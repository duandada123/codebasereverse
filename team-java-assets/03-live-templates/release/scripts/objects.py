"""Generate object skeletons and IDEA Live Templates from a shared method catalog."""
import argparse
import json
from pathlib import Path
import re
import tempfile
from textwrap import indent
import xml.etree.ElementTree as ET

import render
from scaffold import java_name

ASSETS = Path(__file__).resolve().parents[1] / "assets/objects"
DEFAULT_FRAMEWORK = "com.bjzdph"
VAR = re.compile(r"\$(\w+)\$")


def load(name):
    return json.loads((ASSETS / name).read_text(encoding="utf-8-sig"))


CLASSES = load("classes.json")
METHODS = load("methods.json")
MAPPER = load("mapper.json")
OPERATIONS = {
    "findById": ["Vo"], "findByPage": ["Vo", "Query"],
    "create": ["Dto", "Mapper"], "update": ["Updater"],
    "valid": [], "invalid": []
}


def fill(source, values):
    return VAR.sub(lambda m: values[m[1]], source)


def selection(data, key):
    values = data.get(key, [])
    if (not isinstance(values, list) or any(v not in METHODS for v in values)
            or len(values) != len(set(values))):
        raise ValueError(f"{key} must be a list of distinct names from {list(METHODS)}")
    return [op for op in METHODS if op in values]


def parameters(data, framework):
    if not isinstance(data, dict):
        raise ValueError("Expected a JSON object")
    keys = {"packageSuffix", "companyPackage", "entity", "objectPackage", "camelEntity",
            "tableName", "members", "methods", "http", "route", "validAction",
            "invalidAction", "predicate", "sort", "frameworkPackage"}
    if data.keys() - keys:
        raise ValueError(f"Unknown keys: {sorted(data.keys() - keys)}")
    p = dict(data)
    methods = selection(p, "methods")
    http = selection(p, "http")
    if not methods or not set(http) <= set(methods):
        raise ValueError("Choose methods explicitly. HTTP operations must be a subset.")
    p["frameworkPackage"] = framework or p.get("frameworkPackage", DEFAULT_FRAMEWORK)
    p.setdefault("companyPackage", render.DEFAULT_COMPANY_PACKAGE)
    for key in ["companyPackage", "packageSuffix", "frameworkPackage", "objectPackage",
                "entity", "camelEntity"] + [x+"Action" for x in ("valid","invalid") if x in methods]:
        java_name(p[key])
        if key not in ("companyPackage","packageSuffix","frameworkPackage") and "." in p[key]:
            raise ValueError("Expected one Java identifier: " + key)
    if not re.fullmatch(r"[A-Za-z_]\w*", p["tableName"]):
        raise ValueError("Expected simple table name")
    if http and not re.fullmatch(r"/?[A-Za-z0-9_-]+(?:/[A-Za-z0-9_-]+)*", p["route"]):
        raise ValueError("Expected a literal route")
    if "findByPage" in methods and not all(p[k].strip() for k in ["predicate", "sort"]):
        raise ValueError("Pagination requires a predicate and a stable sort")
    p = render.package_values(p)
    p["domain"] = p["packageName"] + ".domain." + p["objectPackage"]
    p["members"] = indent(fill(p["members"], {"frameworkPackage":p["frameworkPackage"]}), "    ")
    if re.search(r"@[\w.]*Gen(Mapper|Dto|Vo|Query|Updater)\b", p["members"]):
        raise ValueError("The generator owns model annotations")
    p["methods"], p["http"] = methods, http
    return p


def split_imports(text):
    imports, lines = [], []
    for line in text.splitlines():
        if line.startswith("import "):
            imports.append(line[7:-1])
        else:
            lines.append(line)
    return imports, "\n".join(lines).strip()


def unit(pkg, imports, body):
    head = "\n".join("import " + x + ";" for x in sorted(set(imports)))
    return f"package {pkg};\n\n" + (head+"\n\n" if head else "") + body + "\n"


