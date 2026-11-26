#!/usr/bin/env python3
"""
Procedural 16x16 JAPPA / Bio-Industrial texture generator for Mekanism: BioSynthesis.
Generates all Phase 1 block textures, item textures, animated fluid strips, and .png.mcmeta files
using deterministic handcrafted pixel grids and periodic wave synthesis (zero random noise).
"""

from __future__ import annotations

import json
import math
import random
from pathlib import Path
from typing import Dict, Iterable, List, Tuple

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


# Core Bio-Industrial / JAPPA Palette
T: RGBA = (0, 0, 0, 0)  # Transparent

# Dark Steel
DS_0 = hex_rgba("#141619")  # Deep outline / recess
DS_1 = hex_rgba("#1D1F23")  # Shadow
DS_2 = hex_rgba("#2B2E33")  # Base dark steel
DS_3 = hex_rgba("#34383F")  # Mid steel
DS_4 = hex_rgba("#434850")  # Light steel
DS_5 = hex_rgba("#525862")  # Specular edge

# Brushed Alloy Trim
AL_1 = hex_rgba("#4B5563")  # Alloy shadow
AL_2 = hex_rgba("#6B7280")  # Alloy base
AL_3 = hex_rgba("#9CA3AF")  # Alloy highlight
AL_4 = hex_rgba("#D1D5DB")  # Alloy bright specular

# Bioluminescent Emerald
EM_0 = hex_rgba("#0B3B1E")  # Deep dark emerald
EM_1 = hex_rgba("#166534")  # Emerald shadow
EM_2 = hex_rgba("#22C55E")  # Mid green
EM_3 = hex_rgba("#4ADE80")  # Bioluminescent emerald
EM_4 = hex_rgba("#86EFAC")  # Highlight emerald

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
TH_1 = hex_rgba("#9A3412")
TH_2 = hex_rgba("#EA580C")
TH_3 = hex_rgba("#FB923C")

# Borosilicate Glass (35% interior tint, 60% specular highlights)
GL_BG = hex_rgba("#CFE8F3", 89)
GL_MID = hex_rgba("#CFE8F3", 108)
GL_SP = hex_rgba("#FFFFFF", 153)
GL_SP2 = hex_rgba("#FFFFFF", 108)
GL_ED = hex_rgba("#64748B", 220)
GL_EM = hex_rgba("#4ADE80", 115)

# Tier Accents (Elite / Ultimate)
CY_1 = hex_rgba("#0284C7")
CY_2 = hex_rgba("#38BDF8")
CY_3 = hex_rgba("#BAE6FD")
PU_1 = hex_rgba("#7E22CE")
PU_2 = hex_rgba("#A855F7")
PU_3 = hex_rgba("#E9D5FF")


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
    data: Dict[str, object] = {"animation": {"frametime": frametime}}
    if interpolate:
        data["animation"] = {"frametime": frametime, "interpolate": True}
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


# =============================================================================
# BLOCK TEXTURES (16x16)
# =============================================================================

