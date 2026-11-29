# Changelog — Mekanism: Bio-Synthesis

All notable changes to **Mekanism: Bio-Synthesis** (`mekanism_biosynthesis`, Minecraft 1.21.1 / NeoForge + Mekanism 10.7) are documented in this file.

---

## [1.1.2] — MekaSuit X-Ray Scanner, Bioreactor Glass Fix & Nutrient Capsule Upgrade

### Added
- **MekaSuit `Bio-Optical X-Ray Scanner Unit` (`XRayScannerModule`, `XRayWorldRenderer`, `XRayScannerScreen`):**
  - Installable on the MekaSuit Helmet; renders through-walls colored wireframes and translucent fills using pure NeoForge/Minecraft rendering (`100–500 FE/t` scaled by radius).
  - Configurable in Mekanism's **Module Tweaker** (`Scan Radius`: `8–48` blocks, `Render Mode`: `Outline + Fill`, `Outline Only`, `Fill Only`).
  - Dedicated Search & Digital Miner-style Tag/Wildcard Filter UI (`G` keybind): search any block or ore from any mod, add exact tags (`c:ores`, `c:ores/diamond`) or wildcards (`*ore*`, `mekanism:*`), toggle filters, and customize highlight colors (`config/mekanism_biosynthesis_xray.json`).

### Fixed
- **Myco-Bioreactor Glass Interaction (`BioBlocks`):** `bioreactor_glass` now intercepts right-clicks when the multiblock is formed (except with wrenches/configurators) and opens the Bio Reactor GUI instead of placing held blocks onto layer 3.

### Changed
- **Nutrient Paste Capsule (`NutrientCapsuleItem`, `BioConfig`, `BioRecipeProvider`):** Increased fluid capacity from `8,000 mB` to `512,000 mB` and updated its crafting recipe to use Mekanism's `Canteen` as the base center ingredient.

---

## [1.1.1] — Tier 2–4 Model, VoxelShape & Renderer Polish

### Fixed
- **Tier 2–4 Model Z-Fighting & Coplanar Overlap (`BioBlockStateProvider`):**
  - Eliminated coplanar quad fighting and overlapping casing geometry across all 12 `Advanced`, `Elite`, and `Ultimate` machine models (`pyrolytic_retort`, `microbial_fermenter`, `hydroponic_chamber`, `nitrogen_fixer`), recessed inner backplates, normalized `bioreactor_glass` and lamp UVs, and added `.cullface` on flush outer faces.
  - Cut transparent hearth windows (`px 4..11, 5..11`) into `{advanced,elite,ultimate}_pyrolytic_front[_active].png` so the internal animated BER hearth renders cleanly without clipping.
- **VoxelShapes, Occlusion & `1x2x1` Bounding Delegation (`BioBlocks`, `BioBlockTypes`, `TileEntity*HydroponicChamber`):**
  - Added `.noOcclusion()` to all sculpted Tier 1–4 machines in `BioBlocks` to prevent adjacent face culling artifacts.
  - Added horizontally rotated `VoxelShape[4]` bounds (`EnumUtils.HORIZONTAL_DIRECTIONS` + `VoxelShapeUtils.setShape`) across `SINGLE_MACHINE_SHAPE`, per-tier machine shapes, and `HYDROPONIC_SHAPE`.
  - Tightened `isOffsetCapabilityDisabled` on `TileEntityHydroponicChamber` and `TileEntityTieredHydroponicChamber` so the `(0, 1, 0)` bounding block delegates only `Direction.UP` (and `null`) side capabilities.
- **BlockEntityRenderer Winding, Sprites & Clipping (`BioRenderUtil`, `RenderTiered*`):**
  - Fixed outward cube face winding and positive-Y UV orientation in `BioRenderUtil`, switched active glow passes to `RenderType.eyes` backed by a dedicated `16x16` `tier_glow_core.png` sprite, and aligned/clamped animated BER geometry across `RenderTieredPyrolyticRetort`, `RenderTieredMicrobialFermenter`, `RenderTieredHydroponicChamber` (with `pos.above()` idle light sampling), and `RenderTieredNitrogenFixer`.

