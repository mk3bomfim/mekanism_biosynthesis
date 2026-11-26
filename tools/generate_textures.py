#!/usr/bin/env python3
"""
Procedural 16x16 JAPPA / Official Mekanism v10 (1.21.1) Bio-Industrial texture generator
for Mekanism: Bio-Synthesis (modid: mekanism_biosynthesis).

Visual language aligned with official Mekanism 10.7 assets:
- Recessed 1px industrial seam channels, 2x2 brushed-alloy corner bolts, top-left bevel lighting.
- Authentic Mekanism BaseTier palette (Basic #5FFF7F, Advanced #C9071F, Elite #30FFF9, Ultimate #A460FF).
- Official Mekanism diagonal alloy bar silhouette, MekaSuit module cartridge silhouette,
  structural glass clasps, dynamic valve ports, and quantized 5-tone seamless fluid strips.
- Zero random noise on pixel art; deterministic verification suite included.
"""

from __future__ import annotations

import json
import math
import random
from pathlib import Path
from typing import Dict, Iterable, List, Set, Tuple

from PIL import Image, ImageDraw

RGBA = Tuple[int, int, int, int]

ROOT = Path(__file__).resolve().parent.parent
RESOURCES_DIR = ROOT / "src" / "main" / "resources"
TEX_DIR = RESOURCES_DIR / "assets" / "mekanism_biosynthesis" / "textures"
BLOCK_DIR = TEX_DIR / "block"
ITEM_DIR = TEX_DIR / "item"


def hex_rgba(h: str, a: int = 255) -> RGBA:
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


# =============================================================================
# OFFICIAL BIO-INDUSTRIAL + MEKANISM v10 PALETTE (SYSTEM.md)
# =============================================================================
T: RGBA = (0, 0, 0, 0)  # Transparent

# Dark Steel (Mekanism chassis & multiblock frame)
DS_0 = hex_rgba("#141619")  # Deep seam / shadow recess
DS_1 = hex_rgba("#1D1F23")  # Outer border shadow
DS_2 = hex_rgba("#2B2E33")  # Base dark steel
DS_3 = hex_rgba("#34383F")  # Mid steel plate
DS_4 = hex_rgba("#434850")  # Light steel bevel
DS_5 = hex_rgba("#525862")  # Specular bevel edge

# Brushed Alloy Trim (Mekanism steel casing / rivets / ports)
AL_0 = hex_rgba("#374151")  # Deep brushed shadow
AL_1 = hex_rgba("#4B5563")  # Alloy shadow
AL_2 = hex_rgba("#6B7280")  # Alloy base
AL_3 = hex_rgba("#9CA3AF")  # Alloy highlight
AL_4 = hex_rgba("#D1D5DB")  # Bright metallic specular

# Bioluminescent Emerald
EM_0 = hex_rgba("#0B3B1E")  # Deep emerald recess
EM_1 = hex_rgba("#166534")  # Emerald shadow
EM_2 = hex_rgba("#22C55E")  # Mid bioluminescent green
EM_3 = hex_rgba("#4ADE80")  # Bioluminescent emerald
EM_4 = hex_rgba("#86EFAC")  # Highlight emerald glow

# Nutrient Amber
AM_0 = hex_rgba("#451A03")  # Deep umber
AM_1 = hex_rgba("#92400E")  # Amber shadow
AM_2 = hex_rgba("#B45309")  # Mid amber
AM_3 = hex_rgba("#D97706")  # Nutrient amber
AM_4 = hex_rgba("#FBBF24")  # Highlight gold
AM_5 = hex_rgba("#FEF08A")  # Pale warm glow

# Activated Biochar
BC_0 = hex_rgba("#09090B")  # Deep carbon shadow
BC_1 = hex_rgba("#18181B")  # Activated biochar
BC_2 = hex_rgba("#27272A")  # Mid biochar
BC_3 = hex_rgba("#3F3F46")  # Biochar highlight

# Thermal Core Orange
TH_1 = hex_rgba("#9A3412")  # Deep kiln glow
TH_2 = hex_rgba("#EA580C")  # Thermal core orange
TH_3 = hex_rgba("#FB923C")  # Bright thermal orange

# Borosilicate Glass (~35% alpha interior, crisp specular streaks)
GL_BG = hex_rgba("#CFE8F3", 86)
GL_MID = hex_rgba("#CFE8F3", 108)
GL_SP = hex_rgba("#FFFFFF", 162)
GL_SP2 = hex_rgba("#FFFFFF", 110)
GL_ED = hex_rgba("#64748B", 218)
GL_EM = hex_rgba("#4ADE80", 118)

# Official Mekanism BaseTier / EnumColor Palette
TIER_BASIC_RIM = hex_rgba("#16A34A")
TIER_BASIC_MID = hex_rgba("#5FFF7F")     # BRIGHT_GREEN
TIER_BASIC_HI = hex_rgba("#75FF89")

TIER_ADV_RIM = hex_rgba("#7F1D1D")
TIER_ADV_MID = hex_rgba("#C9071F")       # DARK_RED
TIER_ADV_HI = hex_rgba("#F87171")

TIER_ELITE_RIM = hex_rgba("#0891B2")
TIER_ELITE_MID = hex_rgba("#30FFF9")     # AQUA
TIER_ELITE_HI = hex_rgba("#CFFAFE")

TIER_ULT_RIM = hex_rgba("#6B21A8")
TIER_ULT_MID = hex_rgba("#A460FF")       # PURPLE
TIER_ULT_HI = hex_rgba("#E9D5FF")

# Cyan / Ammonia Gauge Accents (aligned with Mekanism Aqua)
CY_1 = hex_rgba("#0E7490")
CY_2 = hex_rgba("#22D3EE")
CY_3 = hex_rgba("#30FFF9")


def render_grid(rows: List[str], palette: Dict[str, RGBA]) -> Image.Image:
    assert len(rows) == 16, f"Expected 16 rows, got {len(rows)}"
    img = Image.new("RGBA", (16, 16), T)
    px = img.load()
    for y, row in enumerate(rows):
        assert len(row) == 16, f"Row {y} length {len(row)} != 16: {row!r}"
        for x, ch in enumerate(row):
            if ch not in palette:
                raise KeyError(f"Unknown palette symbol {ch!r} at ({x}, {y})")
            px[x, y] = palette[ch]
    return img


def save_png(img: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, format="PNG")


def save_mcmeta(path: Path, frametime: int, interpolate: bool = False) -> None:
    anim: Dict[str, object] = {"frametime": frametime}
    if interpolate:
        anim["interpolate"] = True
    path.write_text(json.dumps({"animation": anim}, indent=2) + "\n", encoding="utf-8")


def stack_frames(frames: List[Image.Image]) -> Image.Image:
    strip = Image.new("RGBA", (16, 16 * len(frames)), T)
    for idx, frame in enumerate(frames):
        strip.paste(frame, (0, idx * 16))
    return strip


def make_emissive_mask(frames: List[Image.Image], emissive_colors: Set[RGBA]) -> Image.Image:
    out_frames: List[Image.Image] = []
    for frame in frames:
        mask = Image.new("RGBA", (16, 16), T)
        src_px = frame.load()
        dst_px = mask.load()
        for y in range(16):
            for x in range(16):
                c = src_px[x, y]
                if c in emissive_colors:
                    dst_px[x, y] = c
        out_frames.append(mask)
    return stack_frames(out_frames) if len(out_frames) > 1 else out_frames[0]


