import subprocess
from pathlib import Path

def ffmpeg_args(src, dst, start, seconds=12, crf=28):
    return [
        "ffmpeg", "-y",
        "-ss", str(start),
        "-i", str(src),
        "-t", str(seconds),
        "-c:v", "libx264",
        "-crf", str(crf),
        "-preset", "medium",
        "-an",
        str(dst)
    ]

def make_clip(src, dst, start=0, seconds=12, max_bytes=4*1024*1024):
    dst_path = Path(dst)
    dst_path.parent.mkdir(parents=True, exist_ok=True)
    crf = 28
    while crf <= 40:
        cmd = ffmpeg_args(src, dst_path, start, seconds, crf)
        try:
            subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=True)
        except (subprocess.SubprocessError, FileNotFoundError) as e:
            raise RuntimeError(f"FFmpeg execution failed: {e}")
        if dst_path.is_file() and dst_path.stat().st_size <= max_bytes:
            return dst_path.stat().st_size
        crf += 2
    if dst_path.is_file() and dst_path.stat().st_size <= max_bytes:
        return dst_path.stat().st_size
    raise RuntimeError(f"Could not reduce clip size under {max_bytes} bytes even with crf=40")
