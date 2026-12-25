"""Verify D6 traces, evidence snapshots and skill synchronization; not runtime semantics."""
import csv
import hashlib
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/ddd-skill/invoice-validation"
REPORT = BASE / "d6-integrity.json"
main = (BASE / "design-review-and-handoff.md").read_text(encoding='utf-8-sig')
req = (BASE / "requirements.md").read_text(encoding='utf-8-sig')
traces = list(csv.DictReader((BASE / 'design-trace.csv').open(encoding='utf-8-sig', newline='')))
summary = json.loads((BASE / 'design-trace-summary.json').read_text(encoding='utf-8'))
errors = []


def check(condition, message):
    if not condition:
        errors.append(message)


def ids(prefix, text):
    return set(re.findall(rf"\b{prefix}-\d{{2}}\b", text))


def expected(prefix, count):
    return {f'{prefix}-{number:02}' for number in range(1, count + 1)}


def read(name):
    return (BASE / name).read_text(encoding='utf-8-sig')


source = '\n'.join(read(name) for name in ['requirements.md', 'behaviors-and-events.md', 'contexts-and-aggregates.md', 'data-and-implementation.md'])
scenarios = set(re.findall(r'\bSC\d{2}-\d{2}\b', req))
check(len(traces) == 46 and len({r['scenario'] for r in traces}) == 46, 'Scenario trace count or uniqueness incorrect')
check({r['scenario'] for r in traces} == scenarios, 'Scenario enumeration incomplete')
check({r['use_case'] for r in traces} == expected('UC', 18), 'Use-case coverage incomplete')
all_behaviors, all_aggregates, all_rules = set(), set(), set()
table_names = {item['table'] for item in json.loads(read('data-source-manifest.json'))['tables']}
for row in traces:
    uc = row['use_case']
    check(row['scenario'].startswith('SC' + uc[-2:] + '-'), f'Scenario/UC mismatch: {row["scenario"]}')
    line = req.splitlines()[int(row['source_line']) - 1]
    check(row['scenario'] in line, f'Bad source line: {row["scenario"]}')
    for field, prefix in [('use_case_rule_refs', 'BR'), ('proposed_additional_rule_refs', 'BR'), ('use_case_behavior_refs', 'BEH'), ('use_case_aggregate_refs', 'AG'), ('use_case_implementation_refs', 'IM'), ('direct_acceptance_refs', 'AC')]:
        check(ids(prefix, row[field]) <= ids(prefix, source), f'Unknown {prefix} in {row["scenario"]}')
    check(set(row['data_tables'].split()) <= table_names, f'Unknown table in {row["scenario"]}')
    check(ids('BLK', row['use_case_blockers']) <= ids('BLK', main), f'Unknown blocker in {row["scenario"]}')
    all_behaviors |= ids('BEH', row['use_case_behavior_refs'])
    all_aggregates |= ids('AG', row['use_case_aggregate_refs'])
    all_rules |= ids('BR', row['use_case_rule_refs'] + ' ' + row['proposed_additional_rule_refs'])
    check(row['trace_level'] == 'scenario_enumeration_with_use_case_level_design_links', 'Trace semantic scope missing')
check(all_behaviors == expected('BEH', 30), 'Behavior trace incomplete')
check(all_aggregates == expected('AG', 12), 'Aggregate trace incomplete')
check(all_rules == expected('BR', 26), 'Rule references incomplete')
for row in [r for r in traces if r['use_case'] == 'UC-01']:
    check('BR-01' not in row['use_case_rule_refs'] and row['excluded_rule_mention'] == 'BR-01', 'Configuration audit rule exclusion lost')

ac_pairs = re.findall(r'^\| (AC-\d{2}) \| (SC\d{2}-\d{2}) \|', req, re.M)
expected_ac = {}
for ac, scenario in ac_pairs:
    expected_ac.setdefault(scenario, set()).add(ac)
for row in traces:
    check(ids('AC', row['direct_acceptance_refs']) == expected_ac.get(row['scenario'], set()), f'Wrong direct AC for {row["scenario"]}')
check(len(ac_pairs) == 17 and len(expected_ac) == 16, 'Acceptance count changed')
check(sum(bool(r['direct_acceptance_refs']) for r in traces) == 16, 'Direct acceptance coverage incorrect')
check(summary['scenarios_without_direct_AC'] == 30, 'Missing AC count incorrect')
for name, sha in summary['inputs_sha256'].items():
    check(hashlib.sha256((BASE / name).read_bytes()).hexdigest() == sha, f'Trace input changed: {name}')

