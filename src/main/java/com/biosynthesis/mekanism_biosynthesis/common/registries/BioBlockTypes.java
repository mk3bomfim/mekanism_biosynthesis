// language: Java, file: BioBlockTypes.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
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
import mekanism.api.Upgrade;
import mekanism.common.block.attribute.AttributeHasBounding;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.block.attribute.Attributes;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.BlockTypeTile.BlockTileBuilder;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.content.blocktype.Machine.MachineBuilder;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismSounds;
import mekanism.common.tier.FactoryTier;
import mekanism.common.util.EnumUtils;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import mekanism.common.util.VoxelShapeUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mekanism Machine and Multiblock BlockType definitions.
 */
public final class BioBlockTypes {

    private static final VoxelShape[] SINGLE_MACHINE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_PYROLYTIC_ADVANCED_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_PYROLYTIC_ELITE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_PYROLYTIC_ULTIMATE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_FERMENTER_ADVANCED_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_FERMENTER_ELITE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_FERMENTER_ULTIMATE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_NITROGEN_ADVANCED_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_NITROGEN_ELITE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] TIERED_NITROGEN_ULTIMATE_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];
    private static final VoxelShape[] HYDROPONIC_SHAPE = new VoxelShape[EnumUtils.HORIZONTAL_DIRECTIONS.length];

    static {
        VoxelShapeUtils.setShape(
                VoxelShapeUtils.combine(
                        Block.box(0, 0, 0, 16, 4, 16),
                        Block.box(0, 4, 0.75, 16, 16, 16)
                ),
                SINGLE_MACHINE_SHAPE
        );
        VoxelShape pyrolyticBase = VoxelShapeUtils.combine(
                Block.box(0, 0, 0, 16, 4, 16),
                Block.box(1.5, 4, 1.5, 14.5, 13.5, 15.5),
                Block.box(0, 5, 3, 1.5, 12.5, 13),
                Block.box(14.5, 5, 3, 16, 12.5, 13),
                Block.box(1.5, 13.5, 2, 3.5, 15.8, 14),
                Block.box(12.5, 13.5, 2, 14.5, 15.8, 14)
        );
        VoxelShapeUtils.setShape(pyrolyticBase, TIERED_PYROLYTIC_ADVANCED_SHAPE);
        VoxelShapeUtils.setShape(pyrolyticBase, TIERED_PYROLYTIC_ELITE_SHAPE);
        VoxelShapeUtils.setShape(pyrolyticBase, TIERED_PYROLYTIC_ULTIMATE_SHAPE);

        VoxelShape fermenterBase = VoxelShapeUtils.combine(
                Block.box(0, 0, 0, 16, 4, 16),
                Block.box(0.5, 4, 12.5, 15.5, 14, 16),
                Block.box(0.5, 4, 1.2, 15.5, 14, 2.2),
                Block.box(0.5, 4, 1.2, 2.5, 14, 3.2),
                Block.box(13.5, 4, 1.2, 15.5, 14, 3.2),
                Block.box(2.2, 4.5, 2.0, 13.8, 14, 12.5),
                Block.box(0.5, 14, 1.0, 15.5, 16, 16.0)
        );
        VoxelShapeUtils.setShape(fermenterBase, TIERED_FERMENTER_ADVANCED_SHAPE);
        VoxelShapeUtils.setShape(fermenterBase, TIERED_FERMENTER_ELITE_SHAPE);
        VoxelShapeUtils.setShape(fermenterBase, TIERED_FERMENTER_ULTIMATE_SHAPE);

        VoxelShape nitrogenBase = VoxelShapeUtils.combine(
                Block.box(0, 0, 0, 16, 4, 16),
                Block.box(0.5, 4, 1.5, 3.5, 14.0, 14.5),
                Block.box(12.5, 4, 1.5, 15.5, 14.0, 14.5),
                Block.box(3.5, 4, 12.5, 12.5, 14.0, 15.5),
                Block.box(3.8, 4, 1.5, 5.2, 14.0, 2.5),
                Block.box(10.8, 4, 1.5, 12.2, 14.0, 2.5),
                Block.box(1.0, 14.0, 1.5, 15.0, 16.0, 14.5)
        );
        VoxelShapeUtils.setShape(nitrogenBase, TIERED_NITROGEN_ADVANCED_SHAPE);
        VoxelShapeUtils.setShape(nitrogenBase, TIERED_NITROGEN_ELITE_SHAPE);
        VoxelShapeUtils.setShape(nitrogenBase, TIERED_NITROGEN_ULTIMATE_SHAPE);

        VoxelShapeUtils.setShape(
                VoxelShapeUtils.combine(
                        Block.box(0, 0, 0, 16, 16, 16),
                        Block.box(0, 16, 0, 2, 30, 2),
                        Block.box(14, 16, 0, 16, 30, 2),
                        Block.box(0, 16, 14, 2, 30, 16),
                        Block.box(14, 16, 14, 16, 30, 16),
                        Block.box(0.4, 16, 0.4, 15.6, 30, 15.6),
                        Block.box(0, 30, 0, 16, 32, 16)
                ),
                HYDROPONIC_SHAPE
        );
    }

    public static final Machine<TileEntityPyrolyticRetort> PYROLYTIC_RETORT = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.PYROLYTIC_RETORT, BioLang.DESCRIPTION_PYROLYTIC_RETORT)
            .withGui(() -> BioContainerTypes.PYROLYTIC_RETORT)
            .withSound(MekanismSounds.PRESSURIZED_REACTION_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.PYROLYTIC_RETORT_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.PYROLYTIC_RETORT_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.CHEMICAL,
                    TransmissionType.ENERGY,
                    TransmissionType.HEAT
            )
            .with(new AttributeTier<>(FactoryTier.BASIC), new AttributeUpgradeable(() -> BioBlocks.ADVANCED_PYROLYTIC_RETORT))
            .withCustomShape(SINGLE_MACHINE_SHAPE)
            .build();

    public static final Machine<TileEntityAdvancedPyrolyticRetort> ADVANCED_PYROLYTIC_RETORT = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ADVANCED_PYROLYTIC_RETORT, BioLang.DESCRIPTION_ADVANCED_PYROLYTIC_RETORT)
            .withGui(() -> BioContainerTypes.ADVANCED_PYROLYTIC_RETORT)
            .withSound(MekanismSounds.PRESSURIZED_REACTION_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_PYROLYTIC_RETORT_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_PYROLYTIC_RETORT_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.CHEMICAL,
                    TransmissionType.ENERGY,
                    TransmissionType.HEAT
            )
            .with(new AttributeTier<>(FactoryTier.ADVANCED), new AttributeUpgradeable(() -> BioBlocks.ELITE_PYROLYTIC_RETORT))
            .withCustomShape(TIERED_PYROLYTIC_ADVANCED_SHAPE)
            .build();

    public static final Machine<TileEntityElitePyrolyticRetort> ELITE_PYROLYTIC_RETORT = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ELITE_PYROLYTIC_RETORT, BioLang.DESCRIPTION_ELITE_PYROLYTIC_RETORT)
            .withGui(() -> BioContainerTypes.ELITE_PYROLYTIC_RETORT)
            .withSound(MekanismSounds.PRESSURIZED_REACTION_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_PYROLYTIC_RETORT_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_PYROLYTIC_RETORT_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.CHEMICAL,
                    TransmissionType.ENERGY,
                    TransmissionType.HEAT
            )
            .with(new AttributeTier<>(FactoryTier.ELITE), new AttributeUpgradeable(() -> BioBlocks.ULTIMATE_PYROLYTIC_RETORT))
            .withCustomShape(TIERED_PYROLYTIC_ELITE_SHAPE)
            .build();

    public static final Machine<TileEntityUltimatePyrolyticRetort> ULTIMATE_PYROLYTIC_RETORT = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ULTIMATE_PYROLYTIC_RETORT, BioLang.DESCRIPTION_ULTIMATE_PYROLYTIC_RETORT)
            .withGui(() -> BioContainerTypes.ULTIMATE_PYROLYTIC_RETORT)
            .withSound(MekanismSounds.PRESSURIZED_REACTION_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_PYROLYTIC_RETORT_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_PYROLYTIC_RETORT_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.CHEMICAL,
                    TransmissionType.ENERGY,
                    TransmissionType.HEAT
            )
            .with(new AttributeTier<>(FactoryTier.ULTIMATE))
            .withCustomShape(TIERED_PYROLYTIC_ULTIMATE_SHAPE)
            .build();

    public static final Machine<TileEntityMicrobialFermenter> MICROBIAL_FERMENTER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.MICROBIAL_FERMENTER, BioLang.DESCRIPTION_MICROBIAL_FERMENTER)
            .withGui(() -> BioContainerTypes.MICROBIAL_FERMENTER)
            .withSound(MekanismSounds.NUTRITIONAL_LIQUIFIER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.MICROBIAL_FERMENTER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.MICROBIAL_FERMENTER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.BASIC), new AttributeUpgradeable(() -> BioBlocks.ADVANCED_MICROBIAL_FERMENTER))
            .withCustomShape(SINGLE_MACHINE_SHAPE)
            .build();

    public static final Machine<TileEntityAdvancedMicrobialFermenter> ADVANCED_MICROBIAL_FERMENTER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ADVANCED_MICROBIAL_FERMENTER, BioLang.DESCRIPTION_ADVANCED_MICROBIAL_FERMENTER)
            .withGui(() -> BioContainerTypes.ADVANCED_MICROBIAL_FERMENTER)
            .withSound(MekanismSounds.NUTRITIONAL_LIQUIFIER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_MICROBIAL_FERMENTER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_MICROBIAL_FERMENTER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.ADVANCED), new AttributeUpgradeable(() -> BioBlocks.ELITE_MICROBIAL_FERMENTER))
            .withCustomShape(TIERED_FERMENTER_ADVANCED_SHAPE)
            .build();

    public static final Machine<TileEntityEliteMicrobialFermenter> ELITE_MICROBIAL_FERMENTER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ELITE_MICROBIAL_FERMENTER, BioLang.DESCRIPTION_ELITE_MICROBIAL_FERMENTER)
            .withGui(() -> BioContainerTypes.ELITE_MICROBIAL_FERMENTER)
            .withSound(MekanismSounds.NUTRITIONAL_LIQUIFIER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_MICROBIAL_FERMENTER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_MICROBIAL_FERMENTER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.ELITE), new AttributeUpgradeable(() -> BioBlocks.ULTIMATE_MICROBIAL_FERMENTER))
            .withCustomShape(TIERED_FERMENTER_ELITE_SHAPE)
            .build();

    public static final Machine<TileEntityUltimateMicrobialFermenter> ULTIMATE_MICROBIAL_FERMENTER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ULTIMATE_MICROBIAL_FERMENTER, BioLang.DESCRIPTION_ULTIMATE_MICROBIAL_FERMENTER)
            .withGui(() -> BioContainerTypes.ULTIMATE_MICROBIAL_FERMENTER)
            .withSound(MekanismSounds.NUTRITIONAL_LIQUIFIER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_MICROBIAL_FERMENTER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_MICROBIAL_FERMENTER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.ULTIMATE))
            .withCustomShape(TIERED_FERMENTER_ULTIMATE_SHAPE)
            .build();

    public static final Machine<TileEntityHydroponicChamber> HYDROPONIC_CHAMBER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.HYDROPONIC_CHAMBER, BioLang.DESCRIPTION_HYDROPONIC_CHAMBER)
            .withGui(() -> BioContainerTypes.HYDROPONIC_CHAMBER)
            .withSound(MekanismSounds.ENRICHMENT_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.HYDROPONIC_CHAMBER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.HYDROPONIC_CHAMBER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(AttributeHasBounding.ABOVE_ONLY, new AttributeTier<>(FactoryTier.BASIC), new AttributeUpgradeable(() -> BioBlocks.ADVANCED_HYDROPONIC_CHAMBER))
            .withCustomShape(HYDROPONIC_SHAPE)
            .build();

    public static final Machine<TileEntityAdvancedHydroponicChamber> ADVANCED_HYDROPONIC_CHAMBER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ADVANCED_HYDROPONIC_CHAMBER, BioLang.DESCRIPTION_ADVANCED_HYDROPONIC_CHAMBER)
            .withGui(() -> BioContainerTypes.ADVANCED_HYDROPONIC_CHAMBER)
            .withSound(MekanismSounds.ENRICHMENT_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_HYDROPONIC_CHAMBER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_HYDROPONIC_CHAMBER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(AttributeHasBounding.ABOVE_ONLY, new AttributeTier<>(FactoryTier.ADVANCED), new AttributeUpgradeable(() -> BioBlocks.ELITE_HYDROPONIC_CHAMBER))
            .withCustomShape(HYDROPONIC_SHAPE)
            .build();

    public static final Machine<TileEntityEliteHydroponicChamber> ELITE_HYDROPONIC_CHAMBER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ELITE_HYDROPONIC_CHAMBER, BioLang.DESCRIPTION_ELITE_HYDROPONIC_CHAMBER)
            .withGui(() -> BioContainerTypes.ELITE_HYDROPONIC_CHAMBER)
            .withSound(MekanismSounds.ENRICHMENT_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_HYDROPONIC_CHAMBER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_HYDROPONIC_CHAMBER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(AttributeHasBounding.ABOVE_ONLY, new AttributeTier<>(FactoryTier.ELITE), new AttributeUpgradeable(() -> BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER))
            .withCustomShape(HYDROPONIC_SHAPE)
            .build();

    public static final Machine<TileEntityUltimateHydroponicChamber> ULTIMATE_HYDROPONIC_CHAMBER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ULTIMATE_HYDROPONIC_CHAMBER, BioLang.DESCRIPTION_ULTIMATE_HYDROPONIC_CHAMBER)
            .withGui(() -> BioContainerTypes.ULTIMATE_HYDROPONIC_CHAMBER)
            .withSound(MekanismSounds.ENRICHMENT_CHAMBER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_HYDROPONIC_CHAMBER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_HYDROPONIC_CHAMBER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.ITEM,
                    TransmissionType.FLUID,
                    TransmissionType.ENERGY
            )
            .with(AttributeHasBounding.ABOVE_ONLY, new AttributeTier<>(FactoryTier.ULTIMATE))
            .withCustomShape(HYDROPONIC_SHAPE)
            .build();

    public static final Machine<TileEntityNitrogenFixer> NITROGEN_FIXER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.NITROGEN_FIXER, BioLang.DESCRIPTION_NITROGEN_FIXER)
            .withGui(() -> BioContainerTypes.NITROGEN_FIXER)
            .withSound(MekanismSounds.CHEMICAL_INFUSER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.NITROGEN_FIXER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.NITROGEN_FIXER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.CHEMICAL, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.CHEMICAL,
                    TransmissionType.ITEM,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.BASIC), new AttributeUpgradeable(() -> BioBlocks.ADVANCED_NITROGEN_FIXER))
            .withCustomShape(SINGLE_MACHINE_SHAPE)
            .build();

    public static final Machine<TileEntityAdvancedNitrogenFixer> ADVANCED_NITROGEN_FIXER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ADVANCED_NITROGEN_FIXER, BioLang.DESCRIPTION_ADVANCED_NITROGEN_FIXER)
            .withGui(() -> BioContainerTypes.ADVANCED_NITROGEN_FIXER)
            .withSound(MekanismSounds.CHEMICAL_INFUSER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_NITROGEN_FIXER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ADVANCED_NITROGEN_FIXER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.CHEMICAL, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.CHEMICAL,
                    TransmissionType.ITEM,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.ADVANCED), new AttributeUpgradeable(() -> BioBlocks.ELITE_NITROGEN_FIXER))
            .withCustomShape(TIERED_NITROGEN_ADVANCED_SHAPE)
            .build();

    public static final Machine<TileEntityEliteNitrogenFixer> ELITE_NITROGEN_FIXER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ELITE_NITROGEN_FIXER, BioLang.DESCRIPTION_ELITE_NITROGEN_FIXER)
            .withGui(() -> BioContainerTypes.ELITE_NITROGEN_FIXER)
            .withSound(MekanismSounds.CHEMICAL_INFUSER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_NITROGEN_FIXER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ELITE_NITROGEN_FIXER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.CHEMICAL, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.CHEMICAL,
                    TransmissionType.ITEM,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.ELITE), new AttributeUpgradeable(() -> BioBlocks.ULTIMATE_NITROGEN_FIXER))
            .withCustomShape(TIERED_NITROGEN_ELITE_SHAPE)
            .build();

    public static final Machine<TileEntityUltimateNitrogenFixer> ULTIMATE_NITROGEN_FIXER = MachineBuilder
            .createMachine(() -> BioTileEntityTypes.ULTIMATE_NITROGEN_FIXER, BioLang.DESCRIPTION_ULTIMATE_NITROGEN_FIXER)
            .withGui(() -> BioContainerTypes.ULTIMATE_NITROGEN_FIXER)
            .withSound(MekanismSounds.CHEMICAL_INFUSER)
            .withEnergyConfig(
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_NITROGEN_FIXER_FE_PER_TICK)),
                    () -> feToJoules(BioConfig.getInt(BioConfig.ULTIMATE_NITROGEN_FIXER_ENERGY_CAPACITY))
            )
            .withSupportedUpgrades(Upgrade.SPEED, Upgrade.ENERGY, Upgrade.CHEMICAL, Upgrade.MUFFLING)
            .withSideConfig(
                    TransmissionType.CHEMICAL,
                    TransmissionType.ITEM,
                    TransmissionType.ENERGY
            )
            .with(new AttributeTier<>(FactoryTier.ULTIMATE))
            .withCustomShape(TIERED_NITROGEN_ULTIMATE_SHAPE)
            .build();

    public static final BlockTypeTile<TileEntityBioreactorCasing> BIOREACTOR_CASING = BlockTileBuilder
            .createBlock(() -> BioTileEntityTypes.BIOREACTOR_CASING, BioLang.DESCRIPTION_BIOREACTOR_CASING)
            .withGui(() -> BioContainerTypes.MYCO_BIOREACTOR, BioLang.MYCO_BIOREACTOR)
            .withSound(MekanismSounds.SPS)
            .with(Attributes.INVENTORY, Attributes.COMPARATOR, Attributes.REDSTONE)
            .externalMultiblock()
            .build();

    public static final BlockTypeTile<TileEntityBioreactorCasing> BIOREACTOR_GLASS = BlockTileBuilder
            .createBlock(() -> BioTileEntityTypes.BIOREACTOR_GLASS, BioLang.DESCRIPTION_BIOREACTOR_GLASS)
            .withGui(() -> BioContainerTypes.MYCO_BIOREACTOR, BioLang.MYCO_BIOREACTOR)
            .withSound(MekanismSounds.SPS)
            .with(Attributes.INVENTORY)
            .externalMultiblock()
            .build();

    public static final BlockTypeTile<TileEntityBioreactorValve> BIOREACTOR_VALVE = BlockTileBuilder
            .createBlock(() -> BioTileEntityTypes.BIOREACTOR_VALVE, BioLang.DESCRIPTION_BIOREACTOR_VALVE)
            .withGui(() -> BioContainerTypes.MYCO_BIOREACTOR, BioLang.MYCO_BIOREACTOR)
            .withSound(MekanismSounds.SPS)
            .with(Attributes.INVENTORY, Attributes.COMPARATOR, Attributes.REDSTONE)
            .externalMultiblock()
            .build();

    public static final BlockTypeTile<TileEntityBioreactorIntakeValve> BIOREACTOR_INTAKE_VALVE = BlockTileBuilder
            .createBlock(() -> BioTileEntityTypes.BIOREACTOR_INTAKE_VALVE, BioLang.DESCRIPTION_BIOREACTOR_INTAKE_VALVE)
            .withGui(() -> BioContainerTypes.MYCO_BIOREACTOR, BioLang.MYCO_BIOREACTOR)
            .withSound(MekanismSounds.SPS)
            .with(Attributes.INVENTORY, Attributes.COMPARATOR, Attributes.REDSTONE)
            .externalMultiblock()
            .build();

    public static long feToJoules(long fe) {
        return EnergyUnit.FORGE_ENERGY.convertFrom(fe);
    }

    private BioBlockTypes() {
    }
}
