"""Exercise preflight handling of common Java annotation forms without compiling."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile

tool = Path(sys.argv[1]).resolve()/"scripts/check_codegen.py"
with tempfile.TemporaryDirectory(prefix="ph-preflight-") as temp:
    root = Path(temp)
    (root/"pom.xml").write_text("<project/>")
    src = root/"src/main/java"
    src.mkdir(parents=True)
    out = src/"p/mapper/ItemMapper.java"
    out.parent.mkdir(parents=True)
    out.write_text("interface ItemMapper { String handwritten(); }")
    def verify(annotation, status, writes, extra=""):
        (src/"Item.java").write_text(annotation+"\npublic class Item {"+extra+"}",encoding="utf8")
        before = {f:f.read_bytes() for f in root.rglob("*") if f.is_file()}
        result = subprocess.run([sys.executable,"-B","-X","utf8",tool,root],capture_output=True)
        assert result.returncode == status,(annotation,result.stdout,result.stderr)
        assert len(json.loads(result.stdout)["writes"]) == writes
        assert before == {f:f.read_bytes() for f in root.rglob("*") if f.is_file()}
    active = '@GenMapper(pkgName="p.mapper")'
    verify(active,1,1)
    verify("// "+active,0,0)
    verify("/* "+active+" */",0,0,'String text = "@GenMapper";')
    verify('@com.bjzdph.codegen.mapper.GenMapper(\n pkgName = "p.mapper", overrideSource = false)',1,1)
    verify('@GenMapper(pkgName = Paths.ROOT + ".mapper")',1,0)
    verify('@GenMapper(pkgName="p.mapper", sourcePath="../outside")',1,0)
    verify('@GenQuery(pkgName="p.query")',0,1)
    verify('@GenVo(pkgName="p.vo", jpa=false)',0,1)
    verify(active,1,0,"class Nested {}")
    out.unlink()
    verify(active,0,1)
    print("10 preflight cases passed")
