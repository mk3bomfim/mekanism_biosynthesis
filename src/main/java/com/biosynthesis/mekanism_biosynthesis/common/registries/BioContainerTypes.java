// language: Java, file: BioContainerTypes.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityPyrolyticRetort;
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

    public static final ContainerTypeRegistryObject<MekanismTileContainer<TileEntityBioreactorCasing>> MYCO_BIOREACTOR =
            CONTAINER_TYPES.register(BioBlocks.BIOREACTOR_CASING, TileEntityBioreactorCasing.class);

    private BioContainerTypes() {
    }
}