# =============================================================================
# SHARED MEKANISM v10 BLOCK PALETTE
# =============================================================================
MACHINE_BASE_PAL: Dict[str, RGBA] = {
    "0": DS_0,
    "1": DS_1,
    "2": DS_2,
    "3": DS_3,
    "4": DS_4,
    "5": DS_5,
    "a": AM_1,
    "A": AM_3,
    "G": AM_4,
    "Y": AM_5,
    "p": AL_0,
    "b": AL_1,
    "B": AL_2,
    "H": AL_3,
    "W": AL_4,
    "k": BC_0,
    "e": EM_1,
    "m": EM_2,
    "E": EM_3,
    "L": EM_4,
    "o": TH_1,
    "O": TH_2,
    "F": TH_3,
    "g": GL_BG,
    "M": GL_MID,
    "s": GL_SP,
    "S": GL_SP2,
    "d": GL_ED,
    "c": CY_1,
    "C": CY_2,
    "I": CY_3,
    "l": hex_rgba("#4ADE80", 92),
    "w": hex_rgba("#86EFAC", 126),
    "K": hex_rgba("#FFFFFF", 235),
}


# =============================================================================
# BLOCK TEXTURES — SOIL & MYCO-BIOREACTOR MULTIBLOCK (MEKANISM v10 STYLE)
# =============================================================================

def make_black_dirt() -> Image.Image:
    """Rich biochar-infused soil matching vanilla JAPPA dirt rhythm with subtle nutrient flecks."""
    pal = {
        "0": BC_0,
        "1": BC_1,
        "2": BC_2,
        "3": BC_3,
        "a": AM_1,
        "A": AM_3,
        "e": EM_1,
        "E": EM_3,
    }
    grid = [
        "3221033210221032",
        "2110122110110121",
        "10a12110321e1210",
        "0322101221012211",
        "1221103211021103",
        "2110121101210E12",
        "1013210a12211021",
        "0122101101101210",
        "3211032210132110",
        "210e1211012210a1",
        "1022101321101221",
        "1221012210102110",
        "211032110A221032",
        "1012210122110121",
        "03211012110e1210",
        "1210122103211011",
    ]
    return render_grid(grid, pal)


def make_black_dirt_top() -> Image.Image:
    """Moist furrowed biochar farmland top with subtle microbial sheen."""
    pal = {
        "0": BC_0,
        "1": BC_1,
        "2": BC_2,
        "3": BC_3,
        "e": EM_1,
        "E": EM_3,
        "a": AM_1,
    }
    grid = [
        "3323321332332132",
        "211211e211211a21",
        "0000100000010000",
        "3233232133233213",
        "1121111e21121121",
        "1a10111210111011",
        "0000001000000010",
        "332133232133E233",
        "211e211211211121",
        "1101110111011a10",
        "0000000010000000",
        "3233231332332133",
        "1e21121121121121",
        "1111011a11101E11",
        "0001000000100000",
        "2133213321332132",
    ]
    return render_grid(grid, pal)


