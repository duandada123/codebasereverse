"""Create a new team Java service from the packaged plans."""
import argparse
from pathlib import Path
import re

import render

PLANS = Path(__file__).resolve().parents[1] / "assets" / "scaffold"
RESERVED = set("""abstract assert boolean break byte case catch char class const continue
default do double else enum extends final finally float for goto if implements import
instanceof int interface long native new package private protected public return
short static strictfp super switch synchronized this throw throws transient try
void volatile while true false null""".split())


def java_name(value):
    if any(not part.isidentifier() or part in RESERVED for part in value.split(".")):
        raise argparse.ArgumentTypeError("Invalid Java name: " + value)
    return value


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("--artifact", required=True)
    parser.add_argument("--package", required=True, type=java_name)
    parser.add_argument("--application", required=True, type=java_name)
    parser.add_argument("--company", type=java_name, default=render.DEFAULT_COMPANY_PACKAGE)
    parser.add_argument("--packaging", choices=["jar", "war"], default="jar")
    parser.add_argument("--apply", action="store_true")
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.-]*", args.artifact):
        parser.error("Invalid Maven artifactId")
    if "." in args.application:
        parser.error("Specify a simple application class name")
    values = dict(companyPackage=args.company, packageSuffix=args.package,
                  artifactId=args.artifact, application=args.application)
    try:
        render.generate(PLANS / (args.packaging + ".json"), args.output.resolve(),
                        args.apply, values)
    except (ValueError, OSError, KeyError, TypeError) as exc:
        parser.error(str(exc))


if __name__ == "__main__":
    main()
