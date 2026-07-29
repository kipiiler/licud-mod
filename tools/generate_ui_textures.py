#!/usr/bin/env python3
"""Generate Lucid's pixel UI textures without external image dependencies."""

from __future__ import annotations

import struct
import zlib
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
RGBA = tuple[int, int, int, int]


class Canvas:
    def __init__(self, width: int, height: int) -> None:
        self.width = width
        self.height = height
        self.pixels = bytearray(width * height * 4)

    def set(self, x: int, y: int, color: RGBA) -> None:
        if not 0 <= x < self.width or not 0 <= y < self.height:
            return
        offset = (y * self.width + x) * 4
        self.pixels[offset : offset + 4] = bytes(color)

    def octagon(self, x: int, y: int, width: int, height: int, cut: int, color: RGBA) -> None:
        for local_y in range(height):
            edge = min(local_y, height - 1 - local_y)
            inset = max(0, cut - edge)
            for local_x in range(inset, width - inset):
                self.set(x + local_x, y + local_y, color)

    def rectangle(self, x: int, y: int, width: int, height: int, color: RGBA) -> None:
        for local_y in range(height):
            for local_x in range(width):
                self.set(x + local_x, y + local_y, color)

    def write(self, path: Path) -> None:
        path.parent.mkdir(parents=True, exist_ok=True)
        raw = b"".join(
            b"\x00" + bytes(self.pixels[y * self.width * 4 : (y + 1) * self.width * 4])
            for y in range(self.height)
        )
        signature = b"\x89PNG\r\n\x1a\n"
        header = struct.pack(">IIBBBBB", self.width, self.height, 8, 6, 0, 0, 0)
        path.write_bytes(signature + _chunk(b"IHDR", header) + _chunk(b"IDAT", zlib.compress(raw, 9)) + _chunk(b"IEND", b""))


def _chunk(kind: bytes, data: bytes) -> bytes:
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)


def draw_slot(canvas: Canvas, x: int, y: int) -> None:
    canvas.octagon(x, y, 18, 18, 4, (56, 58, 62, 245))
    canvas.octagon(x + 1, y + 1, 16, 16, 3, (27, 29, 34, 238))
    canvas.rectangle(x + 5, y + 2, 8, 1, (80, 82, 84, 120))


def inventory() -> None:
    canvas = Canvas(256, 256)
    canvas.octagon(0, 0, 176, 166, 6, (223, 222, 214, 245))
    canvas.octagon(1, 1, 174, 164, 5, (100, 110, 116, 242))
    canvas.octagon(4, 4, 168, 158, 4, (119, 128, 131, 232))

    canvas.octagon(25, 7, 53, 72, 5, (52, 55, 59, 245))
    canvas.octagon(27, 9, 49, 68, 4, (38, 46, 51, 220))
    canvas.rectangle(30, 12, 43, 1, (121, 137, 143, 150))

    for row in range(4):
        draw_slot(canvas, 7, 7 + row * 18)
    draw_slot(canvas, 77, 61)

    for row in range(2):
        for column in range(2):
            draw_slot(canvas, 97 + column * 18, 18 + row * 18)
    draw_slot(canvas, 151, 27)

    arrow = (224, 222, 214, 235)
    canvas.rectangle(134, 33, 11, 3, arrow)
    canvas.rectangle(141, 30, 3, 9, arrow)
    canvas.rectangle(144, 32, 2, 5, arrow)

    for row in range(3):
        for column in range(9):
            draw_slot(canvas, 7 + column * 18, 83 + row * 18)
    for column in range(9):
        draw_slot(canvas, 7 + column * 18, 141)

    canvas.write(ROOT / "src/main/resources/assets/minecraft/textures/gui/container/inventory.png")


