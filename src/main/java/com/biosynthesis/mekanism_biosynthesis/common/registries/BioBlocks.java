// language: Java, file: BioBlocks.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.content.block.BlackDirtBlock;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorCasing;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorIntakeValve;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorValve;
import mekanism.common.block.interfaces.IHasDescription;
import mekanism.common.block.prefab.BlockBasicMultiblock;
import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.block.prefab.BlockTileGlass;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import java.util.List;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

/**
 * Block and BlockItem registrations for Bio-Synthesis soils, machines, and multiblock components.
 */
public final class BioBlocks {

    public static final BlockDeferredRegister BLOCKS =
            new BlockDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final BlockRegistryObject<BlackDirtBlock, BlockItem> BLACK_DIRT = BLOCKS.register(
            "black_dirt",
            () -> new BlackDirtBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.8F)
                    .sound(SoundType.GRAVEL)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true))
    );

    public static final BlockRegistryObject<BlockBasicMultiblock<TileEntityBioreactorCasing>, ItemBlockTooltip<BlockBasicMultiblock<TileEntityBioreactorCasing>>> BIOREACTOR_CASING =
            BLOCKS.registerDetails(
                    "bioreactor_casing",
                    () -> new BlockBasicMultiblock<>(BioBlockTypes.BIOREACTOR_CASING, properties -> properties.mapColor(MapColor.METAL))
            );

    public static final BlockRegistryObject<BlockTileGlass<TileEntityBioreactorCasing, BlockTypeTile<TileEntityBioreactorCasing>>, ItemBlockTooltip<BlockTileGlass<TileEntityBioreactorCasing, BlockTypeTile<TileEntityBioreactorCasing>>>> BIOREACTOR_GLASS =
            BLOCKS.registerDetails(
                    "bioreactor_glass",
                    () -> new BlockTileGlass<>(BioBlockTypes.BIOREACTOR_GLASS)
            );

    public static final BlockRegistryObject<BlockBasicMultiblock<TileEntityBioreactorValve>, ItemBlockTooltip<BlockBasicMultiblock<TileEntityBioreactorValve>>> BIOREACTOR_VALVE =
            BLOCKS.registerDetails(
                    "bioreactor_valve",
                    () -> new BlockBasicMultiblock<>(BioBlockTypes.BIOREACTOR_VALVE, properties -> properties.mapColor(MapColor.METAL))
            );

    public static final BlockRegistryObject<BlockBasicMultiblock<TileEntityBioreactorIntakeValve>, ItemBlockTooltip<BlockBasicMultiblock<TileEntityBioreactorIntakeValve>>> BIOREACTOR_INTAKE_VALVE =
            BLOCKS.registerDetails(
                    "bioreactor_intake_valve",
                    () -> new BlockBasicMultiblock<>(BioBlockTypes.BIOREACTOR_INTAKE_VALVE, properties -> properties.mapColor(MapColor.METAL))
            );

    public static final BlockRegistryObject<BlockTileModel<TileEntityPyrolyticRetort, Machine<TileEntityPyrolyticRetort>>, ItemBlockTooltip<BlockTileModel<TileEntityPyrolyticRetort, Machine<TileEntityPyrolyticRetort>>>> PYROLYTIC_RETORT =
            registerSafeDetails(
                    "pyrolytic_retort",
                    () -> new BlockTileModel<>(BioBlockTypes.PYROLYTIC_RETORT, properties -> properties.mapColor(MapColor.METAL))
            );

    public static final BlockRegistryObject<BlockTileModel<TileEntityMicrobialFermenter, Machine<TileEntityMicrobialFermenter>>, ItemBlockTooltip<BlockTileModel<TileEntityMicrobialFermenter, Machine<TileEntityMicrobialFermenter>>>> MICROBIAL_FERMENTER =
            registerSafeDetails(
                    "microbial_fermenter",
                    () -> new BlockTileModel<>(BioBlockTypes.MICROBIAL_FERMENTER, properties -> properties.mapColor(MapColor.METAL))
            );

    public static final BlockRegistryObject<BlockTileModel<TileEntityHydroponicChamber, Machine<TileEntityHydroponicChamber>>, ItemBlockTooltip<BlockTileModel<TileEntityHydroponicChamber, Machine<TileEntityHydroponicChamber>>>> HYDROPONIC_CHAMBER =
            registerSafeDetails(
                    "hydroponic_chamber",
                    () -> new BlockTileModel<>(BioBlockTypes.HYDROPONIC_CHAMBER, properties -> properties.mapColor(MapColor.METAL).noOcclusion())
            );

    public static final BlockRegistryObject<BlockTileModel<TileEntityNitrogenFixer, Machine<TileEntityNitrogenFixer>>, ItemBlockTooltip<BlockTileModel<TileEntityNitrogenFixer, Machine<TileEntityNitrogenFixer>>>> NITROGEN_FIXER =
            registerSafeDetails(
                    "nitrogen_fixer",
                    () -> new BlockTileModel<>(BioBlockTypes.NITROGEN_FIXER, properties -> properties.mapColor(MapColor.METAL))
            );

    private static <B extends Block & IHasDescription> BlockRegistryObject<B, ItemBlockTooltip<B>> registerSafeDetails(String name, Supplier<B> blockSupplier) {
        return BLOCKS.register(name, blockSupplier, (block, props) -> new ItemBlockTooltip<>(block, true, props) {
            @Override
            protected void addDetails(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
                try {
                    super.addDetails(stack, context, tooltip, flag);
                } catch (IllegalArgumentException ignored) {
                    // Guard against missing Mekanism ContainerType item attachments when machine items carry block data
                }
            }
        });
    }

    private BioBlocks() {
    }
}
