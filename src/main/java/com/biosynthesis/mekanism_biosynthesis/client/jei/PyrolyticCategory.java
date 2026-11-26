// language: Java, file: PyrolyticCategory.java, target: NeoForge 1.21.1 + JEI 19.76 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.PyrolyticRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * JEI recipe category for the Pyrolytic Retort.
 */
public final class PyrolyticCategory implements IRecipeCategory<RecipeHolder<PyrolyticRecipe>> {

    private static final int WIDTH = 152;
    private static final int HEIGHT = 56;

    private static final int FLUID_TANK_X = 94;
    private static final int CHEM_TANK_X = 122;
    private static final int TANK_Y = 4;
    private static final int TANK_W = 16;
    private static final int TANK_H = 40;

    private final IDrawable icon;

    public PyrolyticCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BioBlocks.PYROLYTIC_RETORT));
    }

    @Override
    public RecipeType<RecipeHolder<PyrolyticRecipe>> getRecipeType() {
        return BioJeiPlugin.PYROLYTIC_TYPE;
    }

    @Override
    public Component getTitle() {
        return BioLang.JEI_PYROLYTIC_RETORT.translate();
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
    public @Nullable ResourceLocation getRegistryName(RecipeHolder<PyrolyticRecipe> recipeHolder) {
        return recipeHolder.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PyrolyticRecipe> recipeHolder, IFocusGroup focuses) {
        PyrolyticRecipe recipe = recipeHolder.value();

        List<ItemStack> inputs = BioJeiPlugin.expandIngredient(recipe.getInput(), recipe.getInputCount());
        builder.addSlot(RecipeIngredientRole.INPUT, 8, 16)
                .setStandardSlotBackground()
                .addItemStacks(inputs);

        ItemStack itemOutput = recipe.getItemOutput();
        if (!itemOutput.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 66, 16)
                    .setOutputSlotBackground()
                    .addItemStack(itemOutput);
        }

        FluidStack fluidOutput = recipe.getFluidOutput();
        if (!fluidOutput.isEmpty()) {
            long fluidCap = Math.max(1000L, fluidOutput.getAmount());
            builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_TANK_X, TANK_Y)
                    .setFluidRenderer(fluidCap, false, TANK_W, TANK_H)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, fluidOutput);
        }

        ChemicalStack chemicalOutput = recipe.getChemicalOutput();
        if (!chemicalOutput.isEmpty()) {
            long chemCap = Math.max(1000L, chemicalOutput.getAmount());
            builder.addSlot(RecipeIngredientRole.OUTPUT, CHEM_TANK_X, TANK_Y)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(chemCap, TANK_W, TANK_H))
                    .addIngredient(MekanismJEI.TYPE_CHEMICAL, chemicalOutput);
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<PyrolyticRecipe> recipeHolder, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(recipeHolder.value().getTicks()).setPosition(34, 17);
    }

    @Override
    public void draw(RecipeHolder<PyrolyticRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        BioJeiPlugin.drawTankFrame(guiGraphics, FLUID_TANK_X, TANK_Y, TANK_W, TANK_H);
        BioJeiPlugin.drawTankFrame(guiGraphics, CHEM_TANK_X, TANK_Y, TANK_W, TANK_H);
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                BioJeiPlugin.formatTicks(recipeHolder.value().getTicks()),
                8,
                44,
                0x404040,
                false
        );
    }
}
