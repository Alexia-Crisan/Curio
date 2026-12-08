import unittest
from unittest.mock import patch, MagicMock
from curio_ingest import llm
import json

class TestLlm(unittest.TestCase):
    @patch("os.environ", {"ANTHROPIC_API_KEY": "test-key"})
    @patch("curio_ingest.llm.urllib.request.urlopen")
    def test_complete_json_uses_model_and_tolerates_text(self, mock_urlopen):
        mock_resp = MagicMock()
        mock_resp.read.return_value = json.dumps({
            "content": [{"type": "text", "text": "Iata raspunsul: {\"result\": true}\nCu bine."}]
        }).encode("utf-8")
        mock_resp.__enter__.return_value = mock_resp
        mock_urlopen.return_value = mock_resp

        res = llm.complete_json("system", "user")
        self.assertEqual(res, {"result": True})

        req = mock_urlopen.call_args[0][0]
        body = json.loads(req.data.decode("utf-8"))
        self.assertEqual(body["model"], "claude-haiku-5-5")

    @patch("os.environ", {"ANTHROPIC_API_KEY": "test-key"})
    @patch("curio_ingest.llm.urllib.request.urlopen")
    def test_invalid_json_returns_none(self, mock_urlopen):
        mock_resp = MagicMock()
        mock_resp.read.return_value = json.dumps({
            "content": [{"type": "text", "text": "nu stiu sa raspund"}]
        }).encode("utf-8")
        mock_resp.__enter__.return_value = mock_resp
        mock_urlopen.return_value = mock_resp

        self.assertIsNone(llm.complete_json("system", "user"))

    @patch("os.environ", {})
    def test_missing_api_key_returns_none(self):
        self.assertIsNone(llm.complete_json("system", "user"))

if __name__ == "__main__":
    unittest.main()