def compose(p, stage):
    entity, domain = p["entity"], p["domain"]
    roles = {
        "entity": (domain, entity), "rep": (domain+".repository", entity+"Repository"),
        "service": (domain+".application", "I"+entity+"Service"),
        "impl": (domain+".application", entity+"ServiceImpl"),
        "controller": (p["packageName"]+".controller", entity+"Controller"),
    }
    outputs = {}
    chosen = ("entity","rep") if stage=="model" else ("service","impl","controller")
    for role in chosen:
        ops = p["http"] if role == "controller" else p["methods"]
        if not ops:
            continue
        pkg, name = roles[role]
        imports, body = split_imports(CLASSES[role])
        imports = [fill(item, p) for item in imports]
        parts, annotations = [], []
        if role == "entity":
            required = {item for op in ops for item in OPERATIONS[op]}
            for kind in ["Dto","Vo","Query","Updater","Mapper"]:
                if kind in required:
                    folder = kind.lower()
                    imports.append(p["frameworkPackage"] + ".codegen." + folder + ".Gen" + kind)
                    annotations.append(f'@Gen{kind}(pkgName = "{domain}.{folder}")')
        if role in ("service","impl","controller"):
            for op in ops:
                extra, code = split_imports(fill(METHODS[op][role], p))
                imports.extend(extra)
                parts.append(indent(code, "    "))
        body = fill(body, dict(p, methods="\n\n".join(parts), annotations="\n".join(annotations)))
        path = "src/main/java/" + pkg.replace(".", "/") + "/" + name + ".java"
        outputs[path] = unit(pkg, imports, body)
    return outputs


def create_files(outputs, target, apply):
    with tempfile.TemporaryDirectory() as scratch:
        root = Path(scratch).resolve()
        files = []
        for i, (path, data) in enumerate(outputs.items()):
            tpl = f"source{i}.tpl"
            (root/tpl).write_bytes(data.encode("utf8"))
            files.append(dict(path=path, template=tpl))
        plan = root/"files.json"
        plan.write_text(json.dumps(dict(baseline="team-object-v1", values={}, files=files)))
        render.generate(plan, target, apply)


def mapper_files(p, target):
    base = "src/main/java/" + p["domain"].replace(".", "/")
    entity = p["entity"]
    return (render.local_file(target, base+"/"+entity+".java"),
            render.local_file(target, base+"/mapper/"+entity+"Mapper.java"))


def handoff(p, target, apply):
    source, mapper = mapper_files(p, target)
    if "create" not in p["methods"]:
        raise ValueError("Only create requires a new Mapper in this catalog")
    raw = source.read_text(encoding="utf8")
    text = mapper.read_text(encoding="utf8")
    pkg, name = p["domain"]+".mapper", p["entity"]+"Mapper"
    annotation = '@GenMapper(pkgName = "' + pkg + '")'
    imp = "import "+p["frameworkPackage"]+".codegen.mapper.GenMapper;"
    if raw.count(imp)!=1 or raw.count(annotation)!=1:
        raise ValueError("Expected the initial entity with precisely one GenMapper")
    if (f"package {pkg};" not in text or "@Mapper\n" not in text
            or not re.search(r"public interface "+re.escape(name)+r"\s*\{\s*"+
                 re.escape(name+" INSTANCE = Mappers.getMapper("+name+".class);")+r"\s*\}\s*\Z", text)):
        raise ValueError("Expected an unmodified generated interface. Protect it manually before rebuilding.")
    new_entity = raw.replace(imp+"\n","").replace(annotation+"\n","")
    if "GenMapper" in new_entity:
        raise ValueError("Cannot confirm that GenMapper was removed")
    new_mapper = text.rstrip()[:-1].rstrip()+"\n\n    "+fill(MAPPER["dtoToEntity"],p)+"\n}\n"
    print("REMOVE GenMapper",source)
    print("ADD dtoToEntity",mapper)
    if apply:
        for path, old, new in [(source,raw,new_entity),(mapper,text,new_mapper)]:
            if path.read_text(encoding="utf8") != old:
                raise ValueError("File changed during handoff")
            with tempfile.NamedTemporaryFile(dir=path.parent,delete=False) as tmp:
                tmp.write(new.encode("utf8"))
            Path(tmp.name).replace(path)


