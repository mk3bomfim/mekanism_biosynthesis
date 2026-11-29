// language: Java, file: BioConfig.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server configuration specification for Mekanism: Bio-Synthesis.
 */
public final class BioConfig {

    public static final ModConfigSpec SERVER_SPEC;

    public static final ModConfigSpec.IntValue PYROLYTIC_RETORT_FE_PER_TICK;
    public static final ModConfigSpec.IntValue PYROLYTIC_RETORT_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue MICROBIAL_FERMENTER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue MICROBIAL_FERMENTER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue HYDROPONIC_CHAMBER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue HYDROPONIC_CHAMBER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue NITROGEN_FIXER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue NITROGEN_FIXER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ADVANCED_PYROLYTIC_RETORT_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ADVANCED_PYROLYTIC_RETORT_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ADVANCED_MICROBIAL_FERMENTER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ADVANCED_MICROBIAL_FERMENTER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ADVANCED_HYDROPONIC_CHAMBER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ADVANCED_HYDROPONIC_CHAMBER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ADVANCED_NITROGEN_FIXER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ADVANCED_NITROGEN_FIXER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ELITE_PYROLYTIC_RETORT_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ELITE_PYROLYTIC_RETORT_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ELITE_MICROBIAL_FERMENTER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ELITE_MICROBIAL_FERMENTER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ELITE_HYDROPONIC_CHAMBER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ELITE_HYDROPONIC_CHAMBER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ELITE_NITROGEN_FIXER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ELITE_NITROGEN_FIXER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ULTIMATE_PYROLYTIC_RETORT_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ULTIMATE_PYROLYTIC_RETORT_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ULTIMATE_MICROBIAL_FERMENTER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ULTIMATE_MICROBIAL_FERMENTER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ULTIMATE_HYDROPONIC_CHAMBER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ULTIMATE_HYDROPONIC_CHAMBER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ULTIMATE_NITROGEN_FIXER_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ULTIMATE_NITROGEN_FIXER_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue BIOREACTOR_MODE_A_FE_PER_TICK;
    public static final ModConfigSpec.IntValue BIOREACTOR_MODE_B_FE_PER_TICK;

    public static final ModConfigSpec.IntValue BLACK_DIRT_TICK_MULTIPLIER;

    public static final ModConfigSpec.IntValue SYNGAS_BURN_TICKS;
    public static final ModConfigSpec.LongValue SYNGAS_ENERGY_DENSITY;
    public static final ModConfigSpec.IntValue ACTIVATED_BIOCHAR_BURN_TICKS;

    public static final ModConfigSpec.BooleanValue HYDROPONIC_ALLOW_MODDED_CROPS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> HYDROPONIC_CROP_WHITELIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> HYDROPONIC_CROP_BLACKLIST;

