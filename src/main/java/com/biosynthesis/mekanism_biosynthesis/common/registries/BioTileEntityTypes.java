// language: Java, file: BioTileEntityTypes.java, target: NeoForge 1.21.1 + Mekanism 10.7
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
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorIntakeValve;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorValve;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;

/**
 * Mekanism TileEntityType registrations with automatic side-config and multiblock capability wiring.
 */
public final class BioTileEntityTypes {

    public static final TileEntityTypeDeferredRegister TILE_ENTITY_TYPES =
            new TileEntityTypeDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final TileEntityTypeRegistryObject<TileEntityPyrolyticRetort> PYROLYTIC_RETORT =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.PYROLYTIC_RETORT, TileEntityPyrolyticRetort::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityMicrobialFermenter> MICROBIAL_FERMENTER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.MICROBIAL_FERMENTER, TileEntityMicrobialFermenter::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityHydroponicChamber> HYDROPONIC_CHAMBER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.HYDROPONIC_CHAMBER, TileEntityHydroponicChamber::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityNitrogenFixer> NITROGEN_FIXER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.NITROGEN_FIXER, TileEntityNitrogenFixer::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityAdvancedPyrolyticRetort> ADVANCED_PYROLYTIC_RETORT =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ADVANCED_PYROLYTIC_RETORT, TileEntityAdvancedPyrolyticRetort::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityAdvancedMicrobialFermenter> ADVANCED_MICROBIAL_FERMENTER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ADVANCED_MICROBIAL_FERMENTER, TileEntityAdvancedMicrobialFermenter::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityAdvancedHydroponicChamber> ADVANCED_HYDROPONIC_CHAMBER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER, TileEntityAdvancedHydroponicChamber::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityAdvancedNitrogenFixer> ADVANCED_NITROGEN_FIXER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ADVANCED_NITROGEN_FIXER, TileEntityAdvancedNitrogenFixer::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityElitePyrolyticRetort> ELITE_PYROLYTIC_RETORT =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ELITE_PYROLYTIC_RETORT, TileEntityElitePyrolyticRetort::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityEliteMicrobialFermenter> ELITE_MICROBIAL_FERMENTER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ELITE_MICROBIAL_FERMENTER, TileEntityEliteMicrobialFermenter::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityEliteHydroponicChamber> ELITE_HYDROPONIC_CHAMBER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ELITE_HYDROPONIC_CHAMBER, TileEntityEliteHydroponicChamber::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityEliteNitrogenFixer> ELITE_NITROGEN_FIXER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ELITE_NITROGEN_FIXER, TileEntityEliteNitrogenFixer::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityUltimatePyrolyticRetort> ULTIMATE_PYROLYTIC_RETORT =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ULTIMATE_PYROLYTIC_RETORT, TileEntityUltimatePyrolyticRetort::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityUltimateMicrobialFermenter> ULTIMATE_MICROBIAL_FERMENTER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER, TileEntityUltimateMicrobialFermenter::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityUltimateHydroponicChamber> ULTIMATE_HYDROPONIC_CHAMBER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER, TileEntityUltimateHydroponicChamber::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityUltimateNitrogenFixer> ULTIMATE_NITROGEN_FIXER =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.ULTIMATE_NITROGEN_FIXER, TileEntityUltimateNitrogenFixer::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIG_CARD)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityBioreactorCasing> BIOREACTOR_CASING =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.BIOREACTOR_CASING, TileEntityBioreactorCasing::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityBioreactorCasing> BIOREACTOR_GLASS =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.BIOREACTOR_GLASS, (pos, state) -> new TileEntityBioreactorCasing(BioBlocks.BIOREACTOR_GLASS, pos, state))
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityBioreactorValve> BIOREACTOR_VALVE =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.BIOREACTOR_VALVE, TileEntityBioreactorValve::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    public static final TileEntityTypeRegistryObject<TileEntityBioreactorIntakeValve> BIOREACTOR_INTAKE_VALVE =
            TILE_ENTITY_TYPES.mekBuilder(BioBlocks.BIOREACTOR_INTAKE_VALVE, TileEntityBioreactorIntakeValve::new)
                    .clientTicker(TileEntityMekanism::tickClient)
                    .serverTicker(TileEntityMekanism::tickServer)
                    .withSimple(Capabilities.CONFIGURABLE)
                    .build();

    private BioTileEntityTypes() {
    }
}
