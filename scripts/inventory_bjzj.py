"""Build a read-only, lexical inventory for the supplied BJZJ source snapshot."""

import argparse
import csv
import hashlib
import json
import re
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

import yaml


def without_comments(source):
    pattern = r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*[\s\S]*?\*/'
    return re.sub(pattern, lambda m: re.sub(r"[^\n]", " ", m[0])
                  if m[0].startswith(("//", "/*")) else m[0], source)


def annotations(source):
    found = []
    for match in re.finditer(r"@([\w.]+)\b", source):
        end = match.end()
        start = end
        while end < len(source) and source[end].isspace():
            end += 1
        if end < len(source) and source[end] == "(":
            depth = 1
            end += 1
            while depth and end < len(source):
                if source[end] == '"':
                    string = re.match(r'"(?:\\.|[^"\\])*"', source[end:])
                    if string:
                        end += string.end()
                        continue
                if source[end] == "(":
                    depth += 1
                elif source[end] == ")":
                    depth -= 1
                end += 1
        else:
            end = start
        found.append((match.start(), end, match[1].split(".")[-1], source[match.end():end]))
    return found


def line_at(source, position):
    return source.count("\n", 0, position) + 1


def module_for(path):
    return path.parts[0] if len(path.parts) > 1 else "根目录元数据"


