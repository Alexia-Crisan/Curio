"""Optional image shrinking for the app (max 1080 px wide, JPEG, at most 300 KB).

Needs Pillow (py -m pip install pillow). The rest of the tool stays standard-library only.
"""
from pathlib import Path

from .promote import MAX_IMAGE_BYTES

MAX_WIDTH = 1080
QUALITIES = (85, 80, 75, 70, 65, 60, 55, 50)


class ShrinkError(Exception):
    pass


def shrink_image(source, destination, max_bytes=MAX_IMAGE_BYTES, max_width=MAX_WIDTH):
    try:
        from PIL import Image
    except ImportError as error:
        raise ShrinkError("Pillow is not installed: run py -m pip install pillow") from error
    destination = Path(destination)
    destination.parent.mkdir(parents=True, exist_ok=True)
    with Image.open(source) as image:
        image = image.convert("RGB")
        width = max_width
        while width >= 320:
            copy = image
            if copy.width > width:
                copy = image.resize((width, round(image.height * width / image.width)), Image.LANCZOS)
            for quality in QUALITIES:
                temp = destination.with_name(destination.name + ".tmp")
                copy.save(temp, "JPEG", quality=quality, optimize=True, progressive=True)
                size = temp.stat().st_size
                if size <= max_bytes:
                    temp.replace(destination)
                    return size
            width = int(width * 0.8)
        temp.unlink(missing_ok=True)
    raise ShrinkError("could not get " + str(source) + " under " + str(max_bytes // 1024) + " KB")
