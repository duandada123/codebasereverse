"""Run an offline, unmodified framework build in a temporary tracked-file snapshot."""
import hashlib
import difflib
import json
import os
import re
import shutil
import subprocess
import tempfile
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = Path(r'E:\work\gxzd\invoiceservices\pom-parent')
OUT = ROOT / 'docs/ddd-skill/invoice-validation/c0-evidence'
OUT.mkdir(exist_ok=True)
commit = subprocess.check_output(['git', '-C', str(SOURCE), 'rev-parse', 'HEAD'], text=True).strip()
before = subprocess.check_output(['git', '-C', str(SOURCE), 'status', '--porcelain'], text=True)
paths = subprocess.check_output(['git', '-C', str(SOURCE), 'ls-files', '-z']).decode('utf-8').split('\0')
snapshot = Path(tempfile.mkdtemp(prefix='invoice-c0-framework-'))
copied = []
for rel in filter(None, paths):
    source = SOURCE / rel
    if source.is_file():
        target = snapshot / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(source, target)
        copied.append(rel)
maven = shutil.which('mvn.cmd') or shutil.which('mvn')
if not maven:
    raise RuntimeError('Maven is not available')
args = ['-o', '-B', '-pl', 'sz-commons,sz-boot-starters/sz-jpa-spring-boot-starter', '-am', '-DskipTests', 'compile']
# On Windows a .cmd requires the command interpreter; all arguments are fixed here.
command = [os.environ.get('COMSPEC', r'C:\Windows\System32\cmd.exe'), '/d', '/c', maven, *args]
started = time.monotonic()
timed_out = False
process = subprocess.Popen(command, cwd=snapshot, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
try:
    output, _ = process.communicate(timeout=50)
except subprocess.TimeoutExpired:
    timed_out = True
    subprocess.run(['taskkill', '/PID', str(process.pid), '/T', '/F'], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    output, _ = process.communicate()
text = output.decode('utf-8', errors='replace')
text = re.sub(r'https?://[^\s<>\]\)]+', '<repository-url>', text)
(OUT / 'framework-offline-build.log').write_text(text, encoding='utf-8')
after = subprocess.check_output(['git', '-C', str(SOURCE), 'status', '--porcelain'], text=True)
record = {
    'date': '2026-11-06', 'source': str(SOURCE), 'commit': commit,
    'snapshot': str(snapshot), 'tracked_files_copied': len(copied),
    'source_worktree_unchanged': before == after, 'source_initially_clean': not before.strip(),
    'maven': maven, 'arguments': args, 'offline': True, 'timed_out': timed_out,
    'exit_code': process.returncode, 'duration_seconds': round(time.monotonic() - started, 2),
    'result': 'BUILD_SUCCESS' if process.returncode == 0 and not timed_out else 'BASELINE_NOT_BUILT',
    'scope': 'Unmodified framework compile attempt only; no invoice code or integration tests',
    'log_sanitization': 'All repository URLs replaced; artifact coordinates and error categories retained',
    'pom_sha256': {rel: hashlib.sha256((SOURCE / rel).read_bytes()).hexdigest() for rel in copied if rel.endswith('pom.xml')},
}
(OUT / 'framework-baseline.json').write_text(json.dumps(record, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(json.dumps({key: record[key] for key in ['result', 'exit_code', 'duration_seconds', 'tracked_files_copied', 'source_worktree_unchanged', 'snapshot']}, ensure_ascii=False))
print('\n'.join(line for line in text.splitlines() if '[ERROR]' in line or 'BUILD ' in line)[:5000])

# A separate diagnostic probe changes only the two broken parent paths in the
# temporary copy; it must never be reported as the unmodified baseline result.
patches = []
for rel in ['sz-commons/pom.xml', 'sz-codegen/pom.xml']:
    path = snapshot / rel
    original = path.read_text(encoding='utf-8-sig')
    marker = '<relativePath>../pom-parent/pom.xml</relativePath>'
    if original.count(marker) != 1:
        raise RuntimeError('Unexpected parent-path declaration: ' + rel)
    changed = original.replace(marker, '<relativePath>../pom.xml</relativePath>')
    path.write_text(changed, encoding='utf-8')
    patches.extend(difflib.unified_diff(original.splitlines(True), changed.splitlines(True), fromfile='a/' + rel, tofile='b/' + rel))
(OUT / 'parent-relative-path-proposal.patch').write_text(''.join(patches), encoding='utf-8')
started = time.monotonic()
probe = subprocess.Popen(command, cwd=snapshot, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
probe_timed_out = False
try:
    output, _ = probe.communicate(timeout=50)
except subprocess.TimeoutExpired:
    probe_timed_out = True
    subprocess.run(['taskkill', '/PID', str(probe.pid), '/T', '/F'], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    output, _ = probe.communicate()
text = re.sub(r'https?://[^\s<>\]\)]+', '<repository-url>', output.decode('utf-8', errors='replace'))
(OUT / 'framework-parent-path-probe.log').write_text(text, encoding='utf-8')
probe_record = {
    'date': '2026-11-06', 'source_commit': commit, 'snapshot': str(snapshot),
    'changes_in_temporary_copy_only': ['sz-commons/pom.xml parent.relativePath', 'sz-codegen/pom.xml parent.relativePath'],
    'arguments': args, 'offline': True, 'exit_code': probe.returncode,
    'duration_seconds': round(time.monotonic() - started, 2), 'timed_out': probe_timed_out,
    'result': 'ADJUSTED_PROBE_BUILD_SUCCESS' if probe.returncode == 0 and not probe_timed_out else 'ADJUSTED_PROBE_NOT_BUILT',
    'source_worktree_unchanged': before == subprocess.check_output(['git', '-C', str(SOURCE), 'status', '--porcelain'], text=True),
    'not_unmodified_baseline': True,
}
(OUT / 'framework-parent-path-probe.json').write_text(json.dumps(probe_record, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
print(json.dumps({key: probe_record[key] for key in ['result', 'exit_code', 'duration_seconds', 'source_worktree_unchanged']}, ensure_ascii=False))
print('\n'.join(line for line in text.splitlines() if '[ERROR]' in line or 'BUILD ' in line)[:5000])