def make_bioreactor_casing() -> Image.Image:
    """
    Mekanism Dynamic Tank / Fission Reactor Casing grammar:
    1px dark chamfered corners, brushed-alloy corner bolts, recessed seam channel,
    machined armor plate, and subtle bioluminescent emerald containment seal.
    """
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "5403343333433021",
        "5403222222223021",
        "5402233223322021",
        "5402231111322021",
        "5402e1EEEE1e2021",
        "5402e1ELLe1e2021",
        "5402211111122021",
        "5402232222322021",
        "5403222222223021",
        "5302232222322011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_bioreactor_glass() -> Image.Image:
    """
    Mekanism Structural Glass + Pressure Chamber viewing window:
    sleek 2px dark-steel frame with alloy corner clasps and crystal-clear borosilicate interior.
    """
    pal = dict(MACHINE_BASE_PAL)
    pal["e"] = GL_ED
    pal["G"] = GL_EM
    grid = [
        "1555555555555541",
        "5HW4433333344BH2",
        "5Beemwseeeeeeeb1",
        "54ewswgggggggge1",
        "54eswggggggggge1",
        "54eggggggggggge1",
        "54egggggggggwge1",
        "54eggggggggwsgM1",
        "54egggwgggwsggM1",
        "54eggwsggggggge1",
        "54egwsgggggggge1",
        "54egggggggggGge1",
        "53eggggggggGGge1",
        "4beeeeeeeeeeeeb1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, pal)


def make_bioreactor_valve_textures() -> Tuple[Image.Image, Image.Image]:
    """
    Mekanism Dynamic Valve / Fission Reactor Port grammar:
    octagonal machined alloy collar, recessed dark bore, emerald & amber I/O indicator LEDs,
    plus a static 16x16 emissive overlay for dark-room glow.
    """
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "54033HHHHHH33021",
        "5403HWBBBBWb3021",
        "540HW0EkkG0Bb021",
        "540HBe0kk0ABb021",
        "540HBEkkkkGBb021",
        "540HBEkkkkGBb021",
        "540HBe0kk0ABb021",
        "540Bbe0kk0AbB021",
        "5403bBBBBBBb3021",
        "53022bbbbbb22011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    base = render_grid(grid, MACHINE_BASE_PAL)
    emissive = make_emissive_mask([base], {EM_3, AM_4})
    return base, emissive


def make_bioreactor_intake_valve_frame(s1: str, s2: str, s3: str, corner_led: str) -> Image.Image:
    """Mekanism Turbine Vent + Emerald Radiation-Scrubbing Intake Valve (Concept Sheet Diagram B)."""
    assert len(s1) == 6 and len(s2) == 6 and len(s3) == 6
    grid = [
        "1555555555555541",
        f"5{corner_led}W4444444444B{corner_led}2",
        "5B100000000001b1",
        "5403HHHHHHHH3021",
        "540H04444440b021",
        f"540H0{s1}0b021",
        "540H04444440b021",
        f"540H0{s2}0b021",
        "540B03333330b021",
        f"540B0{s3}0b021",
        "540b03333330b021",
        "5403bbbbbbbb3021",
        "5302222222222011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_bioreactor_intake_valve_textures() -> Tuple[Image.Image, Image.Image]:
    """Static base intake valve + 4-frame pulsing emerald emissive strip (16x64)."""
    base = make_bioreactor_intake_valve_frame("mEELLm", "EELLLE", "mEELLm", "E")
    emissive_frames = [
        make_bioreactor_intake_valve_frame("mEELLm", "EELLLE", "mEELLm", "E"),
        make_bioreactor_intake_valve_frame("EELLLE", "ELLLLE", "mEEEEm", "L"),
        make_bioreactor_intake_valve_frame("mEEEEm", "mEELLm", "EELLLE", "E"),
        make_bioreactor_intake_valve_frame("mEELLm", "mEEEEm", "ELLLLE", "E"),
    ]
    emissive = make_emissive_mask(emissive_frames, {EM_2, EM_3, EM_4})
    return base, emissive


def make_bioreactor_mycelium() -> Image.Image:
    """Dedicated 16x16 seamless bioluminescent mycelium voxel surface for RenderMycoBioreactor."""
    pal = {
        "0": EM_0,
        "1": EM_1,
        "2": EM_2,
        "3": EM_3,
        "4": EM_4,
    }
    grid = [
        "1232112343211221",
        "2343212232212332",
        "2232101221123432",
        "1121112321012321",
        "1232223432112211",
        "2343212321123221",
        "2232101211234322",
        "1121122101223211",
        "1221234321122112",
        "2332223221232123",
        "3432112112343234",
        "2321012222232123",
        "1211223432121012",
        "1122332321111221",
        "2234321210122332",
        "1223211111233221",
    ]
    return render_grid(grid, pal)


def make_bioreactor_ash_tray() -> Image.Image:
    """Dedicated 16x16 industrial Neutralized Ash recovery tray grate for RenderMycoBioreactor."""
    grid = [
        "1444444444444431",
        "4HB3333333333bB2",
        "4B011111111110b1",
        "4302H202H202H021",
        "4302B202B202B021",
        "4302b202b202b021",
        "4300000000000021",
        "4302H202H202H021",
        "4302B202B202B021",
        "4302b202b202b021",
        "4300000000000021",
        "4302H202H202H021",
        "4302B202B202B021",
        "3B011111111110b1",
        "2bB2222222222b10",
        "1221111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


# =============================================================================
# MEKANISM v10 STANDARD MACHINE CHASSIS & 4 SINGLE-BLOCK / 1x2 MACHINES
# =============================================================================

def make_machine_side() -> Image.Image:
    """Mekanism standard machine side plate with recessed brushed alloy frame & emerald seam."""
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "5403323333233021",
        "5403HBBBBBBb3021",
        "5403B232232b3021",
        "5403B210012b3021",
        "5403eEEEEEEE3021",
        "5403B210012b3021",
        "5403B223322b3021",
        "5403bbbbbbbb3021",
        "5403323333233021",
        "5302322332232011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_machine_top() -> Image.Image:
    """Mekanism machine top cover with bolted service hatch."""
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "5403324444233021",
        "5403HBBBBBBb3021",
        "5403B2k33k2b3021",
        "5403B233322b3021",
        "5403B234432b3021",
        "5403B233332b3021",
        "5403B223322b3021",
        "5403B2k33k2b3021",
        "5403bbbbbbbb3021",
        "5302322332232011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_machine_bottom() -> Image.Image:
    """Mekanism machine bottom chassis with recessed mounting plate."""
    grid = [
        "1444444444444431",
        "4HB2232222322BH2",
        "4b10000000000111",
        "4202322332232021",
        "4202121111112021",
        "4202100000012021",
        "4202102332012021",
        "4202102HB2012021",
        "4202102Bb2012021",
        "4202102122012021",
        "4202100000012021",
        "4202111221212021",
        "3202232222322011",
        "3b10000000000111",
        "2bB1121111211b10",
        "1111111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_machine_back() -> Image.Image:
    """Mekanism machine rear panel with power/pipe coupling bay."""
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "5403323333233021",
        "54033HHHHHH33021",
        "5403H000000b3021",
        "5403H044340b3021",
        "5403H04EA40b3021",
        "5403H04EA40b3021",
        "5403H023220b3021",
        "5403b000000b3021",
        "54033bbbbbb33021",
        "5302322332232011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_pyrolytic_retort_top() -> Image.Image:
    """Pyrolytic Retort top thermal exhaust ring (Mekanism Energized Smelter / Fuelwood Heater vibe)."""
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "54033HHHHHH33021",
        "5403HWBBBBWb3021",
        "540HBooOOooBb021",
        "540HBokkkkoBb021",
        "540HBokkkkoBb021",
        "540HBokkkkoBb021",
        "540HBooAAooBb021",
        "5403bBBBBBBb3021",
        "54033bbbbbb33021",
        "5302222222222011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_pyrolytic_retort_front_frame(led: str, slit_a: str, slit_b: str, slit_c: str) -> Image.Image:
    grid = [
        "1555555555555541",
        f"5{led}W4444444444BH2",
        "5B100000000001b1",
        "5403HHHHHH333021",
        "5403H4444b3H3021",
        "5403H4332b3B3021",
        "5403H43W2b3b3021",
        "5403bbbbbb333021",
        f"5403k{slit_a * 6}k3021",
        "5403333333333021",
        f"5403k{slit_b * 6}k3021",
        "5403333333333021",
        f"5302k{slit_c * 6}k2011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_pyrolytic_retort_textures() -> Tuple[Image.Image, Image.Image, Image.Image]:
    idle = make_pyrolytic_retort_front_frame("e", "0", "0", "0")
    active_frames = [
        make_pyrolytic_retort_front_frame("E", "o", "O", "F"),
        make_pyrolytic_retort_front_frame("L", "O", "F", "O"),
        make_pyrolytic_retort_front_frame("E", "F", "O", "o"),
        make_pyrolytic_retort_front_frame("E", "O", "o", "O"),
    ]
    emissive = make_emissive_mask(active_frames, {EM_3, EM_4, TH_1, TH_2, TH_3})
    return idle, stack_frames(active_frames), emissive


def make_microbial_fermenter_front_frame(led: str, tank_rows: List[str]) -> Image.Image:
    assert len(tank_rows) == 6
    grid = [
        "1555555555555541",
        f"5{led}W4444444444BH2",
        "5B100000000001b1",
        "540HBddddddbb021",
        f"540H{tank_rows[0]}b021",
        f"540H{tank_rows[1]}b021",
        f"540B{tank_rows[2]}b021",
        f"540B{tank_rows[3]}b021",
        f"540b{tank_rows[4]}b021",
        f"540b{tank_rows[5]}b021",
        "540BddddddddB021",
        "5403HBBBBBBb3021",
        "5302222222222011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_microbial_fermenter_textures() -> Tuple[Image.Image, Image.Image, Image.Image]:
    """
    Mekanism Chemical Infuser / PRC glass culture chamber.
    Strictly 29 emissive pixels across all 4 frames (1 LED + 28 rising glowing culture pixels).
    """
    idle = make_microbial_fermenter_front_frame(
        "e",
        [
            "sggggggs",
            "SggggggM",
            "gmmeemmg",
            "emeeeeem",
            "eemmmeee",
            "eeeeeeee",
        ],
    )
    active_frames = [
        make_microbial_fermenter_front_frame(
            "E",
            [
                "sggggggs",
                "SgmLEgmM",
                "gEEmLEEg",
                "gELmmELg",
                "gmEELmEg",
                "gEmEmEmg",
            ],
        ),
        make_microbial_fermenter_front_frame(
            "L",
            [
                "sggggggs",
                "SgELmEgM",
                "gELmEEgg"[:7] + "g",  # replaced cleanly below
                "gEEmLEEg",
                "gELmmELg",
                "gmEELmEg",
            ],
        ),
        make_microbial_fermenter_front_frame(
            "E",
            [
                "sggggggs",
                "SgmEELgM",
                "gEmLEEmg",
                "gEELmmEg",
                "gEmEELmg",
                "gELmEmEg",
            ],
        ),
        make_microbial_fermenter_front_frame(
            "E",
            [
                "sggggggs",
                "SgEmELgM",
                "gELmmELg",
                "gmEELmEg",
                "gEmEmELg",
                "gEEmLEEg",
            ],
        ),
    ]
    # Ensure Frame 1 row 2 also has exactly 6 emissive pixels (cols 1..6)
    active_frames[1] = make_microbial_fermenter_front_frame(
        "L",
        [
            "sggggggs",
            "SgELmEgM",
            "gELmEEmg",
            "gEEmLEEg",
            "gELmmELg",
            "gmEELmEg",
        ],
    )
    emissive = make_emissive_mask(active_frames, {EM_2, EM_3, EM_4})
    return idle, stack_frames(active_frames), emissive


def make_hydroponic_bottom_frame(led: str, tank_rows: List[str]) -> Image.Image:
    assert len(tank_rows) == 6
    grid = [
        "1555555555555541",
        f"5{led}W4444444444BH2",
        "5B100000000001b1",
        "5403dddddddd3021",
        f"5403{tank_rows[0]}3021",
        f"5403{tank_rows[1]}3021",
        f"5403{tank_rows[2]}3021",
        f"5403{tank_rows[3]}3021",
        f"5403{tank_rows[4]}3021",
        f"5403{tank_rows[5]}3021",
        "5403BddddddB3021",
        "5403HBBBBBBb3021",
        "5302222222222011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_hydroponic_bottom_textures() -> Tuple[Image.Image, Image.Image]:
    idle = make_hydroponic_bottom_frame(
        "e",
        [
            "sggggggs",
            "SggggggM",
            "aAAAAAaa",
            "AAaaaaAA",
            "aAaeemaA",
            "aaeemeea",
        ],
    )
    active_frames = [
        make_hydroponic_bottom_frame(
            "E",
            [
                "sggggggs",
                "SgGggggM",
                "AAGAAaAA",
                "AAaGAaAG",
                "aAEmEmaA",
                "eeEmLEee",
            ],
        ),
        make_hydroponic_bottom_frame(
            "L",
            [
                "sggggggs",
                "SggggGgM",
                "AGGGAAAG",
                "AaAAaGAA",
                "aEmEEmAa",
                "emELmEee",
            ],
        ),
        make_hydroponic_bottom_frame(
            "E",
            [
                "sggggggs",
                "SggGgggM",
                "AGAAAGGA",
                "AAaGAAaA",
                "aAEEmEma",
                "eELmmEee",
            ],
        ),
        make_hydroponic_bottom_frame(
            "E",
            [
                "sggggggs",
                "SggggggM",
                "AAAGGGAA",
                "AGAAaAAa",
                "aEmEEmaA",
                "eeEmLEee",
            ],
        ),
    ]
    return idle, stack_frames(active_frames)


def make_hydroponic_top_frame(led: str, lamp: str, beam_a: str, beam_b: str, plant_hi: str) -> Image.Image:
    grid = [
        "1555555555555541",
        f"5{led}W4444444444BH2",
        "5B100000000001b1",
        "5403dddddddd3021",
        f"5403s{lamp * 6}M3021",
        f"5403S{beam_a * 6}g3021",
        f"5403g{beam_b * 6}g3021",
        f"5403g{beam_b}e{plant_hi}g{plant_hi}eg3021",
        f"5403ge{plant_hi}mm{plant_hi}eg3021",
        f"5403gmm{plant_hi}m{plant_hi}mg3021",
        "5403emeemmee3021",
        "5403emememee3021",
        "5302dddddddd2011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_hydroponic_top_textures() -> Tuple[Image.Image, Image.Image, Image.Image]:
    idle = make_hydroponic_top_frame("e", "M", "g", "g", "m")
    active_frames = [
        make_hydroponic_top_frame("E", "L", "w", "l", "E"),
        make_hydroponic_top_frame("L", "K", "w", "w", "L"),
        make_hydroponic_top_frame("E", "L", "l", "w", "L"),
        make_hydroponic_top_frame("E", "E", "l", "l", "E"),
    ]
    emissive = make_emissive_mask(
        active_frames,
        {
            EM_3,
            EM_4,
            MACHINE_BASE_PAL["l"],
            MACHINE_BASE_PAL["w"],
            MACHINE_BASE_PAL["K"],
        },
    )
    return idle, stack_frames(active_frames), emissive


def make_nitrogen_fixer_side() -> Image.Image:
    """Mekanism air-intake side louver panel with cyan atmospheric condenser core."""
    grid = [
        "1555555555555541",
        "5HW4444444444BH2",
        "5B100000000001b1",
        "5403HHHHHHHH3021",
        "5403k444444k3021",
        "5403kcCIIICk3021",
        "5403k444444k3021",
        "5403k000000k3021",
        "5403k444444k3021",
        "5403k000000k3021",
        "5403k333333k3021",
        "5403bbbbbbbb3021",
        "5302222222222011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_nitrogen_fixer_front_frame(
    led: str,
    gauge_top: str,
    gauge_mid: str,
    gauge_bot: str,
    vent_glow: str,
    fan_rows: List[str],
) -> Image.Image:
    assert len(fan_rows) == 5 and len(vent_glow) == 6
    grid = [
        "1555555555555541",
        f"5{led}W4444444444BH2",
        "5B100000000001b1",
        "5403HHHHH3333021",
        f"540H{fan_rows[0]}B3d{gauge_top}021",
        f"540H{fan_rows[1]}b3d{gauge_mid}021",
        f"540H{fan_rows[2]}b3d{gauge_bot}021",
        f"540B{fan_rows[3]}b3dd021",
        f"540b{fan_rows[4]}b333021",
        "5403bbbbb3333021",
        "5403k444444k3021",
        f"5403k{vent_glow}k3021",
        "5302222222222011",
        "4b100000000001b1",
        "3bB2222222222b10",
        "1222111111111100",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_nitrogen_fixer_textures() -> Tuple[Image.Image, Image.Image, Image.Image]:
    idle = make_nitrogen_fixer_front_frame(
        "e",
        "d",
        "d",
        "d",
        "000000",
        [
            "kkHkk",
            "kkBkk",
            "HBBBb",
            "kkbkk",
            "kkbkk",
        ],
    )
    active_frames = [
        make_nitrogen_fixer_front_frame(
            "E",
            "I",
            "C",
            "c",
            "cCCIIc",
            [
                "kkHkk",
                "kkWkk",
                "HWWWb",
                "kkBkk",
                "kkbkk",
            ],
        ),
        make_nitrogen_fixer_front_frame(
            "L",
            "C",
            "I",
            "C",
            "CCIIIC",
            [
                "kkkHk",
                "kHkBk",
                "kkWkk",
                "kBkbk",
                "kbkkk",
            ],
        ),
        make_nitrogen_fixer_front_frame(
            "E",
            "c",
            "C",
            "I",
            "cCCCCc",
            [
                "Hkkkb",
                "kHkbk",
                "kkWkk",
                "kBkbk",
                "bkkkH",
            ],
        ),
        make_nitrogen_fixer_front_frame(
            "E",
            "I",
            "I",
            "C",
            "CIIICC",
            [
                "kHkkk",
                "kBkHk",
                "kkWkk",
                "kbkBk",
                "kkkbk",
            ],
        ),
    ]
    emissive = make_emissive_mask(active_frames, {EM_3, EM_4, CY_1, CY_2, CY_3})
    return idle, stack_frames(active_frames), emissive


# =============================================================================
# ANIMATED FLUID STRIPS (16x64 = 4 frames of 16x16, Mekanism 5-tone quantized)
# =============================================================================

def _make_5tone_ramp(c_low: str, c_high: str, alpha: int) -> List[RGBA]:
    r0, g0, b0, _ = hex_rgba(c_low, alpha)
    r1, g1, b1, _ = hex_rgba(c_high, alpha)
    return [
        (
            round(r0 + (r1 - r0) * (i / 4.0)),
            round(g0 + (g1 - g0) * (i / 4.0)),
            round(b0 + (b1 - b0) * (i / 4.0)),
            alpha,
        )
        for i in range(5)
    ]


def make_fluid_strip(tones: List[RGBA], mode: str, phase_shift: float = 0.0) -> Image.Image:
    """
    Deterministic 4-frame vertical 16x64 fluid strip in Mekanism's quantized 5-tone pixel-ripple style.
    Strictly period-16 harmonics guarantee seamless X/Y wrap continuity (<= 25 RGB-sum).
    """
    assert len(tones) == 5
    frames = 4
    strip = Image.new("RGBA", (16, 16 * frames), T)
    px = strip.load()
    two_pi = 2.0 * math.pi

    for f in range(frames):
        ft = (f / frames) * two_pi
        for y in range(16):
            for x in range(16):
                u = (x / 16.0) * two_pi
                if mode == "still":
                    v = (y / 16.0) * two_pi
                    w1 = math.sin(u + ft + phase_shift)
                    w2 = math.cos(v - ft + phase_shift * 0.7)
                    w3 = math.sin(u + v + ft)
                    val = 0.50 + 0.18 * w1 + 0.16 * w2 + 0.08 * w3
                else:
                    y_eff = (y - f * 4) % 16
                    v = (y_eff / 16.0) * two_pi
                    stream = math.sin(u + 0.35 * math.sin(v) + phase_shift)
                    ripple = math.cos(v + phase_shift)
                    crest = math.sin(u - v)
                    val = 0.50 + 0.20 * stream + 0.15 * ripple + 0.07 * crest
                norm = max(0.0, min(0.9999, (val - 0.14) / 0.72))
                band = int(norm * 5)
                px[x, f * 16 + y] = tones[band]
    return strip


FLUID_SPECS = {
    "wood_vinegar": {
        "tones": _make_5tone_ramp("#74320E", "#B0500A", 232),
        "still_ft": 3,
        "flow_ft": 2,
        "phase": 0.0,
    },
    "microbial_inoculant": {
        "tones": _make_5tone_ramp("#1E914B", "#39B068", 224),
        "still_ft": 3,
        "flow_ft": 2,
        "phase": 1.1,
    },
    "liquid_npk": {
        "tones": _make_5tone_ramp("#AC700B", "#D49816", 234),
        "still_ft": 3,
        "flow_ft": 2,
        "phase": 2.2,
    },
    "bio_resin": {
        "tones": _make_5tone_ramp("#4E8012", "#70A422", 244),
        "still_ft": 4,
        "flow_ft": 3,
        "phase": 3.3,
    },
}


# =============================================================================
# ITEM TEXTURES (16x16 — OFFICIAL MEKANISM v10 & JAPPA SILHOUETTES)
# =============================================================================

def make_activated_biochar() -> Image.Image:
    """Faceted angular biochar nugget (Mekanism enriched carbon / charcoal rhythm)."""
    pal = {
        ".": T,
        "0": BC_0,
        "1": BC_1,
        "2": BC_2,
        "3": BC_3,
        "S": DS_5,
        "e": EM_3,
        "a": AM_3,
    }
    grid = [
        "................",
        "......0000......",
        "....00SS3200....",
        "...0S33322110...",
        "..0S322111e100..",
        "..03211a111210..",
        ".0S321112211100.",
        ".03211e12110110.",
        ".02111111101110.",
        ".02122101111a00.",
        "..011111011100..",
        "..00112111000...",
        "...00111100.....",
        ".....00000......",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_humic_compost() -> Image.Image:
    """Rich humic mound in umber/amber/biochar with emerald microbial flecks."""
    pal = {
        ".": T,
        "0": AM_0,
        "1": AM_1,
        "2": AM_2,
        "3": AM_3,
        "4": AM_4,
        "a": AM_3,
        "b": BC_1,
        "B": BC_2,
        "e": EM_1,
        "E": EM_3,
    }
    grid = [
        "................",
        "................",
        "......000.......",
        ".....03430......",
        "....0321b00.....",
        "....02E11B0.....",
        "...0321b1110....",
        "..0342b1a1b00...",
        "..02111E11B10...",
        ".0321B11e11b10..",
        ".02111b11b1110..",
        ".01b1e11B11b00..",
        ".000111b11000...",
        "...00000000.....",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_alloy_biocarbon() -> Image.Image:
    """
    Official Mekanism v10 Alloy silhouette (matches alloy_infused / alloy_reinforced / alloy_atomic):
    crisp diagonal beveled steel bar with brushed alloy highlights, biochar core, and glowing emerald vein.
    """
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "c": BC_1,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
    }
    grid = [
        "................",
        "..........000...",
        "........00WWH0..",
        ".......0WWHHBb0.",
        "......0WHcELB20.",
        ".....0WHcELeB20.",
        "....0WHcELec310.",
        "...0WHcELec320..",
        "..0WHcELec320...",
        ".0WHceEec320....",
        ".0HBccec320.....",
        ".0bB333210......",
        "..0b22210.......",
        "...00000........",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_mycelial_fiber() -> Image.Image:
    """Woven bioluminescent emerald strand bundle with crystalline sheen."""
    pal = {
        ".": T,
        "0": EM_0,
        "1": EM_1,
        "2": EM_2,
        "3": EM_3,
        "4": EM_4,
        "g": hex_rgba("#CFE8F3"),
        "w": hex_rgba("#FFFFFF"),
    }
    grid = [
        "................",
        "..........000...",
        "........004g40..",
        ".......04w3230..",
        "......0432120...",
        "....00321340....",
        "...04g203210....",
        "..043210210.....",
        "..032103420.....",
        "..021043210.....",
        ".001032120......",
        ".04322100.......",
        ".032110.........",
        "..0000..........",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_bio_polymer_sheet() -> Image.Image:
    """Mekanism HDPE-sheet inspired dark-steel & emerald flexible polymer plate."""
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "H": AL_3,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
    }
    grid = [
        "................",
        "................",
        "....000000000...",
        "...0H544444450..",
        "..05433eEe33340.",
        "..0433eELe33220.",
        "..04323eE322220.",
        "..0432222222120.",
        "..032222222110..",
        "..032222211HL0..",
        "..02221111450...",
        "..0211111440....",
        "..011111000.....",
        "...00000........",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_neutralized_ash() -> Image.Image:
    """Mekanism dust/pellet pile silhouette in clean mineral gray-white."""
    pal = {
        ".": T,
        "0": DS_1,
        "1": AL_1,
        "2": AL_2,
        "3": AL_3,
        "4": AL_4,
        "g": hex_rgba("#CFE8F3"),
        "w": hex_rgba("#FFFFFF"),
    }
    grid = [
        "................",
        "................",
        "................",
        ".......00.......",
        "......0430......",
        ".....04g320.....",
        "....03432210....",
        "...04w323210....",
        "..03432212210...",
        ".034223g212110..",
        ".0322122112110..",
        ".0221112111100..",
        ".001111111000...",
        "...0000000..00..",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_nutrient_capsule() -> Image.Image:
    """Mekanism cylindrical fluid/nutrient cartridge with alloy caps and golden NPK fill."""
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "4": DS_4,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "e": hex_rgba("#64748B"),
        "g": hex_rgba("#CFE8F3", 170),
        "w": hex_rgba("#FFFFFF"),
        "a": AM_1,
        "A": AM_3,
        "Y": AM_4,
    }
    grid = [
        "................",
        ".....000000.....",
        "....0WHBBBb0....",
        "....04222210....",
        "....0ewggge0....",
        "....0ewggge0....",
        "....0ewYYAe0....",
        "....0ewAAae0....",
        "....0ewYAae0....",
        "....0ewAAae0....",
        "....0ewAaae0....",
        "....04222210....",
        "....0HBBBBb0....",
        ".....000000.....",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_botanical_scanner() -> Image.Image:
    """Mekanism Network Reader / Dosimeter inspired handheld botanical scanner."""
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
        "a": AM_4,
    }
    grid = [
        "................",
        "..........000...",
        ".........0WHB0..",
        ".........0b00...",
        "....00000040....",
        "...0544444320...",
        "...04eEEELe20...",
        "...04eELeEe20...",
        "...04eeeeea10...",
        "...0322222110...",
        "....04Bbb110....",
        "....03Bbb10.....",
        "....02Bbb10.....",
        "....021110......",
        ".....0000.......",
        "................",
    ]
    return render_grid(grid, pal)


def make_grow_bulb(tier: str) -> Image.Image:
    """Spectrum Grow Bulb in official Mekanism BaseTier colors (Basic, Advanced, Elite, Ultimate)."""
    if tier == "basic":
        glow_core, glow_mid, glow_rim = TIER_BASIC_HI, TIER_BASIC_MID, TIER_BASIC_RIM
        fin_l, fin_r = DS_4, DS_2
    elif tier == "advanced":
        glow_core, glow_mid, glow_rim = TIER_ADV_HI, TIER_ADV_MID, TIER_ADV_RIM
        fin_l, fin_r = AL_3, AL_1
    elif tier == "elite":
        glow_core, glow_mid, glow_rim = TIER_ELITE_HI, TIER_ELITE_MID, TIER_ELITE_RIM
        fin_l, fin_r = AL_4, DS_3
    else:  # ultimate
        glow_core, glow_mid, glow_rim = TIER_ULT_HI, TIER_ULT_MID, TIER_ULT_RIM
        fin_l, fin_r = EM_3, EM_1

    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "w": hex_rgba("#FFFFFF"),
        "C": glow_core,
        "M": glow_mid,
        "R": glow_rim,
        "L": fin_l,
        "D": fin_r,
    }
    if tier in ("basic", "advanced"):
        grid = [
            "................",
            "......0000......",
            "....00wRRR00....",
            "...0wRMCCMRR0...",
            "...0RMCCCCMR0...",
            "...0RMCCCMMR0...",
            "...0LRRMMRRD0...",
            "....0L4444D0....",
            "....05322210....",
            ".....0WHBb0.....",
            ".....042210.....",
            ".....0HBBb0.....",
            "......0110......",
            ".......00.......",
            "................",
            "................",
        ]
    else:
        # Elite & Ultimate feature Mekanism lateral heat-sink guard fins
        grid = [
            "................",
            "......0000......",
            "....00wRRR00....",
            "..0L0wMCCMR0D0..",
            "..0L0MCwCCR0D0..",
            "..0L0RMCCMR0D0..",
            "...0LRRMMRRD0...",
            "....0L4444D0....",
            "....05322210....",
            ".....0WHBb0.....",
            ".....042210.....",
            ".....0HBBb0.....",
            "......0110......",
            ".......00.......",
            "................",
            "................",
        ]
    return render_grid(grid, pal)


def make_bucket(fluid_name: str) -> Image.Image:
    """Official JAPPA / Mekanism steel fluid bucket with distinct meniscus and top highlight."""
    liquid_palettes = {
        "wood_vinegar": (hex_rgba("#451A03"), hex_rgba("#78350F"), hex_rgba("#92400E"), hex_rgba("#B45309"), hex_rgba("#D97706")),
        "microbial_inoculant": (hex_rgba("#166534"), hex_rgba("#15803D"), hex_rgba("#22C55E"), hex_rgba("#86EFAC"), hex_rgba("#4ADE80")),
        "liquid_npk": (hex_rgba("#A16207"), hex_rgba("#CA8A04"), hex_rgba("#FACC15"), hex_rgba("#FEF08A"), EM_3),
        "bio_resin": (hex_rgba("#3F6212"), hex_rgba("#65A30D"), hex_rgba("#84CC16"), hex_rgba("#BEF264"), hex_rgba("#E2FF66")),
    }
    l0, l1, l2, l3, glint = liquid_palettes[fluid_name]
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "x": l0,
        "y": l1,
        "z": l2,
        "h": l3,
        "g": glint,
    }
    grid = [
        "................",
        "......0000......",
        "....00HBBb00....",
        "...0H0....0b0...",
        "...0B000000b0...",
        "..0WHBBBBBBb10..",
        "..0WHhzgzzzx10..",
        "..0WHyzgzyyx10..",
        "...0WHBBBBb10...",
        "...0WBBBBBb10...",
        "...0HBBBBbb10...",
        "....0HBBBbb0....",
        "....0BBBBb10....",
        ".....000000.....",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_module_photosynthetic_unit() -> Image.Image:
    """
    Official Mekanism MekaSuit Module cartridge silhouette (matches module_solar_recharging_unit):
    brushed steel outer bezel, dark circuit bay, emerald photovoltaic cells, gold bottom pins.
    """
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "e": EM_1,
        "m": EM_2,
        "E": EM_3,
        "L": EM_4,
        "A": AM_3,
        "G": AM_4,
    }
    grid = [
        "................",
        "...0000000000...",
        "..0WHBBBBBBBb0..",
        "..0H22222222b0..",
        "..0B2eLE2eLE10..",
        "..0B2mEE2mEE10..",
        "..0B2222222210..",
        "..0B2eLE2eLE10..",
        "..0B2mEE2mEE10..",
        "..0b2222222210..",
        "..0bHBBBBBBb10..",
        "...0211111110...",
        "....0G0G0G00....",
        "....0A0A0A0.....",
        ".....00000......",
        "................",
    ]
    return render_grid(grid, pal)


def make_module_myco_detox_unit() -> Image.Image:
    """
    Official Mekanism MekaSuit Module cartridge silhouette (matches module_radiation_shielding_unit):
    brushed steel outer bezel, activated biochar scrubber core, emerald mycelial veins, gold pins.
    """
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "W": AL_4,
        "c": BC_1,
        "C": BC_3,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
        "A": AM_3,
        "G": AM_4,
    }
    grid = [
        "................",
        "...0000000000...",
        "..0WHBBBBBBBb0..",
        "..0H2cCccCc2b0..",
        "..0B2cLEcELc10..",
        "..0B2ccEeEcc10..",
        "..0B2cCELECc10..",
        "..0B2ccEeEcc10..",
        "..0B2cEcCcEc10..",
        "..0b2222222210..",
        "..0bHBBBBBBb10..",
        "...0211111110...",
        "....0G0G0G00....",
        "....0A0A0A0.....",
        ".....00000......",
        "................",
    ]
    return render_grid(grid, pal)


# =============================================================================
# MOD BANNER (logo.png) & ICON (icon.png / pack.png)
# =============================================================================

def _draw_stencil_char(draw: ImageDraw.ImageDraw, ch: str, x: int, y: int, w: int, h: int, color: RGBA) -> None:
    """Crisp geometric stencil letterforms matching official Mekanism's banner typography."""
    t = max(2, round(w * 0.23))
    if ch == "M":
        draw.polygon([
            (x, y + h), (x, y), (x + t, y), (x + w // 2, y + round(h * 0.52)),
            (x + w - t, y), (x + w, y), (x + w, y + h), (x + w - t, y + h),
            (x + w - t, y + round(h * 0.34)), (x + w // 2, y + round(h * 0.72)),
            (x + t, y + round(h * 0.34)), (x + t, y + h),
        ], fill=color)
    elif ch == "E":
        draw.rectangle([x, y, x + t, y + h], fill=color)
        draw.rectangle([x + t + 2, y, x + w, y + t], fill=color)
        draw.rectangle([x + t + 2, y + h // 2 - t // 2, x + round(w * 0.82), y + h // 2 + t // 2], fill=color)
        draw.rectangle([x + t + 2, y + h - t, x + w, y + h], fill=color)
    elif ch == "K":
        draw.rectangle([x, y, x + t, y + h], fill=color)
        draw.polygon([
            (x + w - t, y), (x + w, y), (x + t + 3, y + h // 2),
            (x + w, y + h), (x + w - t, y + h), (x + t + 1, y + round(h * 0.58)),
            (x + t + 1, y + round(h * 0.42)),
        ], fill=color)
    elif ch == "A":
        draw.polygon([
            (x + round(w * 0.36), y), (x + round(w * 0.64), y),
            (x + w, y + h), (x + w - t - 2, y + h),
            (x + round(w * 0.72), y + round(h * 0.66)),
            (x + round(w * 0.48), y + round(h * 0.56)),
            (x + round(w * 0.68), y + round(h * 0.56)),
            (x + w // 2, y + round(h * 0.24)),
            (x + t + 2, y + h), (x, y + h),
        ], fill=color)
    elif ch == "N":
        draw.polygon([
            (x, y + h), (x, y), (x + t, y),
            (x + w - t, y + round(h * 0.68)), (x + w - t, y), (x + w, y),
            (x + w, y + h), (x + w - t, y + h),
            (x + t, y + round(h * 0.32)), (x + t, y + h),
        ], fill=color)
    elif ch == "I":
        draw.rectangle([x + w // 2 - t // 2, y, x + w // 2 + t // 2, y + h], fill=color)
    elif ch == "S":
        draw.rectangle([x, y, x + w, y + t], fill=color)
        draw.rectangle([x, y, x + t, y + h // 2 + t // 2], fill=color)
        draw.rectangle([x, y + h // 2 - t // 2, x + w, y + h // 2 + t // 2], fill=color)
        draw.rectangle([x + w - t, y + h // 2 - t // 2, x + w, y + h], fill=color)
        draw.rectangle([x, y + h - t, x + w, y + h], fill=color)
    elif ch == "B":
        draw.rectangle([x, y, x + t, y + h], fill=color)
        draw.rectangle([x + t + 1, y, x + w - 2, y + t], fill=color)
        draw.rectangle([x + t + 1, y + h // 2 - t // 2, x + w - 2, y + h // 2 + t // 2], fill=color)
        draw.rectangle([x + t + 1, y + h - t, x + w - 2, y + h], fill=color)
        draw.rectangle([x + w - t, y + 2, x + w, y + h // 2 - 1], fill=color)
        draw.rectangle([x + w - t, y + h // 2 + 1, x + w, y + h - 2], fill=color)
    elif ch == "O":
        draw.rectangle([x, y, x + w, y + t], fill=color)
        draw.rectangle([x, y + h - t, x + w, y + h], fill=color)
        draw.rectangle([x, y, x + t, y + h], fill=color)
        draw.rectangle([x + w - t, y, x + w, y + h], fill=color)
    elif ch == "-":
        draw.rectangle([x + 1, y + h // 2 - t // 2, x + w - 1, y + h // 2 + t // 2], fill=color)
    elif ch == "Y":
        draw.polygon([
            (x, y), (x + t, y), (x + w // 2, y + round(h * 0.48)),
            (x + w - t, y), (x + w, y),
            (x + w // 2 + t // 2, y + round(h * 0.56)),
            (x + w // 2 + t // 2, y + h), (x + w // 2 - t // 2, y + h),
            (x + w // 2 - t // 2, y + round(h * 0.56)),
        ], fill=color)
    elif ch == "T":
        draw.rectangle([x, y, x + w, y + t], fill=color)
        draw.rectangle([x + w // 2 - t // 2, y, x + w // 2 + t // 2, y + h], fill=color)
    elif ch == "H":
        draw.rectangle([x, y, x + t, y + h], fill=color)
        draw.rectangle([x + w - t, y, x + w, y + h], fill=color)
        draw.rectangle([x + t + 1, y + h // 2 - t // 2, x + w - t - 1, y + h // 2 + t // 2], fill=color)


def _draw_screw_bolt(draw: ImageDraw.ImageDraw, cx: int, cy: int, r: int) -> None:
    draw.line([(cx - r - 4, cy), (cx + r + 4, cy)], fill=hex_rgba("#4B5563"), width=2)
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=hex_rgba("#9CA3AF"), outline=hex_rgba("#4B5563"), width=2)
    draw.line([(cx - r + 3, cy), (cx + r - 3, cy)], fill=hex_rgba("#525862"), width=1)


def make_mod_logo() -> Image.Image:
    """Wide brushed-steel official Mekanism-style banner (613x237 RGBA, transparent background)."""
    w, h = 613, 237
    mask_img = Image.new("RGBA", (w, h), T)
    draw = ImageDraw.Draw(mask_img)

    silver = hex_rgba("#F3F4F6")
    emerald = hex_rgba("#4ADE80")
    letters_top = [
        ("M", 6, 70),
        ("E", 95, 58),
        ("K", 168, 62),
        ("A", 244, 76),
        ("N", 336, 62),
        ("I", 412, 34),
        ("S", 460, 62),
        ("M", 536, 70),
    ]
    for ch, lx, lw in letters_top:
        _draw_stencil_char(draw, ch, lx, 6, lw, 174, emerald if ch == "A" else silver)

    sub = "BIO-SYNTHESIS"
    widths = [11 if ch in ("I", "-") else 19 for ch in sub]
    gap = 4
    total_sub_w = sum(widths) + gap * (len(sub) - 1)
    sx = (w - total_sub_w) // 2
    bar_pad = 16
    draw.rectangle([8, 212, sx - bar_pad, 217], fill=hex_rgba("#D1D5DB"))
    draw.rectangle([sx + total_sub_w + bar_pad, 212, w - 8, 217], fill=hex_rgba("#D1D5DB"))

    for ch, cw in zip(sub, widths):
        col = hex_rgba("#4ADE80") if ch == "-" else hex_rgba("#E5E7EB")
        _draw_stencil_char(draw, ch, sx, 199, cw, 30, col)
        sx += cw + gap

    overlay = Image.new("RGBA", (w, h), T)
    odraw = ImageDraw.Draw(overlay)
    rng = random.Random(10719)
    for _ in range(140):
        x0 = rng.randint(-20, w + 20)
        y0 = rng.randint(0, h)
        dx = rng.randint(-75, 75)
        dy = rng.randint(-90, 90)
        shade = rng.choice([hex_rgba("#6B7280", 95), hex_rgba("#9CA3AF", 85), hex_rgba("#4B5563", 75)])
        odraw.line([(x0, y0), (x0 + dx, y0 + dy)], fill=shade, width=1)
    for _ in range(220):
        px0 = rng.randint(0, w - 1)
        py0 = rng.randint(0, h - 1)
        rad = rng.choice([1, 1, 2, 3])
        col = rng.choice([hex_rgba("#6B7280", 95), hex_rgba("#4B5563", 85), hex_rgba("#D1D5DB", 75)])
        odraw.ellipse([px0 - rad, py0 - rad, px0 + rad, py0 + rad], fill=col)

    alpha_mask = mask_img.split()[3]
    masked_overlay = Image.new("RGBA", (w, h), T)
    masked_overlay.paste(overlay, (0, 0), alpha_mask)
    final_img = Image.alpha_composite(mask_img, masked_overlay)

    bdraw = ImageDraw.Draw(final_img)
    _draw_screw_bolt(bdraw, 114, 48, 8)
    _draw_screw_bolt(bdraw, 429, 152, 8)
    return final_img


def make_mod_icon() -> Image.Image:
    """64x64 pixel-aligned bio-industrial hexagon/leaf-gear emblem (4x NEAREST from 16x16)."""
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "c": BC_1,
        "a": AM_3,
        "A": AM_4,
        "e": EM_1,
        "m": EM_2,
        "E": EM_3,
        "L": EM_4,
    }
    grid = [
        ".....000000.....",
        "...0055AA4400...",
        "..05H4322234b0..",
        ".0542cccccc2210.",
        ".0A2ccceELcc2a0.",
        "0542cceLEEmc2210",
        "0432ceLEEmEc2210",
        "0422ceEmEmec2210",
        "0422cceEmecc2210",
        "0322cccEcccc2110",
        "0322cccecccc2110",
        ".0a2cccccccc2A0.",
        ".0212cccccc2110.",
        "..0b21111111B0..",
        "...0022aa1100...",
        ".....000000.....",
    ]
    base = render_grid(grid, pal)
    return base.resize((64, 64), resample=Image.Resampling.NEAREST)


# =============================================================================
# GENERATION & DETERMINISTIC VERIFICATION PIPELINE
# =============================================================================

def generate_all() -> Tuple[List[Path], List[Path]]:
    written: List[Path] = []

    valve_base, valve_emissive = make_bioreactor_valve_textures()
    intake_base, intake_emissive = make_bioreactor_intake_valve_textures()

    retort_idle, retort_active, retort_emissive = make_pyrolytic_retort_textures()
    ferm_idle, ferm_active, ferm_emissive = make_microbial_fermenter_textures()
    hydro_bot_idle, hydro_bot_active = make_hydroponic_bottom_textures()
    hydro_top_idle, hydro_top_active, hydro_top_emissive = make_hydroponic_top_textures()
    nitro_idle, nitro_active, nitro_emissive = make_nitrogen_fixer_textures()

    # 1. Static Block Textures (16x16)
    static_blocks = {
        "black_dirt.png": make_black_dirt(),
        "black_dirt_top.png": make_black_dirt_top(),
        "bioreactor_casing.png": make_bioreactor_casing(),
        "bioreactor_glass.png": make_bioreactor_glass(),
        "bioreactor_valve.png": valve_base,
        "bioreactor_valve_emissive.png": valve_emissive,
        "bioreactor_intake_valve.png": intake_base,
        "bioreactor_mycelium.png": make_bioreactor_mycelium(),
        "bioreactor_ash_tray.png": make_bioreactor_ash_tray(),
        "machine_side.png": make_machine_side(),
        "machine_top.png": make_machine_top(),
        "machine_bottom.png": make_machine_bottom(),
        "machine_back.png": make_machine_back(),
        "pyrolytic_retort_top.png": make_pyrolytic_retort_top(),
        "pyrolytic_retort_front.png": retort_idle,
        "microbial_fermenter_front.png": ferm_idle,
        "hydroponic_chamber_bottom_front.png": hydro_bot_idle,
        "hydroponic_chamber_top_front.png": hydro_top_idle,
        "nitrogen_fixer_side.png": make_nitrogen_fixer_side(),
        "nitrogen_fixer_front.png": nitro_idle,
    }
    for fname, img in static_blocks.items():
        out = BLOCK_DIR / fname
        save_png(img, out)
        written.append(out)

    # 2. Animated Block Fronts & Emissive Masks (4-frame 16x64 + .png.mcmeta)
    animated_blocks = {
        "bioreactor_intake_valve_emissive.png": (intake_emissive, 4),
        "pyrolytic_retort_front_active.png": (retort_active, 3),
        "pyrolytic_retort_front_emissive.png": (retort_emissive, 3),
        "microbial_fermenter_front_active.png": (ferm_active, 3),
        "microbial_fermenter_front_emissive.png": (ferm_emissive, 3),
        "hydroponic_chamber_bottom_front_active.png": (hydro_bot_active, 3),
        "hydroponic_chamber_top_front_active.png": (hydro_top_active, 3),
        "hydroponic_chamber_top_front_emissive.png": (hydro_top_emissive, 3),
        "nitrogen_fixer_front_active.png": (nitro_active, 2),
        "nitrogen_fixer_front_emissive.png": (nitro_emissive, 2),
    }
    for fname, (img, ft) in animated_blocks.items():
        out = BLOCK_DIR / fname
        save_png(img, out)
        save_mcmeta(BLOCK_DIR / f"{fname}.mcmeta", frametime=ft, interpolate=True)
        written.append(out)

    # 3. Animated Fluid Strips (16x64 + .png.mcmeta)
    for fluid_name, spec in FLUID_SPECS.items():
        still_img = make_fluid_strip(spec["tones"], "still", spec["phase"])
        still_out = BLOCK_DIR / f"{fluid_name}_still.png"
        save_png(still_img, still_out)
        save_mcmeta(BLOCK_DIR / f"{fluid_name}_still.png.mcmeta", frametime=spec["still_ft"], interpolate=True)
        written.append(still_out)

        flow_img = make_fluid_strip(spec["tones"], "flow", spec["phase"])
        flow_out = BLOCK_DIR / f"{fluid_name}_flow.png"
        save_png(flow_img, flow_out)
        save_mcmeta(BLOCK_DIR / f"{fluid_name}_flow.png.mcmeta", frametime=spec["flow_ft"], interpolate=False)
        written.append(flow_out)

    # 4. Items (All registered items, buckets, tier bulbs & MekaSuit modules)
    items = {
        "activated_biochar.png": make_activated_biochar(),
        "humic_compost.png": make_humic_compost(),
        "alloy_biocarbon.png": make_alloy_biocarbon(),
        "mycelial_fiber.png": make_mycelial_fiber(),
        "bio_polymer_sheet.png": make_bio_polymer_sheet(),
        "neutralized_ash.png": make_neutralized_ash(),
        "nutrient_capsule.png": make_nutrient_capsule(),
        "botanical_scanner.png": make_botanical_scanner(),
        "spectrum_grow_bulb_basic.png": make_grow_bulb("basic"),
        "spectrum_grow_bulb_advanced.png": make_grow_bulb("advanced"),
        "spectrum_grow_bulb_elite.png": make_grow_bulb("elite"),
        "spectrum_grow_bulb_ultimate.png": make_grow_bulb("ultimate"),
        "wood_vinegar_bucket.png": make_bucket("wood_vinegar"),
        "microbial_inoculant_bucket.png": make_bucket("microbial_inoculant"),
        "liquid_npk_bucket.png": make_bucket("liquid_npk"),
        "bio_resin_bucket.png": make_bucket("bio_resin"),
        "module_photosynthetic_unit.png": make_module_photosynthetic_unit(),
        "module_myco_detox_unit.png": make_module_myco_detox_unit(),
    }
    for fname, img in items.items():
        out = ITEM_DIR / fname
        save_png(img, out)
        written.append(out)

    # 5. Mod Banner & Icons
    branding: List[Path] = []
    logo_out = RESOURCES_DIR / "logo.png"
    save_png(make_mod_logo(), logo_out)
    branding.append(logo_out)

    icon_img = make_mod_icon()
    for bname in ("icon.png", "pack.png"):
        bout = RESOURCES_DIR / bname
        save_png(icon_img, bout)
        branding.append(bout)

    return written, branding


def verify_all(paths: Iterable[Path], branding: Iterable[Path]) -> None:
    seen_hashes: Dict[bytes, str] = {}
    for p in paths:
        with Image.open(p) as im:
            assert im.mode == "RGBA", f"{p} mode is {im.mode}, expected RGBA"
            w, h = im.size
            assert w == 16, f"{p} width is {w}, expected 16"
            assert h in (16, 64), f"{p} height is {h}, expected 16 or 64"
            raw = im.tobytes()
            if raw in seen_hashes:
                raise AssertionError(f"Duplicate pixel data between {p.name} and {seen_hashes[raw]}")
            seen_hashes[raw] = p.name

            if h == 64:
                px = im.load()
                frames = [im.crop((0, f * 16, 16, (f + 1) * 16)).tobytes() for f in range(4)]
                assert len(set(frames)) == 4, f"{p.name} has duplicate animation frames"
                if p.name.endswith(("_still.png", "_flow.png")):
                    limit = 25 if p.name.endswith("_still.png") else 30
                    for f in range(4):
                        y0 = f * 16
                        frame_im = im.crop((0, y0, 16, y0 + 16))
                        pixel_getter = getattr(frame_im, "get_flattened_data", frame_im.getdata)
                        uc = len(set(pixel_getter()))
                        assert uc <= 5, f"{p.name} frame {f} has {uc} colors, expected <= 5 quantized tones"
                        lr_max = max(
                            sum(abs(px[0, y0 + y][c] - px[15, y0 + y][c]) for c in range(3))
                            for y in range(16)
                        )
                        tb_max = max(
                            sum(abs(px[x, y0][c] - px[x, y0 + 15][c]) for c in range(3))
                            for x in range(16)
                        )
                        assert lr_max <= limit, f"{p.name} frame {f} left-right seam {lr_max} > {limit}"
                        assert tb_max <= limit, f"{p.name} frame {f} top-bottom seam {tb_max} > {limit}"
                if p.name.endswith("_emissive.png"):
                    counts = [
                        sum(1 for y in range(16) for x in range(16) if px[x, f * 16 + y][3] != 0)
                        for f in range(4)
                    ]
                    assert len(set(counts)) == 1 and counts[0] > 0, (
                        f"{p.name} inconsistent emissive pixel counts across frames: {counts}"
                    )

    for bp in branding:
        with Image.open(bp) as im:
            assert im.mode == "RGBA", f"{bp} mode is {im.mode}, expected RGBA"
            if bp.name == "logo.png":
                assert im.size == (613, 237), f"{bp} size is {im.size}"
            else:
                assert im.size == (64, 64), f"{bp} size is {im.size}"


if __name__ == "__main__":
    generated, branding = generate_all()
    verify_all(generated, branding)
    print(f"Generated and verified {len(generated)} textures + {len(branding)} branding assets.")