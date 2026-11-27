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

| Machine / Multiblock | Role |
| :--- | :--- |
| **Pyrolytic Retort** | Converts biomass and wood into **Activated Biochar** and **Wood Vinegar**. |
| **Microbial Fermenter** | Cultures **Microbial Inoculant** and **Liquid NPK** from organic feedstocks. |
| **Hydroponic Growth Chamber** | 1×2 tall cultivation unit powered by tiered **Spectrum Grow Bulbs** and **Liquid NPK** bonuses. |
| **Atmospheric Nitrogen Fixer** | Extracts ambient atmospheric nitrogen into **Ammonia** and **Humic Compost**. |
| **Myco-Bioreactor** (`3×3×3` – `7×7×7`) | Scalable hollow multiblock with **Mode A (Bio-Synthesis)** and **Mode B (Myco-Remediation)** for scrubbing chunk radiation or **Spent Nuclear Waste** into **Neutralized Ash**, **Polonium Pellets**, and **Plutonium Pellets**. |

---

## Spectrum Grow Bulbs (Official Mekanism Tier Palette)

| Tier | Color | Hex |
| :--- | :--- | :--- |
| **Basic** | Bright Green | `#5FFF7F` |
| **Advanced** | Dark Red | `#C9071F` |
| **Elite** | Aqua | `#30FFF9` |
| **Ultimate** | Purple | `#A460FF` |

---

## MekaSuit Modules & Fluids

- **MekaSuit Modules**: `Photosynthetic Unit` · `Myco-Detox Unit`
- **Fluids**: `Wood Vinegar` · `Microbial Inoculant` · `Liquid NPK` · `Bio-Resin`
- **Tools & Materials**: `Botanical Scanner` · `Biocarbon Alloy` · `Mycelial Fiber` · `Bio-Polymer Sheet` · `Nutrient Capsule`

---

- **Guia para Novos Jogadores:** consulte [GUIA_INICIANTES.md](GUIA_INICIANTES.md) para progressão passo a passo.
- **Documentação Técnica:** consulte [MOD_DOCUMENTATION.md](MOD_DOCUMENTATION.md).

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

The compiled `.jar` is output to `build/libs/mekanism_biosynthesis-1.21.1-1.0.0.jar`.