### Changed
- **Distinct Tier 2 / Tier 3 / Tier 4 Silhouettes:** Added zero-overlap architectural details differentiating `Elite` (rear exhaust stacks, side cooling ribs, mid-height brace rails, intake fins) and `Ultimate` (upper cross-gantry bridges, front upper visors, crown fins) from `Advanced`.
- **Automated Verification:** Expanded the NeoForge GameTest suite to `26` automated server tests covering non-full rotated `VoxelShape`s, `.noOcclusion()`, top-only Hydroponic bounding delegation, and `Elite -> Ultimate` bounding preservation; bumped mod version to `1.21.1-1.1.1`.

---

## [1.1.0] — Ultimate Machine Tier

### Added
- **Ultimate Tier Machines (`#AB5AAF / #EC8DE2` Mekanism Ultimate Purple, `7` parallel lanes/cores, `100,000 mB / 100,000 L` tanks):**
  - `ultimate_pyrolytic_retort` (`500 FE/t`, `500,000 FE`, Heat Capacity `300.0`): Hyper-Thermal Overdrive above `500 K` granting up to `+150%` thermal speed and `+100%` (`2x`) **Wood Vinegar** & **Syngas** yield.
  - `ultimate_microbial_fermenter` (`350 FE/t`, `350,000 FE`): Symbiotic Continuous Culture activates at `>= 45%` maturity, saving `50%` input fluid, accelerating speed to `1.65x`, and quadrupling (`4x`) solid byproduct odds.
  - `ultimate_hydroponic_chamber` (`700 FE/t`, `800,000 FE`, `1x2x1`): Hepta-Rack renders and cultivates `7` simultaneous crops in staggered rows sharing `1` **Spectrum Grow Bulb**, `14` output slots, and `75%` closed-loop nutrient cycle recycling.
  - `ultimate_nitrogen_fixer` (`2,000 FE/t`, `1,000,000 FE`): 7-core quantum intake operating at `200%` enclosed up to `300%` open speed, generating bonus `1x Humic Compost` every `2` cycles.
- **Ultimate Purple Textures, BERs & Full `Basic -> Ultimate` Upgrade Chain:**
  - 16 new animated Mekanism 10.7 Ultimate Purple textures (`#52315C`–`#FFE4FC`) mapped to the same sculpted `neoforge:composite` 3D geometry and emissive `15/15` LEDs.
  - Upgraded `RenderTiered*` BlockEntityRenderers and `266 px` / `208 px` parallel GUIs with Auto-Sort, shaped crafting (`CIRCUITS_ULTIMATE` + `ALLOYS_ATOMIC`), and direct in-world upgrades from Elite using Mekanism's `Ultimate Tier Installer`.
- **Automated Verification & Refactor:**
  - Unified internal `FactoryTier` parameterization across `TileEntityTiered*`, `GuiTiered*`, and `RenderTiered*`.
  - Expanded NeoForge GameTest suite to `23` automated server tests covering Ultimate parallel processing and `Elite -> Ultimate` upgrade state preservation.

---

## [1.0.1] — Advanced & Elite Machine Tiers

### Added
- **Advanced Tier Machines (`#C9071F` Mekanism Dark Red, `3` parallel lanes/cores, `30,000 mB/L` tanks):**
  - `advanced_pyrolytic_retort` (`180 FE/t`, `120,000 FE`): Regenerative Overdrive above `500 K` granting up to `+50%` extra thermal speed and `+25%` bonus `Wood Vinegar` / `Syngas` recovery.
  - `advanced_microbial_fermenter` (`120 FE/t`, `72,000 FE`): Continuous Culture Matrix (`>= 75%` maturity saves `25%` input fluid, grants `+15%` speed, and `2x` solid byproduct odds) + Auto-Sort.
  - `advanced_hydroponic_chamber` (`240 FE/t`, `192,000 FE`, `1x2x1`): Triple-Rack cultivates `3` simultaneous crops sharing `1` `Spectrum Grow Bulb`, `6` output slots, and `25%` closed-loop nutrient cycle recycling.
  - `advanced_nitrogen_fixer` (`750 FE/t`, `360,000 FE`): 3-core Turbocharged Intake (`100%` enclosed baseline up to `200%` with 4 open faces) and bonus `1x Humic Compost` every `8` cycles.
