"""Check the C0 plan against its recorded probes; does not run invoice tests."""
import hashlib
import json
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'docs/ddd-skill/invoice-validation'
REPORT = BASE / 'c0-integrity.json'
names = ['c0-implementation-map.md', 'c0-review.md', 'progress.md', 'README.md', 'validation-plan.md']
texts = {name: (BASE / name).read_text(encoding='utf-8-sig') for name in names}
main = texts[names[0]]
errors = []


def check(condition, message):
    if not condition:
        errors.append(message)


baseline = json.loads((BASE / 'c0-evidence/framework-baseline.json').read_text(encoding='utf-8'))
offline = json.loads((BASE / 'c0-evidence/framework-parent-path-probe.json').read_text(encoding='utf-8'))
online = json.loads((BASE / 'c0-evidence/framework-online-probe.json').read_text(encoding='utf-8'))
check(baseline['result'] == 'BASELINE_NOT_BUILT' and baseline['exit_code'] != 0, 'Unmodified baseline result changed')
check(baseline['source_worktree_unchanged'] and baseline['source_initially_clean'], 'Original framework cleanliness not established')
check(offline['not_unmodified_baseline'] and offline['exit_code'] != 0, 'Adjusted offline probe not separated')
check(online['not_unmodified_baseline'] and online['exit_code'] == 0 and not online['timed_out'], 'Adjusted online build not successful')
check('BUILD SUCCESS' in (BASE / 'c0-evidence/framework-online-probe.log').read_text(encoding='utf-8'), 'Success log missing')
source = Path(baseline['source'])
current_commit = subprocess.check_output(['git', '-C', str(source), 'rev-parse', 'HEAD'], text=True).strip()
status = subprocess.check_output(['git', '-C', str(source), 'status', '--porcelain'], text=True)
check(current_commit == baseline['commit'] == online['source_commit'], 'Framework commit changed')
check(not status.strip(), 'Original framework is no longer clean')
for rel, sha in baseline['pom_sha256'].items():
    check(hashlib.sha256((source / rel).read_bytes()).hexdigest() == sha, 'Original POM changed: ' + rel)
patch = (BASE / 'c0-evidence/parent-relative-path-proposal.patch').read_text(encoding='utf-8')
check(patch.count('--- a/') == 2 and patch.count('+        <relativePath>../pom.xml</relativePath>') == 2, 'Unexpected proposed parent-path patch')

cases = re.findall(r'^\| (CT-\d{2}) ', main, re.M)
check(len(cases) == 8 and set(cases) == {f'CT-{n:02}' for n in range(1, 9)}, 'Validation plan coverage incorrect')
handoff = (BASE / 'design-review-and-handoff.md').read_text(encoding='utf-8-sig')
for ct, sv in re.findall(r'^\| (CT-\d{2}) [^|]*\| (SV-\d{2})', main, re.M):
    check(ct[-2:] == sv[-2:] and sv in handoff, 'Validation trace mismatch: ' + ct)
all_sources = '\n'.join((BASE / name).read_text(encoding='utf-8-sig') for name in ['requirements.md', 'behaviors-and-events.md', 'contexts-and-aggregates.md', 'data-and-implementation.md', 'design-review-and-handoff.md'])
for prefix in ['BR', 'BEH', 'AG', 'TX', 'GAP', 'AC', 'SV', 'D5V', 'EC']:
    references = set(re.findall(rf'\b{prefix}-\d{{2}}\b', main))
    known = set(re.findall(rf'\b{prefix}-\d{{2}}\b', all_sources))
    check(references <= known, 'Unknown design reference prefix: ' + prefix)

links = 0
for name, content in texts.items():
    for target in re.findall(r'\[[^\]\n]+\]\(([^)]+)\)', content):
        if target.startswith(('http://', 'https://', '#')):
            continue
        path = Path(re.sub(r':\d+$', '', target.strip('<>').split('#', 1)[0]))
        if not path.is_absolute():
            path = BASE / path
        check(path.exists() or path.resolve() == REPORT.resolve(), 'Missing link in ' + name + ': ' + target)
        links += 1

evidence_files = [p for p in (BASE / 'c0-evidence').iterdir() if p.is_file()]
fingerprints = {str(p.relative_to(BASE)).replace('\\', '/'): hashlib.sha256(p.read_bytes()).hexdigest() for p in evidence_files}
for name in names:
    fingerprints[name] = hashlib.sha256((BASE / name).read_bytes()).hexdigest()
source_paths = [
    source / 'sz-boot-starters/sz-jpa-spring-boot-starter/src/main/java/com/sinogale/jpa/support/BaseJpaAggregate.java',
    source / 'sz-boot-starters/sz-jpa-spring-boot-starter/src/main/java/com/sinogale/jpa/support/BaseRepository.java',
    source / 'sz-codegen/src/main/java/com/sinogale/codegen/BaseGenProcessor.java',
    source / 'sz-commons/src/main/java/com/sinogale/common/exception/BusinessException.java',
    Path(r'E:\work\gxzd\invoiceservices\gx-invoice-centersrv\src\main\java\com\sgcc\ywzt\invoice\domain\invoicerecord\InvoiceRecord.java'),
]
report = {
    'date': '2026-11-06', 'phase': 'C0 candidate pending confirmation; C1 not started',
    'result': 'PASS' if not errors else 'FAIL',
    'scope': 'C0 static references, recorded framework probe distinction and source fingerprints only',
    'validation_plan_cases': len(cases), 'local_links_checked': links,
    'unmodified_framework_compile': 'FAILED_PARENT_RELATIVE_PATH',
    'adjusted_offline_compile': 'FAILED_PUBLIC_DEPENDENCY_CACHE',
    'adjusted_online_compile': 'PASSED_COMMONS_AND_JPA_MINIMAL_REACTOR',
    'source_commit': current_commit, 'original_framework_clean': not status.strip(), 'invoice_tests_executed': False,
    'not_verified': ['C0 business/implementation approval', 'codegen execution', 'all framework starters', 'invoice compilation or tests', 'production DDL', 'DB/MQ/SMTP business runtime'],
    'errors': errors, 'sha256': fingerprints,
    'source_sha256': {str(p): hashlib.sha256(p.read_bytes()).hexdigest() for p in source_paths},
    'script_sha256': {name: hashlib.sha256((ROOT / 'scripts' / name).read_bytes()).hexdigest() for name in ['check_invoice_c0_baseline.py', 'verify_invoice_c0.py']},
}
REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(json.dumps({key: report[key] for key in ['result', 'validation_plan_cases', 'local_links_checked', 'original_framework_clean', 'invoice_tests_executed', 'errors']}, ensure_ascii=False))
raise SystemExit(1 if errors else 0)