def fully_qualified(source):
    imports, text = split_imports(source)
    for path in sorted(imports,key=len,reverse=True):
        name = path.split(".")[-1]
        text = re.sub(r"(?<![\w.$])"+re.escape(name)+r"(?![\w$])",lambda m:path,text)
    return text


def export_idea(framework):
    root = ET.Element("templateSet",group="bjzdph")
    def add(name, text):
        text = text.replace("$frameworkPackage$",framework)
        item = ET.SubElement(root,"template",name=name,value=text,description=name,
                             toReformat="true",toShortenFQNames="true")
        for key in dict.fromkeys(VAR.findall(text)):
            expr = {"camelEntity":"camelCase(entity)", "lowCase":"camelCase(entity)",
                    "lowEntity":"camelCase(entity)"}.get(key,"")
            if key == "domain" and name.startswith("ph-gen-"):
                expr = "currentPackage()"
            ET.SubElement(item,"variable",name=key,expression=expr,defaultValue="",
                          alwaysStopAt="true")
        ET.SubElement(ET.SubElement(item,"context"),"option",name="JAVA_CODE",value="true")
    for name, text in CLASSES.items():
        text = text.replace("$methods$", "$END$").replace("$annotations$\n","").replace("$members$","    $END$")
        add("ph-"+name,text)
    for op,roles in METHODS.items():
        for role,text in roles.items():
            add("ph-"+role+"-"+op, fully_qualified(text))
    for kind in ["Dto","Vo","Query","Updater","Mapper"]:
        suffix = kind.lower()
        add("ph-gen-"+suffix, f'@{framework}.codegen.{suffix}.Gen{kind}(pkgName = "$domain$.{suffix}")')
    for name,text in MAPPER.items():
        add("ph-mapper-"+name,text)
    for name,text in load("snippets.json").items():
        add(name,text)
    for item in root:
        for v in list(item.findall("variable")):
            if v.get("name")=="END":
                item.remove(v)
    ET.indent(root)
    return ET.tostring(root,encoding="unicode")+"\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("stage",choices=["model","handoff","service","idea"])
    parser.add_argument("target",type=Path)
    parser.add_argument("--plan",type=Path)
    parser.add_argument("--framework",type=java_name)
    parser.add_argument("--apply",action="store_true")
    args = parser.parse_args()
    try:
        target = args.target.resolve()
        if args.stage=="idea":
            create_files({"bjzdph.xml":export_idea(args.framework or DEFAULT_FRAMEWORK)},target,args.apply)
            return
        if not args.plan:
            parser.error("Choose an explicit --plan")
        p = parameters(json.loads(args.plan.read_text(encoding="utf-8-sig")),args.framework)
        source, mapper = mapper_files(p,target)
        if args.stage=="handoff":
            handoff(p,target,args.apply)
            return
        if args.stage=="model" and "create" in p["methods"] and mapper.exists():
            raise ValueError("Existing Mapper. Do not regenerate the model or re-enable GenMapper.")
        if args.stage=="service" and args.apply:
            if not source.exists() or "@GenMapper" in source.read_text(encoding="utf8"):
                raise ValueError("Check the model and complete Mapper handoff first")
            if "create" in p["methods"] and (not mapper.exists() or "dtoToEntity(" not in mapper.read_text(encoding="utf8")):
                raise ValueError("Mapper missing dtoToEntity")
        create_files(compose(p,args.stage),target,args.apply)
    except (OSError, ValueError, KeyError, TypeError, AttributeError, argparse.ArgumentTypeError) as exc:
        parser.error(str(exc))


if __name__ == "__main__":
    main()
