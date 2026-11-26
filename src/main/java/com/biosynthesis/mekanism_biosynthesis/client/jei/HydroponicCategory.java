// language: Java, file: HydroponicCategory.java, target: NeoForge 1.21.1 + JEI 19.76
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * JEI recipe category for the Hydroponic Growth Chamber.
 */
public final class HydroponicCategory implements IRecipeCategory<RecipeHolder<HydroponicRecipe>> {

    private static final int WIDTH = 160;
    private static final int HEIGHT = 68;

    private static final int FLUID_X = 32;
    private static final int TANK_Y = 8;
    private static final int TANK_W = 16;
    private static final int TANK_H = 40;

    private final IDrawable icon;

    public HydroponicCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BioBlocks.HYDROPONIC_CHAMBER));
    }

    @Override
    public RecipeType<RecipeHolder<HydroponicRecipe>> getRecipeType() {
        return BioJeiPlugin.HYDROPONIC_TYPE;
    }

    @Override
    public Component getTitle() {
        return BioLang.JEI_HYDROPONIC_CHAMBER.translate();
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(RecipeHolder<HydroponicRecipe> recipeHolder) {
        return recipeHolder.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<HydroponicRecipe> recipeHolder, IFocusGroup focuses) {
        HydroponicRecipe recipe = recipeHolder.value();

        builder.addSlot(RecipeIngredientRole.CATALYST, 8, 8)
                .setStandardSlotBackground()
                .addIngredients(recipe.getSeed())
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        BioLang.GUI_CATALYST_NOT_CONSUMED.translate().withStyle(ChatFormatting.AQUA)
                ));

        List<ItemStack> compatibleBulbs = getCompatibleBulbs(recipe.getMinTier());
        String tierDisplay = formatTierName(recipe.getMinTier());
        builder.addSlot(RecipeIngredientRole.CATALYST, 8, 30)
                .setStandardSlotBackground()
                .addItemStacks(compatibleBulbs)
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        BioLang.TOOLTIP_REQUIRES_BULB.translate(tierDisplay).withStyle(ChatFormatting.GOLD)
                ));

        FluidStack waterOption = new FluidStack(Fluids.WATER, 250);
        FluidStack npkOption = BioFluids.LIQUID_NPK.asStack(100);
        builder.addSlot(RecipeIngredientRole.INPUT, FLUID_X, TANK_Y)
                .setFluidRenderer(1000L, false, TANK_W, TANK_H)
                .addIngredients(NeoForgeTypes.FLUID_STACK, List.of(npkOption, waterOption))
                .addRichTooltipCallback((view, tooltip) ->
                        view.getDisplayedIngredient(NeoForgeTypes.FLUID_STACK).ifPresent(fluid -> {
                            if (fluid.getFluid().isSame(BioFluids.LIQUID_NPK.get())) {
                                tooltip.add(BioLang.GUI_FERTILIZER_BONUS.translate().withStyle(ChatFormatting.GREEN));
                            } else {
                                tooltip.add(Component.literal("Water (250 mB): 1x Speed, 1x Yield")
                                        .withStyle(ChatFormatting.GRAY));
                            }
                        })
                );

        List<ItemStack> outputs = recipe.getOutputs();
        for (int i = 0; i < outputs.size() && i < 4; i++) {
            int outX = 96 + (i % 2) * 20;
            int outY = 10 + (i / 2) * 20;
            builder.addSlot(RecipeIngredientRole.OUTPUT, outX, outY)
                    .setOutputSlotBackground()
                    .addItemStack(outputs.get(i));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<HydroponicRecipe> recipeHolder, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(recipeHolder.value().getTicks()).setPosition(58, 20);
    }

    @Override
    public void draw(RecipeHolder<HydroponicRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        BioJeiPlugin.drawTankFrame(guiGraphics, FLUID_X, TANK_Y, TANK_W, TANK_H);
        HydroponicRecipe recipe = recipeHolder.value();
        var font = Minecraft.getInstance().font;
        String summary = formatTierName(recipe.getMinTier()) + "+ | " + recipe.getTicks() + "t (" + (recipe.getTicks() / 4) + "t NPK)";
        guiGraphics.drawString(font, summary, 8, 56, 0x404040, false);
    }

    private static List<ItemStack> getCompatibleBulbs(BulbTier minTier) {
        List<ItemStack> bulbs = new ArrayList<>(4);
        if (minTier.ordinal() <= BulbTier.BASIC.ordinal()) {
            bulbs.add(BioItems.SPECTRUM_GROW_BULB_BASIC.asStack());
        }
        if (minTier.ordinal() <= BulbTier.ADVANCED.ordinal()) {
            bulbs.add(BioItems.SPECTRUM_GROW_BULB_ADVANCED.asStack());
        }
        if (minTier.ordinal() <= BulbTier.ELITE.ordinal()) {
            bulbs.add(BioItems.SPECTRUM_GROW_BULB_ELITE.asStack());
        }
        bulbs.add(BioItems.SPECTRUM_GROW_BULB_ULTIMATE.asStack());
        return bulbs;
    }

    private static String formatTierName(BulbTier tier) {
        return switch (tier) {
            case BASIC -> "Basic";
            case ADVANCED -> "Advanced";
            case ELITE -> "Elite";
            case ULTIMATE -> "Ultimate";
        };
    }
}