counts = {}
for prefix, count in [('REV', 8), ('BLK', 9), ('SLC', 4), ('SV', 8)]:
    definitions = re.findall(rf'^\| ({prefix}-\d{{2}})(?=[ ：])', main, re.M)
    check(len(definitions) == len(set(definitions)) and set(definitions) == expected(prefix, count), f'Incorrect {prefix} definitions')
    counts[prefix] = len(definitions)
old = json.loads(read('d4-integrity.json'))
check(hashlib.sha256((BASE / 'contexts-and-aggregates-v0.1.md').read_bytes()).hexdigest() == old['sha256']['contexts-and-aggregates.md'], 'D4 snapshot does not match prior evidence')
check('暂归核心子域' not in read('contexts-and-aggregates.md'), 'Old premature classification still active')

skill_source = ROOT / 'skills/ddd-requirements-design'
skill_installed = Path(r'C:\Users\63059\.codex\skills\ddd-requirements-design')
skill_files = [p for p in skill_source.rglob('*') if p.is_file()]
for path in skill_files:
    target = skill_installed / path.relative_to(skill_source)
    check(target.exists() and target.read_bytes() == path.read_bytes(), f'Installed skill differs: {path.name}')

manifest = json.loads(read('data-source-manifest.json'))
for item in manifest['tables']:
    check(hashlib.sha256(Path(item['source']).read_bytes()).hexdigest() == item['sha256'], f'Entity evidence changed: {item["table"]}')

docs = ['design-review-and-handoff.md', 'd6-review.md', 'progress.md', 'README.md', 'validation-plan.md', 'contexts-and-aggregates.md']
links = 0
for name in docs:
    for raw in re.findall(r'\[[^\]\n]+\]\(([^)]+)\)', read(name)):
        if raw.startswith(('http://', 'https://', '#')):
            continue
        raw_path = re.sub(r':\d+$', '', raw.strip('<>').split('#', 1)[0])
        path = Path(raw_path)
        if not path.is_absolute():
            path = BASE / path
        check(path.exists() or path.resolve() == REPORT.resolve(), f'Missing link in {name}: {raw}')
        links += 1

artifacts = docs + ['requirements.md', 'behaviors-and-events.md', 'data-and-implementation.md', 'design-trace.csv', 'design-trace-summary.json']
report = {
    'date': '2026-11-05', 'phase': 'D6 candidate pending review; C0 not started', 'result': 'PASS' if not errors else 'FAIL',
    'scope': 'Static source links, UC-level trace coverage, acceptance counts, historical snapshot and skill sync only',
    'use_cases': 18, 'scenarios': len(traces), 'behaviors_linked': len(all_behaviors), 'aggregates_linked': len(all_aggregates), 'rules_linked': len(all_rules),
    'direct_AC_examples': len(ac_pairs), 'scenarios_with_direct_AC': len(expected_ac), 'scenarios_without_direct_AC': 46 - len(expected_ac),
    'definitions': counts, 'skill_files_compared': len(skill_files), 'local_links_checked': links, 'errors': errors,
    'not_verified': ['business approval', 'per-scenario semantic correctness', 'independent behavioral evaluation', 'Mermaid renderer', 'Java build', 'production DDL', 'DB/MQ/SMTP runtime'],
    'sha256': {name: hashlib.sha256((BASE / name).read_bytes()).hexdigest() for name in artifacts},
    'skill_model_review_sha256': hashlib.sha256((skill_source / 'references/model-review.md').read_bytes()).hexdigest(),
    'script_sha256': {name: hashlib.sha256((ROOT / 'scripts' / name).read_bytes()).hexdigest() for name in ['build_invoice_d6_trace.py', 'verify_invoice_d6.py']},
}
REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(json.dumps({key: report[key] for key in ['result', 'use_cases', 'scenarios', 'behaviors_linked', 'aggregates_linked', 'rules_linked', 'direct_AC_examples', 'scenarios_with_direct_AC', 'scenarios_without_direct_AC', 'skill_files_compared', 'local_links_checked', 'errors']}, ensure_ascii=False))
raise SystemExit(1 if errors else 0)
