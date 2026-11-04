"""Join an existing HTTP inventory to local Java permission annotations.

This is a source declaration inventory, not a Spring authorization evaluator.
"""
import argparse
import csv
import hashlib
import json
import re
from collections import Counter
from pathlib import Path


def inventory(source, endpoints, output):
    with endpoints.open(encoding="utf-8-sig", newline="") as stream:
        entries = list(csv.DictReader(stream))
    rows = []
    unresolved = []
    cache = {}
    for entry in entries:
        path = source / entry["File"]
        if path not in cache:
            data = path.read_bytes()
            text = data.decode("utf-8-sig")
            declarations = list(re.finditer(
                r"(?m)^[ \t]*(?:public|protected|private)\s+"
                r"[^;{}=\n]+?\b(\w+)\s*\(", text))
            class_decl = re.search(r"\bclass\s+\w+", text)
            cache[path] = (text, declarations, class_decl, hashlib.sha256(data).hexdigest())
        text, declarations, class_decl, digest = cache[path]
        candidates = [(i, item) for i, item in enumerate(declarations)
                      if item.group(1) == entry["Method"]]
        row = dict(entry)
        row.update(AuthorityCodes="", PermissionDeclaration="unresolved",
                   SecuredLine="", AuditLabel="", RepeatSubmit="",
                   SourceSHA256=digest)
        if not candidates:
            unresolved.append(f'{entry["File"]}:{entry["Method"]}')
        else:
            index, method = min(candidates, key=lambda pair: abs(
                text.count("\n", 0, pair[1].start()) + 1 - int(entry["Line"])))
            start = declarations[index - 1].end() if index else (
                class_decl.end() if class_decl else 0)
            block = text[start:method.start()]
            secured = list(re.finditer(r"@Secured\s*\((.*?)\)", block, re.S))
            codes = []
            for item in secured:
                codes.extend(re.findall(r'"([^"\n]+)"', item.group(1)))
            row["AuthorityCodes"] = "|".join(codes)
            row["PermissionDeclaration"] = "declared" if secured else "no-local-declaration"
            if secured:
                row["SecuredLine"] = str(text.count("\n", 0, start + secured[0].start()) + 1)
            audit = re.search(r'@AdminAudit\s*\(\s*name\s*=\s*"([^"]+)"', block)
            row["AuditLabel"] = audit.group(1) if audit else ""
            row["RepeatSubmit"] = str(bool(re.search(r"@RepeatSubmit\b", block))).lower()
            row["Line"] = str(text.count("\n", 0, method.start()) + 1)
        rows.append(row)
    if unresolved:
        raise ValueError("Unresolved HTTP methods: " + "; ".join(unresolved))
    output.parent.mkdir(parents=True, exist_ok=True)
    fields = list(entries[0]) + ["AuthorityCodes", "PermissionDeclaration", "SecuredLine",
                               "AuditLabel", "RepeatSubmit", "SourceSHA256"]
    with output.open("w", encoding="utf-8-sig", newline="") as stream:
        writer = csv.DictWriter(stream, fieldnames=fields)
        writer.writeheader()
        writer.writerows(rows)
    web = [row for row in rows if row["Module"] == "gx-invoice-web"]
    codes = {code for row in web for code in row["AuthorityCodes"].split("|") if code}
    print(json.dumps({"total_http_rows": len(rows), "web_http_rows": len(web),
                      "web_permission_declarations": sum(bool(row["AuthorityCodes"]) for row in web),
                      "web_distinct_authority_codes": len(codes),
                      "by_module": dict(Counter(row["Module"] for row in rows)),
                      "output": str(output)}, ensure_ascii=False))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--endpoints", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    inventory(args.source, args.endpoints, args.output)
