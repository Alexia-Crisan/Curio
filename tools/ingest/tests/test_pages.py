import unittest
from unittest.mock import patch, MagicMock
from curio_ingest import pages

class TestPages(unittest.TestCase):
    @patch("curio_ingest.pages.urllib.robotparser.RobotFileParser")
    @patch("curio_ingest.pages.urllib.request.urlopen")
    @patch("time.sleep")
    def test_page_text(self, mock_sleep, mock_urlopen, mock_robot):
        mock_rp = MagicMock()
        mock_rp.can_fetch.return_value = True
        mock_robot.return_value = mock_rp

        mock_resp = MagicMock()
        mock_resp.read.return_value = b"<html><body><script>var x=1;</script><p>Hello NASA</p></body></html>"
        mock_resp.__enter__.return_value = mock_resp
        mock_urlopen.return_value = mock_resp

        text = pages.page_text("https://example.com/page", cache_dir=".cache/test_pages")
        self.assertIn("Hello NASA", text)
        self.assertNotIn("var x=1", text)

if __name__ == "__main__":
    unittest.main()
