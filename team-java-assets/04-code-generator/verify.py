"""Exercise processors only in a new disposable module. Run with an installed skill directory."""
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import zipfile
from xml.etree import ElementTree as ET

skill = Path(sys.argv[1]).resolve()
scripts = skill/"scripts"
here = Path(__file__).resolve().parent
root = Path(tempfile.mkdtemp(prefix="team-ph-apt-")).resolve()
print(root,flush=True)
project = root/"service"
main = project/"src/main/java/com/zdph/trial/domain/trialpart"
entity = main/"TrialPart.java"
mapper = main/"mapper/TrialPartMapper.java"
generated = project/"target/generated-sources/annotations"
report = {"framework":"com.bjzdph","builds":[],"checks":[]}


def check(condition, description):
    if not condition:
        raise RuntimeError(description)
    report["checks"].append(description)


def digest(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()


def run(script,*args,expected=0):
    result=subprocess.run([sys.executable,"-B","-X","utf8",scripts/script,*args],
                          cwd=root,capture_output=True,encoding="utf8")
    if result.returncode!=expected:
        raise RuntimeError(result.stdout+result.stderr)
    return result.stdout


def preflight(expected):
    return json.loads(run("check_codegen.py",project,expected=expected))


def build(label,goal="compile",failure=False):
    if (project/"target").exists():
        (project/"target").rename(root/("before-"+label))
    log=root/(label+".log")
    with log.open("wb") as stream:
        result=subprocess.run([shutil.which("mvn"),"-B","-o",goal],cwd=project,
                              stdout=stream,stderr=subprocess.STDOUT)
    if bool(result.returncode)!=failure:
        raise RuntimeError(str(log))
    report["builds"].append(dict(label=label,goal=goal,exit=result.returncode))
    print(label,result.returncode,flush=True)


def snapshot():
    items=[p for p in main.rglob("*.java") if p.stem in
           {"TrialPart"+x for x in ["Mapper","Dto","Vo","Query","Updater"]}]
    items.extend(generated.rglob("*.java"))
    return {p.relative_to(project).as_posix():digest(p) for p in sorted(items)}


run("scaffold.py",project,"--artifact","trial-service","--package","trial",
    "--application","TrialApplication","--apply")
plan=here/"fixture.json"
def stage(mode):
    run("objects.py",mode,project,"--plan",plan,"--apply")
stage("model")
source=entity.read_text(encoding="utf8")
report["initial"]=preflight(0)
check(len(report["initial"]["writes"])==5,"five source outputs predicted")
build("initial")
paths=[project/x["path"] for x in report["initial"]["writes"]]
check(all(p.is_file() for p in paths),"five sources materialized on first compile")
report["blocked"]=preflight(1)["blocked"]
check(len(report["blocked"])==1 and "Mapper.java" in report["blocked"][0],"active GenMapper blocks repeat")
# Deliberate destructive experiment limited to this run's synthetic files.
for p in paths:
    with p.open("ab") as out:
        out.write(b"\n// disposable marker\n")
build("overwrite")
check(all(b"disposable marker" not in p.read_bytes() for p in paths),"five markers overwritten with default overrideSource=false")
stage("handoff")
expected=digest(mapper)
check("dtoToEntity(" in mapper.read_text() and "@GenMapper" not in entity.read_text(),"handoff completed")
stage("service")
report["postHandoff"]=preflight(0)
check(len(report["postHandoff"]["writes"])==4,"only four regenerations after handoff")
test=project/"src/test/java/com/zdph/trial/OperationsTest.java"
shutil.copyfile(here/"OperationsTest.java",test)
for name in ("first","second"):
    build(name,"test")
    check(digest(mapper)==expected,name+" hand-written Mapper unchanged")
    suites=[ET.parse(x).getroot() for x in (project/"target/surefire-reports").glob("TEST-*.xml")]
    cases=[x.get("name") for suite in suites for x in suite.findall("testcase")]
    check(len(cases)==2 and all(s.get("skipped")=="0" for s in suites),name+" tests executed")
    report[name]=snapshot()
    report["tests"]=sorted(cases)
check(report["first"]==report["second"],"stable source bytes across two clean outputs")
base=generated/"com/zdph/trial/domain/trialpart"
for suffix in ("Dto","Vo","Updater"):
    text=(base/suffix.lower()/("BaseTrialPart"+suffix+".java")).read_text()
    check("getLabel()" in text and ("getEnabled()" in text)==(suffix=="Vo"),suffix+" field selection")
query=main/"query/TrialPartQuery.java"
check("String label" in query.read_text() and "enabled" not in query.read_text(),"QueryItem selection")
check((base/"mapper/TrialPartMapperImpl.java").is_file() and (base/"QTrialPart.java").is_file(),"MapStruct and QueryDSL outputs")
javap=subprocess.run([shutil.which("javap"),"-classpath",project/"target/classes",
                      "com.zdph.trial.domain.trialpart.TrialPart"],capture_output=True,check=True)
check(b"getLabel()" in javap.stdout and b"setLabel(" in javap.stdout,"Lombok accessors in bytecode")
original=entity.read_text(encoding="utf8")
entity.write_text(original.replace("private String label;","private String label;\n\n    @com.bjzdph.codegen.query.QueryItem\n    private Integer rankNo;"),encoding="utf8")
build("new-field")
check("rankNo" in query.read_text() and digest(mapper)==expected,"new field propagated without changing Mapper")
entity.write_text(original,encoding="utf8")
build("removed-field")
check("rankNo" not in query.read_text() and digest(mapper)==expected,"field removal propagated without changing Mapper")
entity.write_text(original.replace("private String label;","private String label;\n    private int quantity;"),encoding="utf8")
build("primitive",failure=True)
logs=(root/"primitive.log").read_bytes()
check(any("原始类型".encode(enc) in logs for enc in ["gbk","utf8"]),"primitive rejected by Updater processor")
entity.write_text(original,encoding="utf8")
report["inputs"]={p.name:digest(p) for p in [plan,here/"OperationsTest.java",here/"verify.py",
                    scripts/"check_codegen.py",scripts/"objects.py",scripts/"scaffold.py"]}
(root/"verification.json").write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf8")
print("PASS",len(report["checks"]),flush=True)
