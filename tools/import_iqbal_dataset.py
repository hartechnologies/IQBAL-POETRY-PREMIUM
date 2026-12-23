#!/usr/bin/env python3
"""Build an offline Urdu/Persian-only Iqbal poetry catalogue from public-domain works.

Only original Urdu/Persian verse and poem headings are imported. English translations,
commentary, editorial notes, audio URLs and user discussion content are deliberately excluded.
"""
import json
from pathlib import Path
import sys
import yaml

ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else "iqbal-source")
OUT = Path("app/src/main/assets/poems.json")
BOOKS = {
    "001": ("بانگِ درا", "Bang-e-Dara", "Urdu"),
    "002": ("بالِ جبریل", "Bal-e-Jibreel", "Urdu"),
    "003": ("ضربِ کلیم", "Zarb-e-Kaleem", "Urdu"),
    "004": ("ارمغانِ حجاز (اردو)", "Armaghan-e-Hijaz (Urdu)", "Urdu"),
    "005": ("اسرارِ خودی", "Asrar-e-Khudi", "Persian"),
    "006": ("رموزِ بیخودی", "Rumuz-e-Bekhudi", "Persian"),
    "007": ("پیامِ مشرق", "Payam-e-Mashriq", "Persian"),
    "008": ("زبورِ عجم", "Zabur-e-Ajam", "Persian"),
    "009": ("جاوید نامہ", "Javed Nama", "Persian"),
    "010": ("پس چہ باید کرد", "Pas Che Bayad Kard", "Persian"),
    "011": ("ارمغانِ حجاز (فارسی)", "Armaghan-e-Hijaz (Persian)", "Persian"),
}

def localized(items, language="ur"):
    if not isinstance(items, list):
        return ""
    for item in items:
        if isinstance(item, dict) and item.get("lang") == language:
            return str(item.get("text", "")).strip()
    return ""

def main():
    source = ROOT / "data" / "poems"
    rows = []
    for code, (book_ur, book_en, language) in BOOKS.items():
        folder = source / code
        if not folder.exists():
            raise SystemExit(f"Missing source collection folder: {folder}")
        for path in sorted(folder.glob("*.yaml")):
            try:
                poem = yaml.safe_load(path.read_text(encoding="utf-8")) or {}
            except Exception as exc:
                raise SystemExit(f"Could not parse {path}: {exc}")
            title = localized(poem.get("heading", [])) or path.stem
            couplets = []
            for sher in poem.get("sher", []) or []:
                lines = localized(sher.get("sherContent", []))
                if lines:
                    # Source uses a pipe to separate the two lines of a couplet.
                    couplets.append(lines.replace(" | ", "\\n").strip())
            body = "\\n".join(couplets).strip()
            if not body:
                continue
            rows.append({
                "id": str(poem.get("id") or path.stem),
                "title": title,
                "book": book_ur,
                "bookLatin": book_en,
                "lang": language,
                "text": body,
                "source": "Iqbal Demystified Dataset / Iqbal Academy Pakistan source attribution",
                "sourceId": str(poem.get("id") or path.stem)
            })
    if len(rows) < 500:
        raise SystemExit(f"Unexpectedly small catalogue ({len(rows)} poems); refusing to package partial data.")
    ids = [row["id"] for row in rows]
    if len(ids) != len(set(ids)):
        raise SystemExit("Duplicate poem IDs found; refusing to package catalogue.")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(rows, ensure_ascii=False, indent=2) + "\\n", encoding="utf-8")
    print(f"Generated {len(rows)} poems ({sum(x['lang']=='Urdu' for x in rows)} Urdu, {sum(x['lang']=='Persian' for x in rows)} Persian).")

if __name__ == "__main__":
    main()