    public static final ModConfigSpec.IntValue BOTANICAL_SCANNER_CAPACITY;
    public static final ModConfigSpec.IntValue BOTANICAL_SCANNER_COST_PER_USE;
    public static final ModConfigSpec.IntValue NUTRIENT_CAPSULE_CAPACITY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Machine Energy Costs (FE/t) & Capacities (FE)").push("energy");
        PYROLYTIC_RETORT_FE_PER_TICK = builder
                .comment("Base FE/t consumed by the Pyrolytic Retort.")
                .defineInRange("pyrolyticRetortFePerTick", 60, 1, 100_000);
        PYROLYTIC_RETORT_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Pyrolytic Retort in FE.")
                .defineInRange("pyrolyticRetortEnergyCapacity", 40_000, 1_000, 10_000_000);
        MICROBIAL_FERMENTER_FE_PER_TICK = builder
                .comment("Base FE/t consumed by the Microbial Fermenter.")
                .defineInRange("microbialFermenterFePerTick", 40, 1, 100_000);
        MICROBIAL_FERMENTER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Microbial Fermenter in FE.")
                .defineInRange("microbialFermenterEnergyCapacity", 24_000, 1_000, 10_000_000);
        HYDROPONIC_CHAMBER_FE_PER_TICK = builder
                .comment("Base FE/t consumed by the Hydroponic Growth Chamber.")
                .defineInRange("hydroponicChamberFePerTick", 80, 1, 100_000);
        HYDROPONIC_CHAMBER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Hydroponic Growth Chamber in FE.")
                .defineInRange("hydroponicChamberEnergyCapacity", 64_000, 1_000, 10_000_000);
        NITROGEN_FIXER_FE_PER_TICK = builder
                .comment("Base FE/t consumed by the Atmospheric Nitrogen Fixer.")
                .defineInRange("nitrogenFixerFePerTick", 250, 1, 100_000);
        NITROGEN_FIXER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Atmospheric Nitrogen Fixer in FE.")
                .defineInRange("nitrogenFixerEnergyCapacity", 120_000, 1_000, 10_000_000);
        ADVANCED_PYROLYTIC_RETORT_FE_PER_TICK = builder
                .comment("Base FE/t per lane consumed by the Advanced Pyrolytic Retort.")
                .defineInRange("advancedPyrolyticRetortFePerTick", 180, 1, 100_000);
        ADVANCED_PYROLYTIC_RETORT_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Advanced Pyrolytic Retort in FE.")
                .defineInRange("advancedPyrolyticRetortEnergyCapacity", 120_000, 1_000, 10_000_000);
        ADVANCED_MICROBIAL_FERMENTER_FE_PER_TICK = builder
                .comment("Base FE/t per lane consumed by the Advanced Microbial Fermenter.")
                .defineInRange("advancedMicrobialFermenterFePerTick", 120, 1, 100_000);
        ADVANCED_MICROBIAL_FERMENTER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Advanced Microbial Fermenter in FE.")
                .defineInRange("advancedMicrobialFermenterEnergyCapacity", 72_000, 1_000, 10_000_000);
        ADVANCED_HYDROPONIC_CHAMBER_FE_PER_TICK = builder
                .comment("Base FE/t per active lane consumed by the Advanced Hydroponic Growth Chamber.")
                .defineInRange("advancedHydroponicChamberFePerTick", 240, 1, 100_000);
        ADVANCED_HYDROPONIC_CHAMBER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Advanced Hydroponic Growth Chamber in FE.")
                .defineInRange("advancedHydroponicChamberEnergyCapacity", 192_000, 1_000, 10_000_000);
        ADVANCED_NITROGEN_FIXER_FE_PER_TICK = builder
                .comment("Base FE/t consumed by the Advanced Atmospheric Nitrogen Fixer.")
                .defineInRange("advancedNitrogenFixerFePerTick", 750, 1, 100_000);
        ADVANCED_NITROGEN_FIXER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Advanced Atmospheric Nitrogen Fixer in FE.")
                .defineInRange("advancedNitrogenFixerEnergyCapacity", 360_000, 1_000, 10_000_000);
        ELITE_PYROLYTIC_RETORT_FE_PER_TICK = builder
                .comment("Base FE/t across all 5 lanes consumed by the Elite Pyrolytic Retort.")
                .defineInRange("elitePyrolyticRetortFePerTick", 300, 1, 100_000);
        ELITE_PYROLYTIC_RETORT_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Elite Pyrolytic Retort in FE.")
                .defineInRange("elitePyrolyticRetortEnergyCapacity", 250_000, 1_000, 10_000_000);
        ELITE_MICROBIAL_FERMENTER_FE_PER_TICK = builder
                .comment("Base FE/t across all 5 lanes consumed by the Elite Microbial Fermenter.")
                .defineInRange("eliteMicrobialFermenterFePerTick", 200, 1, 100_000);
        ELITE_MICROBIAL_FERMENTER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Elite Microbial Fermenter in FE.")
                .defineInRange("eliteMicrobialFermenterEnergyCapacity", 150_000, 1_000, 10_000_000);
        ELITE_HYDROPONIC_CHAMBER_FE_PER_TICK = builder
                .comment("Base FE/t across all 5 lanes consumed by the Elite Hydroponic Growth Chamber.")
                .defineInRange("eliteHydroponicChamberFePerTick", 400, 1, 100_000);
        ELITE_HYDROPONIC_CHAMBER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Elite Hydroponic Growth Chamber in FE.")
                .defineInRange("eliteHydroponicChamberEnergyCapacity", 400_000, 1_000, 10_000_000);
        ELITE_NITROGEN_FIXER_FE_PER_TICK = builder
                .comment("Base FE/t across all 5 cores consumed by the Elite Atmospheric Nitrogen Fixer.")
                .defineInRange("eliteNitrogenFixerFePerTick", 1_250, 1, 100_000);
        ELITE_NITROGEN_FIXER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Elite Atmospheric Nitrogen Fixer in FE.")
                .defineInRange("eliteNitrogenFixerEnergyCapacity", 600_000, 1_000, 10_000_000);
        ULTIMATE_PYROLYTIC_RETORT_FE_PER_TICK = builder
                .comment("Base FE/t across all 7 lanes consumed by the Ultimate Pyrolytic Retort.")
                .defineInRange("ultimatePyrolyticRetortFePerTick", 500, 1, 100_000);
        ULTIMATE_PYROLYTIC_RETORT_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Ultimate Pyrolytic Retort in FE.")
                .defineInRange("ultimatePyrolyticRetortEnergyCapacity", 500_000, 1_000, 10_000_000);
        ULTIMATE_MICROBIAL_FERMENTER_FE_PER_TICK = builder
                .comment("Base FE/t across all 7 lanes consumed by the Ultimate Microbial Fermenter.")
                .defineInRange("ultimateMicrobialFermenterFePerTick", 350, 1, 100_000);
        ULTIMATE_MICROBIAL_FERMENTER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Ultimate Microbial Fermenter in FE.")
                .defineInRange("ultimateMicrobialFermenterEnergyCapacity", 350_000, 1_000, 10_000_000);
        ULTIMATE_HYDROPONIC_CHAMBER_FE_PER_TICK = builder
                .comment("Base FE/t across all 7 lanes consumed by the Ultimate Hydroponic Growth Chamber.")
                .defineInRange("ultimateHydroponicChamberFePerTick", 700, 1, 100_000);
        ULTIMATE_HYDROPONIC_CHAMBER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Ultimate Hydroponic Growth Chamber in FE.")
                .defineInRange("ultimateHydroponicChamberEnergyCapacity", 800_000, 1_000, 10_000_000);
        ULTIMATE_NITROGEN_FIXER_FE_PER_TICK = builder
                .comment("Base FE/t across all 7 cores consumed by the Ultimate Atmospheric Nitrogen Fixer.")
                .defineInRange("ultimateNitrogenFixerFePerTick", 2_000, 1, 100_000);
        ULTIMATE_NITROGEN_FIXER_ENERGY_CAPACITY = builder
                .comment("Internal energy capacity of the Ultimate Atmospheric Nitrogen Fixer in FE.")
                .defineInRange("ultimateNitrogenFixerEnergyCapacity", 1_000_000, 1_000, 10_000_000);
        BIOREACTOR_MODE_A_FE_PER_TICK = builder
                .comment("FE/t consumed by the Myco-Bioreactor in Mode A (Bio-Synthesis).")
                .defineInRange("bioreactorModeAFePerTick", 400, 1, 1_000_000);
        BIOREACTOR_MODE_B_FE_PER_TICK = builder
                .comment("FE/t consumed by the Myco-Bioreactor in Mode B (Myco-Remediation).")
                .defineInRange("bioreactorModeBFePerTick", 800, 1, 1_000_000);
        builder.pop();

