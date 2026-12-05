import unittest
from curio_ingest import media_match

class TestMediaMatch(unittest.TestCase):
    def test_validate_match(self):
        candidate = {
            "mediaAlt": "Imagine cu roverul pe Marte",
            "evidenceQuote": "Rover on Mars",
            "nasaId": "PIA12345"
        }
        page_content = "The Rover on Mars explored the crater."
        search_results = [{"nasaId": "PIA12345"}]
        warnings = media_match.validate_match(candidate, page_content, search_results)
        self.assertEqual(warnings, [])

if __name__ == "__main__":
    unittest.main()
