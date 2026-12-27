"""Read-only preflight for the team's single-module Maven annotation processors."""
import argparse
import json
from pathlib import Path
import re
import sys

# Keep offsets intact while excluding comments, strings and character literals.
LEX = re.compile(r'//[^\r\n]*|/\*.*?\*/|"(?:\\.|[^"\\])*"|'+r"'(?:\\.|[^'\\])*'", re.S)
TRIGGER = re.compile(r'@\s*(?:[\w$]+\s*\.\s*)*Gen(Dto|Vo|Query|Updater|Mapper)\b')
TYPE = re.compile(r'\b(?:class|interface|enum)\s+([\w$]+)\b')
PARAM = re.compile(r'\s*(pkgName|sourcePath|overrideSource|jpa)\s*=\s*("[^"\\\r\n]*"|true|false)\s*')
PKG = re.compile(r'[^\W\d]\w*(?:\.[^\W\d]\w*)*')


def inspect(project):
    base = project / "src/main/java"
    if not (project / "pom.xml").is_file() or not base.is_dir():
        raise ValueError("Specify one Maven module containing pom.xml and src/main/java")
    if not base.resolve().is_relative_to(project):
        raise ValueError("Source directory outside the module")
    report = {"files": 0, "writes": [], "blocked": []}
    owners = {}
    for f in sorted(base.rglob("*.java")):
        path = f.relative_to(project).as_posix()
        if not f.resolve().is_relative_to(base.resolve()):
            report["blocked"].append(path + ": source outside module")
            continue
        report["files"] += 1
        raw = f.read_text(encoding="utf-8-sig")
        masked = LEX.sub(lambda m: " "*len(m[0]), raw)
        if re.search(r'\\u+[\da-fA-F]{4}',masked):
            report["blocked"].append(path + ": check Java Unicode escapes")
            continue
        for trigger in TRIGGER.finditer(masked):
            kind = trigger[1]
            source = path + ":" + str(raw.count("\n",0,trigger.start())+1)
            args = re.compile(r'\s*\(([^()]*)\)').match(masked, trigger.end())
            if not args or TYPE.findall(masked) != [f.stem] or not TYPE.search(masked,args.end()):
                report["blocked"].append(source + ": check nonstandard declaration")
                continue
            content = raw[args.start(1):args.end(1)]
            tokens = [PARAM.fullmatch(x) for x in content.split(",")]
            if not all(tokens) or len({x[1] for x in tokens}) != len(tokens):
                report["blocked"].append(source + ": resolve annotation arguments manually")
                continue
            values = {x[1]:x[2] for x in tokens}
            pkg = values.get("pkgName","")
            if (not pkg.startswith('"') or not PKG.fullmatch(pkg[1:-1]) or
                    values.get("sourcePath",'"src/main/java"') != '"src/main/java"'):
                report["blocked"].append(source + ": custom sourcePath or package")
                continue
            target = base.joinpath(*pkg[1:-1].split("."),f.stem+kind+".java")
            dest = target.relative_to(project).as_posix()
            key = target.resolve()
            if not key.is_relative_to(base.resolve()) or target.is_symlink():
                report["blocked"].append(source + ": check linked output " + dest)
                continue
            if key in owners:
                report["blocked"].append(source + ": same output as " + owners[key])
            owners[key] = source
            state = "new"
            if target.exists():
                state = "review-regeneration"
                if kind == "Mapper" or not target.is_file():
                    state = "blocked"
                    report["blocked"].append(source + ": protect existing " + dest)
            report["writes"].append(dict(source=source,annotation="Gen"+kind,path=dest,state=state))
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("module",type=Path)
    args = parser.parse_args()
    try:
        report = inspect(args.module.resolve())
    except (OSError,ValueError) as error:
        parser.error(str(error))
    print(json.dumps(report,ensure_ascii=False,indent=2))
    return 1 if report["blocked"] else 0


if __name__=="__main__":
    sys.exit(main())
