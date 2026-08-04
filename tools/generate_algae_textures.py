#!/usr/bin/env python3
"""Generate deterministic pixel textures sampled from the Lucid wiki Algae references."""

from pathlib import Path
from random import Random

from PIL import Image, ImageColor, ImageDraw


ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/lucid/textures"
BLOCKS = ROOT / "block"
ITEMS = ROOT / "item"
BLOCKS.mkdir(parents=True, exist_ok=True)
ITEMS.mkdir(parents=True, exist_ok=True)


def noisy_texture(path: Path, palette: list[str], seed: int) -> None:
    random = Random(seed)
    image = Image.new("RGB", (16, 16), palette[0])
    pixels = image.load()
    for y in range(16):
        for x in range(16):
            roll = random.random()
            color = palette[0]
            if roll < 0.12:
                color = palette[1]
            elif roll < 0.22:
                color = palette[2]
            elif roll < 0.27:
                color = palette[3]
            pixels[x, y] = ImageColor.getrgb(color)
    image.save(path)


def limestone_tiles() -> None:
    image = Image.new("RGB", (16, 16), "#9493a2")
    draw = ImageDraw.Draw(image)
    for y in range(0, 16, 4):
        draw.line((0, y, 15, y), fill="#666878")
        offset = 4 if (y // 4) % 2 else 0
        for x in range(offset, 16, 8):
            draw.line((x, y, x, min(15, y + 3)), fill="#737484")
    random = Random(43069)
    for _ in range(34):
        x, y = random.randrange(16), random.randrange(16)
        image.putpixel((x, y), ImageColor.getrgb(random.choice(["#aaa8b3", "#858694", "#c0bbc3"])))
    image.save(BLOCKS / "limestone_tile_block.png")


def plant_texture(path: Path, age: int) -> None:
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    height = 4 + age * 3
    base = 15
    draw.line((8, base, 8, base - height), fill="#536d3b", width=2)
    for step in range(age + 1):
        y = base - 2 - step * 3
        draw.rectangle((4, y - 1, 7, y), fill="#829b56")
        draw.rectangle((9, y - 2, 12, y - 1), fill="#a4b96c")
    if age == 3:
        draw.rectangle((6, 2, 9, 5), fill="#eee8cf")
        draw.point((7, 3), fill="#ffffff")
    image.save(path)


def item_icon(path: Path, kind: str) -> None:
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    if kind == "nut":
        draw.rectangle((5, 5, 11, 12), fill="#7b5131")
        draw.rectangle((6, 4, 10, 5), fill="#a17647")
        draw.rectangle((4, 7, 12, 10), fill="#91603a")
        draw.rectangle((7, 5, 8, 9), fill="#c49a62")
    elif kind == "style_seed":
        draw.rectangle((6, 5, 10, 11), fill="#b24b9b")
        draw.rectangle((7, 4, 9, 12), fill="#e783ca")
        draw.point((8, 6), fill="#f4c8ea")
        draw.line((8, 12, 6, 14), fill="#6f843c")
    elif kind == "spawn_egg":
        draw.ellipse((3, 1, 12, 14), fill="#6d86ad")
        for x, y in ((6, 4), (10, 6), (5, 9), (9, 12)):
            draw.rectangle((x, y, x + 1, y + 1), fill="#b8c47d")
    image.save(path)


noisy_texture(
    BLOCKS / "limestone_block.png",
    ["#aaa89a", "#c5c2ad", "#8d8f82", "#a9b27b"],
    172784065,
)
noisy_texture(
    BLOCKS / "grass_grass_block.png",
    ["#72856c", "#91a183", "#536f61", "#b5ad91"],
    128455900,
)
limestone_tiles()
for plant_age in range(4):
    plant_texture(BLOCKS / f"fruit_plant_{plant_age}.png", plant_age)
item_icon(ITEMS / "nut.png", "nut")
item_icon(ITEMS / "style_seed.png", "style_seed")
item_icon(ITEMS / "fruit_femme_spawn_egg.png", "spawn_egg")
