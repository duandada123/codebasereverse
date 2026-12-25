"""Check the D4 document's references and coverage; does not validate business semantics."""

import hashlib
import json
import re
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/ddd-skill/invoice-validation"
REPORT = BASE / "d4-integrity.json"
sources = ["requirements.md", "objects-and-lifecycles.md", "behaviors-and-events.md"]
outputs = ["contexts-and-aggregates.md", "d4-review.md", "progress.md", "README.md", "validation-plan.md"]
texts = {name: (BASE / name).read_text(encoding="utf-8-sig") for name in sources + outputs}
doc = texts[outputs[0]]
errors = []


def check(condition, description):
    if not condition:
        errors.append(description)


def ids(prefix, text):
    return set(re.findall(rf"\b{prefix}-\d{{2}}\b", text))


def expected(prefix, count):
    return {f"{prefix}-{number:02}" for number in range(1, count + 1)}


counts = {}
for prefix, count in [("BC", 4), ("AG", 12), ("MAP", 8), ("TX", 8), ("D4V", 8)]:
    declarations = re.findall(rf"^\| ({prefix}-\d{{2}})(?=[ /／])", doc, re.M)
    check(len(declarations) == len(set(declarations)), f"Duplicate {prefix} declarations")
    check(set(declarations) == expected(prefix, count), f"Incorrect {prefix} declarations")
    check(ids(prefix, doc) <= set(declarations), f"Undefined {prefix} reference")
    counts[prefix] = len(declarations)

invariants = re.findall(r"\bINV-\d{2}(?=：)", doc)
invariants += re.findall(r"^\| (INV-\d{2}) ", doc, re.M)
check(len(invariants) == len(set(invariants)), "Duplicate invariant declarations")
check(set(invariants) == expected("INV", 16), "Incorrect invariant declarations")
check(ids("INV", doc) <= set(invariants), "Undefined invariant reference")
counts["INV"] = len(invariants)

source_text = "\n".join(texts[name] for name in sources)
for prefix in ["OBJ", "VAL", "BEH", "CONS", "UC", "BR", "AC"]:
    check(ids(prefix, doc) <= ids(prefix, source_text), f"Unknown source reference: {prefix}")
for prefix, count in [("OBJ", 17), ("VAL", 7), ("BEH", 30), ("CONS", 9)]:
    check(expected(prefix, count) <= ids(prefix, doc), f"Incomplete {prefix} coverage")
    counts[prefix] = len(ids(prefix, doc))

trace_section = doc.split("## 8.", 1)[1].split("## 9.", 1)[0]
check(ids("BEH", trace_section) == expected("BEH", 30), "Behavior trace matrix incomplete")
check(ids("CONS", trace_section) == expected("CONS", 9), "Consistency trace matrix incomplete")

blocks = re.findall(r"```mermaid\s*\n(.*?)```", doc, re.S)
check(len(blocks) == 4, "Expected four Mermaid blocks")
check(len(re.findall(r"^```", doc, re.M)) == 8, "Unbalanced code fences")
for number, block in enumerate(blocks, 1):
    check(block.lstrip().startswith(("flowchart LR", "classDiagram")), f"Unknown diagram {number}")
    if block.lstrip().startswith("classDiagram"):
        nodes = set(re.findall(r"^\s*class (\w+)\[", block, re.M))
        for line in block.splitlines():
            if re.search(r"(?:\*--|<--)", line):
                relation = re.match(r'\s*(\w+) "[^"]+" (?:\*--|<--) "[^"]+" (\w+)', line)
                check(bool(relation), f"Unrecognized relation in diagram {number}: {line}")
                if relation:
                    check(set(relation.groups()) <= nodes, f"Unknown class in diagram {number}")

link_count = 0
for name in outputs:
    for target in re.findall(r"\[[^\]\n]+\]\(([^)]+)\)", texts[name]):
        if target.startswith(("https://", "http://", "#")):
            continue
        raw = unquote(target.strip("<>").split("#", 1)[0])
        raw = re.sub(r":\d+$", "", raw)
        path = Path(raw)
        if not path.is_absolute():
            path = BASE / path
        check(path.exists() or path.resolve() == REPORT.resolve(), f"Missing link in {name}: {target}")
        link_count += 1

report = {
    "date": "2026-11-05",
    "phase": "D4 candidate pending review",
    "result": "PASS" if not errors else "FAIL",
    "scope": "Static ID, reference, trace coverage, local link and basic diagram structure checks only",
    "counts": counts,
    "mermaid_blocks": len(blocks),
    "local_links_checked": link_count,
    "errors": errors,
    "not_verified": ["business approval", "Mermaid rendering", "Java build", "database transactions", "MQ delivery", "independent evaluation"],
    "sha256": {name: hashlib.sha256((BASE / name).read_bytes()).hexdigest() for name in sources + outputs},
    "verifier_sha256": hashlib.sha256(Path(__file__).read_bytes()).hexdigest(),
}
REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(json.dumps({key: report[key] for key in ["result", "counts", "mermaid_blocks", "local_links_checked", "errors"]}, ensure_ascii=False))
raise SystemExit(1 if errors else 0)
