"""Run a fixed, synthetic integration test in fresh scratch directories only."""
import argparse
from hashlib import sha256
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
from xml.etree import ElementTree

here = Path(__file__).resolve().parent


def check(valid, reason):
    if not valid:
        raise RuntimeError(reason)


def digest(path):
    return sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("skill", type=Path)
    scripts = parser.parse_args().skill.resolve() / "scripts"
    root = Path(tempfile.mkdtemp(prefix="team-lookup-"))
    print("Scratch", root, flush=True)
    project = root / "trial"
    java = project / "src/main/java/com/zdph/trial/domain/trialpart"
    entity = java / "TrialPart.java"
    mapper = java / "mapper/TrialPartMapper.java"
    report = {"builds": [], "checks": []}
    mvn = shutil.which("mvn")
    check(mvn, "Maven not found")

    def generate(script, *args):
        subprocess.run([sys.executable, "-B", "-X", "utf8", scripts / script,
                        *args, "--apply"], cwd=root, check=True)

    def build(name, goal):
        with (root / (name + ".log")).open("wb") as log:
            subprocess.run([mvn, "-B", "-o", goal], cwd=project,
                           stdout=log, stderr=subprocess.STDOUT, check=True)
        report["builds"].append([name, goal])
        print(name, "OK", flush=True)

    generate("scaffold.py", project, "--artifact", "trial-service", "--package",
             "trial", "--application", "TrialApplication")
    generate("render.py", here / "model.json", project)
    check(not mapper.exists(), "Mapper present before first compile")
    build("initial", "compile")
    check(mapper.exists(), "GenMapper did not produce the expected interface")
    source = entity.read_text(encoding="utf8")
    lines = [line for line in source.splitlines(keepends=True)
             if not line.startswith(("@GenMapper(", "import com.bjzdph.codegen.mapper.GenMapper;"))]
    check(len(lines) + 2 == len(source.splitlines()), "Unexpected GenMapper annotation")
    entity.write_bytes("".join(lines).encode())
    body = mapper.read_text(encoding="utf8").rstrip()
    check(body.endswith("}") and "@Mapper" in body and "entityToVo(" not in body,
          "Unexpected mapper structure")
    check(body.count("@Mapper\n") == 1, "Expected a plain MapStruct annotation")
    body = body.replace("@Mapper\n", "@Mapper(uses = com.bjzdph.common.mapper.DateMapper.class)\n")
    prefix = "com.zdph.trial.domain.trialpart."
    method = "    " + prefix + "vo.TrialPartVo entityToVo(" + prefix + "TrialPart entity);"
    mapper.write_bytes((body[:-1].rstrip() + "\n\n" + method + "\n}\n").encode())
    expected = digest(mapper)
    generate("render.py", here / "lookup.json", project)
    snapshots = []
    for name in ("first", "second"):
        check("@GenMapper" not in entity.read_text(encoding="utf8"), "Mapper trigger still enabled")
        if name == "second":
            (project / "target").rename(root / "first-target")
        build(name, "test")
        check(digest(mapper) == expected, "Mapper was overwritten")
        generated = project / "target/generated-sources/annotations"
        types = [*java.rglob("*.java"), *generated.rglob("*.java")]
        names = {p.stem for p in types}
        required = {"TrialPartMapperImpl", "QTrialPart", "TrialPartMapper"}
        required.update(p + "TrialPart" + suffix for p in ("", "Base")
                        for suffix in ("Dto", "Vo", "Updater"))
        required.add("TrialPartQuery")
        check(not required - names, str(required - names))
        snapshots.append({p.relative_to(project).as_posix(): digest(p) for p in types
                          if p.stem in required})
        suites = [ElementTree.parse(p).getroot() for p in
                  (project / "target/surefire-reports").glob("TEST-*.xml")]
        tests = [test.get("name") for suite in suites for test in suite.findall("testcase")]
        check(len(tests) == 4 and all(int(suite.get("skipped")) == 0 for suite in suites),
              "Expected four tests")
        report[name] = sorted(tests)
    check(snapshots[0] == snapshots[1], "Derived source contents changed")
    report["checks"] = ["GenMapper disabled", "Mapper preserved", "two builds match"]
    report["sourceHashes"] = snapshots[0]
    report["inputHashes"] = {p.relative_to(here).as_posix(): digest(p)
                             for p in sorted(here.rglob("*")) if p.suffix in (".py", ".tpl", ".json")}
    (root / "verification.json").write_bytes(json.dumps(report, indent=2).encode())
    print("Verified", root / "verification.json")


if __name__ == "__main__":
    main()
