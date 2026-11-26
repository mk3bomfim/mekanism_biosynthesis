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
    TOOLTIP_REQUIRES_BULB("tooltip", "requires_bulb");

    private final String key;

    BioLang(String type, String path) {
        this.key = Util.makeDescriptionId(type, ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, path));
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
