"""Build source-linked D6 traces; associations remain review candidates, not proof of correctness."""
import csv
import hashlib
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/ddd-skill/invoice-validation"
req = (BASE / "requirements.md").read_text(encoding="utf-8-sig")
beh = (BASE / "behaviors-and-events.md").read_text(encoding="utf-8-sig")
impl = (BASE / "data-and-implementation.md").read_text(encoding="utf-8-sig")
# Each row: aggregate ownership, data needed for this use case, relevant blockers.
mapping = {
    1: ("AG-05 AG-06 AG-07 AG-08", "corp_subject trade_subject_router invoice_rate invoice_rate_item invoice_config", "BLK-01 BLK-06 BLK-09"),
    2: ("AG-01", "order_apply_record order_apply_invoice_item", "BLK-01 BLK-07"),
    3: ("AG-01", "order_apply_record", "BLK-06"),
    4: ("AG-01 AG-02", "order_apply_record invoice_record invoice_record_item invoice_order_rel", "BLK-01 BLK-02"),
    5: ("AG-01 AG-02 AG-11", "order_apply_record invoice_record invoice_record_item invoice_order_rel invoice_express_record", "BLK-01 BLK-03 BLK-06 BLK-07"),
    6: ("AG-01 AG-02", "invoice_record invoice_audit_record order_apply_record invoice_order_rel", "BLK-03 BLK-06 BLK-07"),
    7: ("AG-01 AG-02", "invoice_record invoice_audit_record invoice_record_item invoice_order_rel order_apply_record", "BLK-01 BLK-03 BLK-06"),
    8: ("AG-02 AG-10", "invoice_record invoice_record_item invoice_apply_record log_record", "BLK-07 BLK-08"),
    9: ("AG-01 AG-02 AG-03 AG-04 AG-10", "invoice_record invoice_order_rel order_apply_record invoice_change_record invoice_result invoice_apply_record invoice_info", "BLK-01 BLK-07 BLK-08"),
    10: ("AG-03 AG-12", "invoice_change_record email_record email_config", "BLK-05 BLK-06 BLK-08"),
    11: ("AG-02 AG-11", "invoice_record invoice_express_record", "BLK-06"),
    12: ("AG-01 AG-02 AG-10", "invoice_record order_apply_record invoice_order_rel invoice_apply_record", "BLK-03 BLK-04 BLK-08"),
    13: ("AG-01 AG-02", "invoice_record invoice_order_rel invoice_record_item order_apply_record", "BLK-01 BLK-03 BLK-04"),
    14: ("AG-01 AG-02 AG-03 AG-04 AG-10", "invoice_record invoice_reopen_record invoice_change_record invoice_order_rel order_apply_record invoice_apply_record", "BLK-01 BLK-04 BLK-05 BLK-07 BLK-08"),
    15: ("AG-04 AG-10 AG-12", "invoice_reopen_record invoice_apply_record log_record email_record", "BLK-05 BLK-06 BLK-08"),
    16: ("AG-01 AG-02 AG-03 AG-04 AG-11 AG-12", "order_apply_record invoice_record invoice_audit_record invoice_change_record invoice_reopen_record invoice_express_record email_record audit_log", "BLK-06"),
    17: ("AG-01", "order_apply_record order_apply_invoice_item order_apply_change_record", "BLK-01 BLK-07"),
    18: ("AG-09", "user_invoice_router", "BLK-06 BLK-09"),
}
behavior_map = {}
for bid, cell in re.findall(r"^\| (BEH-\d{2}) \| ([^|]+)\|", beh, re.M):
    for uc in re.findall(r"UC-\d{2}", cell):
        behavior_map.setdefault(uc, []).append(bid)
im_map = {}
for im_id, mentions in re.findall(r"^\| (IM-\d{2})：([^|]+)\|", impl, re.M):
    for bid in re.findall(r"BEH-\d{2}", mentions):
        im_map.setdefault(bid, []).append(im_id)
acceptance = {}
for ac, sc in re.findall(r"^\| (AC-\d{2}) \| (SC\d{2}-\d{2}) \|", req, re.M):
    acceptance.setdefault(sc, []).append(ac)

rows = []
for match in re.finditer(r"^### (UC-\d{2}) (.*?)\n(.*?)(?=^### |^## |\Z)", req, re.M | re.S):
    uc, title, body = match.groups()
    number = int(uc[-2:])
    aggregates, tables, blockers = mapping[number]
    bids = behavior_map.get(uc, [])
    scopes = list(dict.fromkeys(re.findall(r"BR-\d{2}", body)))
    # BR-01 is mentioned in UC-01 specifically to exclude configuration audit.
    excluded = "BR-01" if number == 1 else ""
    if excluded:
        scopes.remove(excluded)
    supplements = "BR-21" if number in {2, 4, 5} else ""
    for sc in dict.fromkeys(re.findall(r"SC\d{2}-\d{2}", body)):
        line = next((n for n, text in enumerate(req.splitlines(), 1) if sc in text), 0)
        rows.append({
            "use_case": uc, "use_case_title": title, "scenario": sc,
            "use_case_rule_refs": " ".join(scopes), "excluded_rule_mention": excluded,
            "proposed_additional_rule_refs": supplements,
            "use_case_behavior_refs": " ".join(bids),
            "use_case_aggregate_refs": aggregates,
            "use_case_implementation_refs": " ".join(dict.fromkeys(im for bid in bids for im in im_map.get(bid, []))),
            "data_tables": tables, "direct_acceptance_refs": " ".join(acceptance.get(sc, [])),
            "acceptance_status": "existing_candidate_not_executed" if sc in acceptance else "no_direct_AC_example_yet",
            "use_case_blockers": blockers,
            "source": "requirements.md", "source_line": line,
            "trace_level": "scenario_enumeration_with_use_case_level_design_links",
            "approval": "candidate_links_not_business_approval",
        })
with (BASE / "design-trace.csv").open("w", encoding="utf-8-sig", newline="") as handle:
    writer = csv.DictWriter(handle, fieldnames=rows[0].keys())
    writer.writeheader()
    writer.writerows(rows)
direct = sum(bool(row['direct_acceptance_refs']) for row in rows)
summary = {
    "date": "2026-11-05", "use_cases": len({row['use_case'] for row in rows}),
    "scenarios": len(rows), "scenarios_with_direct_AC": direct,
    "scenarios_without_direct_AC": len(rows) - direct,
    "acceptance_examples": sum(len(value) for value in acceptance.values()),
    "coverage_semantics": "UC-level rule/behavior/aggregate/implementation links repeat per scenario; not per-scenario semantic validation",
    "rule_link_corrections": ["BR-01 excluded from UC-01 configuration audit", "BR-21 suggested for UC-02/04/05, remains D/U"],
    "inputs_sha256": {name: hashlib.sha256((BASE / name).read_bytes()).hexdigest() for name in ['requirements.md', 'behaviors-and-events.md', 'contexts-and-aggregates.md', 'data-and-implementation.md']},
}
(BASE / "design-trace-summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(json.dumps({key: summary[key] for key in ['use_cases', 'scenarios', 'scenarios_with_direct_AC', 'scenarios_without_direct_AC', 'acceptance_examples']}, ensure_ascii=False))
