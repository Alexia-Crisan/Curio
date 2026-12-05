import unittest
from curio_ingest import video

class TestVideo(unittest.TestCase):
    def test_ffmpeg_args(self):
        args = video.ffmpeg_args("src.mp4", "dst.mp4", 10, 12, 28)
        self.assertIn("libx264", args)
        self.assertIn("-ss", args)
        self.assertIn("10", args)

if __name__ == "__main__":
    unittest.main()
