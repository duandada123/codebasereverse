"""Initialize or inspect a separate, explicitly selected team asset library."""
import argparse
import json
from pathlib import Path

CATEGORIES = (
    "01-framework", "02-scaffold", "03-live-templates", "04-code-generator",
    "05-examples", "06-standards", "07-database", "08-requirements",
    "09-testing", "10-documents",
)


def inspect_category(folder):
    if not folder.exists():
        return {"state": "missing", "count": 0}
    if not folder.is_dir() or folder.is_symlink():
        raise ValueError(f"Expected a regular directory: {folder}")
    paths = []
    for file in folder.rglob("*"):
        relative = file.relative_to(folder)
        if any(part.startswith(".") or part in {"target", "build", "out", "node_modules"}
               for part in relative.parts):
            continue
        if file.is_file() and not file.is_symlink():
            paths.append(relative.as_posix())
    return {"state": "received" if paths else "empty", "count": len(paths),
            "examples": sorted(paths)[:5]}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["init", "scan"])
    parser.add_argument("library", type=Path)
    args = parser.parse_args()
    root = args.library.resolve()
    try:
        if args.action == "init":
            for name in CATEGORIES:
                (root / name).mkdir(parents=True, exist_ok=True)
        if not root.is_dir():
            raise ValueError(f"Library not found: {root}")
        inventory = {name: inspect_category(root / name) for name in CATEGORIES}
    except (OSError, ValueError) as error:
        parser.error(str(error))
    print(json.dumps(inventory, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    main()
