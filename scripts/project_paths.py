"""Resolve machine-specific inputs without editing the reverse-engineering evidence."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
EXAMPLES = ROOT / "team-java-assets/05-examples"
LOCAL = ROOT / "paths.local.json"


def load_paths():
    settings = json.loads((ROOT / "paths.example.json").read_text(encoding="utf-8"))
    if LOCAL.is_file():
        settings.update(json.loads(LOCAL.read_text(encoding="utf-8-sig")))
    else:
        print("尚未创建 paths.local.json，使用示例配置。")
    return {key: (ROOT / Path(value).expanduser()).resolve() if value else None
            for key, value in settings.items()}


def resolve_evidence(raw, paths):
    match = re.fullmatch(r"[A-Za-z]:/work/gxzd/(invoice|order)services/(.+)",
                         raw.strip("<>").replace("\\", "/"), re.I)
    if not match:
        raise SystemExit("请输入逆向文档中指向发票或订单源码的完整文件路径。")
    key = match[1].lower() + "Services"
    base = paths[key]
    if not base:
        raise SystemExit("请配置 " + key)
    target = (base / match[2]).resolve()
    if base not in target.parents or not target.is_file():
        raise SystemExit("未找到对应文件，请核对本机模块名、路径及版本。")
    print(target)


def check_sources(paths):
    records = json.loads((EXAMPLES / "inventory/sources.json").read_bytes())
    for service in ("invoice", "order"):
        base = paths[service + "Services"]
        if not base or not base.is_dir():
            continue
        group = [r for r in records if r["service"] == service]
        anchor = Path(group[0]["path"])
        matches = [p for p in base.rglob(anchor.name)
                   if p.is_file() and p.as_posix().endswith("/" + anchor.as_posix())]
        # 同一目录可能同时含 Web 和业务服务，按完整样例的相对路径区分。
        if len(matches) > 1:
            scores = {p: sum((p.parents[len(anchor.parts) - 1] / r["path"]).is_file()
                             for r in group) for p in matches}
            matches = [p for p in matches if scores[p] == max(scores.values())]
        if len(matches) != 1:
            print(f"{service} 找到 {len(matches)} 份 {anchor}，请核对本机目录。")
            continue
        package = matches[0].parents[len(anchor.parts) - 1]
        verified = 0
        for record in group:
            candidate = package / record["path"]
            if not candidate.is_file():
                print("缺失", candidate)
            elif hashlib.sha256(candidate.read_bytes()).hexdigest() != record["sha256"]:
                print("内容有差异", candidate)
            else:
                verified += 1
        print(f"{service} 指纹一致 {verified}/{len(group)}  {package}")


def verify(paths):
    env = os.environ.copy()
    repo = paths["mavenRepo"]
    if repo:
        if not repo.is_dir():
            raise SystemExit("mavenRepo 不存在，请检查 paths.local.json")
        env["MAVEN_OPTS"] = (env.get("MAVEN_OPTS", "") +
                             f' "-Dmaven.repo.local={repo}"').strip()
    sys.stdout.flush()
    subprocess.run([sys.executable, "-B", "-X", "utf8", EXAMPLES / "verify.py",
                    ROOT / "skills/team-java-codegen"], env=env, cwd=ROOT, check=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--resolve", metavar="FILE", help="解析历史源码路径")
    mode.add_argument("--verify", action="store_true", help="离线执行 05 样例回归")
    args = parser.parse_args()
    config = load_paths()
    if args.resolve:
        resolve_evidence(args.resolve, config)
    else:
        print("工程", ROOT)
        for key, path in config.items():
            print(key, "可用" if path and path.is_dir() else "未找到", path or "未配置")
        check_sources(config)
        if args.verify:
            verify(config)