def hotbar() -> None:
    canvas = Canvas(182, 22)
    for slot in range(9):
        x = 1 + slot * 20
        canvas.octagon(x, 1, 20, 20, 6, (51, 52, 55, 245))
        canvas.octagon(x + 1, 2, 18, 18, 5, (27, 29, 34, 238))
        canvas.rectangle(x + 6, 3, 8, 1, (75, 76, 78, 115))
    canvas.write(ROOT / "src/main/resources/assets/minecraft/textures/gui/sprites/hud/hotbar.png")

    selection = Canvas(24, 23)
    selection.octagon(0, 0, 24, 23, 7, (250, 250, 244, 255))
    selection.octagon(2, 2, 20, 19, 6, (50, 51, 55, 255))
    selection.octagon(3, 3, 18, 17, 5, (0, 0, 0, 0))
    selection.rectangle(5, 20, 14, 2, (244, 191, 179, 255))
    selection.rectangle(7, 19, 10, 1, (255, 223, 211, 255))
    selection.write(ROOT / "src/main/resources/assets/minecraft/textures/gui/sprites/hud/hotbar_selection.png")


def health_badge() -> None:
    canvas = Canvas(24, 24)
    outer_rows = (
        (3, 4, 9), (3, 14, 19),
        (2, 2, 21), (4, 1, 22), (6, 1, 22), (8, 2, 21),
        (10, 3, 20), (12, 5, 18), (14, 7, 16), (16, 9, 14),
        (18, 11, 12),
    )
    for y, left, right in outer_rows:
        canvas.rectangle(left, y, right - left + 1, 2, (88, 32, 51, 255))

    inner_rows = (
        (4, 4, 9), (4, 14, 19),
        (6, 3, 20), (8, 4, 19), (10, 5, 18),
        (12, 7, 16), (14, 9, 14), (16, 11, 12),
    )
    for y, left, right in inner_rows:
        canvas.rectangle(left, y, right - left + 1, 2, (218, 48, 104, 255))

    canvas.rectangle(6, 4, 4, 2, (255, 133, 172, 255))
    canvas.rectangle(5, 6, 3, 2, (245, 89, 139, 255))
    canvas.rectangle(17, 6, 2, 4, (247, 112, 149, 220))
    canvas.write(ROOT / "src/main/resources/assets/lucid/textures/gui/health_badge.png")


def windigo_spawn_egg() -> None:
    canvas = Canvas(16, 16)
    outline = (12, 14, 23, 255)
    shadow = (29, 31, 48, 255)
    body = (50, 49, 70, 255)
    highlight = (76, 67, 88, 255)
    bone_shadow = (132, 119, 91, 255)
    bone = (208, 192, 145, 255)
    bone_light = (237, 222, 172, 255)
    eye = (178, 39, 61, 255)

    rows = (
        (1, 7, 8),
        (2, 5, 10),
        (3, 4, 11),
        (4, 3, 12),
        (5, 2, 13),
        (6, 2, 13),
        (7, 1, 14),
        (8, 1, 14),
        (9, 2, 13),
        (10, 2, 13),
        (11, 3, 12),
        (12, 4, 11),
        (13, 5, 10),
        (14, 7, 8),
    )
    for y, left, right in rows:
        canvas.rectangle(left, y, right - left + 1, 1, outline)
        if right - left > 1:
            canvas.rectangle(left + 1, y, right - left - 1, 1, body)

    canvas.rectangle(3, 5, 2, 5, highlight)
    canvas.rectangle(5, 3, 2, 2, highlight)
    canvas.rectangle(11, 7, 2, 4, shadow)
    canvas.rectangle(8, 11, 3, 2, shadow)

    # Antlers frame a compact skull face in the middle of the egg.
    for x, y in ((4, 4), (3, 3), (3, 5), (11, 4), (12, 3), (12, 5)):
        canvas.set(x, y, bone_shadow)
    canvas.rectangle(5, 5, 6, 1, bone_shadow)
    canvas.rectangle(5, 6, 6, 4, bone)
    canvas.rectangle(6, 5, 4, 1, bone)
    canvas.rectangle(7, 10, 2, 2, bone_shadow)
    canvas.rectangle(6, 6, 3, 1, bone_light)
    canvas.set(6, 8, eye)
    canvas.set(9, 8, eye)
    canvas.set(7, 9, shadow)
    canvas.set(8, 9, shadow)

    canvas.write(ROOT / "src/main/resources/assets/lucid/textures/item/windigo_spawn_egg.png")


if __name__ == "__main__":
    inventory()
    hotbar()
    health_badge()
    windigo_spawn_egg()
