import io
import json
import tempfile
import unittest
import urllib.error
from pathlib import Path

from curio_ingest import translate
from curio_ingest.cli import main

THEME = {
    "theme": {"id": "art", "name": "Artă", "tagline": "Privește mai atent.", "available": True},
    "subcategories": [{"id": "met-1", "name": "Lan de grâu"}],
    "discoveries": [
        {"id": "art.met-1.quiz.01", "subcategoryId": "met-1", "type": "QUIZ", "title": "Cine a creat „Wheat Field”?",
         "quiz": {"question": "Cine a creat „Wheat Field”?", "options": ["Van Gogh", "Monet"], "correctIndex": 0,
                  "explanation": "Muzeul o atribuie lui Van Gogh."}},
        {"id": "art.met-1.image.01", "subcategoryId": "met-1", "type": "IMAGE", "title": "„Wheat Field”, de Van Gogh",
         "body": "Datare: 1889.", "mediaAlt": "Un lan auriu sub un cer cu nori."},
    ],
}


class FakeResponse(io.BytesIO):
    def __enter__(self):
        return self

    def __exit__(self, *args):
        return False


class FakeApi:
    """Upper-cases the text, like a very loud translator, and records every request."""

    def __init__(self, fail_first=None):
        self.requests = []
        self.fail_first = fail_first

    def __call__(self, request, timeout=30):
        body = json.loads(request.data.decode("utf-8"))
        self.requests.append((request.full_url, body))
        if self.fail_first:
            code, self.fail_first = self.fail_first, None
            raise urllib.error.HTTPError(request.full_url, code, "error", {}, None)
        out = [{"translatedText": "EN:" + q.replace("&", "&amp;")} for q in body["q"]]
        return FakeResponse(json.dumps({"data": {"translations": out}}).encode("utf-8"))


class TranslateTest(unittest.TestCase):
    def test_batches_of_100_and_empty_strings_kept(self):
        api = FakeApi()
        texts = ["t" + str(i) for i in range(250)] + [""]
        out = translate.translate_batch(texts, "k", opener=api)
        self.assertEqual([100, 100, 50], [len(b["q"]) for _, b in api.requests])
        self.assertEqual("EN:t0", out[0])
        self.assertEqual("", out[-1])
        self.assertTrue(api.requests[0][0].endswith("?key=k"))
        self.assertEqual("ro", api.requests[0][1]["source"])

    def test_quoted_titles_are_protected_and_entities_decoded(self):
        api = FakeApi()
        out = translate.translate_batch(["Cine a creat „Wheat Field” & cine nu?"], "k", opener=api)
        sent = api.requests[0][1]["q"][0]
        self.assertNotIn("Wheat", sent)
        self.assertEqual("EN:Cine a creat „Wheat Field” & cine nu?", out[0])

    def test_one_retry_on_429_then_error(self):
        api = FakeApi(fail_first=429)
        self.assertEqual(["EN:a"], translate.translate_batch(["a"], "k", opener=api, sleep=lambda s: None))
        api = FakeApi(fail_first=403)
        with self.assertRaises(translate.TranslateError):
            translate.translate_batch(["a"], "k", opener=api, sleep=lambda s: None)

    def test_missing_key_stops(self):
        with self.assertRaises(translate.TranslateError):
            translate.api_key({})
        self.assertEqual("abc", translate.api_key({"GOOGLE_TRANSLATE_API_KEY": " abc "}))

    def test_collect_and_apply_keep_romanian_untouched(self):
        data = json.loads(json.dumps(THEME))
        original = json.dumps(THEME, sort_keys=True)
        entries = translate.review_entries(data, lambda texts: ["EN " + t for t in texts])
        paths = [e["path"] for e in entries]
        self.assertIn("theme.name", paths)
        self.assertIn("subcategory:met-1.name", paths)
        self.assertIn("discovery:art.met-1.quiz.01.quiz.options.1", paths)
        self.assertIn("discovery:art.met-1.quiz.01.title", paths)
        self.assertEqual([], translate.apply_review(data, entries))
        card = data["discoveries"][0]
        self.assertEqual(["EN Van Gogh", "EN Monet"], card["en"]["quiz"]["options"])
        self.assertNotIn("correctIndex", card["en"]["quiz"])
        self.assertEqual("EN Un lan auriu sub un cer cu nori.", data["discoveries"][1]["en"]["mediaAlt"])
        self.assertEqual("EN Artă", data["theme"]["en"]["name"])
        stripped = json.loads(json.dumps(data))
        stripped["theme"].pop("en")
        stripped["subcategories"][0].pop("en")
        for c in stripped["discoveries"]:
            c.pop("en")
        self.assertEqual(original, json.dumps(stripped, sort_keys=True))

    def test_incomplete_options_skip_the_english_quiz(self):
        data = json.loads(json.dumps(THEME))
        entries = translate.review_entries(data, lambda texts: ["EN " + t for t in texts])
        entries = [e for e in entries if not e["path"].endswith("options.1")]
        warnings = translate.apply_review(data, entries)
        self.assertTrue(any("options incomplete" in w for w in warnings))
        self.assertNotIn("quiz", data["discoveries"][0]["en"])
        self.assertIn("title", data["discoveries"][0]["en"])

    def test_already_translated_texts_are_skipped_unless_overwrite(self):
        data = json.loads(json.dumps(THEME))
        data["discoveries"][1]["en"] = {"title": "Wheat Field, by Van Gogh"}
        entries = translate.review_entries(data, lambda texts: texts)
        self.assertNotIn("discovery:art.met-1.image.01.title", [e["path"] for e in entries])
        entries = translate.review_entries(data, lambda texts: texts, overwrite=True)
        self.assertIn("discovery:art.met-1.image.01.title", [e["path"] for e in entries])

    def test_empty_english_is_skipped_with_a_warning(self):
        data = json.loads(json.dumps(THEME))
        warnings = translate.apply_review(data, [{"path": "theme.name", "ro": "Artă", "en": " "}])
        self.assertTrue(warnings)
        self.assertNotIn("en", data["theme"])


class TranslateCliTest(unittest.TestCase):
    def test_write_reads_only_the_reviewed_file(self):
        tmp = Path(tempfile.mkdtemp())
        target = tmp / "art.json"
        target.write_text(json.dumps(THEME, ensure_ascii=False), encoding="utf-8")
        review = tmp / "review.json"
        entries = translate.review_entries(json.loads(json.dumps(THEME)), lambda texts: ["EN " + t for t in texts])
        review.write_text(json.dumps({"theme": "art", "entries": entries}, ensure_ascii=False), encoding="utf-8")
        code = main(["translate", "--theme", "art", "--target", str(target), "--review", str(review), "--write"])
        self.assertEqual(0, code)
        written = json.loads(target.read_text(encoding="utf-8"))
        self.assertEqual("EN Artă", written["theme"]["en"]["name"])
        self.assertEqual("Artă", written["theme"]["name"])

    def test_dry_run_without_key_fails_cleanly(self):
        import os
        tmp = Path(tempfile.mkdtemp())
        target = tmp / "art.json"
        target.write_text(json.dumps(THEME, ensure_ascii=False), encoding="utf-8")
        old = os.environ.pop("GOOGLE_TRANSLATE_API_KEY", None)
        try:
            code = main(["translate", "--theme", "art", "--target", str(target), "--review", str(tmp / "r.json")])
        finally:
            if old is not None:
                os.environ["GOOGLE_TRANSLATE_API_KEY"] = old
        self.assertEqual(2, code)
        self.assertFalse((tmp / "r.json").exists())


if __name__ == "__main__":
    unittest.main()
