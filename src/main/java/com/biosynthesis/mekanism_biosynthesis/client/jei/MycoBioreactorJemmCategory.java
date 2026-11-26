// language: Java, file: MycoBioreactorJemmCategory.java, target: NeoForge 1.21.1 + JEMM 7.21
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockCategory;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockWidget;
import giselle.jei_mekanism_multiblocks.client.jei.ResultWidget;
import giselle.jei_mekanism_multiblocks.client.jei.category.ICostConsumer;
import giselle.jei_mekanism_multiblocks.common.util.VolumeTextHelper;
import java.util.function.Consumer;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Optional Just Enough Mekanism Multiblocks (JEMM) interactive dimension/cost/capacity category for the Myco-Bioreactor.
 */
public final class MycoBioreactorJemmCategory extends MultiblockCategory<MycoBioreactorJemmCategory.MycoBioreactorWidget> {

    public static final RecipeType<MycoBioreactorWidget> RECIPE_TYPE = MultiblockCategory.createRecipeType(
            ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor_multiblock"),
            MycoBioreactorWidget.class
    );

    public MycoBioreactorJemmCategory(IGuiHelper guiHelper) {
        super(
                guiHelper,
                RECIPE_TYPE,
                BioLang.MYCO_BIOREACTOR.translate(),
                new ItemStack(BioBlocks.BIOREACTOR_CASING)
        );
    }

    @Override
    protected void getRecipeCatalystItemStacks(Consumer<ItemStack> consumer) {
        super.getRecipeCatalystItemStacks(consumer);
        consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_CASING));
        consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_GLASS));
        consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_VALVE));
        consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_INTAKE_VALVE));
    }

    public static final class MycoBioreactorWidget extends MultiblockWidget {

        @Override
        protected void collectCost(ICostConsumer consumer) {
            super.collectCost(consumer);
            int edges = getEdgeBlocks();
            int sides = getSideBlocks();
            int valves = Math.min(1, sides);
            int intakes = Math.min(1, Math.max(0, sides - valves));
            int remainingSides = Math.max(0, sides - valves - intakes);

            int casings = edges + (isUseGlass() ? 0 : remainingSides);
            int glass = isUseGlass() ? remainingSides : 0;

            consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_CASING, casings));
            if (glass > 0) {
                consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_GLASS, glass));
            }
            if (valves > 0) {
                consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_VALVE, valves));
            }
            if (intakes > 0) {
                consumer.accept(new ItemStack(BioBlocks.BIOREACTOR_INTAKE_VALVE, intakes));
            }
        }

        @Override
        protected void collectResult(Consumer<AbstractWidget> consumer) {
            super.collectResult(consumer);
            int innerVol = getDimensionInnerVolume();
            long tankCap = (long) innerVol * MycoBioreactorMultiblockData.CAPACITY_PER_INTERIOR_BLOCK;
            int parallel = innerVol / 2 + 1;

            consumer.accept(new ResultWidget(
                    Component.literal("Fluid Tanks"),
                    VolumeTextHelper.formatMB(tankCap)
            ));
            consumer.accept(new ResultWidget(
                    Component.literal("Waste Tank"),
                    VolumeTextHelper.formatMB(tankCap)
            ));
            consumer.accept(new ResultWidget(
                    Component.literal("Parallel Ops"),
                    Component.literal(parallel + "x")
            ));
            consumer.accept(new ResultWidget(
                    Component.literal("Interior"),
                    Component.literal(innerVol + " blocks")
            ));
        }

        @Override
        public int getDimensionWidthMin() {
            return 3;
        }

        @Override
        public int getDimensionWidthMax() {
            return 7;
        }

        @Override
        public int getDimensionLengthMin() {
            return 3;
        }

        @Override
        public int getDimensionLengthMax() {
            return 7;
        }

        @Override
        public int getDimensionHeightMin() {
            return 3;
        }

        @Override
        public int getDimensionHeightMax() {
            return 7;
        }

        @Override
        public Block getGlassBlock() {
            return BioBlocks.BIOREACTOR_GLASS.get();
        }
    }
}
