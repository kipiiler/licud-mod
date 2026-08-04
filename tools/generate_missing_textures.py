#!/usr/bin/env python3
"""Generate original Lucid textures without external image dependencies."""

import struct
import zlib
from pathlib import Path
from random import Random


ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/lucid/textures"
BLOCKS = ROOT / "block"
ITEMS = ROOT / "item"
ENTITIES = ROOT / "entity"
RGBA = tuple[int, int, int, int]


class Canvas:
    def __init__(self, color: RGBA = (0, 0, 0, 0), width: int = 16, height: int = 16) -> None:
        self.width = width
        self.height = height
        self.pixels = bytearray(color * (width * height))

    def set(self, x: int, y: int, color: RGBA) -> None:
        if not 0 <= x < self.width or not 0 <= y < self.height:
            return
        offset = (y * self.width + x) * 4
        self.pixels[offset : offset + 4] = bytes(color)

    def rectangle(self, left: int, top: int, right: int, bottom: int, color: RGBA) -> None:
        for y in range(top, bottom + 1):
            for x in range(left, right + 1):
                self.set(x, y, color)

    def write(self, path: Path) -> None:
        path.parent.mkdir(parents=True, exist_ok=True)
        raw = b"".join(
            b"\x00" + bytes(self.pixels[y * self.width * 4 : (y + 1) * self.width * 4])
            for y in range(self.height)
        )
        signature = b"\x89PNG\r\n\x1a\n"
        header = struct.pack(">IIBBBBB", self.width, self.height, 8, 6, 0, 0, 0)
        path.write_bytes(
            signature
            + png_chunk(b"IHDR", header)
            + png_chunk(b"IDAT", zlib.compress(raw, 9))
            + png_chunk(b"IEND", b"")
        )


def png_chunk(kind: bytes, data: bytes) -> bytes:
    checksum = zlib.crc32(kind + data) & 0xFFFFFFFF
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", checksum)


def pulp_block() -> None:
    """Pink pulp with pale patches, following the LucidWiki block screenshot."""
    canvas = Canvas((201, 137, 172, 255))
    random = Random(0x50554C50)
    flecks = ((189, 121, 160, 255), (214, 154, 187, 255), (173, 112, 152, 255))
    for _ in range(38):
        canvas.set(random.randrange(16), random.randrange(16), random.choice(flecks))

    patches = (
        (1, 1, 3, 3), (6, 0, 8, 2), (12, 2, 14, 4),
        (4, 6, 7, 8), (10, 7, 12, 10), (0, 11, 2, 13),
        (6, 12, 9, 15), (13, 12, 15, 14),
    )
    for left, top, right, bottom in patches:
        canvas.rectangle(left, top, right, bottom, (230, 190, 210, 255))
        canvas.set(left, bottom, (217, 169, 195, 255))
        canvas.set(right, top, (240, 209, 223, 255))
    canvas.write(BLOCKS / "pulp_block.png")


def comb_block() -> None:
    """Mauve cellular comb, following the LucidWiki block screenshot."""
    canvas = Canvas((147, 103, 132, 255))
    for row, y in enumerate(range(-1, 17, 4)):
        offset = 0 if row % 2 == 0 else 2
        for x in range(-2 + offset, 18, 4):
            canvas.rectangle(x, y + 1, x + 2, y + 2, (52, 33, 63, 255))
            canvas.set(x - 1, y + 1, (111, 70, 109, 255))
            canvas.set(x + 3, y + 2, (179, 135, 161, 255))
            canvas.set(x, y, (193, 154, 176, 255))
    canvas.write(BLOCKS / "comb_block.png")


def accelo_glass() -> None:
    """Transparent indigo glass based on the LucidWiki Accelo Block screenshot."""
    canvas = Canvas((29, 34, 66, 78))
    edge = (94, 75, 137, 190)
    shine = (132, 119, 177, 145)
    canvas.rectangle(0, 0, 15, 0, edge)
    canvas.rectangle(0, 15, 15, 15, edge)
    canvas.rectangle(0, 0, 0, 15, edge)
    canvas.rectangle(15, 0, 15, 15, edge)
    canvas.rectangle(1, 1, 1, 6, shine)
    canvas.rectangle(2, 1, 7, 1, shine)
    canvas.set(13, 13, (68, 56, 116, 150))
    canvas.set(4, 10, (55, 63, 105, 105))
    canvas.set(11, 5, (65, 73, 119, 110))
    canvas.write(BLOCKS / "accelo_glass.png")


def moss_block() -> None:
    """Layered olive moss based on the LucidWiki block screenshot."""
    canvas = Canvas((112, 113, 75, 255))
    random = Random(0x4D4F5353)
    palette = (
        (72, 76, 55, 255),
        (91, 94, 62, 255),
        (137, 137, 88, 255),
        (158, 156, 101, 255),
    )
    for y in range(16):
        for x in range(16):
            if random.random() < 0.48:
                canvas.set(x, y, random.choice(palette))
    for y in (4, 9, 13):
        canvas.rectangle(0, y, 15, y, (84, 87, 59, 255))
        for x in range((y * 3) % 5, 16, 6):
            canvas.rectangle(x, y - 1, min(15, x + 2), y - 1, (145, 143, 92, 255))
    canvas.write(BLOCKS / "moss_block.png")


