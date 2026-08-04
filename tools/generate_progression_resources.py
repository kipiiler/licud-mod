#!/usr/bin/env python3
"""Generate repetitive item/block resource declarations for Lucid progression content."""

import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1] / "src/main/resources"
ASSETS = ROOT / "assets/lucid"
DATA = ROOT / "data/lucid"

ITEMS = (
    "dormant_pendant", "empty_capsule", "rosary", "dybbuk_necklace", "ribbon",
    "bunny_ears", "arm_extension", "thorn_talisman", "locket", "agate_armor",
    "squirrel_ring", "bug_ring", "serpent_ring", "purity_ring", "love_ring",
    "string_bracelet", "duck_bracelet", "bead_bracelet", "hair_clip",
    "flower_earring", "duck_earring", "berry_earring", "golden_boots",
    "heavy_boots", "sponge_shoes", "ice_shoes", "vocal_string", "omni_hat",
    "choker", "hallel_torus", "hate_wand",
)

BLOCKS = (
    "rejuvenation_anchor", "revelation_block", "lavender_block", "janqualia_block",
    "osmium_block", "essence_block", "plaster_block", "divine_ground",
)
NO_DROPS = {"revelation_block", "lavender_block", "divine_ground"}


def write_json(path: Path, value: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, separators=(",", ":")) + "\n")


for name in ITEMS:
    write_json(ASSETS / f"models/item/{name}.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"lucid:item/{name}"},
    })
    write_json(ASSETS / f"items/{name}.json", {
        "model": {"type": "minecraft:model", "model": f"lucid:item/{name}"},
    })

for name in BLOCKS:
    write_json(ASSETS / f"models/block/{name}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"lucid:block/{name}"},
    })
    write_json(ASSETS / f"models/item/{name}.json", {"parent": f"lucid:block/{name}"})
    write_json(ASSETS / f"items/{name}.json", {
        "model": {"type": "minecraft:model", "model": f"lucid:block/{name}"},
    })
    write_json(ASSETS / f"blockstates/{name}.json", {
        "variants": {"": {"model": f"lucid:block/{name}"}},
    })
    loot_path = DATA / f"loot_table/blocks/{name}.json"
    if name in NO_DROPS:
        loot_path.unlink(missing_ok=True)
    else:
        write_json(loot_path, {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1,
                "entries": [{"type": "minecraft:item", "name": f"lucid:{name}"}],
            }],
            "random_sequence": f"lucid:blocks/{name}",
        })
