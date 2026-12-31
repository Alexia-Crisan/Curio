import json
import unittest
from pathlib import Path

from curio_ingest.translate import collect, existing_english

CONTENT = Path(__file__).resolve().parents[3] / "app" / "src" / "main" / "assets" / "content"


class EnglishComplete(unittest.TestCase):
    def test_every_romanian_text_has_its_english(self):
        files = sorted(CONTENT.glob("*.json"))
        self.assertTrue(files)
        for path in files:
            data = json.loads(path.read_text(encoding="utf-8"))
            missing = [item for item, _ in collect(data) if existing_english(data, item) is None]
            with self.subTest(theme=path.stem):
                self.assertEqual([], missing)


if __name__ == "__main__":
    unittest.main()
