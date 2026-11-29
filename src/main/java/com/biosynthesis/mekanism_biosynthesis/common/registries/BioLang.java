// language: Java, file: BioLang.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import mekanism.api.text.ILangEntry;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

/**
 * Translation keys exposed to Mekanism BlockType builders, GUIs, and JEI categories.
 */
public enum BioLang implements ILangEntry {
    DESCRIPTION_PYROLYTIC_RETORT("description", "pyrolytic_retort"),
    DESCRIPTION_MICROBIAL_FERMENTER("description", "microbial_fermenter"),
    DESCRIPTION_HYDROPONIC_CHAMBER("description", "hydroponic_chamber"),
    DESCRIPTION_NITROGEN_FIXER("description", "nitrogen_fixer"),
    DESCRIPTION_ADVANCED_PYROLYTIC_RETORT("description", "advanced_pyrolytic_retort"),
    DESCRIPTION_ADVANCED_MICROBIAL_FERMENTER("description", "advanced_microbial_fermenter"),
    DESCRIPTION_ADVANCED_HYDROPONIC_CHAMBER("description", "advanced_hydroponic_chamber"),
    DESCRIPTION_ADVANCED_NITROGEN_FIXER("description", "advanced_nitrogen_fixer"),
    DESCRIPTION_ELITE_PYROLYTIC_RETORT("description", "elite_pyrolytic_retort"),
    DESCRIPTION_ELITE_MICROBIAL_FERMENTER("description", "elite_microbial_fermenter"),
    DESCRIPTION_ELITE_HYDROPONIC_CHAMBER("description", "elite_hydroponic_chamber"),
    DESCRIPTION_ELITE_NITROGEN_FIXER("description", "elite_nitrogen_fixer"),
    DESCRIPTION_ULTIMATE_PYROLYTIC_RETORT("description", "ultimate_pyrolytic_retort"),
    DESCRIPTION_ULTIMATE_MICROBIAL_FERMENTER("description", "ultimate_microbial_fermenter"),
    DESCRIPTION_ULTIMATE_HYDROPONIC_CHAMBER("description", "ultimate_hydroponic_chamber"),
    DESCRIPTION_ULTIMATE_NITROGEN_FIXER("description", "ultimate_nitrogen_fixer"),
    DESCRIPTION_BIOREACTOR_CASING("description", "bioreactor_casing"),
    DESCRIPTION_BIOREACTOR_GLASS("description", "bioreactor_glass"),
    DESCRIPTION_BIOREACTOR_VALVE("description", "bioreactor_valve"),
    DESCRIPTION_BIOREACTOR_INTAKE_VALVE("description", "bioreactor_intake_valve"),

    MYCO_BIOREACTOR("container", "myco_bioreactor"),

    JEI_PYROLYTIC_RETORT("jei", "pyrolytic_retort"),
    JEI_MICROBIAL_FERMENTER("jei", "microbial_fermenter"),
    JEI_HYDROPONIC_CHAMBER("jei", "hydroponic_chamber"),
    JEI_NITROGEN_FIXER("jei", "nitrogen_fixer"),
    JEI_MYCO_BIOREACTOR("jei", "myco_bioreactor"),

    GUI_TEMPERATURE("gui", "temperature"),
    GUI_HEAT_BONUS("gui", "heat_bonus"),
    GUI_AIR_EFFICIENCY("gui", "air_efficiency"),
    GUI_BULB_TIER("gui", "bulb_tier"),
    GUI_FERTILIZER_BONUS("gui", "fertilizer_bonus"),
    GUI_SECONDARY_CHANCE("gui", "secondary_chance"),
    GUI_CATALYST_NOT_CONSUMED("gui", "catalyst_not_consumed"),
    GUI_REQUIRE_AIR_FACE("gui", "require_air_face"),
    GUI_BIOREACTOR_MODE_SYNTHESIS("gui", "bioreactor_mode_synthesis"),
    GUI_BIOREACTOR_MODE_REMEDIATION("gui", "bioreactor_mode_remediation"),
    GUI_BIOREACTOR_STATS("gui", "bioreactor_stats"),
    GUI_AUTO_SORT("gui", "auto_sort"),
    GUI_CULTURE_MATURITY("gui", "culture_maturity"),
    GUI_NUTRIENT_RECYCLE("gui", "nutrient_recycle"),
    GUI_TURBO_COMPRESSOR("gui", "turbo_compressor"),
    GUI_THERMAL_OVERDRIVE("gui", "thermal_overdrive"),
    GUI_PARALLEL_LANES("gui", "parallel_lanes"),
    TOOLTIP_REQUIRES_BULB("tooltip", "requires_bulb"),
    MODULE_XRAY_RADIUS("module", "xray_radius"),
    MODULE_XRAY_RENDER_MODE("module", "xray_render_mode");

    private final String key;

    BioLang(String type, String path) {
        this.key = Util.makeDescriptionId(type, ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, path));
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
