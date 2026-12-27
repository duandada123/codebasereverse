"""Preview or create UTF-8 text files from a versioned, explicit template plan."""
import argparse
import json
from pathlib import Path, PurePosixPath
import re

TOKEN = re.compile(r"\{\{([A-Za-z_][A-Za-z0-9_]*)\}\}")
DEFAULT_COMPANY_PACKAGE = "com.zdph"


def package_values(values):
    values = dict(values)
    company = values.setdefault("companyPackage", DEFAULT_COMPANY_PACKAGE)
    if "packageSuffix" in values:
        suffix = values["packageSuffix"]
        name = company + "." + suffix if suffix else company
        if not company or any(not part.isidentifier() for part in name.split(".")):
            raise ValueError(f"Invalid package: {name}")
        if "packageName" in values and values["packageName"] != name:
            raise ValueError("packageName conflicts with companyPackage and packageSuffix")
        values["packageName"] = name
    if "packageName" in values:
        expected_path = values["packageName"].replace(".", "/")
        if "packageSuffix" in values and values.get("packagePath", expected_path) != expected_path:
            raise ValueError("packagePath conflicts with the derived package")
        values.setdefault("packagePath", expected_path)
    return values


def expand(text, values):
    if "{{" in TOKEN.sub("", text):
        raise ValueError("Invalid template expression")
    return TOKEN.sub(lambda match: values[match.group(1)], text)


def local_file(root, name):
    parts = name.split("/")
    if any(part in {"", ".", ".."} or part.endswith((" ", ".")) or
           re.search(r'[\\:*?"<>|\x00-\x1f]', part) for part in parts):
        raise ValueError(f"Invalid relative path: {name}")
    path = root / PurePosixPath(name)
    if not path.resolve().is_relative_to(root) or path.is_symlink():
        raise ValueError(f"Path escapes root or is a link: {name}")
    return path


def entries(plan_path, output, overrides=None):
    plan = json.loads(plan_path.read_text(encoding="utf-8-sig"))
    values = plan["values"]
    if not isinstance(values, dict) or not all(isinstance(v, str) for v in values.values()):
        raise ValueError("values must be a map of strings")
    values = package_values({**values, **(overrides or {})})
    if not isinstance(plan["files"], list) or not plan["files"]:
        raise ValueError("files must be a nonempty list")
    if not isinstance(plan["baseline"], str) or not plan["baseline"].strip():
        raise ValueError("baseline must identify the selected version")
    print("BASELINE", plan["baseline"])
    targets = {}
    for item in plan["files"]:
        source = local_file(plan_path.parent, item["template"])
        target = local_file(output, expand(item["path"], values))
        resolved = target.resolve()
        if any(parent.exists() and not parent.is_dir() for parent in resolved.parents):
            raise ValueError(f"Output directory blocked by a file: {target}")
        if resolved in targets or any(p in resolved.parents or resolved in p.parents for p in targets):
            raise ValueError(f"Duplicate or overlapping output: {target}")
        text = expand(source.read_text(encoding="utf-8-sig"), values)
        targets[resolved] = (target, text.encode("utf-8"))
    return targets.values()


def generate(plan_path, output, apply, overrides=None):
    if output.exists() and not output.is_dir():
        raise ValueError("Output root must be a directory")
    new_files = []
    conflicts = []
    for path, data in entries(plan_path, output, overrides):
        if path.exists():
            if path.is_file() and path.read_bytes() == data:
                print("UNCHANGED", path)
            else:
                conflicts.append(path)
                print("CONFLICT", path)
        else:
            new_files.append((path, data))
            print("CREATE", path)
    if conflicts:
        raise ValueError("Resolve conflicting destinations before applying this plan")
    if not apply:
        return

    created = []
    try:
        for path, data in new_files:
            path.parent.mkdir(parents=True, exist_ok=True)
            with path.open("xb") as stream:
                created.append((path, data))
                stream.write(data)
    except OSError:
        for path, expected in reversed(created):
            if path.is_file() and expected.startswith(path.read_bytes()):
                path.unlink()
        raise
    print("CREATED", len(created))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("plan", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--apply", action="store_true", help="create missing files")
    args = parser.parse_args()
    try:
        generate(args.plan.resolve(), args.output.resolve(), args.apply)
    except (OSError, ValueError, KeyError, TypeError, AttributeError) as error:
        parser.error(str(error))


if __name__ == "__main__":
    main()
