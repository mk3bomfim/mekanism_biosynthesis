// language: Java, file: NitrogenFixerCategory.java, target: NeoForge 1.21.1 + JEI 19.76 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.NitrogenFixerRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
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
import org.jetbrains.annotations.Nullable;

/**
 * JEI recipe category for the Atmospheric Nitrogen Fixer.
 */
public final class NitrogenFixerCategory implements IRecipeCategory<RecipeHolder<NitrogenFixerRecipe>> {

    private static final int WIDTH = 152;
    private static final int HEIGHT = 64;

    private static final int IN_TANK_X = 24;
    private static final int OUT_TANK_X = 112;
    private static final int TANK_Y = 6;
    private static final int TANK_W = 16;
    private static final int TANK_H = 40;

    private final IDrawable icon;

    public NitrogenFixerCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BioBlocks.NITROGEN_FIXER));
    }

    @Override
    public RecipeType<RecipeHolder<NitrogenFixerRecipe>> getRecipeType() {
        return BioJeiPlugin.NITROGEN_FIXER_TYPE;
    }

    @Override
    public Component getTitle() {
        return BioLang.JEI_NITROGEN_FIXER.translate();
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
    public @Nullable ResourceLocation getRegistryName(RecipeHolder<NitrogenFixerRecipe> recipeHolder) {
        return recipeHolder.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<NitrogenFixerRecipe> recipeHolder, IFocusGroup focuses) {
        NitrogenFixerRecipe recipe = recipeHolder.value();

        ChemicalStack input = recipe.getChemicalInput();
        long inCap = Math.max(1000L, input.getAmount());
        builder.addSlot(RecipeIngredientRole.INPUT, IN_TANK_X, TANK_Y)
                .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(inCap, TANK_W, TANK_H))
                .addIngredient(MekanismJEI.TYPE_CHEMICAL, input);

        ChemicalStack output = recipe.getChemicalOutput();
        long outCap = Math.max(1000L, output.getAmount());
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_TANK_X, TANK_Y)
                .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(outCap, TANK_W, TANK_H))
                .addIngredient(MekanismJEI.TYPE_CHEMICAL, output);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<NitrogenFixerRecipe> recipeHolder, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(recipeHolder.value().getTicks()).setPosition(65, 18);
        builder.addTooltipArea(48, 8, 56, 36)
                .setTooltip(java.util.List.of(
                        BioLang.GUI_AIR_EFFICIENCY.translate(100).withStyle(ChatFormatting.AQUA),
                        Component.literal("Requires open air face(s); -25% efficiency per blocked side")
                                .withStyle(ChatFormatting.GRAY)
                ));
    }

    @Override
    public void draw(RecipeHolder<NitrogenFixerRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        BioJeiPlugin.drawTankFrame(guiGraphics, IN_TANK_X, TANK_Y, TANK_W, TANK_H);
        BioJeiPlugin.drawTankFrame(guiGraphics, OUT_TANK_X, TANK_Y, TANK_W, TANK_H);

        var font = Minecraft.getInstance().font;
        String note = BioJeiPlugin.formatTicks(recipeHolder.value().getTicks()).getString() + " | Needs Air Faces";
        guiGraphics.drawString(font, note, 8, 52, 0x404040, false);
    }
}