def revelation_nut() -> None:
    """Bright green upgraded nut based on the LucidWiki inventory screenshot."""
    canvas = Canvas()
    outline = (35, 47, 20, 255)
    shadow = (69, 104, 25, 255)
    green = (119, 166, 35, 255)
    light = (180, 205, 58, 255)
    rows = ((3, 6, 9), (4, 4, 11), (5, 3, 12), (6, 2, 13), (7, 2, 13),
            (8, 2, 13), (9, 3, 12), (10, 3, 12), (11, 4, 11), (12, 6, 9))
    for y, left, right in rows:
        canvas.rectangle(left, y, right, y, outline)
        if right - left > 2:
            canvas.rectangle(left + 1, y, right - 1, y, green)
    canvas.rectangle(3, 7, 5, 10, shadow)
    canvas.rectangle(5, 4, 8, 5, light)
    canvas.rectangle(7, 1, 8, 3, (111, 82, 35, 255))
    canvas.set(9, 6, light)
    canvas.write(ITEMS / "revelation_nut.png")


def popsicle() -> None:
    canvas = Canvas()
    outline = (42, 62, 91, 255)
    ice = (102, 193, 218, 255)
    light = (184, 238, 239, 255)
    canvas.rectangle(5, 1, 10, 10, outline)
    canvas.rectangle(4, 3, 11, 8, outline)
    canvas.rectangle(5, 2, 10, 9, ice)
    canvas.rectangle(5, 4, 10, 8, ice)
    canvas.rectangle(6, 2, 7, 7, light)
    canvas.rectangle(7, 10, 8, 14, (151, 102, 58, 255))
    canvas.set(9, 3, (231, 249, 246, 255))
    canvas.write(ITEMS / "popsicle.png")


def snorkel() -> None:
    canvas = Canvas()
    dark = (31, 52, 75, 255)
    glass = (104, 209, 216, 210)
    yellow = (238, 196, 58, 255)
    canvas.rectangle(2, 4, 11, 5, dark)
    canvas.rectangle(2, 6, 4, 9, dark)
    canvas.rectangle(9, 6, 11, 9, dark)
    canvas.rectangle(5, 6, 8, 8, glass)
    canvas.rectangle(12, 2, 13, 11, yellow)
    canvas.rectangle(13, 1, 15, 2, yellow)
    canvas.rectangle(10, 10, 13, 11, yellow)
    canvas.set(6, 6, (201, 245, 242, 230))
    canvas.write(ITEMS / "snorkel.png")


def flippers() -> None:
    canvas = Canvas()
    outline = (22, 57, 65, 255)
    aqua = (54, 164, 159, 255)
    light = (105, 211, 194, 255)
    for offset in (0, 7):
        canvas.rectangle(2 + offset, 2, 6 + offset, 4, outline)
        canvas.rectangle(3 + offset, 3, 5 + offset, 9, aqua)
        canvas.rectangle(1 + offset, 9, 6 + offset, 12, outline)
        canvas.rectangle(2 + offset, 9, 5 + offset, 11, aqua)
        canvas.set(4 + offset, 4, light)
    canvas.write(ITEMS / "flippers.png")


def progression_blocks() -> None:
    definitions = {
        "rejuvenation_anchor": ((54, 120, 135, 255), (126, 230, 213, 255), 0xA11CE),
        "revelation_block": ((222, 229, 227, 255), (255, 255, 239, 255), 0xBEAD),
        "lavender_block": ((112, 78, 139, 255), (185, 143, 201, 255), 0x1A6E),
        "janqualia_block": ((42, 126, 153, 255), (150, 246, 238, 255), 0x1A9),
        "osmium_block": ((94, 109, 123, 255), (188, 208, 211, 255), 0x05),
        "essence_block": ((206, 198, 226, 255), (255, 240, 205, 255), 0xE55),
        "plaster_block": ((205, 201, 194, 255), (238, 235, 225, 255), 0xA1A),
        "divine_ground": ((238, 239, 235, 255), (255, 255, 255, 255), 0xD171),
    }
    for name, (base, light, seed) in definitions.items():
        canvas = Canvas(base)
        random = Random(seed)
        for _ in range(64):
            x, y = random.randrange(16), random.randrange(16)
            canvas.set(x, y, light if random.random() < 0.35 else tuple(max(0, c - 24) for c in base[:3]) + (255,))
        if name in {"revelation_block", "janqualia_block", "rejuvenation_anchor"}:
            canvas.rectangle(3, 3, 12, 12, tuple(max(0, c - 35) for c in base[:3]) + (255,))
            canvas.rectangle(5, 5, 10, 10, light)
            canvas.rectangle(7, 2, 8, 13, light)
            canvas.rectangle(2, 7, 13, 8, light)
        canvas.write(BLOCKS / f"{name}.png")


