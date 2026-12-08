"""English versions of the theme files, via Google Cloud Translation (Basic, v2).

Run once on a laptop, reviewed by a human, never from the app. The API key is read only
from the environment variable GOOGLE_TRANSLATE_API_KEY and is never written anywhere.
"""
import html
import json
import os
import re
import time
import urllib.error
import urllib.request
from pathlib import Path

KEY_VARIABLE = "GOOGLE_TRANSLATE_API_KEY"
ENDPOINT = "https://translation.googleapis.com/language/translate/v2"
BATCH = 100
QUOTED = re.compile("„[^„”]*”")
TOKEN = "[[Q{}]]"
TOKEN_BACK = re.compile(r"\[\[\s*Q\s*(\d+)\s*\]\]")


class TranslateError(Exception):
    pass


def api_key(environ=None):
    value = (environ if environ is not None else os.environ).get(KEY_VARIABLE, "").strip()
    if not value:
        raise TranslateError("Set " + KEY_VARIABLE + " (a key restricted to the Cloud Translation API) before running translate")
    return value


def protect(text):
    """„Artwork titles” are kept as written: they are swapped for tokens before translating."""
    kept = []

    def swap(match):
        kept.append(match.group(0))
        return TOKEN.format(len(kept) - 1)

    return QUOTED.sub(swap, text), kept


def restore(text, kept):
    def back(match):
        index = int(match.group(1))
        return kept[index] if index < len(kept) else match.group(0)

    return TOKEN_BACK.sub(back, text)


def post_json(url, payload, opener=None, timeout=30):
    opener = opener or urllib.request.urlopen
    request = urllib.request.Request(
        url, data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json; charset=utf-8"}, method="POST")
    with opener(request, timeout=timeout) as response:
        return json.loads(response.read().decode("utf-8"))


def translate_batch(texts, key, source="ro", target="en", opener=None, sleep=time.sleep):
    """Translates a list of strings, in order. Empty strings stay empty."""
    out = [""] * len(texts)
    todo = [(i, t) for i, t in enumerate(texts) if t.strip()]
    for start in range(0, len(todo), BATCH):
        chunk = todo[start:start + BATCH]
        protected = [protect(t) for _, t in chunk]
        payload = {"q": [p[0] for p in protected], "source": source, "target": target, "format": "text"}
        url = ENDPOINT + "?key=" + key
        for attempt in (1, 2):
            try:
                data = post_json(url, payload, opener)
                break
            except urllib.error.HTTPError as error:
                if attempt == 1 and (error.code == 429 or error.code >= 500):
                    sleep(2)
                    continue
                raise TranslateError("Cloud Translation answered HTTP " + str(error.code)) from None
            except urllib.error.URLError as error:
                raise TranslateError("Cloud Translation is unreachable: " + str(error.reason)) from None
        results = data.get("data", {}).get("translations", [])
        if len(results) != len(chunk):
            raise TranslateError("Cloud Translation returned " + str(len(results)) + " texts for " + str(len(chunk)))
        for (index, _), (_, kept), result in zip(chunk, protected, results):
            out[index] = restore(html.unescape(result.get("translatedText", "")), kept)
    return out


def collect(data):
    """Every Romanian string that needs an English version, as (path, text) in file order."""
    items = []
    theme = data.get("theme", {})
    for key in ("name", "tagline"):
        if theme.get(key):
            items.append(("theme." + key, theme[key]))
    for sub in data.get("subcategories", []):
        if sub.get("name"):
            items.append(("subcategory:" + sub["id"] + ".name", sub["name"]))
    for card in data.get("discoveries", []):
        prefix = "discovery:" + card["id"] + "."
        for key in ("title", "body", "mediaAlt"):
            if card.get(key):
                items.append((prefix + key, card[key]))
        quiz = card.get("quiz") or {}
        for key in ("question", "explanation"):
            if quiz.get(key):
                items.append((prefix + "quiz." + key, quiz[key]))
        for i, option in enumerate(quiz.get("options", [])):
            items.append((prefix + "quiz.options." + str(i), option))
    return items


def existing_english(data, path):
    target, field = locate(data, path)
    if target is None:
        return None
    english = target.get("en") or {}
    parts = field.split(".")
    value = english
    for part in parts:
        if isinstance(value, list):
            value = value[int(part)] if part.isdigit() and int(part) < len(value) else None
        elif isinstance(value, dict):
            value = value.get(part)
        else:
            return None
    return value if isinstance(value, str) and value else None


def locate(data, path):
    """Returns (object that owns the "en" block, field path inside it)."""
    if path.startswith("theme."):
        return data.get("theme"), path[len("theme."):]
    kind, rest = path.split(":", 1)
    ident, field = rest.split(".", 1) if kind == "subcategory" else split_card(rest)
    collection = data.get("subcategories" if kind == "subcategory" else "discoveries", [])
    for entry in collection:
        if entry.get("id") == ident:
            return entry, field
    return None, field


CARD_FIELD = re.compile(r"^(.+)\.(title|body|mediaAlt|quiz\.(?:question|explanation|options\.\d+))$")


def split_card(rest):
    match = CARD_FIELD.match(rest)
    if not match:
        raise TranslateError("Unknown path " + rest)
    return match.group(1), match.group(2)


def review_entries(data, translate, overwrite=False):
    """Builds the review list; translate is a function list[str] -> list[str]."""
    items = collect(data)
    if not overwrite:
        items = [(p, t) for p, t in items if existing_english(data, p) is None]
    english = translate([t for _, t in items]) if items else []
    return [{"path": p, "ro": t, "en": e} for (p, t), e in zip(items, english)]


def apply_review(data, entries):
    """Writes reviewed English text into optional "en" blocks. Romanian fields are never touched."""
    warnings = []
    by_owner = {}
    for entry in entries:
        english = (entry.get("en") or "").strip()
        if not english:
            warnings.append(entry["path"] + ": empty English text, skipped")
            continue
        owner, field = locate(data, entry["path"])
        if owner is None:
            warnings.append(entry["path"] + ": no such entry in the theme file, skipped")
            continue
        by_owner.setdefault(id(owner), (owner, []))[1].append((field, english))
    for owner, fields in by_owner.values():
        block = dict(owner.get("en") or {})
        options = dict(enumerate((block.get("quiz") or {}).get("options", [])))
        quiz = {k: v for k, v in (block.get("quiz") or {}).items() if k != "options"}
        for field, english in fields:
            if field.startswith("quiz.options."):
                options[int(field.rsplit(".", 1)[1])] = english
            elif field.startswith("quiz."):
                quiz[field[len("quiz."):]] = english
            else:
                block[field] = english
        ro_options = (owner.get("quiz") or {}).get("options", [])
        if quiz or options:
            if ro_options and sorted(options) == list(range(len(ro_options))):
                quiz["options"] = [options[i] for i in range(len(ro_options))]
            elif ro_options:
                warnings.append(owner.get("id", "?") + ": English quiz options incomplete, English quiz skipped")
                quiz = {}
            if quiz and (not ro_options or "options" in quiz):
                block["quiz"] = quiz
            else:
                block.pop("quiz", None)
        if block:
            owner["en"] = block
    return warnings


def write_json(path, data):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    temp = path.with_name(path.name + ".tmp")
    temp.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    temp.replace(path)
