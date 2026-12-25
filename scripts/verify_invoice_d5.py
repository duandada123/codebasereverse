"""Verify D5 source correspondence and static traces, not business or runtime behavior."""
import csv
import hashlib
import json
import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/ddd-skill/invoice-validation"
REPORT = BASE / "d5-integrity.json"
doc_names = ["data-and-implementation.md", "data-dictionary.md", "d5-review.md", "progress.md", "README.md", "validation-plan.md"]
texts = {name: (BASE / name).read_text(encoding="utf-8-sig") for name in doc_names}
doc = texts[doc_names[0]]
errors = []


def check(condition, message):
    if not condition:
        errors.append(message)


def ids(prefix, text):
    return set(re.findall(rf"\b{prefix}-\d{{2}}\b", text))


def expected(prefix, count):
    return {f"{prefix}-{number:02}" for number in range(1, count + 1)}


fields = list(csv.DictReader((BASE / "data-fields.csv").open(encoding="utf-8-sig", newline="")))
manifest = json.loads((BASE / "data-source-manifest.json").read_text(encoding="utf-8"))
tables = {item["table"]: item for item in manifest["tables"]}
check(len(tables) == 30 and len(fields) == 291, "Unexpected table or field inventory count")
check(len({(row['table'], row['java_field']) for row in fields}) == len(fields), "Duplicate declared field")
old = list(csv.DictReader((ROOT / "docs/invoiceservices/inventory/entity-fields.csv").open(encoding="utf-8-sig", newline="")))
check({(r["Table"], r["JavaField"], r["JavaType"]) for r in old} == {(r["table"], r["java_field"], r["java_type"]) for r in fields}, "Field type/name mismatch against inventory")
inherited = set()
for table, item in tables.items():
    path = Path(item["source"])
    check(hashlib.sha256(path.read_bytes()).hexdigest() == item["sha256"], f"Source changed: {table}")
    source = path.read_text(encoding="utf-8-sig")
    if re.search(r"extends\s+BaseJpaAggregate\b", source):
        inherited.add(table)
    check(len([r for r in fields if r['table'] == table]) == item['declared_fields'], f"Field count mismatch: {table}")
    check(bool(re.search(rf"\b{table}\b", doc)), f"Table omitted from main mapping: {table}")
    for row in [r for r in fields if r['table'] == table]:
        line = source.splitlines()[int(row['source_line']) - 1]
        check(bool(re.search(rf"\b{row['java_field']}\s*(?:=|;)", line)), f"Bad source line: {table}.{row['java_field']}")
check(len(inherited) == 29 and 'sys_org' not in inherited, "Unexpected inheritance coverage")

counts = {}
for prefix, count in [("DM", 12), ("IDX", 12), ("GAP", 8), ("IM", 13), ("EC", 5), ("D5V", 8)]:
    declared = re.findall(rf"^\| ({prefix}-\d{{2}})(?=[ ：])", doc, re.M)
    check(len(declared) == len(set(declared)), f"Duplicate {prefix} definitions")
    check(set(declared) == expected(prefix, count), f"Incomplete {prefix} definitions")
    check(ids(prefix, doc) <= set(declared), f"Undefined {prefix} reference")
    counts[prefix] = len(declared)
source_text = "\n".join((BASE / name).read_text(encoding="utf-8-sig") for name in ["requirements.md", "objects-and-lifecycles.md", "behaviors-and-events.md", "contexts-and-aggregates.md"])
for prefix in ["AG", "BEH", "VAL", "INV", "BR", "TX", "CF"]:
    check(ids(prefix, doc) <= ids(prefix, source_text), f"Unknown {prefix} reference")
check(ids("AG", doc) == expected("AG", 12), "Aggregate coverage incomplete")
implementation = doc.split("## 9.", 1)[1].split("## 10.", 1)[0]
check(ids("BEH", implementation) == expected("BEH", 30), "Implementation behavior coverage incomplete")

