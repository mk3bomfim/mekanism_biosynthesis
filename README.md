<p align="center">
  <img src="src/main/resources/logo.png" alt="Mekanism: Bio-Synthesis" width="480" />
</p>

<h1 align="center">Mekanism: Bio-Synthesis</h1>

<p align="center">
  <strong>Bio-industrial processing, myco-remediation, and hydroponic automation for Minecraft 1.21.1 (NeoForge + Mekanism 10.7).</strong>
</p>

---

## Overview

**Mekanism: Bio-Synthesis** (`mekanism_biosynthesis`) extends Mekanism's industrial tech tree with closed-loop organic chemistry, atmospheric nitrogen fixation, tiered hydroponic cultivation, and a scalable **Myco-Bioreactor** multiblock capable of both **Bio-Synthesis** and **Nuclear Myco-Remediation**.

---

## Machinery & Multiblocks

| Machine / Multiblock | Role | Tiers |
| :--- | :--- | :--- |
| **Pyrolytic Retort** | Converts biomass and wood into **Activated Biochar**, **Wood Vinegar**, and **Syngas** with thermal overdrive bonuses. | `Basic` (`1`) · `Advanced` (`3`) · `Elite` (`5`) · `Ultimate` (`7`) |
| **Microbial Fermenter** | Cultures **Microbial Inoculant** and **Liquid NPK Slurry** with Continuous Culture Maturity scaling. | `Basic` (`1`) · `Advanced` (`3`) · `Elite` (`5`) · `Ultimate` (`7`) |
| **Hydroponic Growth Chamber** | 1×2 tall universal cultivation unit powered by **Spectrum Grow Bulbs** and **Liquid NPK** with closed-loop recycling. | `Basic` (`1`) · `Advanced` (`3`) · `Elite` (`5`) · `Ultimate` (`7`) |
| **Atmospheric Nitrogen Fixer** | Fixes ambient atmospheric nitrogen with Hydrogen into **Ammonia** and bonus **Humic Compost**. | `Basic` (`1`) · `Advanced` (`3`) · `Elite` (`5`) · `Ultimate` (`7`) |
| **Myco-Bioreactor** (`3×3×3` – `7×7×7`) | Scalable hollow multiblock with **Mode A (Bio-Synthesis)** and **Mode B (Myco-Remediation)** for scrubbing chunk radiation or **Spent Nuclear Waste** into **Neutralized Ash**, **Polonium Pellets**, and **Plutonium Pellets**. | Multiblock |

> **In-World Upgrades:** Right-click any machine with Mekanism's **Advanced**, **Elite**, or **Ultimate Tier Installer** to upgrade in place (`Basic -> Advanced -> Elite -> Ultimate`) while preserving fluids, gases, heat, inventories, and upgrades.

---

## Spectrum Grow Bulbs & Machine Tiers (Mekanism 10.7 Palette)

| Tier | Color | Hex | Machines / Bulbs |
| :--- | :--- | :--- | :--- |
| **Basic** | Bright Green | `#5FFF7F` | Base machines (`1` lane) · `Basic Spectrum Grow Bulb` |
| **Advanced** | Dark Red | `#C9071F` | `3` parallel lanes · `30,000 mB/L` · `Advanced Spectrum Grow Bulb` |
| **Elite** | Aqua / Cyan | `#2CB7BD` / `#30FFF9` | `5` parallel lanes · `50,000 mB/L` · `Elite Spectrum Grow Bulb` |
| **Ultimate** | Purple | `#AB5AAF` / `#A460FF` | `7` parallel lanes · `100,000 mB/L` · `Ultimate Spectrum Grow Bulb` |

---

## MekaSuit Modules & Fluids

- **MekaSuit Modules**: `Photosynthetic Unit` · `Myco-Detox Unit`
- **Fluids**: `Wood Vinegar` · `Microbial Inoculant` · `Liquid NPK` · `Bio-Resin`
- **Tools & Materials**: `Botanical Scanner` · `Biocarbon Alloy` · `Mycelial Fiber` · `Bio-Polymer Sheet` · `Nutrient Capsule`

---

- **Guia para Novos Jogadores:** consulte [GUIA_INICIANTES.md](GUIA_INICIANTES.md) para progressão passo a passo.
- **Documentação Técnica:** consulte [MOD_DOCUMENTATION.md](MOD_DOCUMENTATION.md).
- **Histórico de Versões:** consulte [CHANGELOG.md](CHANGELOG.md).

---

## Building from Source

Requires **Java 21 LTS**:

```powershell
# Windows (runs datagen, compiles and packages the mod jar)
.\build_mod.bat
```

Or manually with Gradle:

```powershell
.\gradlew.bat runData build runGameTestServer --no-daemon
```

The compiled `.jar` is output to `build/libs/mekanism_biosynthesis-1.21.1-1.1.1.jar`.
