#!/usr/bin/env python3
"""Builds skyblock_icons.json from Hypixel's official item list.

Usage: python3 tools/gen_icons.py [OUTPUT.json [ITEMS.json]]
Without arguments it updates the mod's own icon file. The list is downloaded
when ITEMS.json is not given; no API key is needed.
"""
import base64
import json
import pathlib
import sys
import urllib.request

RESOURCE = pathlib.Path(__file__).resolve().parents[1] / "src/main/resources/assets/litesky/skyblock_icons.json"

COLORS = ("white orange magenta light_blue yellow lime pink gray light_gray "
          "cyan purple blue brown green red black").split()
WOODS = "oak spruce birch jungle acacia dark_oak".split()


def numbered(names):
    return dict(enumerate(names.split()))


# Legacy (1.8) material -> modern item id, where lower-casing the name is not enough
RENAMED = {
    "BANNER": "white_banner", "BED": "red_bed", "BOAT": "oak_boat", "BOOK_AND_QUILL": "writable_book",
    "BREWING_STAND_ITEM": "brewing_stand", "BRICK": "bricks", "BIRCH_WOOD_STAIRS": "birch_stairs",
    "CARROT_ITEM": "carrot", "CARROT_STICK": "carrot_on_a_stick", "CAULDRON_ITEM": "cauldron",
    "CLAY_BRICK": "brick", "COBBLE_WALL": "cobblestone_wall", "COMMAND": "command_block",
    "DIODE": "repeater", "EMPTY_MAP": "map", "ENCHANTMENT_TABLE": "enchanting_table",
    "ENDER_PORTAL_FRAME": "end_portal_frame", "ENDER_STONE": "end_stone",
    "EXPLOSIVE_MINECART": "tnt_minecart", "EXP_BOTTLE": "experience_bottle", "EYE_OF_ENDER": "ender_eye",
    "FENCE": "oak_fence", "FENCE_GATE": "oak_fence_gate", "FIREWORK": "firework_rocket",
    "FIREWORK_CHARGE": "firework_star", "FLOWER_POT_ITEM": "flower_pot", "GOLD_PLATE": "light_weighted_pressure_plate",
    "GOLD_RECORD": "music_disc_13", "GREEN_RECORD": "music_disc_cat", "GRASS": "grass_block",
    "GRILLED_PORK": "cooked_porkchop", "HARD_CLAY": "terracotta", "HUGE_MUSHROOM_1": "brown_mushroom_block",
    "HUGE_MUSHROOM_2": "red_mushroom_block", "IRON_FENCE": "iron_bars", "IRON_PLATE": "heavy_weighted_pressure_plate",
    "JUNGLE_WOOD_STAIRS": "jungle_stairs", "LEASH": "lead", "MAP": "filled_map", "MELON": "melon_slice",
    "MELON_BLOCK": "melon", "MOB_SPAWNER": "spawner", "MONSTER_EGG": "pig_spawn_egg",
    "MUSHROOM_SOUP": "mushroom_stew", "MYCEL": "mycelium", "NETHER_BRICK": "nether_bricks",
    "NETHER_BRICK_ITEM": "nether_brick", "NETHER_FENCE": "nether_brick_fence", "NETHER_STALK": "nether_wart",
    "PISTON_BASE": "piston", "PISTON_STICKY_BASE": "sticky_piston", "PORK": "porkchop", "POTATO_ITEM": "potato",
    "POWERED_MINECART": "furnace_minecart", "PUMPKIN": "carved_pumpkin", "QUARTZ_ORE": "nether_quartz_ore",
    "RAILS": "rail", "RAW_BEEF": "beef", "RAW_CHICKEN": "chicken", "RECORD_3": "music_disc_blocks",
    "RECORD_4": "music_disc_chirp", "RECORD_5": "music_disc_far", "RECORD_6": "music_disc_mall",
    "RECORD_7": "music_disc_mellohi", "RECORD_8": "music_disc_stal", "RECORD_9": "music_disc_strad",
    "RECORD_10": "music_disc_ward", "RECORD_11": "music_disc_11", "RECORD_12": "music_disc_wait",
    "REDSTONE_COMPARATOR": "comparator", "REDSTONE_LAMP_OFF": "redstone_lamp", "REDSTONE_TORCH_ON": "redstone_torch",
    "SEEDS": "wheat_seeds", "SIGN": "oak_sign", "SMOOTH_STAIRS": "stone_brick_stairs", "SNOW_BALL": "snowball",
    "SPECKLED_MELON": "glistering_melon_slice", "STONE_PLATE": "stone_pressure_plate",
    "STORAGE_MINECART": "chest_minecart", "SULPHUR": "gunpowder", "THIN_GLASS": "glass_pane",
    "TRAP_DOOR": "oak_trapdoor", "WATCH": "clock", "WATER_LILY": "lily_pad", "WEB": "cobweb",
    "WOOD_BUTTON": "oak_button", "WOOD_DOOR": "oak_door", "WOOD_PLATE": "oak_pressure_plate",
    "WOOD_STAIRS": "oak_stairs", "WORKBENCH": "crafting_table", "YELLOW_FLOWER": "dandelion",
}
for wood in WOODS:
    RENAMED[f"{wood.upper()}_DOOR_ITEM"] = f"{wood}_door"
RENAMED["SPRUCE_WOOD_STAIRS"] = "spruce_stairs"

