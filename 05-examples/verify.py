"""Compile the four isolated examples using the installed Java skill and cached Maven artifacts."""
from pathlib import Path
from xml.etree import ElementTree as ET
import hashlib, json, shutil, subprocess, sys, tempfile

root = Path(__file__).resolve().parent
demo = root/"demo"
scripts = Path(sys.argv[1]).resolve()/"scripts"
run = Path(tempfile.mkdtemp(prefix="ph-examples-")).resolve()
project = run/"trial"
print(run, flush=True)


def execute(label, command):
    log = run/(label+".log")
    with log.open("wb") as out:
        result = subprocess.run(command, cwd=project if project.exists() else run,
                                stdout=out, stderr=subprocess.STDOUT)
    if result.returncode:
        raise RuntimeError(str(log))
    print(label, "OK", flush=True)


def generate(label, script, *args):
    execute(label, [sys.executable, "-B", "-X", "utf8", scripts/script, *args])


generate("scaffold","scaffold.py",project,"--artifact","example-service","--package","trial",
         "--application","TrialApplication","--apply")
for stage in ("model","service"):
    generate(stage,"objects.py",stage,project,"--plan",demo/"dictionary.json","--apply")
    if stage=="model":
        generate("preflight","check_codegen.py",project)
        execute("compile",[shutil.which("mvn"),"-B","-o","compile"])
shutil.copytree(demo/"src",project/"src",dirs_exist_ok=True)
generate("recheck","check_codegen.py",project)
execute("test",[shutil.which("mvn"),"-B","-o","test"])
suites = [ET.parse(p).getroot() for p in sorted((project/"target/surefire-reports").glob("TEST-*.xml"))]
cases = {s.get("name"):sorted(t.get("name") for t in s.findall("testcase")) for s in suites}
if sorted(map(len,cases.values())) != [1,4,5] or any(int(s.get(k)) for s in suites for k in ("failures","errors","skipped")):
    raise RuntimeError(str(cases))
report={"cases":cases,"environment":"Java 8 / Maven offline / Spring Boot / H2 / MockMvc",
        "inputs":{p.relative_to(root).as_posix():hashlib.sha256(p.read_bytes()).hexdigest()
                  for p in sorted([Path(__file__).resolve(),*demo.rglob("*")]) if p.is_file()}}
(run/"results.json").write_text(json.dumps(report,indent=2),encoding="utf8")
print("PASS",sum(map(len,cases.values())))