        builder.comment("Black Dirt Living Soil").push("black_dirt");
        BLACK_DIRT_TICK_MULTIPLIER = builder
                .comment("Random-tick growth multiplier applied to crops planted on Black Dirt.")
                .defineInRange("tickMultiplier", 3, 1, 16);
        builder.pop();

        builder.comment("Fuels & Syngas Burn Values").push("fuels");
        SYNGAS_BURN_TICKS = builder
                .comment("Ticks per mB of Syngas burned in a Gas-Burning Generator (burn rate = 2 mB/t at default).")
                .defineInRange("syngasBurnTicks", 1, 1, 200);
        SYNGAS_ENERGY_DENSITY = builder
                .comment("Energy density of Syngas in FE/mB.")
                .defineInRange("syngasEnergyDensity", 120L, 1L, 1_000_000L);
        ACTIVATED_BIOCHAR_BURN_TICKS = builder
                .comment("Furnace burn time in ticks for Activated Biochar.")
                .defineInRange("activatedBiocharBurnTicks", 3200, 1, 200_000);
        builder.pop();

        builder.comment("Hydroponic Growth Chamber Options").push("hydroponics");
        HYDROPONIC_ALLOW_MODDED_CROPS = builder
                .comment("Allow Ultimate Spectrum Grow Bulb to cultivate modded resource crops.")
                .define("allowModdedCrops", true);
        HYDROPONIC_CROP_WHITELIST = builder
                .comment("Explicitly whitelisted crop/seed item IDs (e.g. 'minecraft:wheat_seeds').")
                .defineList("cropWhitelist", List.of(), () -> "", entry -> entry instanceof String s && !s.isBlank());
        HYDROPONIC_CROP_BLACKLIST = builder
                .comment("Blacklisted crop/seed item IDs disallowed in the Hydroponic Growth Chamber.")
                .defineList("cropBlacklist", List.of(), () -> "", entry -> entry instanceof String s && !s.isBlank());
        builder.pop();

        builder.comment("Portable Equipment").push("equipment");
        BOTANICAL_SCANNER_CAPACITY = builder
                .comment("Internal energy capacity of the Botanical Scanner in FE.")
                .defineInRange("botanicalScannerCapacity", 50_000, 1_000, 10_000_000);
        BOTANICAL_SCANNER_COST_PER_USE = builder
                .comment("Energy consumed per Botanical Scanner scan in FE.")
                .defineInRange("botanicalScannerCostPerUse", 100, 0, 50_000);
        NUTRIENT_CAPSULE_CAPACITY = builder
                .comment("Fluid capacity of the Nutrient Paste Capsule in mB.")
                .defineInRange("nutrientCapsuleCapacity", 512_000, 1_000, 512_000);
        builder.pop();

        SERVER_SPEC = builder.build();
    }

    public static int getInt(ModConfigSpec.IntValue value) {
        return SERVER_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static long getLong(ModConfigSpec.LongValue value) {
        return SERVER_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static boolean getBoolean(ModConfigSpec.BooleanValue value) {
        return SERVER_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    private BioConfig() {
    }
}
