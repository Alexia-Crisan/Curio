import json
import re
import tempfile
import unittest
from pathlib import Path

from curio_ingest.build import build_all, build_topic, load_template
from curio_ingest.localize import date_ro, dimensions_ro, load_glossary, localize_record, untranslated
from tests.support import TEMPLATE, batch, record

GLOSSARY = Path(__file__).resolve().parent.parent / "glossary" / "ro.json"

# Same idea as the app's ContentLanguageTest: no English words outside „quoted titles”.
ENGLISH = set(
    "the and of is was were with from that which this its than you your has have not but about would their they "
    "oil canvas panel paper ink watercolor watercolour wood stone marble gold silver glass porcelain stoneware glazed "
    "linen silk cotton copper ivory bronze lithograph graphite charcoal pencil overall framed sheet height width depth diameter "
    "germany france italy netherlands england spain japan greece".split()
)
PROPER_NAMES = ("Art Institute of Chicago", "Metropolitan Museum of Art")
QUOTED = re.compile("[„“«][^„“”»]*[”»]")


def english_words(text):
    for name in PROPER_NAMES:
        text = text.replace(name, " ")
    text = QUOTED.sub(" ", text)
    return {w.lower() for w in re.findall(r"[^\W\d_]+", text)} & ENGLISH


class LocalizeTest(unittest.TestCase):
    def setUp(self):
        self.glossary = load_glossary(GLOSSARY)

    def test_dimensions_keep_only_centimetres_with_a_decimal_comma(self):
        self.assertEqual("73,2 × 93,4 cm", dimensions_ro("28 7/8 × 36 3/4 in. (73.2 × 93.4 cm)"))
        self.assertEqual("73,7 × 92,1 × 5 cm", dimensions_ro("Overall: 73.7 x 92.1 x 5 cm"))
        self.assertEqual("", dimensions_ro("29 in."))

    def test_dates(self):
        self.assertEqual("1889", date_ro("1889"))
        self.assertEqual("cca. 1665", date_ro("ca. 1665"))
        self.assertEqual("1885–1886", date_ro("1885-1886"))
        self.assertEqual("secolul al XIX-lea", date_ro("19th century"))
        self.assertEqual("sfârșitul secolului al XV-lea", date_ro("late 15th century"))
        self.assertEqual("", date_ro("Edo period (1615–1868)"))

    def test_glossary_fields_are_translated_or_emptied(self):
        rec = localize_record(record(1, medium="Oil on canvas", classification="Paintings", origin="France"), self.glossary)
        self.assertEqual("ulei pe pânză", rec["medium"])
        self.assertEqual("pictură", rec["classification"])
        self.assertEqual("Franța", rec["origin"])
        rec = localize_record(record(1, medium="Gouache on vellum"), self.glossary)
        self.assertEqual("", rec["medium"])

    def test_names_titles_and_links_are_kept_and_credit_line_dropped(self):
        rec = localize_record(record(1), self.glossary)
        self.assertEqual("Work 1", rec["title"])
        self.assertEqual("Artist 1", rec["artist"])
        self.assertEqual("Metropolitan Museum of Art", rec["museum"])
        self.assertEqual("", rec["credit_line"])

    def test_untranslated_lists_what_a_human_should_add(self):
        missing = untranslated([record(1, medium="Gouache on vellum", origin="Place 1")], self.glossary)
        self.assertEqual(["Gouache on vellum"], missing["medium"])
        self.assertEqual(["Place 1"], missing["origin"])

    def test_an_untranslated_medium_falls_back_to_the_classification_variant(self):
        template = load_template(TEMPLATE)
        records = batch(6, medium="Gouache on vellum", origin="France")
        candidates, skipped = build_all(template, records, self.glossary)
        self.assertEqual([], skipped)
        self.assertEqual("Muzeul încadrează „Work 1” la: pictură.", candidates[0]["discoveries"][1]["title"])

    def test_a_romanian_build_has_no_english_words_outside_titles(self):
        template = load_template(TEMPLATE)
        records = batch(6, origin="France", dimensions="28 7/8 × 36 3/4 in. (73.2 × 93.4 cm)", date="ca. 1665")
        candidates, _ = build_all(template, records, self.glossary)
        self.assertEqual(6, len(candidates))
        for candidate in candidates:
            for entry in candidate["discoveries"]:
                texts = [entry["title"], entry.get("body", "")]
                quiz = entry.get("quiz") or {}
                texts += [quiz.get("question", ""), quiz.get("explanation", "")] + list(quiz.get("options", []))
                for text in texts:
                    self.assertEqual(set(), english_words(text), entry["id"] + ": " + text)

    def test_the_provenance_keeps_the_museum_credit_line(self):
        template = load_template(TEMPLATE)
        candidates, _ = build_all(template, batch(6), self.glossary)
        self.assertEqual("Gift 1", candidates[0]["provenance"]["creditLine"])
        self.assertEqual("Metropolitan Museum of Art, colecția online", candidates[0]["discoveries"][0]["source"]["name"])

    def test_the_knowledge_card_may_be_long(self):
        template = load_template(TEMPLATE)
        candidate, _ = build_topic(template, record(1), batch(6))
        candidate["discoveries"][5]["body"] = "x" * 900
        from curio_ingest.build import warnings_of
        self.assertEqual([], warnings_of("Work 1", candidate["discoveries"]))


class ShrinkTest(unittest.TestCase):
    def test_a_large_image_ends_under_300_kb(self):
        try:
            from PIL import Image
        except ImportError:
            self.skipTest("Pillow is not installed")
        from curio_ingest.media import shrink_image
        tmp = Path(tempfile.mkdtemp())
        source = tmp / "big.png"
        import random
        rnd = random.Random(1)
        image = Image.new("RGB", (3000, 2000))
        image.putdata([(rnd.randrange(256), rnd.randrange(256), rnd.randrange(256)) for _ in range(3000 * 2000)])
        image.save(source)
        size = shrink_image(source, tmp / "out" / "art" / "met-1.jpg")
        self.assertLessEqual(size, 300 * 1024)
        with Image.open(tmp / "out" / "art" / "met-1.jpg") as result:
            self.assertLessEqual(result.width, 1080)


if __name__ == "__main__":
    unittest.main()
