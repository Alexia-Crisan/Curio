"""Turns the museum's English field values into Romanian before the template is filled.

No model is involved: a human-written glossary (glossary/ro.json) maps exact values,
and a few fixed rules handle dimensions and dates. A value that cannot be translated
becomes "" so the template falls back to a variant that does not need it.
"""
import json
import re
from pathlib import Path

from .records import clean

# Fields that are copied unchanged: names, titles, links, licences.
KEEP = ("source", "source_id", "museum", "page_url", "title", "artist", "image_url", "alt_hint", "license", "retrieved_at")
# Fields translated through the glossary (exact match, case-insensitive).
GLOSSARY_FIELDS = ("medium", "classification", "origin")
# Never shown: the museum writes it in English and it cannot be translated reliably.
DROP = ("credit_line",)

CM = re.compile(r"(\d+(?:\.\d+)?)\s*[×x]\s*(\d+(?:\.\d+)?)(?:\s*[×x]\s*(\d+(?:\.\d+)?))?\s*cm", re.IGNORECASE)
APPROX = re.compile(r"^(?:ca\.|c\.|circa|about)\s*", re.IGNORECASE)
YEARS = re.compile(r"^\d{3,4}(?:\s*[–-]\s*\d{2,4})?$")
CENTURY = re.compile(r"^(?:(early|mid|late)[- ])?(\d{1,2})(?:st|nd|rd|th) century$", re.IGNORECASE)
CENTURY_PART = {"early": "începutul ", "mid": "mijlocul ", "late": "sfârșitul "}
ROMAN = ["", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII", "XIII",
         "XIV", "XV", "XVI", "XVII", "XVIII", "XIX", "XX", "XXI"]


def load_glossary(path):
    data = json.loads(Path(path).read_text(encoding="utf-8"))
    return {field: {clean(k).lower(): clean(v) for k, v in data.get(field, {}).items()} for field in GLOSSARY_FIELDS}


def number_ro(text):
    return text.replace(".", ",")


def dimensions_ro(value):
    """'28 7/8 × 36 3/4 in. (73.2 × 93.4 cm)' -> '73,2 × 93,4 cm'; no centimetres -> ''."""
    match = CM.search(clean(value))
    if not match:
        return ""
    parts = [number_ro(p) for p in match.groups() if p]
    return " × ".join(parts) + " cm"


def century_ro(number, part):
    if not 1 <= number < len(ROMAN):
        return ""
    name = "secolul I" if number == 1 else "secolul al " + ROMAN[number] + "-lea"
    if part:
        name = CENTURY_PART[part.lower()] + name.replace("secolul", "secolului", 1)
    return name


def date_ro(value):
    """'1889' stays, 'ca. 1665' -> 'cca. 1665', '19th century' -> 'secolul al XIX-lea'; anything else -> ''."""
    text = clean(value)
    if not text:
        return ""
    approx = bool(APPROX.match(text))
    text = APPROX.sub("", text)
    if YEARS.match(text):
        return ("cca. " if approx else "") + re.sub(r"\s*[–-]\s*", "–", text)
    match = CENTURY.match(text)
    if match:
        result = century_ro(int(match.group(2)), match.group(1))
        return ("cca. " + result) if (result and approx) else result
    return ""


def localize_record(record, glossary):
    out = {}
    for name, value in record.items():
        if name in KEEP:
            out[name] = value
        elif name in GLOSSARY_FIELDS:
            out[name] = glossary.get(name, {}).get(clean(value).lower(), "")
        elif name == "dimensions":
            out[name] = dimensions_ro(value)
        elif name == "date":
            out[name] = date_ro(value)
        elif name in DROP:
            out[name] = ""
        else:
            out[name] = value
    return out


def untranslated(records, glossary):
    """Values of glossary fields that have no translation yet, so a human can add them."""
    missing = {field: set() for field in GLOSSARY_FIELDS}
    for record in records:
        for field in GLOSSARY_FIELDS:
            value = clean(record.get(field, ""))
            if value and value.lower() not in glossary.get(field, {}):
                missing[field].add(value)
    return {field: sorted(values) for field, values in missing.items() if values}
