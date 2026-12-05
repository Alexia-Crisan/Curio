import unittest
from unittest.mock import patch, MagicMock
from curio_ingest import llm
import json

class TestLlm(unittest.TestCase):
    @patch("os.environ", {"ANTHROPIC_API_KEY": "test-key"})
    @patch("curio_ingest.llm.urllib.request.urlopen")
    def test_complete_json(self, mock_urlopen):
        mock_resp = MagicMock()
        mock_resp.read.return_value = json.dumps({
            "content": [{"type": "text", "text": "{\"result\": true}"}]
        }).encode("utf-8")
        mock_resp.__enter__.return_value = mock_resp
        mock_urlopen.return_value = mock_resp

        res = llm.complete_json("system", "user")
        self.assertEqual(res, {"result": True})

if __name__ == "__main__":
    unittest.main()
