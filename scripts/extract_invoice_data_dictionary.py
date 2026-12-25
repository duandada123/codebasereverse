"""Extract source-declared invoice fields, without inferring production DDL."""
import csv
import hashlib
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = Path(r"E:\work\gxzd\invoiceservices")
OUT = ROOT / "docs/ddd-skill/invoice-validation"
INDEX = ROOT / "docs/invoiceservices/inventory/entity-tables.csv"
FIELD_INDEX = ROOT / "docs/invoiceservices/inventory/entity-fields.csv"
field_pattern = re.compile(r"^\s*(?:private|protected|public)\s+(?!static\b)([\w<>?, .]+?)\s+(\w+)\s*(?:=\s*([^;]+))?;", re.M)


def annotation(prefix, name):
    match = re.search(r"@" + name + r"\s*\((.*?)\)", prefix, re.S)
    return re.sub(r"\s+", " ", match.group(1)).strip() if match else ""


def attr(body, key):
    match = re.search(r"\b" + key + r'\s*=\s*("[^"]*"|[\w.]+)', body)
    return match.group(1).strip('"') if match else "U"


def cell(value):
    return str(value).replace("|", "\\|").replace("\n", " ")


tables = list(csv.DictReader(INDEX.open(encoding="utf-8-sig", newline="")))
previous = list(csv.DictReader(FIELD_INDEX.open(encoding="utf-8-sig", newline="")))
rows, manifest = [], []
md = ["# D5 源码字段字典", "", "日期：2026-11-05。依据 30 个显式 @Table 实体逐字段提取；这是源码声明，不是生产 DDL。", "", "字段意义取自 @FieldDesc；没有说明时标 U，不从字段名猜测已确认业务规则。未显式指定的物理列名、SQL 类型、可空、唯一及索引均 U。Java 声明初值不等于数据库默认值；init() 的条件初始化另见主设计。", "", "此表只列各类自身声明字段。BaseJpaAggregate 继承字段另见 data-and-implementation.md 的基类核对，不将 SZ 基类自动填为旧 GX DDL。方法中的初始化、运行命名策略、自动应用的转换器、XML 映射及实际数据库约束不由本脚本解析。", "", "机器可读结果：[data-fields.csv](data-fields.csv)；证据指纹：[data-source-manifest.json](data-source-manifest.json)。", ""]
for table in tables:
    path = SOURCE / table["File"]
    source = path.read_text(encoding="utf-8-sig")
    matches = list(field_pattern.finditer(source))
    seen = set()
    md += [f"## {table['Table']} — {table['Entity']}", "", f"模块：{table['Module']}；[源码]({path.as_posix()}:{table['Line']})。", "", "| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |", "| --- | --- | --- | --- | --- | --- |"]
    last = 0
    for match in matches:
        java_type, name, initial = match.groups()
        prefix = source[last:match.start()]
        last = match.end()
        column = annotation(prefix, "Column")
        desc = attr(annotation(prefix, "FieldDesc"), "name")
        converter = attr(annotation(prefix, "Convert"), "converter")
        line = source.count("\n", 0, match.start()) + 1
        # Regex includes leading whitespace/newlines; locate the declaration itself.
        while not source.splitlines()[line - 1].strip():
            line += 1
        row = {
            "module": table["Module"], "table": table["Table"], "entity": table["Entity"],
            "java_field": name, "java_type": java_type.strip(), "meaning_annotation": desc,
            "column_name_explicit": attr(column, "name"), "sql_type_explicit": attr(column, "columnDefinition"),
            "nullable_explicit": attr(column, "nullable"), "unique_explicit": attr(column, "unique"),
            "length_explicit": attr(column, "length"), "precision_explicit": attr(column, "precision"), "scale_explicit": attr(column, "scale"),
            "id_annotation": "yes" if re.search(r"@Id\b", prefix) else "not_declared_on_field",
            "converter_explicit": converter, "java_initializer": initial.strip() if initial else "none_declared",
            "database_default": "U", "database_indexes": "U", "physical_ddl_verified": "no",
            "source_file": str(path), "source_line": line,
        }
        rows.append(row)
        seen.add(name)
        md.append("| " + " | ".join(map(cell, [f"{name} / {java_type.strip()}", desc, f"{row['column_name_explicit']} / {row['sql_type_explicit']}", f"{row['nullable_explicit']} / {row['unique_explicit']} / {row['id_annotation']}", converter, f"{row['java_initializer']} / U"])) + " |")
    old_names = {r["JavaField"] for r in previous if r["Table"] == table["Table"] and r["Module"] == table["Module"]}
    if seen != old_names:
        raise ValueError(f"Field inventory mismatch {table['Table']}: {seen ^ old_names}")
    manifest.append({"table": table["Table"], "entity": table["Entity"], "source": str(path), "sha256": hashlib.sha256(path.read_bytes()).hexdigest(), "declared_fields": len(matches)})
    md += [""]

with (OUT / "data-fields.csv").open("w", encoding="utf-8-sig", newline="") as handle:
    writer = csv.DictWriter(handle, fieldnames=rows[0].keys())
    writer.writeheader()
    writer.writerows(rows)
(OUT / "data-dictionary.md").write_text("\n".join(md), encoding="utf-8")
(OUT / "data-source-manifest.json").write_text(json.dumps({"date": "2026-11-05", "source_root": str(SOURCE), "tables": manifest, "fields": len(rows), "inventory_fields_match": True, "limits": "Source declaration regex, not Java AST or production DDL; inherited fields excluded"}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(json.dumps({"tables": len(tables), "declared_fields": len(rows), "inventory_fields_match": True}, ensure_ascii=False))
