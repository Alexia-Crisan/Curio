import unittest
from unittest.mock import MagicMock
from curio_ingest import nasa_media

class TestNasaMedia(unittest.TestCase):
    def test_search_filters_copyright(self):
        client = MagicMock()
        client.get_json.return_value = {
            "collection": {
                "items": [
                    {
                        "data": [{"nasa_id": "1", "title": "Good", "description": "NASA photo", "copyright": ""}],
                        "links": [{"href": "http://example.com/1.jpg"}]
                    },
                    {
                        "data": [{"nasa_id": "2", "title": "Bad", "description": "Courtesy of AP", "copyright": "© AP"}],
                        "links": [{"href": "http://example.com/2.jpg"}]
                    }
                ]
            }
        }
        results = nasa_media.search(client, "mars")
        self.assertEqual(len(results), 1)
        self.assertEqual(results[0]["nasaId"], "1")

if __name__ == "__main__":
    unittest.main()
