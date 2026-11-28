// language: Java, file: BioContainerTypes.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityElitePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimatePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorCasing;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.impl.ContainerTypeDeferredRegister;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;

/**
 * Mekanism machine container/menu registrations.
 */
public final class BioContainerTypes {

    public static final ContainerTypeDeferredRegister CONTAINER_TYPES =
            new ContainerTypeDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityPyrolyticRetort>> PYROLYTIC_RETORT =
            CONTAINER_TYPES.register(BioBlocks.PYROLYTIC_RETORT, TileEntityPyrolyticRetort.class);

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityMicrobialFermenter>> MICROBIAL_FERMENTER =
            CONTAINER_TYPES.register(BioBlocks.MICROBIAL_FERMENTER, TileEntityMicrobialFermenter.class);

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityHydroponicChamber>> HYDROPONIC_CHAMBER =
            CONTAINER_TYPES.register(BioBlocks.HYDROPONIC_CHAMBER, TileEntityHydroponicChamber.class);

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityNitrogenFixer>> NITROGEN_FIXER =
            CONTAINER_TYPES.register(BioBlocks.NITROGEN_FIXER, TileEntityNitrogenFixer.class);

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityAdvancedPyrolyticRetort>> ADVANCED_PYROLYTIC_RETORT =
            CONTAINER_TYPES.custom(BioBlocks.ADVANCED_PYROLYTIC_RETORT, TileEntityAdvancedPyrolyticRetort.class)
                    .offset(0, 14)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityAdvancedMicrobialFermenter>> ADVANCED_MICROBIAL_FERMENTER =
            CONTAINER_TYPES.custom(BioBlocks.ADVANCED_MICROBIAL_FERMENTER, TileEntityAdvancedMicrobialFermenter.class)
                    .offset(0, 34)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityAdvancedHydroponicChamber>> ADVANCED_HYDROPONIC_CHAMBER =
            CONTAINER_TYPES.custom(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER, TileEntityAdvancedHydroponicChamber.class)
                    .offset(0, 26)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityAdvancedNitrogenFixer>> ADVANCED_NITROGEN_FIXER =
            CONTAINER_TYPES.custom(BioBlocks.ADVANCED_NITROGEN_FIXER, TileEntityAdvancedNitrogenFixer.class)
                    .offset(0, 12)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityElitePyrolyticRetort>> ELITE_PYROLYTIC_RETORT =
            CONTAINER_TYPES.custom(BioBlocks.ELITE_PYROLYTIC_RETORT, TileEntityElitePyrolyticRetort.class)
                    .offset(26, 14)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityEliteMicrobialFermenter>> ELITE_MICROBIAL_FERMENTER =
            CONTAINER_TYPES.custom(BioBlocks.ELITE_MICROBIAL_FERMENTER, TileEntityEliteMicrobialFermenter.class)
                    .offset(26, 34)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityEliteHydroponicChamber>> ELITE_HYDROPONIC_CHAMBER =
            CONTAINER_TYPES.custom(BioBlocks.ELITE_HYDROPONIC_CHAMBER, TileEntityEliteHydroponicChamber.class)
                    .offset(26, 26)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityEliteNitrogenFixer>> ELITE_NITROGEN_FIXER =
            CONTAINER_TYPES.custom(BioBlocks.ELITE_NITROGEN_FIXER, TileEntityEliteNitrogenFixer.class)
                    .offset(10, 24)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityUltimatePyrolyticRetort>> ULTIMATE_PYROLYTIC_RETORT =
            CONTAINER_TYPES.custom(BioBlocks.ULTIMATE_PYROLYTIC_RETORT, TileEntityUltimatePyrolyticRetort.class)
                    .offset(45, 14)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityUltimateMicrobialFermenter>> ULTIMATE_MICROBIAL_FERMENTER =
            CONTAINER_TYPES.custom(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER, TileEntityUltimateMicrobialFermenter.class)
                    .offset(45, 34)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityUltimateHydroponicChamber>> ULTIMATE_HYDROPONIC_CHAMBER =
            CONTAINER_TYPES.custom(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER, TileEntityUltimateHydroponicChamber.class)
                    .offset(45, 26)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityUltimateNitrogenFixer>> ULTIMATE_NITROGEN_FIXER =
            CONTAINER_TYPES.custom(BioBlocks.ULTIMATE_NITROGEN_FIXER, TileEntityUltimateNitrogenFixer.class)
                    .offset(16, 34)
                    .build();

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityBioreactorCasing>> MYCO_BIOREACTOR =
            CONTAINER_TYPES.register(BioBlocks.BIOREACTOR_CASING, TileEntityBioreactorCasing.class);

    private BioContainerTypes() {
    }
}
