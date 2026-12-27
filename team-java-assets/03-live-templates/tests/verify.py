"""Check method selection and both Maven samples in a fresh scratch directory."""
from pathlib import Path
import sys
import subprocess
import json
import shutil
import tempfile
import itertools
import re
import xml.etree.ElementTree as ET
import hashlib

tests = Path(__file__).resolve().parent
skill = Path(sys.argv[1]).resolve()
scripts = skill / "scripts"
sys.path.insert(0,str(scripts))
import objects as obj

scratch = Path(tempfile.mkdtemp(prefix="team-live-test-"))
print(scratch,flush=True)
plan = json.loads((tests/"full.json").read_text(encoding="utf8"))
report = {"framework":"com.bjzdph","combinations":0,"projects":{}}
xml = obj.export_idea("com.bjzdph")
assert xml == (obj.ASSETS/"idea/bjzdph.xml").read_text(encoding="utf8")
templates = ET.fromstring(xml)
assert len(templates)==len(set(t.get("name") for t in templates))==41
for item in templates:
    assert {x.get("name") for x in item.findall("variable")} == set(obj.VAR.findall(item.get("value")))-{"END"}
report["ideaShortcuts"]=len(templates)
names = list(obj.METHODS)
for selection in itertools.product(range(3), repeat=6):
    if not any(selection):
        continue
    a = [n for n,i in zip(names,selection) if i]
    h = [n for n,i in zip(names,selection) if i==2]
    p = obj.parameters(dict(plan,methods=a,http=h),None)
    units = obj.compose(p,"service")
    assert len(units) == 2+bool(h)
    for key,text in units.items():
        assert not obj.VAR.search(text)
        if "Controller.java" in key:
            assert all(bool(re.search(r"\b"+op+r"\(",text))==(op in h) for op in names)
        else:
            for op in names:
                name = op if op.startswith("findBy") else op+"TrialPart"
                assert bool(re.search(r"\b"+name+r"\(",text)) == (op in a),(op,key,a)
    entity = next(iter(obj.compose(p,"model").values()))
    assert "com.bjzdph.jpa.support" in entity
    for kind in ["Vo","Query","Dto","Updater","Mapper"]:
        assert ("@Gen"+kind+"(" in entity)==any(kind in obj.OPERATIONS[op] for op in a)
    report["combinations"]+=1
assert report["combinations"]==728
for bad in [dict(methods=[]),dict(methods=["update"],http=["create"]),dict(methods=["unknown"]),
            dict(methods=["create","create"]),dict(sort=""),dict(invalidAction="bad.name")]:
    try:
        obj.parameters(dict(plan,**bad),None)
    except (ValueError,KeyError,obj.argparse.ArgumentTypeError):
        pass
    else:
        raise AssertionError(bad)
print("selection matrix OK",flush=True)
def run(*args,fail=False):
    status=subprocess.run([sys.executable,"-B","-X","utf8",*args],capture_output=True,encoding="utf8")
    assert bool(status.returncode)==fail,status.stderr
    return status.stdout
for mode, config in [("lookup",obj.ASSETS/"lookup.json"),("full",tests/"full.json")]:
    project=scratch/mode
    def stage(op,*flags,fail=False):
        return run(scripts/"objects.py",op,project,"--plan",config,*flags,fail=fail)
    def build(goal):
        with (scratch/(mode+goal+".log")).open("wb") as stream:
            subprocess.run([shutil.which("mvn"),"-B","-o",goal],cwd=project,stdout=stream,stderr=subprocess.STDOUT,check=True)
    run(scripts/"scaffold.py",project,"--artifact","trial-service","--package","trial",
        "--application","TrialApplication","--apply")
    assert "CREATE " in stage("model")
    stage("model","--apply")
    assert "CREATED 0" in stage("model","--apply")
    build("compile")
    mapper=project/"src/main/java/com/zdph/trial/domain/trialpart/mapper/TrialPartMapper.java"
    if mode=="full":
        assert "REMOVE" in stage("handoff")
        stage("service","--apply",fail=True)
        stage("handoff","--apply")
        old=mapper.read_bytes()
        stage("model","--apply",fail=True)
        stage("handoff","--apply",fail=True)
    else:
        assert not mapper.exists()
    stage("service","--apply")
    assert "CREATED 0" in stage("service","--apply")
    shutil.copyfile(tests/mode/"OperationsTest.java",project/"src/test/java/com/zdph/trial/OperationsTest.java")
    build("test")
    if mode=="full":
        assert old==mapper.read_bytes()
    suites=[ET.parse(p).getroot() for p in (project/"target/surefire-reports").glob("TEST-*.xml")]
    cases=[t.get("name") for x in suites for t in x.findall("testcase")]
    assert len(cases)==2 and all(x.get("skipped")=="0" for x in suites)
    report["projects"][mode]=sorted(cases)
    print(mode,"OK",flush=True)
report["hashes"]={str(p.relative_to(skill).as_posix()):hashlib.sha256(p.read_bytes()).hexdigest()
                  for p in [scripts/"objects.py",*sorted(obj.ASSETS.rglob("*"))] if p.is_file()}
(scratch/"results.json").write_text(json.dumps(report,indent=2),encoding="utf8")
