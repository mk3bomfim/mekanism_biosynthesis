// language: Java, file: FermenterCategory.java, target: NeoForge 1.21.1 + JEI 19.76
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.FermenterRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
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
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * JEI recipe category for the Microbial Fermenter.
 */
public final class FermenterCategory implements IRecipeCategory<RecipeHolder<FermenterRecipe>> {

    private static final int WIDTH = 164;
    private static final int HEIGHT = 60;

    private static final int FLUID_IN_X = 50;
    private static final int FLUID_OUT_X = 136;
    private static final int TANK_Y = 6;
    private static final int TANK_W = 16;
    private static final int TANK_H = 40;

    private final IDrawable icon;

    public FermenterCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BioBlocks.MICROBIAL_FERMENTER));
    }

    @Override
    public RecipeType<RecipeHolder<FermenterRecipe>> getRecipeType() {
        return BioJeiPlugin.FERMENTER_TYPE;
    }

    @Override
    public Component getTitle() {
        return BioLang.JEI_MICROBIAL_FERMENTER.translate();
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
    public @Nullable ResourceLocation getRegistryName(RecipeHolder<FermenterRecipe> recipeHolder) {
        return recipeHolder.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<FermenterRecipe> recipeHolder, IFocusGroup focuses) {
        FermenterRecipe recipe = recipeHolder.value();

        List<ItemStack> primary = BioJeiPlugin.expandIngredient(recipe.getPrimaryInput(), recipe.getPrimaryCount());
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 17)
                .setStandardSlotBackground()
                .addItemStacks(primary);

        List<ItemStack> secondary = BioJeiPlugin.expandIngredient(recipe.getSecondaryInput(), recipe.getSecondaryCount());
        if (!secondary.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 26, 17)
                    .setStandardSlotBackground()
                    .addItemStacks(secondary);
        }

        FluidStack fluidInput = recipe.getFluidInput();
        if (!fluidInput.isEmpty()) {
            long inCap = Math.max(1000L, fluidInput.getAmount());
            builder.addSlot(RecipeIngredientRole.INPUT, FLUID_IN_X, TANK_Y)
                    .setFluidRenderer(inCap, false, TANK_W, TANK_H)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, fluidInput);
        }

        ItemStack itemOutput = recipe.getItemOutput();
        if (!itemOutput.isEmpty()) {
            IRecipeSlotBuilder outSlot = builder.addSlot(RecipeIngredientRole.OUTPUT, 108, 17)
                    .setOutputSlotBackground()
                    .addItemStack(itemOutput);

            float chance = recipe.getSecondaryChance();
            if (chance < 1.0F) {
                int percent = Math.round(chance * 100.0F);
                outSlot.addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        BioLang.GUI_SECONDARY_CHANCE.translate(percent).withStyle(ChatFormatting.YELLOW)
                ));
            }
        }

        FluidStack fluidOutput = recipe.getFluidOutput();
        if (!fluidOutput.isEmpty()) {
            long outCap = Math.max(1000L, fluidOutput.getAmount());
            builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_OUT_X, TANK_Y)
                    .setFluidRenderer(outCap, false, TANK_W, TANK_H)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, fluidOutput);
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<FermenterRecipe> recipeHolder, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(recipeHolder.value().getTicks()).setPosition(76, 18);
    }

    @Override
    public void draw(RecipeHolder<FermenterRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        BioJeiPlugin.drawTankFrame(guiGraphics, FLUID_IN_X, TANK_Y, TANK_W, TANK_H);
        BioJeiPlugin.drawTankFrame(guiGraphics, FLUID_OUT_X, TANK_Y, TANK_W, TANK_H);

        FermenterRecipe recipe = recipeHolder.value();
        var font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, BioJeiPlugin.formatTicks(recipe.getTicks()), 6, 49, 0x404040, false);

        if (!recipe.getItemOutput().isEmpty() && recipe.getSecondaryChance() < 1.0F) {
            int percent = Math.round(recipe.getSecondaryChance() * 100.0F);
            guiGraphics.drawString(font, percent + "%", 107, 38, 0x996600, false);
        }
    }
}