# Materials whose damage value picks a different item
BY_DAMAGE = {
    "CARPET": {i: f"{c}_carpet" for i, c in enumerate(COLORS)},
    "WOOL": {i: f"{c}_wool" for i, c in enumerate(COLORS)},
    "STAINED_CLAY": {i: f"{c}_terracotta" for i, c in enumerate(COLORS)},
    "STAINED_GLASS": {i: f"{c}_stained_glass" for i, c in enumerate(COLORS)},
    "STAINED_GLASS_PANE": {i: f"{c}_stained_glass_pane" for i, c in enumerate(COLORS)},
    "INK_SACK": numbered("ink_sac red_dye green_dye cocoa_beans lapis_lazuli purple_dye cyan_dye light_gray_dye "
                         "gray_dye pink_dye lime_dye yellow_dye light_blue_dye magenta_dye orange_dye bone_meal"),
    "WOOD": {i: f"{w}_planks" for i, w in enumerate(WOODS)},
    "WOOD_STEP": {i: f"{w}_slab" for i, w in enumerate(WOODS)},
    "SAPLING": {i: f"{w}_sapling" for i, w in enumerate(WOODS)},
    "LOG": {i: f"{w}_log" for i, w in enumerate(WOODS[:4])},
    "LOG_2": {0: "acacia_log", 1: "dark_oak_log"},
    "LEAVES": {i: f"{w}_leaves" for i, w in enumerate(WOODS[:4])},
    "LEAVES_2": {0: "acacia_leaves", 1: "dark_oak_leaves"},
    "SKULL_ITEM": numbered("skeleton_skull wither_skeleton_skull zombie_head player_head creeper_head dragon_head"),
    "COAL": numbered("coal charcoal"),
    "DIRT": numbered("dirt coarse_dirt podzol"),
    "SAND": numbered("sand red_sand"),
    "SPONGE": numbered("sponge wet_sponge"),
    "COOKED_FISH": numbered("cooked_cod cooked_salmon"),
    "RAW_FISH": numbered("cod salmon tropical_fish pufferfish"),
    "GOLDEN_APPLE": numbered("golden_apple enchanted_golden_apple"),
    "LONG_GRASS": numbered("dead_bush short_grass fern"),
    "DOUBLE_PLANT": numbered("sunflower lilac tall_grass large_fern rose_bush peony"),
    "RED_ROSE": numbered("poppy blue_orchid allium azure_bluet red_tulip orange_tulip white_tulip pink_tulip oxeye_daisy"),
    "PRISMARINE": numbered("prismarine prismarine_bricks dark_prismarine"),
    "SANDSTONE": numbered("sandstone chiseled_sandstone cut_sandstone"),
    "RED_SANDSTONE": numbered("red_sandstone chiseled_red_sandstone cut_red_sandstone"),
    "SMOOTH_BRICK": numbered("stone_bricks mossy_stone_bricks cracked_stone_bricks chiseled_stone_bricks"),
    "STONE": numbered("stone granite polished_granite diorite polished_diorite andesite polished_andesite"),
    "STEP": {0: "smooth_stone_slab", 1: "sandstone_slab", 3: "cobblestone_slab", 4: "brick_slab",
             5: "stone_brick_slab", 6: "nether_brick_slab", 7: "quartz_slab"},
    "POTION": {0: "potion", 16453: "splash_potion"},
}


def modern(material, damage):
    variants = BY_DAMAGE.get(material)
    if variants:
        return variants.get(damage, variants[min(variants)])
    if material in RENAMED:
        return RENAMED[material]
    name = material.lower()
    if name.startswith("gold_") and name not in ("gold_block", "gold_ingot", "gold_nugget", "gold_ore"):
        name = "golden_" + name[5:]
    if name.startswith("wood_"):
        name = "wooden_" + name[5:]
    return name.replace("_spade", "_shovel").replace("_barding", "_horse_armor")


def texture_hash(skin):
    value = skin["value"]
    profile = json.loads(base64.b64decode(value + "=" * (-len(value) % 4)))
    return profile["textures"]["SKIN"]["url"].rsplit("/", 1)[1]


def entry(item):
    icon = {"i": modern(item["material"], item.get("durability", 0))}
    if "skin" in item:
        icon["h"] = texture_hash(item["skin"])
    if "color" in item:
        red, green, blue = (int(part) for part in item["color"].split(","))
        icon["c"] = (red << 16) | (green << 8) | blue
    if item.get("glowing"):
        icon["g"] = 1
    model = item.get("item_model")
    if model and model != "minecraft:" + icon["i"]:
        icon["m"] = model
    return icon["i"] if len(icon) == 1 else icon


def main():
    if len(sys.argv) > 2:
        with open(sys.argv[2]) as source:
            items = json.load(source)["items"]
    else:
        url = "https://api.hypixel.net/v2/resources/skyblock/items"
        with urllib.request.urlopen(url, timeout=60) as response:
            items = json.load(response)["items"]
    # An entry the mod can guess from the id alone (COBBLESTONE -> cobblestone) is left out
    icons = {item["id"]: entry(item) for item in items}
    icons = {key: value for key, value in sorted(icons.items()) if value != key.lower()}
    path = sys.argv[1] if len(sys.argv) > 1 else RESOURCE
    with open(path, "w") as output:
        json.dump(icons, output, separators=(",", ":"))
    print(f"{len(items)} items, {len(icons)} entries written to {path}")


if __name__ == "__main__":
    main()