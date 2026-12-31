"""Whether two PNG files hold the same picture. zlib builds differ between machines, so the same generator can write
different bytes for identical pixels; check_generated.py and sitecustomize.py must not report that as a change."""

import io


def same_picture(a, b):
    """True when the PNG bytes `a` and `b` decode to the same size, mode and pixels."""
    try:
        from PIL import Image
        with Image.open(io.BytesIO(a)) as x, Image.open(io.BytesIO(b)) as y:
            return (x.format == y.format == "PNG" and x.size == y.size and x.mode == y.mode
                    and x.convert("RGBA").tobytes() == y.convert("RGBA").tobytes())
    except Exception:  # not readable as a picture: the bytes decide
        return False