def write_csv(out, name, rows, columns):
    with (out / name).open("w", encoding="utf-8-sig", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=columns, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    root = args.source.resolve()
    out = args.output.resolve()
    out.mkdir(parents=True, exist_ok=True)
    ignored = {".git", ".idea", "target", "node_modules"}
    files = [p for p in sorted(root.rglob("*")) if p.is_file()
             and not ignored.intersection(p.relative_to(root).parts)]
    ledger, classes, routes, automatic, access, tables, fields, configs, dependencies, rules = ([] for _ in range(10))
    ddl_tables, ddl_fields = [], []
    method_pattern = re.compile(
        r"(?m)^[ \t]*(?:(?:public|private|protected|static|final|abstract|default|synchronized)\s+)*"
        r"([\w.]+(?:\s*<[^;{}()]+>)?(?:\[\])?)\s+(\w+)\s*\(")
    for path in files:
        relative = path.relative_to(root)
        common = dict(module=module_for(relative), path=relative.as_posix())
        raw = path.read_bytes()
        ledger.append(dict(common, size=len(raw), sha256=hashlib.sha256(raw).hexdigest(), extension=path.suffix.lower()))
        if path.suffix == ".java":
            source = without_comments(raw.decode("utf-8-sig", errors="replace"))
            ann = annotations(source)
            masked = list(source)
            for start, end, _, _ in ann:
                masked[start:end] = ["\n" if c == "\n" else " " for c in source[start:end]]
            plain = "".join(masked)
            declaration = re.search(r"\b(class|interface|enum|record)\s+(\w+)", plain)
            if not declaration:
                classes.append(dict(common, symbol=path.stem, package="", category="无类型声明，待人工核对",
                                    line=1, test="/src/test/" in path.as_posix()))
                continue
            name = declaration[2]
            package = re.search(r"\bpackage\s+([\w.]+)", source)
            kind = declaration[1]
            tags = {a[2] for a in ann}
            if "Entity" in tags or "TableName" in tags:
                category = "entity"
            elif kind == "enum":
                category = "enum"
            elif "/rule/" in relative.as_posix():
                category = "rule"
            elif "Dto" in name or "DTO" in name or "/dto/" in relative.as_posix():
                category = "DTO"
            elif name.endswith(("Vo", "VO", "Response")) or "/Vo/" in relative.as_posix():
                category = "VO/response"
            elif name.endswith(("Request", "Query", "Command", "Event", "Updater")):
                category = re.sub(r".*(Request|Query|Command|Event|Updater)$", r"\1", name)
            elif "Configuration" in tags or name.endswith("Config"):
                category = "config"
            elif "Repository" in name or "/mapper/" in relative.as_posix():
                category = "data-access-or-mapper"
            else:
                category = kind
            classes.append(dict(common, symbol=name, package=package[1] if package else "", category=category,
                                line=line_at(source, declaration.start()), test="/src/test/" in path.as_posix()))
            methods = list(method_pattern.finditer(plain))
            is_client = "FeignClient" in tags
            class_mapping = []
            for start, end, tag, content in ann:
                if tag in {"RequestMapping", "FeignClient"} and start < declaration.start():
                    if tag == "FeignClient":
                        match = re.search(r'\bpath\s*=\s*"([^"]*)"', content)
                        if match:
                            class_mapping.append(match[1])
                    else:
                        match = re.search(r'(?:\b(?:value|path)\s*=\s*)?(\{?\s*"[^"]*"(?:\s*,\s*"[^"]*")*\s*\}?)', content)
                        if match:
                            class_mapping.extend(re.findall(r'"([^"]*)"', match[1]))
            for start, end, tag, content in ann:
                if start < declaration.end():
                    continue
                method = next((m for m in methods if m.start() >= end and not plain[end:m.start()].strip()), None)
                if method is None:
                    continue
                item = dict(common, symbol=name + "." + method[2], line=line_at(source, start),
                            test="/src/test/" in path.as_posix())
                if tag in {"RequestMapping", "GetMapping", "PostMapping", "PutMapping", "DeleteMapping", "PatchMapping"}:
                    match = re.search(r'(?:\b(?:value|path)\s*=\s*)?(\{?\s*"[^"]*"(?:\s*,\s*"[^"]*")*\s*\}?)', content)
                    paths = re.findall(r'"([^"]*)"', match[1]) if match else [""]
                    http = tag.replace("Mapping", "").upper()
                    if tag == "RequestMapping":
                        http = ",".join(re.findall(r"RequestMethod\.(\w+)", content)) or "ANY"
                    prefix = class_mapping or [""]
                    for base in prefix:
                        for route in paths:
                            routes.append(dict(item, direction="client" if is_client else "provider", http=http,
                                               route="/" + "/".join(v.strip("/") for v in (base, route) if v.strip("/"))))
                if tag in {"Scheduled", "EventListener", "TransactionalEventListener", "Subscribe", "PostConstruct"}:
                    automatic.append(dict(item, trigger=tag, declaration=re.sub(r"\s+", " ", content),
                                          activation="当前类可见组件声明" if tags.intersection({"Component", "Service", "Configuration"})
                                          else "需核实实例注册或显式调用"))
            if "implements SimpleJob" in source:
                method = next((m for m in methods if m[2] == "execute"), None)
                automatic.append(dict(common, symbol=name + ".execute", trigger="ElasticJob SimpleJob",
                                      line=line_at(source, method.start()) if method else line_at(source, declaration.start()),
                                      test="/src/test/" in path.as_posix(),
                                      declaration="调度配置需与运行环境核对"))
            if "SpringBootApplication" in tags:
                automatic.append(dict(common, symbol=name + ".main", trigger="SpringBootApplication",
                                      test="/src/test/" in path.as_posix(),
                                      line=line_at(source, declaration.start()), declaration="启动入口"))
            if category == "data-access-or-mapper":
                access.append(dict(common, symbol=name, type="ORM/SQL候选" if "repository" in relative.as_posix().lower()
                                   or "BaseMapper" in source or "@Mapper" in source else "含对象转换映射，待区分"))
            for start, end, tag, content in ann:
                if tag in {"Table", "TableName"}:
                    match = re.search(r'"([^"]+)"', content)
                    if match:
                        tables.append(dict(common, table=match[1], evidence=tag, line=line_at(source, start), symbol=name))
            for field in re.finditer(r"(?m)^\s*(?:private|protected|public)\s+(?!static\b)([\w.<>,? \[\]]+)\s+(\w+)\s*(?:=[^;\n]*)?;", plain):
                fields.append(dict(common, symbol=name, java_type=field[1].strip(), field=field[2],
                                   line=line_at(source, field.start()), category=category))
            if category == "rule":
                rules.append(dict(common, symbol=name, sha256=hashlib.sha256(raw).hexdigest()))
            for match in re.finditer(r"\$\{([^}\n]+)\}", source):
                configs.append(dict(common, key=match[1].split(":", 1)[0], evidence="Java配置引用",
                                    line=line_at(source, match.start())))
        elif path.name == "pom.xml":
            xml = ET.fromstring(raw)
            ns = {"m": "http://maven.apache.org/POM/4.0.0"}
            for tag in ("m:parent", "m:dependencies/m:dependency", "m:dependencyManagement/m:dependencies/m:dependency"):
                for element in xml.findall(tag, ns):
                    dependencies.append(dict(common, kind=tag, group=element.findtext("m:groupId", "", ns),
                                             artifact=element.findtext("m:artifactId", "", ns),
                                             version=element.findtext("m:version", "managed", ns)))
        elif path.suffix.lower() in {".yml", ".yaml"}:
            try:
                documents = list(yaml.safe_load_all(raw.decode("utf-8-sig")))
                def walk(value, prefix=""):
                    if isinstance(value, dict):
                        for key, child in value.items():
                            walk(child, f"{prefix}.{key}".strip("."))
                    elif isinstance(value, list):
                        for index, child in enumerate(value):
                            walk(child, f"{prefix}[{index}]")
                    else:
                        configs.append(dict(common, key=prefix, evidence="YAML键，配置值省略", line=""))
                for document in documents:
                    walk(document)
            except yaml.YAMLError:
                configs.append(dict(common, key="解析失败，待人工核对", evidence="YAML", line=""))
        elif path.suffix.lower() == ".properties":
            for index, line in enumerate(raw.decode("utf-8-sig", errors="replace").splitlines(), 1):
                match = re.match(r"\s*([^#!\s][^=:]*?)\s*[=:]", line)
                if match:
                    configs.append(dict(common, key=match[1].strip(), evidence="properties键，配置值省略", line=index))
        if path.suffix.lower() == ".sql":
            ddl_source = raw.decode("utf-8-sig", errors="replace")
            for create in re.finditer(r"CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?"
                                      r"(`[^`]+`(?:\.`[^`]+`)?|[\w.]+)\s*\(([\s\S]*?)\)\s*(?:ENGINE|;)",
                                      ddl_source, re.I):
                table = create[1].replace("`", "")
                ddl_tables.append(dict(common, table=table, line=line_at(ddl_source, create.start())))
                for field in re.finditer(r"(?m)^\s*`([^`]+)`\s+([^\n]+)", create[2]):
                    ddl_fields.append(dict(common, table=table, field=field[1], definition=field[2].rstrip(",\r "),
                                           line=line_at(ddl_source, create.start(2) + field.start())))
        if path.suffix.lower() in {".java", ".xml", ".sql"}:
            source = raw.decode("utf-8-sig", errors="replace")
            source = without_comments(source) if path.suffix == ".java" else re.sub(r"<!--[\s\S]*?-->|/\*[\s\S]*?\*/|--[^\n]*", "", source)
            identifier = r"(?:`[^`]+`|\w+)(?:\s*\.\s*(?:`[^`]+`|\w+))*"
            sql_pattern = (r"\b(from|join|update|insert\s+into|delete\s+from|create\s+table(?:\s+if\s+not\s+exists)?)\s+("
                           + identifier + ")")
            for match in re.finditer(sql_pattern, source, re.I):
                if match[1].lower() == "update" and not re.match(r"\s+set\b", source[match.end():], re.I):
                    continue
                candidate = re.sub(r"[`\s]", "", match[2])
                if candidate.lower() not in {"set", "select", "the", "a", "this", "new"}:
                    tables.append(dict(common, table=candidate, evidence="SQL词法候选", line=line_at(source, match.start()), symbol=""))

    main_rules = {row["path"].split("/rule/", 1)[-1]: row for row in rules if row["module"] == "ccic-evaluate-service"}
    demo_rules = {row["path"].split("/rule/", 1)[-1]: row for row in rules if row["module"] == "ccic-demo"}
    comparisons = []
    for name in sorted(main_rules.keys() & demo_rules.keys()):
        main_rule, demo_rule = main_rules[name], demo_rules[name]
        comparisons.append(dict(rule=name, main_path=main_rule["path"], demo_path=demo_rule["path"],
                                same_bytes=main_rule["sha256"] == demo_rule["sha256"],
                                same_lines=(root / main_rule["path"]).read_text(encoding="utf-8-sig").splitlines()
                                == (root / demo_rule["path"]).read_text(encoding="utf-8-sig").splitlines()))
    outputs = [("source-files.csv", ledger, ["module", "path", "extension", "size", "sha256"]),
               ("java-assets.csv", classes, ["module", "path", "package", "symbol", "category", "line", "test"]),
               ("interfaces.csv", routes, ["module", "path", "symbol", "direction", "http", "route", "line", "test"]),
               ("automatic-entries.csv", automatic, ["module", "path", "symbol", "trigger", "declaration", "line", "test", "activation"]),
               ("data-access-candidates.csv", access, ["module", "path", "symbol", "type"]),
               ("table-candidates.csv", tables, ["module", "path", "table", "evidence", "line", "symbol"]),
               ("field-candidates.csv", fields, ["module", "path", "symbol", "category", "java_type", "field", "line"]),
               ("config-keys.csv", configs, ["module", "path", "key", "evidence", "line"]),
               ("pom-dependencies.csv", dependencies, ["module", "path", "kind", "group", "artifact", "version"]),
               ("rule-classes.csv", rules, ["module", "path", "symbol", "sha256"]),
               ("rule-comparison.csv", comparisons, ["rule", "main_path", "demo_path", "same_bytes", "same_lines"]),
               ("ddl-tables.csv", ddl_tables, ["module", "path", "table", "line"]),
               ("ddl-fields.csv", ddl_fields, ["module", "path", "table", "field", "definition", "line"])]
    for name, rows, columns in outputs:
        write_csv(out, name, rows, columns)
    summary = dict(date="2026-11-09", source=str(root), language="zh-CN", status="in-progress",
                   parser="词法候选清单，尚未完成所有功能与物理数据库的语义归属",
                   exclusions={".idea": "IDE元数据", ".git": "版本控制内部文件", "target": "构建产物", "node_modules": "第三方依赖"},
                   counts={name: len(rows) for name, rows, _ in outputs},
                   modules={module: dict(files=sum(v["module"] == module for v in ledger),
                                         java=sum(v["module"] == module for v in classes),
                                         provider_routes=sum(v["module"] == module and v["direction"] == "provider" for v in routes),
                                         client_routes=sum(v["module"] == module and v["direction"] == "client" for v in routes),
                                         automatic_entries=sum(v["module"] == module and not v["test"] for v in automatic))
                            for module in sorted({v["module"] for v in ledger})},
                   rule_families=dict(Counter((r["module"] + "/" + Path(r["path"]).parent.name) for r in rules)))
    (out / "inventory-summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
