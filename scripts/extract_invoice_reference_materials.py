"""Read selected invoice reference documents without executing prototype code."""
import argparse
import base64
import hashlib
import json
import re
import urllib.parse
import xml.etree.ElementTree as ET
import zipfile
import zlib
from email import policy
from email.parser import BytesParser
from html.parser import HTMLParser
from pathlib import Path


class Text(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.parts = []
        self.skip = 0

    def handle_starttag(self, tag, attrs):
        if tag in ("script", "style"):
            self.skip += 1
        elif tag in ("br", "p", "div", "li", "tr", "h1", "h2", "h3"):
            self.parts.append("\n")

    def handle_endtag(self, tag):
        if tag in ("script", "style"):
            self.skip = max(0, self.skip - 1)
        elif tag in ("p", "div", "li", "tr"):
            self.parts.append("\n")

    def handle_data(self, data):
        if not self.skip:
            self.parts.append(data)

    def result(self):
        lines = [re.sub(r"\s+", " ", line).strip() for line in "".join(self.parts).splitlines()]
        return "\n".join(line for line in lines if line)


def plain(html):
    p = Text()
    p.feed(html)
    return p.result()


def sanitize(text):
    text = re.sub(r"(?i)((?:password|passwd|secret|access[_-]?key)\s*[:=]\s*)[^\s<]+",
                  r"\1[REDACTED]", text)
    return re.sub(r"(?<!\d)(?:10\.\d+|192\.168|172\.(?:1[6-9]|2\d|3[01]))\.\d+\.\d+(?!\d)",
                  "[INTERNAL_IP]", text)


def drawio(path):
    root = ET.fromstring(path.read_bytes())
    lines = ["Modified: " + root.get("modified", "unknown")]
    for d in root.findall("diagram"):
        model = d.find("mxGraphModel")
        if model is None:
            decoded = zlib.decompress(base64.b64decode((d.text or "").strip()), -15)
            model = ET.fromstring(urllib.parse.unquote(decoded.decode("utf-8")))
        lines.append("PAGE " + d.get("name", ""))
        for cell in model.iter("mxCell"):
            label = plain(cell.get("value", "")).replace("\n", " / ")
            if cell.get("edge") == "1":
                lines.append(f"EDGE {cell.get('id')}: {cell.get('source')} -> {cell.get('target')} {label}")
            elif label:
                lines.append(f"CELL {cell.get('id')}: {label}")
    return "\n".join(lines)


def xmind(path):
    with zipfile.ZipFile(path) as z:
        root = ET.fromstring(z.read("content.xml"))
    ns = {"x": root.tag.split("}")[0].lstrip("{")}
    lines = []
    def walk(topic, chain):
        title = topic.find("x:title", ns)
        title = title.text if title is not None else ""
        current = chain + [title or "(untitled)"]
        lines.append(" > ".join(current))
        for child in topic.findall("x:children/x:topics/x:topic", ns):
            walk(child, current)
    for sheet in root.findall("x:sheet", ns):
        topic = sheet.find("x:topic", ns)
        if topic is not None:
            walk(topic, [])
    return "\n".join(lines)


def workbook(path):
    import openpyxl
    book = openpyxl.load_workbook(path, read_only=True, data_only=False)
    lines = []
    try:
        for sheet in book:
            lines.append(f"SHEET {sheet.title} rows={sheet.max_row} cols={sheet.max_column}")
            for row in sheet:
                cells = [f"{cell.coordinate}={cell.value}" for cell in row if cell.value is not None]
                if cells:
                    lines.append(" | ".join(cells))
    finally:
        book.close()
    return "\n".join(lines)


def mhtml(path):
    message = BytesParser(policy=policy.default).parsebytes(path.read_bytes())
    parts = [part for part in message.walk() if part.get_content_type() == "text/html"]
    return "\n".join(plain(part.get_content()) for part in parts)


def main(root, output):
    output.mkdir(parents=True, exist_ok=True)
    items = [(root / "发票系统功能.xmind", xmind)]
    items += [(root / name, drawio) for name in ("发票逻辑.drawio", "发票.drawio", "发票架构.drawio")]
    items += [(root / "前端接口/前端接口Api.xlsx", workbook),
              (root / "开发规范/2020-9-29框架说明.doc", mhtml)]
    page_names = {"发票审核_-2.html", "发票审核.html", "发票管理.html", "权限管理.html",
                  "充电订单发票申请.html", "邮件发送管理.html", "发票下载管理.html"}
    for version in sorted((root / "产品").iterdir()):
        if version.is_dir():
            items += [(p, lambda p: plain(p.read_text(encoding="utf-8-sig")))
                      for p in sorted(version.glob("*/*.html")) if p.name in page_names]
    latest = root / "产品/发票管理平台-06042/发票管理平台"
    for name in ("发票列表-2.html", "用户开票方式管理.html", "规则管理.html", "开票主体关系管理.html"):
        path = latest / name
        if path.exists():
            items.append((path, lambda p: plain(p.read_text(encoding="utf-8-sig"))))
    manifest = []
    for index, (path, reader) in enumerate(items, 1):
        identity = f"REF-{index:02}"
        text = sanitize(reader(path))
        target = output / (identity + ".txt")
        target.write_text(text + "\n", encoding="utf-8")
        manifest.append({"id": identity, "source": str(path), "relative_source": str(path.relative_to(root)),
                         "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
                         "extraction": target.name, "lines": len(text.splitlines())})
    (output / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
                                          encoding="utf-8")
    print(json.dumps({"documents": len(manifest), "output": str(output)}, ensure_ascii=False))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    main(args.source, args.output)
