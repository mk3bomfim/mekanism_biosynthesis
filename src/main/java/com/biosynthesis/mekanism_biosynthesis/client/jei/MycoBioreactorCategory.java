// language: Java, file: MycoBioreactorCategory.java, target: NeoForge 1.21.1 + JEI 19.76 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * JEI recipe category displaying Myco-Bioreactor Mode A (Bio-Synthesis) and Mode B (Myco-Remediation) cycles.
 */
public final class MycoBioreactorCategory implements IRecipeCategory<MycoBioreactorCategory.BioreactorJeiRecipe> {

    private static final int WIDTH = 176;
    private static final int HEIGHT = 80;

    private static final int IN_FLUID_1_X = 6;
    private static final int IN_FLUID_2_X = 26;
    private static final int IN_CHEM_X = 46;
    private static final int OUT_FLUID_X = 148;
    private static final int TANK_Y = 14;
    private static final int TANK_W = 16;
    private static final int TANK_H = 40;

    private final IDrawable icon;

    public MycoBioreactorCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BioBlocks.BIOREACTOR_VALVE));
    }

    @Override
    public RecipeType<BioreactorJeiRecipe> getRecipeType() {
        return BioJeiPlugin.MYCO_BIOREACTOR_TYPE;
    }

    @Override
    public Component getTitle() {
        return BioLang.JEI_MYCO_BIOREACTOR.translate();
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
    public @Nullable ResourceLocation getRegistryName(BioreactorJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BioreactorJeiRecipe recipe, IFocusGroup focuses) {
        if (!recipe.fluidInput1().isEmpty()) {
            long cap1 = Math.max(1000L, recipe.fluidInput1().getAmount());
            builder.addSlot(RecipeIngredientRole.INPUT, IN_FLUID_1_X, TANK_Y)
                    .setFluidRenderer(cap1, false, TANK_W, TANK_H)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidInput1());
        }

        if (!recipe.fluidInput2().isEmpty()) {
            long cap2 = Math.max(1000L, recipe.fluidInput2().getAmount());
            builder.addSlot(RecipeIngredientRole.INPUT, IN_FLUID_2_X, TANK_Y)
                    .setFluidRenderer(cap2, false, TANK_W, TANK_H)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidInput2());
        }

        if (!recipe.chemicalInput().isEmpty()) {
            long chemCap = Math.max(1000L, recipe.chemicalInput().getAmount());
            var chemSlot = builder.addSlot(RecipeIngredientRole.INPUT, IN_CHEM_X, TANK_Y)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(chemCap, TANK_W, TANK_H))
                    .addIngredient(MekanismJEI.TYPE_CHEMICAL, recipe.chemicalInput());
            if (recipe.mode() == BioreactorMode.MYCO_REMEDIATION) {
                chemSlot.addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.literal("Or 0.5 Sv/h ambient chunk radiation via Intake Valve")
                                .withStyle(ChatFormatting.AQUA)
                ));
            }
        }

        if (!recipe.itemInputs().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 68, 25)
                    .setStandardSlotBackground()
                    .addItemStacks(recipe.itemInputs());
        }

        if (!recipe.itemOutput().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 124, 25)
                    .setOutputSlotBackground()
                    .addItemStack(recipe.itemOutput());
        }

        if (!recipe.fluidOutput().isEmpty()) {
            long outCap = Math.max(1000L, recipe.fluidOutput().getAmount());
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_FLUID_X, TANK_Y)
                    .setFluidRenderer(outCap, false, TANK_W, TANK_H)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidOutput());
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, BioreactorJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(recipe.ticks()).setPosition(93, 26);
        builder.addTooltipArea(4, 58, WIDTH - 8, 20)
                .setTooltip(List.of(
                        Component.literal("Structure: Hollow 3x3x3 to 7x7x7").withStyle(ChatFormatting.GOLD),
                        Component.literal("Tank Capacity: V_int * 16,000 mB").withStyle(ChatFormatting.GRAY),
                        Component.literal("Parallel Operations: V_int / 2 + 1").withStyle(ChatFormatting.GRAY)
                ));
    }

    @Override
    public void draw(BioreactorJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        BioJeiPlugin.drawTankFrame(guiGraphics, IN_FLUID_1_X, TANK_Y, TANK_W, TANK_H);
        if (!recipe.fluidInput2().isEmpty()) {
            BioJeiPlugin.drawTankFrame(guiGraphics, IN_FLUID_2_X, TANK_Y, TANK_W, TANK_H);
        }
        if (!recipe.chemicalInput().isEmpty()) {
            BioJeiPlugin.drawTankFrame(guiGraphics, IN_CHEM_X, TANK_Y, TANK_W, TANK_H);
        }
        if (!recipe.fluidOutput().isEmpty()) {
            BioJeiPlugin.drawTankFrame(guiGraphics, OUT_FLUID_X, TANK_Y, TANK_W, TANK_H);
        }

        var font = Minecraft.getInstance().font;
        Component modeLabel = recipe.mode() == BioreactorMode.BIO_SYNTHESIS
                ? BioLang.GUI_BIOREACTOR_MODE_SYNTHESIS.translate()
                : BioLang.GUI_BIOREACTOR_MODE_REMEDIATION.translate();
        guiGraphics.drawString(font, modeLabel, 6, 3, 0x2F4F2F, false);

        String timing = BioJeiPlugin.formatTicks(recipe.ticks()).getString() + " | " + recipe.fePerTick() + " FE/t";
        guiGraphics.drawString(font, timing, 6, 58, 0x404040, false);
        guiGraphics.drawString(font, "3x3x3..7x7x7 | Parallel: V_int/2+1", 6, 69, 0x606060, false);
    }

    public record BioreactorJeiRecipe(
            ResourceLocation id,
            BioreactorMode mode,
            FluidStack fluidInput1,
            FluidStack fluidInput2,
            ChemicalStack chemicalInput,
            List<ItemStack> itemInputs,
            ItemStack itemOutput,
            FluidStack fluidOutput,
            int ticks,
            int fePerTick
    ) {
    }
}