def progression_items() -> None:
    # These lack downloadable inventory icons on the wiki and use original Lucid-styled pixel art.
    capsule = Canvas()
    capsule.rectangle(5, 2, 10, 13, (35, 61, 83, 255))
    capsule.rectangle(4, 5, 11, 10, (35, 61, 83, 255))
    capsule.rectangle(5, 6, 10, 9, (94, 197, 207, 210))
    capsule.rectangle(6, 3, 9, 4, (221, 225, 211, 255))
    capsule.rectangle(6, 11, 9, 12, (221, 225, 211, 255))
    capsule.write(ITEMS / "empty_capsule.png")

    pendant = Canvas()
    pendant.rectangle(7, 1, 8, 5, (104, 78, 50, 255))
    pendant.rectangle(5, 5, 10, 11, (52, 57, 67, 255))
    pendant.rectangle(6, 6, 9, 10, (171, 164, 137, 255))
    pendant.set(8, 8, (235, 239, 219, 255))
    pendant.write(ITEMS / "dormant_pendant.png")

    rosary = Canvas()
    beads = ((4, 2), (7, 1), (10, 2), (12, 5), (11, 8), (8, 10), (5, 9), (3, 6))
    for x, y in beads:
        rosary.rectangle(x, y, x + 1, y + 1, (197, 70, 91, 255))
    rosary.rectangle(7, 11, 8, 15, (224, 211, 174, 255))
    rosary.rectangle(5, 13, 10, 14, (224, 211, 174, 255))
    rosary.write(ITEMS / "rosary.png")

    agate = Canvas()
    agate.rectangle(5, 2, 10, 12, (45, 54, 69, 255))
    agate.rectangle(3, 4, 12, 8, (45, 54, 69, 255))
    agate.rectangle(6, 3, 9, 10, (97, 172, 181, 255))
    agate.rectangle(7, 4, 8, 7, (190, 235, 222, 255))
    agate.write(ITEMS / "agate_armor.png")


def yhvh_texture() -> None:
    canvas = Canvas((235, 232, 220, 255), 128, 128)
    random = Random(0x59485648)
    palette = ((255, 255, 248, 255), (209, 200, 221, 255), (162, 151, 184, 255), (244, 214, 179, 255))
    for _ in range(2400):
        canvas.set(random.randrange(128), random.randrange(128), random.choice(palette))
    for start in range(0, 128, 16):
        canvas.rectangle(start, 0, start, 127, (123, 105, 154, 150))
        canvas.rectangle(0, start, 127, start, (123, 105, 154, 150))
    canvas.write(ENTITIES / "yhvh.png")


def bubble_flesh(path: Path, cooked: bool) -> None:
    canvas = Canvas()
    outline = (87, 57, 71, 255) if not cooked else (73, 52, 46, 255)
    shadow = (169, 88, 112, 255) if not cooked else (135, 80, 68, 255)
    body = (216, 129, 151, 255) if not cooked else (182, 109, 85, 255)
    light = (237, 167, 181, 255) if not cooked else (217, 152, 115, 255)
    fat = (245, 206, 208, 255) if not cooked else (231, 188, 142, 255)

    outline_rows = (
        (2, 5, 10), (3, 3, 12), (4, 3, 12), (5, 2, 13),
        (6, 2, 13), (7, 2, 13), (8, 2, 12), (9, 2, 12),
        (10, 3, 12), (11, 3, 11), (12, 4, 10), (13, 5, 9),
    )
    body_rows = (
        (3, 5, 10), (4, 4, 11), (5, 3, 12), (6, 3, 12),
        (7, 3, 12), (8, 3, 11), (9, 3, 11), (10, 4, 11),
        (11, 4, 10), (12, 5, 9),
    )
    for y, left, right in outline_rows:
        canvas.rectangle(left, y, right, y, outline)
    for y, left, right in body_rows:
        canvas.rectangle(left, y, right, y, body)
    canvas.rectangle(4, 8, 6, 11, shadow)
    canvas.rectangle(6, 4, 10, 5, light)
    canvas.rectangle(9, 6, 11, 8, fat)
    canvas.set(8, 6, light)
    canvas.set(5, 7, (239, 156, 175, 255) if not cooked else (202, 130, 97, 255))
    canvas.write(path)


if __name__ == "__main__":
    pulp_block()
    comb_block()
    accelo_glass()
    moss_block()
    revelation_nut()
    popsicle()
    snorkel()
    flippers()
    progression_blocks()
    progression_items()
    yhvh_texture()
    bubble_flesh(ITEMS / "bubblebear_flesh.png", cooked=False)
    bubble_flesh(ITEMS / "cooked_bubble_flesh.png", cooked=True)
