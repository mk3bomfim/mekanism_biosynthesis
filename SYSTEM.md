# Mekanism: Bio-Synthesis — SYSTEM.md

## 1. Project Identity & Environment
- **Mod Name:** Mekanism: Bio-Synthesis
- **Mod ID:** `mekanism_biosynthesis`
- **Version:** `1.21.1-1.0.0` (`build/libs/mekanism_biosynthesis-1.21.1-1.0.0.jar`)
- **Base Package:** `com.biosynthesis.mekanism_biosynthesis`
- **Minecraft / Loader:** `1.21.1` / NeoForge `21.1.262` (`net.neoforged.moddev:2.0.141`)
- **Required / Optional Mods:** `mekanism` `10.7.19+`, `mekanismgenerators`, `jei` `19.76.1.481`, `jei_mekanism_multiblocks` `7.21`
- **Java 21 LTS:** `C:\Users\amadeus\AppData\Roaming\PrismLauncher\java\java-runtime-delta` (not on system `PATH`; set `JAVA_HOME` before running `./gradlew.bat`)
- **Gradle Memory Lock (`gradle.properties`):** `org.gradle.jvmargs=-Xmx4G`, `org.gradle.workers.max=4`
- **Verification Commands:**
  - `.\gradlew.bat runData --no-daemon`
  - `.\gradlew.bat build --no-daemon`
  - `.\gradlew.bat runGameTestServer --no-daemon` (8 `BioGameTests`)

---

## 2. Visual & Tier Palette Standards
### Bio-Industrial Core Palette (16×16 JAPPA, top-left lighting, zero random noise)
- **Dark Steel:** `#2B2E33` / `#34383F` / `#434850`
- **Brushed Alloy Trim:** `#6B7280` / `#9CA3AF` / `#4B5563`
- **Bioluminescent Emerald:** `#4ADE80` / `#86EFAC` / `#166534`
- **Nutrient Amber:** `#D97706` / `#FBBF24` / `#92400E`
- **Activated Biochar:** `#18181B` / `#3F3F46` / `#09090B`
- **Thermal Core Orange:** `#EA580C` / `#FB923C` / `#9A3412`
- **Borosilicate Glass:** `#CFE8F3` (~35% alpha) + `#FFFFFF` specular

### Official Mekanism Tier Palette (`BaseTier` / `EnumColor`)
- **Basic:** `#5FFF7F` / `#75FF89` (`BRIGHT_GREEN`)
- **Advanced:** `#C9071F` (`DARK_RED`)
- **Elite:** `#30FFF9` (`AQUA`)
- **Ultimate:** `#A460FF` (`PURPLE`)

---

## 3. Registered Content (`mekanism_biosynthesis:*`)
- **Creative Tab:** `main`
- **Blocks:** `black_dirt`, `bioreactor_casing`, `bioreactor_glass`, `bioreactor_valve`, `bioreactor_intake_valve`, `pyrolytic_retort`, `microbial_fermenter`, `hydroponic_chamber` (1×2×1), `nitrogen_fixer`
- **Items:** `activated_biochar`, `humic_compost`, `alloy_biocarbon`, `mycelial_fiber`, `bio_polymer_sheet`, `neutralized_ash`, `nutrient_capsule`, `botanical_scanner`, `spectrum_grow_bulb_{basic,advanced,elite,ultimate}`, `module_photosynthetic_unit`, `module_myco_detox_unit`
- **Fluids & Buckets:** `wood_vinegar`, `microbial_inoculant`, `liquid_npk`, `bio_resin`
- **Chemicals:** `syngas` (fuel), `ammonia`, `biochar` (infuse)
- **MekaSuit Modules:** `photosynthetic_unit` (Helmet/Chestplate, max 4), `myco_detox_unit` (Chestplate, max 1)
- **Sounds:** `pyrolytic_retort`, `microbial_fermenter`, `hydroponic_chamber`, `nitrogen_fixer`, `bioreactor`, `botanical_scanner`

---

## 4. Key Architecture Rules (Do Not Regress)
1. **Fluid Rendering:** Always keep `ClientRegistrationUtil.registerFluidExtensions(event, BioFluids.FLUIDS)` in `BioClient.java` (without it, `FluidSpriteCache` & `Jade` crash with NPE).
2. **1×2 Models:** Always specify explicit `.uvs(0, 0, 16, 16)` on elements above `y = 16` (`BioBlockStateProvider`).
3. **Mekanism Side-Config:** `TileComponentConfig.setupInputConfig(...)` defaults all sides to `DataType.NONE`; always set explicit `DataType` defaults on `RelativeSide`s.
4. **Activated Biochar Bootstrap:** Keep the traditional Mekanism `PRC` recipe (`8x Charcoal + 500 mB Water + 100 mB Oxygen -> 1x Activated Biochar`, 400t) so survival progression never soft-locks.
5. **Zero Per-Tick Allocations:** Cache recipes and `openSides` (`NitrogenFixer`) instead of scanning or allocating in `onUpdateServer()`.
