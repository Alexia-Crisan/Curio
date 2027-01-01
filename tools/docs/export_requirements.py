"""Turns docs/CURIO_requirements_and_diagrams.md into one HTML page with drawn diagrams.

Needs: Java, plantuml.jar, and `py -m pip install markdown`.
Run from the project folder:
  py tools/docs/export_requirements.py path/to/plantuml.jar
Then open build/requirements/requirements.html in Chrome and print it to PDF.
"""
import re
import subprocess
import sys
from pathlib import Path

import markdown

SOURCE = Path("docs/CURIO_requirements_and_diagrams.md")
OUT = Path("build/requirements")
STYLE = """
@page { size: A4; margin: 16mm; }
@page wide { size: A4 landscape; margin: 10mm; }
body { font: 11pt/1.45 "Segoe UI", Arial, sans-serif; color: #1c2726; margin: 0; }
@media screen { body { max-width: 178mm; margin: auto; } }
h1 { font-size: 20pt; margin: 14mm 0 4mm; } h2 { font-size: 15pt; margin-top: 9mm; } h3 { font-size: 12.5pt; margin-top: 7mm; }
h1, h2, h3 { break-after: avoid; color: #0b5750; }
table { border-collapse: collapse; width: 100%; font-size: 10pt; margin: 3mm 0; }
th, td { border: 1px solid #b9c9c6; padding: 1.4mm 2mm; text-align: left; vertical-align: top; }
th { background: #e3f1ef; } tr { break-inside: avoid; }
pre { background: #f3f6f5; padding: 3mm; font-size: 9pt; white-space: pre-wrap; break-inside: avoid; }
figure { margin: 4mm 0; text-align: center; break-inside: avoid; }
figure img { max-width: 100%; max-height: 235mm; }
figure.wide { page: wide; break-before: page; break-after: page; margin: 0; }
figure.wide h1, figure.wide h2, figure.wide h3 { margin: 0 0 2mm; text-align: left; } figure.wide p { margin: 0; text-align: left; }
figure.wide img { width: 100%; max-height: 160mm; object-fit: contain; }
"""


def main() -> int:
    if len(sys.argv) != 2:
        print(__doc__)
        return 2
    jar = Path(sys.argv[1]).resolve()
    OUT.mkdir(parents=True, exist_ok=True)
    text = SOURCE.read_text(encoding="utf-8")
    count = 0

    def draw(match: "re.Match[str]") -> str:
        nonlocal count
        count += 1
        name = f"d{count:02d}"
        (OUT / f"{name}.puml").write_text(match.group(1), encoding="utf-8")
        subprocess.run(
            ["java", "-Djava.awt.headless=true", "-jar", str(jar), "-charset", "UTF-8", "-tsvg", f"{name}.puml"],
            cwd=OUT, check=True, stderr=subprocess.DEVNULL,
        )
        svg = (OUT / f"{name}.svg").read_text(encoding="utf-8")
        box = re.search(r'viewBox="0 0 ([\d.]+) ([\d.]+)"', svg)
        width, height = float(box.group(1)), float(box.group(2))
        kind = "wide" if width > 1150 and width > height else ""
        return f'\n<figure class="{kind}"><img src="{name}.svg" alt="Diagram {count}"></figure>\n'

    text = re.sub(r"```plantuml\n(.*?)```", draw, text, flags=re.S)
    body = markdown.markdown(text, extensions=["tables", "fenced_code"])
    # A heading right before a wide diagram moves onto the landscape page with it.
    wide = r'((?:<h[1-3]>[^<]*</h[1-3]>\s*|<p><strong>[^<]*</strong></p>\s*)+)<figure class="wide">'
    body = re.sub(wide, r'<figure class="wide">\1', body)
    page = f'<!DOCTYPE html><html lang="en"><meta charset="utf-8"><title>Curio</title><style>{STYLE}</style><body>{body}</body></html>'
    (OUT / "requirements.html").write_text(page, encoding="utf-8")
    print(f"{count} diagrams drawn: {OUT / 'requirements.html'}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