- **Elite Tier Machines (`#2CB7BD / #2ADBE1` Mekanism Elite Cyan, `5` parallel lanes/cores, `50,000 mB/L` tanks):**
  - `elite_pyrolytic_retort` (`300 FE/t`, `250,000 FE`, Heat Capacity `200.0`): Plasma Regenerative Overdrive above `500 K` granting up to `+100%` thermal speed and `+50%` extra `Wood Vinegar` / `Syngas` yield.
  - `elite_microbial_fermenter` (`200 FE/t`, `150,000 FE`): Continuous Culture Matrix threshold lowered to `60%`, saving `40%` input fluid, boosting speed to `1.35x`, and tripling (`3x`) solid byproduct odds.
  - `elite_hydroponic_chamber` (`400 FE/t`, `400,000 FE`, `1x2x1`): Penta-Rack cultivates `5` crops simultaneously in quincunx formation sharing `1` `Spectrum Grow Bulb`, `10` output slots, and `50%` nutrient cycle recycling.
  - `elite_nitrogen_fixer` (`1,250 FE/t`, `600,000 FE`): 5-core pressurized intake running at `150%` enclosed up to `250%` open speed, generating bonus `1x Humic Compost` every `4` cycles.
- **3D Sculpted Models, Emissive Overlays & Real-Time BERs:**
  - Multi-part `neoforge:composite` 3D block models (`cutout` + fullbright `15/15` LED layers) across all `Advanced` and `Elite` variants.
  - Animated `BlockEntityRenderer`s (`RenderTieredPyrolyticRetort`, `RenderTieredMicrobialFermenter`, `RenderTieredHydroponicChamber`, `RenderTieredNitrogenFixer`).
- **In-World Mekanism Tier Installer Support & JEI Integration:**
  - Direct right-click in-world upgrades (`Basic -> Advanced -> Elite`) via Mekanism's `Advanced Tier Installer` and `Elite Tier Installer` preserving energy, fluids, chemicals, heat, inventory, side config, and Mekanism upgrades.
  - Shaped crafting recipes, Auto-Sort network packet (`BioToggleSortPacket`), parallel GUIs, and JEI category catalysts/click areas.
- **Automated Verification:**
  - Expanded NeoForge GameTest suite to `18` automated server tests covering both Advanced and Elite parallel lanes, unique mechanics, and Tier Installer state preservation.

### Changed
- Added automatic version property expansion (`minecraft_version`, `mod_version`) in `build.gradle` for `META-INF/neoforge.mods.toml` and bumped mod version to `1.21.1-1.0.1`.

---

## [1.0.0] — Initial Alpha Release
- Core Bio-Synthesis processing loop: `Pyrolytic Retort`, `Microbial Fermenter`, `Hydroponic Growth Chamber` (`1x2x1`), `Atmospheric Nitrogen Fixer`.
- `Black Dirt` universally compatible hydrated living soil (`3x` random-tick growth multiplier).
- Scalable `Myco-Bioreactor` hollow multiblock (`3x3x3` to `7x7x7`) with Mode A (`Bio-Synthesis`), Mode B (`Myco-Remediation`), CTM textures, spatial audio, and floating internal chamber renders.
- `Spectrum Grow Bulb`s (`Basic`, `Advanced`, `Elite`, `Ultimate`), `Botanical Scanner`, `Nutrient Capsule`, `Biocarbon Alloy`, `Mycelial Fiber`, `Bio-Polymer Sheet`, `Neutralized Ash`, and MekaSuit modules (`Photosynthetic Unit`, `Myco-Detox Unit`).