blocks = re.findall(r"```mermaid\s*\n(.*?)```", doc, re.S)
check(len(blocks) == 4 and len(re.findall(r"^```", doc, re.M)) == 8, "Diagram count or fence imbalance")
er_count, er_fields = 0, 0
for block in blocks:
    if block.lstrip().startswith("erDiagram"):
        er_count += 1
        entities = re.findall(r"^\s*(\w+)\s*\{\s*\n(.*?)^\s*\}", block, re.M | re.S)
        nodes = {table for table, _ in entities}
        for table, body in entities:
            check(table in tables, f"Unknown ER table {table}")
            known = {row['java_field'] for row in fields if row['table'] == table}
            if table in inherited:
                known |= {'id', 'createdAt', 'updatedAt', 'version'}
            for line in body.splitlines():
                if not line.strip():
                    continue
                parts = line.strip().split()
                check(len(parts) >= 2 and parts[1] in known, f"Unknown ER field {table}: {line.strip()}")
                er_fields += 1
        for line in block.splitlines():
            if ' : ' in line:
                parts = line.strip().split()
                check(parts[0] in nodes and parts[2] in nodes, f"Unknown ER relation endpoint: {line}")
    if block.lstrip().startswith("sequenceDiagram"):
        participants = set(re.findall(r"^\s*participant (\w+)", block, re.M))
        for left, right in re.findall(r"^\s*(\w+)(?:->>|-->>)(\w+):", block, re.M):
            check({left, right} <= participants, "Undefined sequence participant")
check(er_count == 2, "Expected two table-mapping ER diagrams")

fw_path = BASE / "data-evidence/framework-evidence.json"
fw = json.loads(fw_path.read_text(encoding="utf-8"))
for name, sha in fw['evidence_sha256'].items():
    check(hashlib.sha256((fw_path.parent / name).read_bytes()).hexdigest() == sha, f"Bytecode evidence changed: {name}")
with zipfile.ZipFile(fw['source_container']) as archive:
    nested = archive.read(fw['nested_entry'])
    check(hashlib.sha256(nested).hexdigest() == fw['nested_sha256'], "Original nested dependency changed")

link_count = 0
for name, content in texts.items():
    for raw in re.findall(r"\[[^\]\n]+\]\(([^)]+)\)", content):
        if raw.startswith(('http://', 'https://', '#')):
            continue
        target = raw.strip('<>').split('#', 1)[0]
        line_match = re.search(r":(\d+)$", target)
        line_number = int(line_match.group(1)) if line_match else None
        target = re.sub(r":\d+$", "", target)
        path = Path(target)
        if not path.is_absolute():
            path = BASE / path
        check(path.exists() or path.resolve() == REPORT.resolve(), f"Missing link in {name}: {raw}")
        if path.exists() and line_number is not None:
            check(0 < line_number <= len(path.read_text(encoding='utf-8-sig').splitlines()), f"Invalid link line: {raw}")
        link_count += 1

artifacts = doc_names + ["data-fields.csv", "data-source-manifest.json", "data-evidence/framework-evidence.json"]
report = {
    "date": "2026-11-05", "phase": "D5 candidate pending review", "result": "PASS" if not errors else "FAIL",
    "scope": "Static source correspondence, type/name inventory, trace and local references only",
    "tables": len(tables), "declared_fields": len(fields), "base_aggregate_entities": len(inherited),
    "behavior_coverage": len(ids('BEH', implementation)), "aggregate_coverage": len(ids('AG', doc)),
    "definitions": counts, "mermaid_blocks": len(blocks), "er_diagrams": er_count, "er_field_references_checked": er_fields,
    "local_links_checked": link_count, "errors": errors,
    "not_verified": ["business approval", "production DDL", "Mermaid rendering", "Java build", "DB concurrency/transactions", "MQ/SMTP runtime", "independent evaluation"],
    "sha256": {name: hashlib.sha256((BASE / name).read_bytes()).hexdigest() for name in artifacts},
    "scripts_sha256": {name: hashlib.sha256((ROOT / 'scripts' / name).read_bytes()).hexdigest() for name in ['extract_invoice_data_dictionary.py', 'verify_invoice_d5.py']},
}
REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(json.dumps({key: report[key] for key in ['result', 'tables', 'declared_fields', 'base_aggregate_entities', 'behavior_coverage', 'aggregate_coverage', 'definitions', 'mermaid_blocks', 'er_field_references_checked', 'local_links_checked', 'errors']}, ensure_ascii=False))
raise SystemExit(1 if errors else 0)
