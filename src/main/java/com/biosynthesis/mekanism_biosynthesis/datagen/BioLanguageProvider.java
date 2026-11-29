// language: Java, file: BioLanguageProvider.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioChemicals;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * English (en_us) localization provider for Phase 1 entries.
 */
public class BioLanguageProvider extends LanguageProvider {

    public BioLanguageProvider(PackOutput output) {
        super(output, MekaBioSynthesis.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + MekaBioSynthesis.MOD_ID + ".main", "Mekanism: Bio-Synthesis");

        // Blocks
        addBlock(BioBlocks.BLACK_DIRT, "Black Dirt");
        addBlock(BioBlocks.BIOREACTOR_CASING, "Myco-Bioreactor Casing");
        addBlock(BioBlocks.BIOREACTOR_GLASS, "Myco-Bioreactor Glass");
        addBlock(BioBlocks.BIOREACTOR_VALVE, "Myco-Bioreactor Valve");
        addBlock(BioBlocks.BIOREACTOR_INTAKE_VALVE, "Myco-Bioreactor Intake Valve");
        addBlock(BioBlocks.PYROLYTIC_RETORT, "Pyrolytic Retort");
        addBlock(BioBlocks.MICROBIAL_FERMENTER, "Microbial Fermenter");
        addBlock(BioBlocks.HYDROPONIC_CHAMBER, "Hydroponic Growth Chamber");
        addBlock(BioBlocks.NITROGEN_FIXER, "Atmospheric Nitrogen Fixer");
        addBlock(BioBlocks.ADVANCED_PYROLYTIC_RETORT, "Advanced Pyrolytic Retort");
        addBlock(BioBlocks.ADVANCED_MICROBIAL_FERMENTER, "Advanced Microbial Fermenter");
        addBlock(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER, "Advanced Hydroponic Growth Chamber");
        addBlock(BioBlocks.ADVANCED_NITROGEN_FIXER, "Advanced Atmospheric Nitrogen Fixer");
        addBlock(BioBlocks.ELITE_PYROLYTIC_RETORT, "Elite Pyrolytic Retort");
        addBlock(BioBlocks.ELITE_MICROBIAL_FERMENTER, "Elite Microbial Fermenter");
        addBlock(BioBlocks.ELITE_HYDROPONIC_CHAMBER, "Elite Hydroponic Growth Chamber");
        addBlock(BioBlocks.ELITE_NITROGEN_FIXER, "Elite Atmospheric Nitrogen Fixer");
        addBlock(BioBlocks.ULTIMATE_PYROLYTIC_RETORT, "Ultimate Pyrolytic Retort");
        addBlock(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER, "Ultimate Microbial Fermenter");
        addBlock(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER, "Ultimate Hydroponic Growth Chamber");
        addBlock(BioBlocks.ULTIMATE_NITROGEN_FIXER, "Ultimate Atmospheric Nitrogen Fixer");

        // Container titles (fallback for Mekanism/Vanilla container keys)
        add("container.mekanism_biosynthesis.pyrolytic_retort", "Pyrolytic Retort");
        add("container.mekanism_biosynthesis.microbial_fermenter", "Microbial Fermenter");
        add("container.mekanism_biosynthesis.hydroponic_chamber", "Hydroponic Growth Chamber");
        add("container.mekanism_biosynthesis.nitrogen_fixer", "Atmospheric Nitrogen Fixer");
        add("container.mekanism_biosynthesis.advanced_pyrolytic_retort", "Advanced Pyrolytic Retort");
        add("container.mekanism_biosynthesis.advanced_microbial_fermenter", "Advanced Microbial Fermenter");
        add("container.mekanism_biosynthesis.advanced_hydroponic_chamber", "Advanced Hydroponic Growth Chamber");
        add("container.mekanism_biosynthesis.advanced_nitrogen_fixer", "Advanced Atmospheric Nitrogen Fixer");
        add("container.mekanism_biosynthesis.elite_pyrolytic_retort", "Elite Pyrolytic Retort");
        add("container.mekanism_biosynthesis.elite_microbial_fermenter", "Elite Microbial Fermenter");
        add("container.mekanism_biosynthesis.elite_hydroponic_chamber", "Elite Hydroponic Growth Chamber");
        add("container.mekanism_biosynthesis.elite_nitrogen_fixer", "Elite Atmospheric Nitrogen Fixer");
        add("container.mekanism_biosynthesis.ultimate_pyrolytic_retort", "Ultimate Pyrolytic Retort");
        add("container.mekanism_biosynthesis.ultimate_microbial_fermenter", "Ultimate Microbial Fermenter");
        add("container.mekanism_biosynthesis.ultimate_hydroponic_chamber", "Ultimate Hydroponic Growth Chamber");
        add("container.mekanism_biosynthesis.ultimate_nitrogen_fixer", "Ultimate Atmospheric Nitrogen Fixer");

        // Items
        addItem(BioItems.ACTIVATED_BIOCHAR, "Activated Biochar");
        addItem(BioItems.HUMIC_COMPOST, "Humic Compost");
        addItem(BioItems.ALLOY_BIOCARBON, "Bio-Carbon Alloy");
        addItem(BioItems.MYCELIAL_FIBER, "Mycelial Fiber");
        addItem(BioItems.BIO_POLYMER_SHEET, "Bio-Polymer Sheet");
        addItem(BioItems.NEUTRALIZED_ASH, "Neutralized Ash");
        addItem(BioItems.NUTRIENT_CAPSULE, "Nutrient Paste Capsule");
        addItem(BioItems.BOTANICAL_SCANNER, "Botanical Scanner");
        addItem(BioItems.SPECTRUM_GROW_BULB_BASIC, "Basic Spectrum Grow Bulb");
        addItem(BioItems.SPECTRUM_GROW_BULB_ADVANCED, "Advanced Spectrum Grow Bulb");
        addItem(BioItems.SPECTRUM_GROW_BULB_ELITE, "Elite Spectrum Grow Bulb");
        addItem(BioItems.SPECTRUM_GROW_BULB_ULTIMATE, "Ultimate Spectrum Grow Bulb");

        // Fluids, Fluid Types, and Buckets
        addFluidTranslation(BioFluids.WOOD_VINEGAR.getTranslationKey(), BioFluids.WOOD_VINEGAR.getFluidType().getDescriptionId(), "Wood Vinegar");
        addItem(BioFluids.WOOD_VINEGAR.getBucket(), "Wood Vinegar Bucket");

        addFluidTranslation(BioFluids.MICROBIAL_INOCULANT.getTranslationKey(), BioFluids.MICROBIAL_INOCULANT.getFluidType().getDescriptionId(), "Microbial Inoculant");
        addItem(BioFluids.MICROBIAL_INOCULANT.getBucket(), "Microbial Inoculant Bucket");

        addFluidTranslation(BioFluids.LIQUID_NPK.getTranslationKey(), BioFluids.LIQUID_NPK.getFluidType().getDescriptionId(), "Liquid NPK Slurry");
        addItem(BioFluids.LIQUID_NPK.getBucket(), "Liquid NPK Slurry Bucket");

        addFluidTranslation(BioFluids.BIO_RESIN.getTranslationKey(), BioFluids.BIO_RESIN.getFluidType().getDescriptionId(), "Bio-Resin");
        addItem(BioFluids.BIO_RESIN.getBucket(), "Bio-Resin Bucket");

        // Chemicals
        add(BioChemicals.SYNGAS.getTranslationKey(), "Syngas");
        add(BioChemicals.AMMONIA.getTranslationKey(), "Ammonia");
        add(BioChemicals.BIOCHAR.getTranslationKey(), "Biochar");

        // Tooltips & Actionbar Messages
        add("tooltip.mekanism_biosynthesis.grow_bulb.yield", "Hydroponic Yield: %sx");
        add("tooltip.mekanism_biosynthesis.grow_bulb.tier.basic", "Supports Overworld crops & saplings");
        add("tooltip.mekanism_biosynthesis.grow_bulb.tier.advanced", "Unlocks Nether crops & fungi");
        add("tooltip.mekanism_biosynthesis.grow_bulb.tier.elite", "Unlocks Aquatic & Cave crops");
        add("tooltip.mekanism_biosynthesis.grow_bulb.tier.ultimate", "Unlocks End & modded resource crops");

        add("tooltip.mekanism_biosynthesis.scanner.energy", "Stored Energy: %s / %s FE");
        add("message.mekanism_biosynthesis.scanner.no_energy", "Botanical Scanner out of energy!");
        add("message.mekanism_biosynthesis.scanner.scan", "Crop: %s | Soil: %s | Radiation: %s Sv/h | Humidity: %s%%");
        add("message.mekanism_biosynthesis.scanner.ambient", "Radiation: %s Sv/h | Biome Humidity: %s%%");

        add("tooltip.mekanism_biosynthesis.nutrient_capsule.empty", "Empty (0 / %s mB)");
        add("tooltip.mekanism_biosynthesis.nutrient_capsule.filled", "%s: %s / %s mB");
        add("message.mekanism_biosynthesis.nutrient_capsule.empty", "Nutrient Capsule is empty!");
        add("tooltip.mekanism_biosynthesis.black_dirt.growth", "Growth Speed: %sx");
        add("tooltip.mekanism_biosynthesis.black_dirt.traits", "Permanently hydrated, trample-proof living soil for all plants");

        // Tags
        add("tag.item.mekanism.hdpe_sheets", "HDPE Sheets");
        add("tag.item.mekanism_biosynthesis.bioreactor_substrates", "Bioreactor Substrates");
        add("tag.fluid.mekanism_biosynthesis.bioreactor_fluids", "Bio-Synthesis Fluids");

        // Machine Descriptions, JEI Categories, and Machine GUI Strings
        add(BioLang.DESCRIPTION_PYROLYTIC_RETORT.getTranslationKey(),
                "Oxygen-free thermal decomposition chamber converting organic biomass into Activated Biochar, Wood Vinegar, and Syngas.");
        add(BioLang.DESCRIPTION_MICROBIAL_FERMENTER.getTranslationKey(),
                "Cultivates beneficial bacteria and fungi to produce microbial inoculants and nutrient slurries.");
        add(BioLang.DESCRIPTION_HYDROPONIC_CHAMBER.getTranslationKey(),
                "Closed-loop vertical cultivation chamber powered by Spectrum Grow Bulbs and nutrient fluids.");
        add(BioLang.DESCRIPTION_NITROGEN_FIXER.getTranslationKey(),
                "Haber-Bosch reactor fixing atmospheric nitrogen with Hydrogen into Ammonia.");
        add(BioLang.DESCRIPTION_ADVANCED_PYROLYTIC_RETORT.getTranslationKey(),
                "3-lane thermal retort featuring Regenerative Overdrive above 500 K (+50% max thermal speed, +25% gas & fluid yield).");
        add(BioLang.DESCRIPTION_ADVANCED_MICROBIAL_FERMENTER.getTranslationKey(),
                "3-lane bio-fermenter with Continuous Culture Matrix: builds maturity up to 100%, saving 25% fluid and doubling solid byproduct odds.");
        add(BioLang.DESCRIPTION_ADVANCED_HYDROPONIC_CHAMBER.getTranslationKey(),
                "Triple-rack 1x2 cultivation unit sharing 1 Spectrum Grow Bulb across 3 crops while recycling 25% of nutrient fluid cycles.");
        add(BioLang.DESCRIPTION_ADVANCED_NITROGEN_FIXER.getTranslationKey(),
                "3-core pressurized Haber-Bosch compressor with zero wall-occlusion penalty (100%-200% speed) and periodic Humic Compost recovery.");
        add(BioLang.DESCRIPTION_ELITE_PYROLYTIC_RETORT.getTranslationKey(),
                "5-lane thermal retort featuring plasma Regenerative Overdrive above 500 K (+100% max thermal speed, +50% gas & fluid yield).");
        add(BioLang.DESCRIPTION_ELITE_MICROBIAL_FERMENTER.getTranslationKey(),
                "5-lane bio-fermenter with Continuous Culture Matrix: reaches threshold at 60%, saving 40% fluid and tripling solid byproduct odds.");
        add(BioLang.DESCRIPTION_ELITE_HYDROPONIC_CHAMBER.getTranslationKey(),
                "Penta-rack 1x2 cultivation unit sharing 1 Spectrum Grow Bulb across 5 crops while recycling 50% of nutrient fluid cycles.");
        add(BioLang.DESCRIPTION_ELITE_NITROGEN_FIXER.getTranslationKey(),
                "5-core turbocharged Haber-Bosch compressor running at 150%-250% intake speed and producing 1x Humic Compost every 4 cycles.");
        add(BioLang.DESCRIPTION_ULTIMATE_PYROLYTIC_RETORT.getTranslationKey(),
                "7-lane thermal retort featuring hyper-thermal Overdrive above 500 K (+150% max thermal speed, +100% gas & fluid yield).");
        add(BioLang.DESCRIPTION_ULTIMATE_MICROBIAL_FERMENTER.getTranslationKey(),
                "7-lane bio-fermenter with Symbiotic Culture Matrix: activates at 45%, saving 50% fluid and quadrupling solid byproduct odds.");
        add(BioLang.DESCRIPTION_ULTIMATE_HYDROPONIC_CHAMBER.getTranslationKey(),
                "Hepta-rack 1x2 cultivation unit sharing 1 Spectrum Grow Bulb across 7 crops while recycling 75% of nutrient fluid cycles.");
        add(BioLang.DESCRIPTION_ULTIMATE_NITROGEN_FIXER.getTranslationKey(),
                "7-core quantum Haber-Bosch compressor running at 200%-300% intake speed and producing 1x Humic Compost every 2 cycles.");

        add(BioLang.JEI_PYROLYTIC_RETORT.getTranslationKey(), "Pyrolytic Retort");
        add(BioLang.JEI_MICROBIAL_FERMENTER.getTranslationKey(), "Microbial Fermenter");
        add(BioLang.JEI_HYDROPONIC_CHAMBER.getTranslationKey(), "Hydroponic Growth");
        add(BioLang.JEI_NITROGEN_FIXER.getTranslationKey(), "Nitrogen Fixation");

        add(BioLang.GUI_TEMPERATURE.getTranslationKey(), "Temp: %s");
        add(BioLang.GUI_HEAT_BONUS.getTranslationKey(), "Speed: %sx | FE Cost: %s%%");
        add(BioLang.GUI_AIR_EFFICIENCY.getTranslationKey(), "Air Intake: %s%%");
        add(BioLang.GUI_BULB_TIER.getTranslationKey(), "Bulb: %s (%sx Yield)");
        add(BioLang.GUI_FERTILIZER_BONUS.getTranslationKey(), "NPK Boost: 4x Speed, 2x Yield");
        add(BioLang.GUI_SECONDARY_CHANCE.getTranslationKey(), "Byproduct Chance: %s%%");
        add(BioLang.GUI_CATALYST_NOT_CONSUMED.getTranslationKey(), "Seed catalyst (not consumed)");
        add(BioLang.GUI_REQUIRE_AIR_FACE.getTranslationKey(), "Blocked: Requires open air face");
        add(BioLang.TOOLTIP_REQUIRES_BULB.getTranslationKey(), "Requires %s+ Spectrum Grow Bulb");
        add(BioLang.GUI_AUTO_SORT.getTranslationKey(), "Sort");
        add(BioLang.GUI_CULTURE_MATURITY.getTranslationKey(), "Culture Maturity: %s%% (%s)");
        add(BioLang.GUI_NUTRIENT_RECYCLE.getTranslationKey(), "Yield: %s | Recycled: %s");
        add(BioLang.GUI_TURBO_COMPRESSOR.getTranslationKey(), "Intake: %s%% (%s Open) | Compost: %s");
        add(BioLang.GUI_THERMAL_OVERDRIVE.getTranslationKey(), "Overdrive: %s");
        add(BioLang.GUI_PARALLEL_LANES.getTranslationKey(), "Parallel Lanes: %s");

        // Phase 4 Multiblock
        add(BioLang.MYCO_BIOREACTOR.getTranslationKey(), "Myco-Bioreactor");
        add(BioLang.JEI_MYCO_BIOREACTOR.getTranslationKey(), "Myco-Bioreactor");
        add(BioLang.DESCRIPTION_BIOREACTOR_CASING.getTranslationKey(),
                "Reinforced bio-containment frame for the Myco-Bioreactor multiblock.");
        add(BioLang.DESCRIPTION_BIOREACTOR_GLASS.getTranslationKey(),
                "Borosilicate viewing wall displaying internal mycelial cultivation.");
        add(BioLang.DESCRIPTION_BIOREACTOR_VALVE.getTranslationKey(),
                "Multiblock I/O port transferring items, fluids, chemicals, and energy.");
        add(BioLang.DESCRIPTION_BIOREACTOR_INTAKE_VALVE.getTranslationKey(),
                "Radiation scrubber intake port drawing ambient chunk radiation during Myco-Remediation.");
        add(BioLang.GUI_BIOREACTOR_MODE_SYNTHESIS.getTranslationKey(), "Mode A: Bio-Synthesis");
        add(BioLang.GUI_BIOREACTOR_MODE_REMEDIATION.getTranslationKey(), "Mode B: Myco-Remediation");
        add(BioLang.GUI_BIOREACTOR_STATS.getTranslationKey(), "Vol: %s | Parallel: %sx | Cap: %s mB");

        // Phase 4 MekaSuit Modules (ItemModule.getDescriptionId() resolves to module.<modid>.<name>)
        addItem(BioItems.MODULE_PHOTOSYNTHETIC_UNIT, "Photosynthetic Plating Unit");
        add("description." + MekaBioSynthesis.MOD_ID + ".photosynthetic_unit",
                "Recharges MekaSuit armor in sunlight (+50 FE/t per unit) and boosts health regeneration on Grass or Black Dirt.");

        addItem(BioItems.MODULE_MYCO_DETOX_UNIT, "Myco-Detoxification Unit");
        add("description." + MekaBioSynthesis.MOD_ID + ".myco_detox_unit",
                "Consumes FE and Microbial Inoculant to scrub player radiation dosage during nuclear emergencies.");
        addItem(BioItems.MODULE_XRAY_SCANNER_UNIT, "Bio-Optical X-Ray Scanner Unit");
        add("description." + MekaBioSynthesis.MOD_ID + ".xray_scanner_unit",
                "Highlights selected ores and blocks from any mod through terrain with configurable radius and render mode.");
        add(BioLang.MODULE_XRAY_RADIUS.getTranslationKey(), "Scan Radius");
        add(BioLang.MODULE_XRAY_RENDER_MODE.getTranslationKey(), "Render Mode");
        add("key.categories.mekanism_biosynthesis", "Mekanism: Bio-Synthesis");
        add("key.mekanism_biosynthesis.xray_scanner", "Open X-Ray Block/Ore Search");
        add("screen.mekanism_biosynthesis.xray_scanner", "Bio-Optical X-Ray Scanner");
        add("screen.mekanism_biosynthesis.xray_scanner.search_hint", "Search ore, block, or modid:name...");

        // Sound Subtitles
        add("sound.mekanism_biosynthesis.pyrolytic_retort", "Pyrolytic Retort decomposes biomass");
        add("sound.mekanism_biosynthesis.microbial_fermenter", "Microbial Fermenter churns");
        add("sound.mekanism_biosynthesis.hydroponic_chamber", "Hydroponic Chamber hums");
        add("sound.mekanism_biosynthesis.nitrogen_fixer", "Atmospheric Nitrogen Fixer pressurizes");
        add("sound.mekanism_biosynthesis.bioreactor", "Myco-Bioreactor pulses");
        add("sound.mekanism_biosynthesis.botanical_scanner", "Botanical Scanner pings");
    }

    private void addFluidTranslation(String fluidKey, String fluidTypeKey, String displayName) {
        add(fluidKey, displayName);
        if (!fluidTypeKey.equals(fluidKey)) {
            add(fluidTypeKey, displayName);
        }
    }
}