def make_black_dirt() -> Image.Image:
    # Rich dark biochar soil with top-left lit clods and subtle amber/emerald mineral flecks
    pal = {
        "0": BC_0,  # crevice shadow
        "1": BC_1,  # biochar soil body
        "2": BC_2,  # mid clod
        "3": BC_3,  # top-left lit clod edge
        "a": AM_1,  # warm mineral fleck
        "A": AM_3,  # bright amber fleck
        "e": EM_1,  # deep microbial fleck
        "E": EM_3,  # subtle emerald fleck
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
    # Moist biochar farmland top: furrowed dark grooves with top-lit ridges & microbial sheen
    pal = {
        "0": BC_0,  # deep wet furrow
        "1": BC_1,  # moist biochar ridge body
        "2": BC_2,  # mid ridge
        "3": BC_3,  # top-left furrow lip highlight
        "e": EM_1,  # microbial sheen shadow
        "E": EM_3,  # subtle emerald microbial dot
        "a": AM_1,  # humic fleck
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
    # Mekanism dark steel frame, brushed alloy bevels + corner bolts, emerald micro-seam & 2-tone panel brushing
    pal = {
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "e": EM_1,
        "E": EM_3,
    }
    grid = [
        "5555555555555554",
        "5HB3444444444BH3",
        "5Bb1111111111bB2",
        "5413323323323121",
        "5412322322322121",
        "5413223222232121",
        "5412232232223121",
        "54132eEEEEEe3121",
        "5412311111112121",
        "5413223223223121",
        "5412322232232121",
        "5413222322322121",
        "5312322232223121",
        "4Bb1111111111bB1",
        "3HB2222222222bB1",
        "3222111111111110",
    ]
    return render_grid(grid, pal)


def make_bioreactor_glass() -> Image.Image:
    # Dark steel 2px outer frame with alloy corner rivets + translucent borosilicate glass
    pal = {
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "g": GL_BG,
        "m": GL_MID,
        "e": GL_ED,
        "w": GL_SP,
        "s": GL_SP2,
        "G": GL_EM,
    }
    grid = [
        "5555555555555554",
        "5HB3444444444BH3",
        "5Beeewseeeeeeee2",
        "54ewswmggggggge1",
        "54eswmggggggggm1",
        "54emgggggggggge1",
        "54eggggggggggwe1",
        "54egggggggggwse1",
        "54egggwggggwsge1",
        "54eggwsggggsggm1",
        "54egwsggggggggg1",
        "54emgggggggggGe1",
        "53egggggggggGGe1",
        "4BeeeeeeeeeeeeB1",
        "3HB2222222222bB1",
        "3222111111111110",
    ]
    return render_grid(grid, pal)


def make_bioreactor_valve() -> Image.Image:
    # Casing base + central circular alloy port rim, dark bore, amber/emerald indicator ring
    pal = {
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
        "a": AM_3,
        "A": AM_4,
        "k": BC_0,
    }
    grid = [
        "5555555555555554",
        "5HB3444444444BH3",
        "5Bb1111111111bB2",
        "54133HHHHHH33121",
        "5413HWHHHHBb3121",
        "541HWeEkkAabB121",
        "541HekkkkkkaB121",
        "541HEkkkkkkAB121",
        "541HekkkkkkaB121",
        "541BbeEkkAabB121",
        "5413bBBBBbbb3121",
        "54133bbbbbb33121",
        "5312222222222121",
        "4Bb1111111111bB1",
        "3HB2222222222bB1",
        "3222111111111110",
    ]
    return render_grid(grid, pal)


def make_bioreactor_intake_valve() -> Image.Image:
    # Casing base + recessed intake louver grille + glowing emerald bio-filter core
    pal = {
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
        "e": EM_1,
        "m": EM_2,
        "E": EM_3,
        "L": EM_4,
        "k": BC_0,
    }
    grid = [
        "5555555555555554",
        "5HB3444444444BH3",
        "5Bb1111111111bB2",
        "5413HHHHHHHH3121",
        "5413k444444k3121",
        "5413kmELLLmeb121",
        "5413k444444kB121",
        "5413keELLLmek121",
        "5413k444444kb121",
        "5413kmELLLmeb121",
        "5413k333333kB121",
        "5413bbbbbbbb3121",
        "5312222222222121",
        "4Bb1111111111bB1",
        "3HB2222222222bB1",
        "3222111111111110",
    ]
    return render_grid(grid, pal)


# =============================================================================
# ANIMATED FLUID STRIPS (16x64 = 4 frames of 16x16, pre-colored)
# =============================================================================

def _sample_fluid_ramp(t: float, ramp: List[RGBA]) -> RGBA:
    t = max(0.0, min(0.9999, t))
    scaled = t * (len(ramp) - 1)
    idx = int(scaled)
    frac = scaled - idx
    c0 = ramp[idx]
    c1 = ramp[idx + 1]
    return (
        int(c0[0] + (c1[0] - c0[0]) * frac),
        int(c0[1] + (c1[1] - c0[1]) * frac),
        int(c0[2] + (c1[2] - c0[2]) * frac),
        int(c0[3] + (c1[3] - c0[3]) * frac),
    )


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


def make_fluid_strip(
    tones: List[RGBA],
    mode: str,
    phase_shift: float = 0.0,
) -> Image.Image:
    """
    Deterministic 4-frame vertical 16x64 fluid strip in Mekanism's quantized 5-tone pixel-ripple style.
    Uses strictly period-16 trigonometric harmonics quantized to 5 discrete tones so each 16x16 frame
    has crisp pixel ripples AND <= 25 RGB-sum wrap continuity on both X and Y borders.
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
                    # Strictly downward scroll along y with period-16 horizontal waves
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
# ITEM TEXTURES (16x16)
# =============================================================================

def make_activated_biochar() -> Image.Image:
    # Faceted angular charcoal lump with top-left #525862 specular edge and faint emerald/amber pore sheen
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
    # Organic heaped mound silhouette in dark amber/umber/biochar with emerald flecks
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
    # Mekanism-style beveled ingot: dark steel bevels infused with biochar core & emerald circuit vein
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "c": BC_1,
        "C": BC_2,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
    }
    grid = [
        "................",
        "................",
        ".........0000...",
        ".......0055540..",
        ".....005544340..",
        "....0554cCEc30..",
        "...054cCELeC20..",
        "..0544CcEec320..",
        "..04334cCC3210..",
        "..03223332210...",
        "..02112221100...",
        "..011111100.....",
        "...000000.......",
        "................",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_mycelial_fiber() -> Image.Image:
    # Woven organic strand bundle in emerald/mint with borosilicate crystalline sheen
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
    # Angled square/rectangular polymer plate in dark steel/emerald with folded corner highlight
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
    }
    grid = [
        "................",
        "................",
        "....000000000...",
        "...05544444450..",
        "..05433eEe33340.",
        "..0433eELe33220.",
        "..04323eE322220.",
        "..0432222222120.",
        "..032222222110..",
        "..0322222115L0..",
        "..02221111450...",
        "..0211111440....",
        "..011111000.....",
        "...00000........",
        "................",
        "................",
    ]
    return render_grid(grid, pal)


def make_neutralized_ash() -> Image.Image:
    # Fine gray-white mineral powder pile with borosilicate crystalline glints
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
    # Vertical cylindrical Mekanism capsule: steel/alloy caps, glass body, amber slurry
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "4": DS_4,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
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
        "....0HBBBBb0....",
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
    # Handheld industrial scanner: antenna/probe, dark steel chassis, alloy grip, emerald readout screen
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
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
        "a": AM_4,
    }
    grid = [
        "................",
        "..........000...",
        ".........0HBB0..",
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
    # Distinct light bulb silhouette: screw base, bio-industrial collar, glowing spectrum dome
    if tier == "basic":
        glow_core, glow_mid, glow_rim = hex_rgba("#B7FFCA"), hex_rgba("#5FFF7F"), hex_rgba("#16A34A")
        fin_l, fin_r = DS_3, DS_2
    elif tier == "advanced":
        glow_core, glow_mid, glow_rim = hex_rgba("#FCA5A5"), hex_rgba("#C9071F"), hex_rgba("#7F1D1D")
        fin_l, fin_r = AL_3, AL_1
    elif tier == "elite":
        glow_core, glow_mid, glow_rim = hex_rgba("#CFFAFE"), hex_rgba("#30FFF9"), hex_rgba("#0891B2")
        fin_l, fin_r = DS_5, DS_2
    else:  # ultimate
        glow_core, glow_mid, glow_rim = hex_rgba("#E9D5FF"), hex_rgba("#A460FF"), hex_rgba("#6B21A8")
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
            ".....0HBBb0.....",
            ".....042210.....",
            ".....0HBBb0.....",
            "......0110......",
            ".......00.......",
            "................",
            "................",
        ]
    else:
        # Elite & Ultimate add bio-industrial lateral guard fins around the dome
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
            ".....0HBBb0.....",
            ".....042210.....",
            ".....0HBBb0.....",
            "......0110......",
            ".......00.......",
            "................",
            "................",
        ]
    return render_grid(grid, pal)


def make_bucket(fluid_name: str) -> Image.Image:
    # Classic JAPPA steel bucket silhouette with distinct colored liquid meniscus inside
    liquid_palettes = {
        "wood_vinegar": (hex_rgba("#451A03"), hex_rgba("#78350F"), hex_rgba("#92400E"), hex_rgba("#B45309"), hex_rgba("#B45309")),
        "microbial_inoculant": (hex_rgba("#166534"), hex_rgba("#15803D"), hex_rgba("#22C55E"), hex_rgba("#86EFAC"), hex_rgba("#4ADE80")),
        "liquid_npk": (hex_rgba("#A16207"), hex_rgba("#CA8A04"), hex_rgba("#FACC15"), hex_rgba("#FEF08A"), EM_3),
        "bio_resin": (hex_rgba("#3F6212"), hex_rgba("#65A30D"), hex_rgba("#84CC16"), hex_rgba("#BEF264"), hex_rgba("#BEF264")),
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


# =============================================================================
# PHASE 2/3/4 MACHINE BLOCK TEXTURES & MEKASUIT MODULES
# =============================================================================

def stack_frames(frames: List[Image.Image]) -> Image.Image:
    strip = Image.new("RGBA", (16, 16 * len(frames)), T)
    for idx, frame in enumerate(frames):
        strip.paste(frame, (0, idx * 16))
    return strip


def make_emissive_mask(frames: List[Image.Image], emissive_colors: set[RGBA]) -> Image.Image:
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
    return stack_frames(out_frames)


MACHINE_BASE_PAL: Dict[str, RGBA] = {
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
    "k": BC_0,
    "e": EM_1,
    "m": EM_2,
    "E": EM_3,
    "L": EM_4,
    "o": TH_1,
    "O": TH_2,
    "F": TH_3,
    "Y": AM_5,
    "a": AM_1,
    "A": AM_3,
    "G": AM_4,
    "g": GL_BG,
    "M": GL_MID,
    "s": GL_SP,
    "S": GL_SP2,
    "d": GL_ED,
    "c": CY_1,
    "C": CY_2,
    "I": CY_3,
    "l": hex_rgba("#4ADE80", 90),
    "w": hex_rgba("#86EFAC", 120),
    "K": hex_rgba("#FFFFFF", 230),
}


def make_machine_side() -> Image.Image:
    grid = [
        "5555555555555554",
        "5HB4434434434BH3",
        "5B111111111111b2",
        "5413323323323121",
        "5413HBBBBBBb3121",
        "5413B232232b3121",
        "5413B212112b3121",
        "5413eEEEEEEE3121",
        "5413B211212b3121",
        "5413B223223b3121",
        "5413bbbbbbbb3121",
        "5413323323323121",
        "5312322322322121",
        "4B111111111111b1",
        "3HB2232232232BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_machine_top() -> Image.Image:
    grid = [
        "5555555555555554",
        "5HB4434434434BH3",
        "5B111111111111b2",
        "5413324444233121",
        "5413HBBBBBBb3121",
        "5413B2k23k2b3121",
        "5413B233223b3121",
        "5413B234432b3121",
        "5413B233232b3121",
        "5413B223223b3121",
        "5413B2k23k2b3121",
        "5413bbbbbbbb3121",
        "5312322322322121",
        "4B111111111111b1",
        "3HB2232232232BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_machine_bottom() -> Image.Image:
    grid = [
        "4444444444444443",
        "4HB2232232232BH2",
        "4b11111111111112",
        "4212322322322121",
        "4212121121112121",
        "4212100000012121",
        "4212102322012121",
        "4212102HB2012121",
        "4212102Bb2012121",
        "4212102122012121",
        "4212100000012121",
        "4212111211212121",
        "3212232232232121",
        "3b11111111111111",
        "2HB1121121121bB1",
        "2111111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_machine_back() -> Image.Image:
    grid = [
        "5555555555555554",
        "5HB4434434434BH3",
        "5B111111111111b2",
        "5413323323323121",
        "54133HHHHHH33121",
        "5413H000000b3121",
        "5413H044340b3121",
        "5413H04EA40b3121",
        "5413H04EA40b3121",
        "5413H023220b3121",
        "5413b000000b3121",
        "54133bbbbbb33121",
        "5312322322322121",
        "4B111111111111b1",
        "3HB2232232232BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_pyrolytic_retort_top() -> Image.Image:
    grid = [
        "5555555555555554",
        "5HB4444444444BH3",
        "5B111111111111b2",
        "54133HHHHHH33121",
        "5413HWBBBBWb3121",
        "541HBooOOooBb121",
        "541HBokkkkoBb121",
        "541HBokkkkoBb121",
        "541HBokkkkoBb121",
        "541HBooAAooBb121",
        "5413bBBBBBBb3121",
        "54133bbbbbb33121",
        "5312222222222121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_pyrolytic_retort_front_frame(led: str, slit_a: str, slit_b: str, slit_c: str) -> Image.Image:
    grid = [
        "5555555555555554",
        f"5{led}B4444444444BH3",
        "5B111111111111b2",
        "5413HHHHHH333121",
        "5413H4444b3H3121",
        "5413H4332b3B3121",
        "5413H43W2b3b3121",
        "5413bbbbbb333121",
        f"5413k{slit_a * 6}k3121",
        "5413333333333121",
        f"5413k{slit_b * 6}k3121",
        "5413333333333121",
        f"5312k{slit_c * 6}k2121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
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
        "5555555555555554",
        f"5{led}B4444444444BH3",
        "5B111111111111b2",
        "541HBddddddbb121",
        f"541H{tank_rows[0]}b121",
        f"541H{tank_rows[1]}b121",
        f"541B{tank_rows[2]}b121",
        f"541B{tank_rows[3]}b121",
        f"541b{tank_rows[4]}b121",
        f"541b{tank_rows[5]}b121",
        "541BddddddddB121",
        "5413HBBBBBBb3121",
        "5312222222222121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_microbial_fermenter_textures() -> Tuple[Image.Image, Image.Image, Image.Image]:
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
                "sggLgggs",
                "SgELmggM",
                "gmLEEmEg",
                "mEEmLmmE",
                "emELmEem",
                "eEEmmEEe",
            ],
        ),
        make_microbial_fermenter_front_frame(
            "L",
            [
                "sggEgmgs",
                "SggLEggM",
                "gmELLmEg",
                "mELmEmmL",
                "eEEmmEem",
                "eEmLEEEe",
            ],
        ),
        make_microbial_fermenter_front_frame(
            "E",
            [
                "sggggLgs",
                "SgmLEggM",
                "gEEmmELg",
                "mEEELmEE",
                "eEmLEEEe",
                "emEEEmEe",
            ],
        ),
        make_microbial_fermenter_front_frame(
            "E",
            [
                "sggggEgs",
                "SgmELggM",
                "gEmLEEmg",
                "mELmmEEe",
                "emEEEmLE",
                "eEEmmEEe",
            ],
        ),
    ]
    emissive = make_emissive_mask(active_frames, {EM_2, EM_3, EM_4})
    return idle, stack_frames(active_frames), emissive


def make_hydroponic_bottom_frame(led: str, tank_rows: List[str]) -> Image.Image:
    assert len(tank_rows) == 6
    grid = [
        "5555555555555554",
        f"5{led}B4444444444BH3",
        "5B111111111111b2",
        "5413dddddddd3121",
        f"5413{tank_rows[0]}3121",
        f"5413{tank_rows[1]}3121",
        f"5413{tank_rows[2]}3121",
        f"5413{tank_rows[3]}3121",
        f"5413{tank_rows[4]}3121",
        f"5413{tank_rows[5]}3121",
        "5413BddddddB3121",
        "5413HBBBBBBb3121",
        "5312222222222121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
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
        "5555555555555554",
        f"5{led}B4444444444BH3",
        "5B111111111111b2",
        "5413dddddddd3121",
        f"5413s{lamp * 6}M3121",
        f"5413S{beam_a * 6}g3121",
        f"5413g{beam_b * 6}g3121",
        f"5413g{beam_b}e{plant_hi}g{plant_hi}eg3121",
        f"5413ge{plant_hi}mm{plant_hi}eg3121",
        f"5413gmm{plant_hi}m{plant_hi}mg3121",
        "5413emeemmee3121",
        "5413emememee3121",
        "5312dddddddd2121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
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
            hex_rgba("#86EFAC", 120),
            hex_rgba("#4ADE80", 90),
            hex_rgba("#FFFFFF", 230),
        },
    )
    return idle, stack_frames(active_frames), emissive


def make_nitrogen_fixer_side() -> Image.Image:
    grid = [
        "5555555555555554",
        "5HB4444444444BH3",
        "5B111111111111b2",
        "5413HHHHHHHH3121",
        "5413k444444k3121",
        "5413kcCIIICk3121",
        "5413k444444k3121",
        "5413k000000k3121",
        "5413k444444k3121",
        "5413k000000k3121",
        "5413k333333k3121",
        "5413bbbbbbbb3121",
        "5312222222222121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_nitrogen_fixer_front_frame(led: str, gauge_top: str, gauge_bot: str, fan_rows: List[str]) -> Image.Image:
    assert len(fan_rows) == 5
    grid = [
        "5555555555555554",
        f"5{led}B4444444444BH3",
        "5B111111111111b2",
        "5413HHHHH3333121",
        f"541H{fan_rows[0]}B3d{gauge_top}121",
        f"541H{fan_rows[1]}b3d{gauge_bot}121",
        f"541H{fan_rows[2]}b3dc121",
        f"541B{fan_rows[3]}b3dd121",
        f"541b{fan_rows[4]}b333121",
        "5413bbbbb3333121",
        "5413k444444k3121",
        "5413k000000k3121",
        "5312222222222121",
        "4B111111111111b1",
        "3HB2222222222BH1",
        "3222111111111110",
    ]
    return render_grid(grid, MACHINE_BASE_PAL)


def make_nitrogen_fixer_textures() -> Tuple[Image.Image, Image.Image, Image.Image]:
    idle = make_nitrogen_fixer_front_frame(
        "e",
        "d",
        "d",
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
            "C",
            "c",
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


def make_module_photosynthetic_unit() -> Image.Image:
    # Dark-steel MekaSuit module wafer with solar-emerald PV grid & gold/amber pins
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "e": EM_1,
        "m": EM_2,
        "E": EM_3,
        "L": EM_4,
        "a": AM_1,
        "A": AM_3,
        "G": AM_4,
        "B": AL_2,
        "H": AL_3,
    }
    grid = [
        "................",
        "....00000000....",
        "...0544444430...",
        "..054222222310..",
        "..042eLEeLE210..",
        "..042mEEmEE210..",
        "..042222222210..",
        "..042eLEeLE210..",
        "..042mEEmEE210..",
        "..032222222110..",
        "..03HBBBBBB110..",
        "...0211111110...",
        "....0G0G0G00....",
        "....0A0A0A0.....",
        ".....00000......",
        "................",
    ]
    return render_grid(grid, pal)


def make_module_myco_detox_unit() -> Image.Image:
    # Dark-steel MekaSuit module wafer with biochar filter core, emerald mycelial veins, alloy pins
    pal = {
        ".": T,
        "0": DS_0,
        "1": DS_1,
        "2": DS_2,
        "3": DS_3,
        "4": DS_4,
        "5": DS_5,
        "c": BC_1,
        "C": BC_3,
        "e": EM_1,
        "E": EM_3,
        "L": EM_4,
        "b": AL_1,
        "B": AL_2,
        "H": AL_3,
    }
    grid = [
        "................",
        ".....000000.....",
        "....0HBBBBb0....",
        "...0544444320...",
        "..054cCccCc310..",
        "..04cLEcELc210..",
        "..04ccEeEcc210..",
        "..04cCEeECc210..",
        "..04ccEeEcc210..",
        "..03cEcCcEc110..",
        "..032222222110..",
        "...0211111110...",
        "....0H0H0H00....",
        "....0b0b0b0.....",
        ".....00000......",
        "................",
    ]
    return render_grid(grid, pal)


# =============================================================================
# MOD BANNER (logo.png) & ICON (icon.png / pack.png)
# =============================================================================

def _draw_stencil_char(draw: ImageDraw.ImageDraw, ch: str, x: int, y: int, w: int, h: int, color: RGBA) -> None:
    """Crisp geometric stencil letterforms matching Mekanism's industrial banner typography."""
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
        # Stylized Mekanism green 'A' with diagonal stencil notch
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
    """Wide brushed-steel Mekanism-style banner (613x237 RGBA, transparent background)."""
    w, h = 613, 237
    mask_img = Image.new("RGBA", (w, h), T)
    draw = ImageDraw.Draw(mask_img)

    # Top row: MEKANISM (condensed stencil geometry)
    silver = hex_rgba("#F3F4F6")
    emerald = hex_rgba("#2EF59B")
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

    # Bottom subtitle: mathematically centered BIO-SYNTHESIS flanked by symmetric steel bars
    sub = "BIO-SYNTHESIS"
    widths = [11 if ch in ("I", "-") else 19 for ch in sub]
    gap = 4
    total_sub_w = sum(widths) + gap * (len(sub) - 1)
    sx = (w - total_sub_w) // 2
    bar_pad = 16
    draw.rectangle([8, 212, sx - bar_pad, 217], fill=hex_rgba("#D1D5DB"))
    draw.rectangle([sx + total_sub_w + bar_pad, 212, w - 8, 217], fill=hex_rgba("#D1D5DB"))

    for ch, cw in zip(sub, widths):
        col = hex_rgba("#2EF59B") if ch == "-" else hex_rgba("#E5E7EB")
        _draw_stencil_char(draw, ch, sx, 199, cw, 30, col)
        sx += cw + gap

    # Deterministic brushed-metal scratches & wear specks masked inside letterforms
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

    # Apply scratches/specks ONLY where mask alpha > 0
    alpha_mask = mask_img.split()[3]
    masked_overlay = Image.new("RGBA", (w, h), T)
    masked_overlay.paste(overlay, (0, 0), alpha_mask)
    final_img = Image.alpha_composite(mask_img, masked_overlay)

    # Classic Mekanism circular slotted screw heads on 'E' and 'I'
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


def generate_all() -> Tuple[List[Path], List[Path]]:
    written: List[Path] = []

    # 1. Static Phase 1 & Phase 2/3/4 blocks
    retort_idle, retort_active, retort_emissive = make_pyrolytic_retort_textures()
    ferm_idle, ferm_active, ferm_emissive = make_microbial_fermenter_textures()
    hydro_bot_idle, hydro_bot_active = make_hydroponic_bottom_textures()
    hydro_top_idle, hydro_top_active, hydro_top_emissive = make_hydroponic_top_textures()
    nitro_idle, nitro_active, nitro_emissive = make_nitrogen_fixer_textures()

    static_blocks = {
        "black_dirt.png": make_black_dirt(),
        "black_dirt_top.png": make_black_dirt_top(),
        "bioreactor_casing.png": make_bioreactor_casing(),
        "bioreactor_glass.png": make_bioreactor_glass(),
        "bioreactor_valve.png": make_bioreactor_valve(),
        "bioreactor_intake_valve.png": make_bioreactor_intake_valve(),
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

    # 2. Animated machine fronts & emissive masks (4-frame 16x64 + .png.mcmeta)
    animated_machines = {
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
    for fname, (img, ft) in animated_machines.items():
        out = BLOCK_DIR / fname
        save_png(img, out)
        save_mcmeta(BLOCK_DIR / f"{fname}.mcmeta", frametime=ft, interpolate=True)
        written.append(out)

    # 3. Animated fluid strips + .png.mcmeta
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

    # 4. Items (Phase 1 + MekaSuit modules)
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

    # 5. Mod banner & icons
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
                        uc = len(set(frame_im.get_flattened_data()))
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
