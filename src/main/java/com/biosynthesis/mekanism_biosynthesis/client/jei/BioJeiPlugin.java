// language: Java, file: BioJeiPlugin.java, target: NeoForge 1.21.1 + JEI 19.76 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiEliteHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiEliteMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiEliteNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiElitePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiMycoBioreactor;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimateHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimateMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimateNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimatePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.jei.MycoBioreactorCategory.BioreactorJeiRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.FermenterRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.NitrogenFixerRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.PyrolyticRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import com.biosynthesis.mekanism_biosynthesis.datagen.BioTagProvider;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.registries.MekanismItems;
import net.minecraft.world.item.Items;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Client-only JEI plugin registering Bio-Synthesis machine recipe categories, recipes, catalysts, and GUI click areas.
 */
@JeiPlugin
public final class BioJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_UID =
            ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "jei_plugin");

    public static final RecipeType<RecipeHolder<PyrolyticRecipe>> PYROLYTIC_TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "pyrolytic_retort"));

    public static final RecipeType<RecipeHolder<FermenterRecipe>> FERMENTER_TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "microbial_fermenter"));

    public static final RecipeType<RecipeHolder<HydroponicRecipe>> HYDROPONIC_TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "hydroponic_chamber"));

    public static final RecipeType<RecipeHolder<NitrogenFixerRecipe>> NITROGEN_FIXER_TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "nitrogen_fixer"));

    public static final RecipeType<BioreactorJeiRecipe> MYCO_BIOREACTOR_TYPE =
            RecipeType.create(MekaBioSynthesis.MOD_ID, "myco_bioreactor", BioreactorJeiRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new PyrolyticCategory(guiHelper),
                new FermenterCategory(guiHelper),
                new HydroponicCategory(guiHelper),
                new NitrogenFixerCategory(guiHelper),
                new MycoBioreactorCategory(guiHelper)
        );
        if (ModList.get().isLoaded("jei_mekanism_multiblocks")) {
            MycoBioreactorJemmCompat.registerCategory(registration, guiHelper);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MYCO_BIOREACTOR_TYPE, List.of(
                new BioreactorJeiRecipe(
                        ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor/mode_a_bio_synthesis"),
                        BioreactorMode.BIO_SYNTHESIS,
                        BioFluids.MICROBIAL_INOCULANT.asStack(MycoBioreactorMultiblockData.MODE_A_INOCULANT_MB),
                        BioFluids.WOOD_VINEGAR.asStack(MycoBioreactorMultiblockData.MODE_A_VINEGAR_MB),
                        ChemicalStack.EMPTY,
                        expandIngredient(Ingredient.of(BioTagProvider.BIOREACTOR_SUBSTRATES), MycoBioreactorMultiblockData.MODE_A_SUBSTRATE_COUNT),
                        BioItems.MYCELIAL_FIBER.asStack(MycoBioreactorMultiblockData.MODE_A_FIBER_OUTPUT),
                        BioFluids.BIO_RESIN.asStack(MycoBioreactorMultiblockData.MODE_A_RESIN_OUTPUT_MB),
                        MycoBioreactorMultiblockData.BASE_TICKS_REQUIRED,
                        BioConfig.getInt(BioConfig.BIOREACTOR_MODE_A_FE_PER_TICK)
                ),
                new BioreactorJeiRecipe(
                        ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor/mode_b_myco_remediation"),
                        BioreactorMode.MYCO_REMEDIATION,
                        BioFluids.MICROBIAL_INOCULANT.asStack(MycoBioreactorMultiblockData.MODE_B_INOCULANT_MB),
                        FluidStack.EMPTY,
                        MekanismChemicals.SPENT_NUCLEAR_WASTE.asStack(MycoBioreactorMultiblockData.MODE_B_WASTE_MB),
                        List.of(BioItems.ACTIVATED_BIOCHAR.asStack(MycoBioreactorMultiblockData.MODE_B_BIOCHAR_COUNT)),
                        BioItems.NEUTRALIZED_ASH.asStack(MycoBioreactorMultiblockData.MODE_B_ASH_OUTPUT),
                        FluidStack.EMPTY,
                        MycoBioreactorMultiblockData.BASE_TICKS_REQUIRED,
                        BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK)
                ),
                new BioreactorJeiRecipe(
                        ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor/mode_b_polonium_fluorite"),
                        BioreactorMode.MYCO_REMEDIATION,
                        BioFluids.MICROBIAL_INOCULANT.asStack(MycoBioreactorMultiblockData.MODE_B_INOCULANT_MB),
                        FluidStack.EMPTY,
                        MekanismChemicals.SPENT_NUCLEAR_WASTE.asStack(MycoBioreactorMultiblockData.MODE_B_WASTE_MB),
                        List.of(MekanismItems.FLUORITE_GEM.asStack(MycoBioreactorMultiblockData.MODE_B_BIOCHAR_COUNT)),
                        MekanismItems.POLONIUM_PELLET.asStack(1),
                        FluidStack.EMPTY,
                        MycoBioreactorMultiblockData.BASE_TICKS_REQUIRED,
                        BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK)
                ),
                new BioreactorJeiRecipe(
                        ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor/mode_b_polonium_fiber"),
                        BioreactorMode.MYCO_REMEDIATION,
                        BioFluids.MICROBIAL_INOCULANT.asStack(MycoBioreactorMultiblockData.MODE_B_INOCULANT_MB),
                        FluidStack.EMPTY,
                        MekanismChemicals.SPENT_NUCLEAR_WASTE.asStack(MycoBioreactorMultiblockData.MODE_B_WASTE_MB),
                        List.of(BioItems.MYCELIAL_FIBER.asStack(MycoBioreactorMultiblockData.MODE_B_BIOCHAR_COUNT)),
                        MekanismItems.POLONIUM_PELLET.asStack(2),
                        FluidStack.EMPTY,
                        MycoBioreactorMultiblockData.BASE_TICKS_REQUIRED,
                        BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK)
                ),
                new BioreactorJeiRecipe(
                        ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor/mode_b_plutonium_uranium"),
                        BioreactorMode.MYCO_REMEDIATION,
                        BioFluids.MICROBIAL_INOCULANT.asStack(MycoBioreactorMultiblockData.MODE_B_INOCULANT_MB),
                        FluidStack.EMPTY,
                        MekanismChemicals.SPENT_NUCLEAR_WASTE.asStack(MycoBioreactorMultiblockData.MODE_B_WASTE_MB),
                        List.of(MekanismItems.YELLOW_CAKE_URANIUM.asStack(MycoBioreactorMultiblockData.MODE_B_BIOCHAR_COUNT)),
                        MekanismItems.PLUTONIUM_PELLET.asStack(1),
                        FluidStack.EMPTY,
                        MycoBioreactorMultiblockData.BASE_TICKS_REQUIRED,
                        BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK)
                ),
                new BioreactorJeiRecipe(
                        ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "myco_bioreactor/mode_b_plutonium_coal"),
                        BioreactorMode.MYCO_REMEDIATION,
                        BioFluids.MICROBIAL_INOCULANT.asStack(MycoBioreactorMultiblockData.MODE_B_INOCULANT_MB),
                        FluidStack.EMPTY,
                        MekanismChemicals.SPENT_NUCLEAR_WASTE.asStack(MycoBioreactorMultiblockData.MODE_B_WASTE_MB),
                        List.of(new ItemStack(Items.COAL, MycoBioreactorMultiblockData.MODE_B_BIOCHAR_COUNT)),
                        MekanismItems.PLUTONIUM_PELLET.asStack(1),
                        FluidStack.EMPTY,
                        MycoBioreactorMultiblockData.BASE_TICKS_REQUIRED,
                        BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK)
                )
        ));
        if (ModList.get().isLoaded("jei_mekanism_multiblocks")) {
            MycoBioreactorJemmCompat.registerRecipe(registration);
        }

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RecipeManager manager = level.getRecipeManager();
        addTypedRecipes(registration, manager, PYROLYTIC_TYPE, BioRecipeTypes.PYROLYTIC_RETORT.get());
        addTypedRecipes(registration, manager, FERMENTER_TYPE, BioRecipeTypes.MICROBIAL_FERMENTER.get());
        addTypedRecipes(registration, manager, HYDROPONIC_TYPE, BioRecipeTypes.HYDROPONIC_CHAMBER.get());
        addTypedRecipes(registration, manager, NITROGEN_FIXER_TYPE, BioRecipeTypes.NITROGEN_FIXER.get());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.PYROLYTIC_RETORT), PYROLYTIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ADVANCED_PYROLYTIC_RETORT), PYROLYTIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ELITE_PYROLYTIC_RETORT), PYROLYTIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ULTIMATE_PYROLYTIC_RETORT), PYROLYTIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.MICROBIAL_FERMENTER), FERMENTER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ADVANCED_MICROBIAL_FERMENTER), FERMENTER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ELITE_MICROBIAL_FERMENTER), FERMENTER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER), FERMENTER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.HYDROPONIC_CHAMBER), HYDROPONIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER), HYDROPONIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ELITE_HYDROPONIC_CHAMBER), HYDROPONIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER), HYDROPONIC_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.NITROGEN_FIXER), NITROGEN_FIXER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ADVANCED_NITROGEN_FIXER), NITROGEN_FIXER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ELITE_NITROGEN_FIXER), NITROGEN_FIXER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.ULTIMATE_NITROGEN_FIXER), NITROGEN_FIXER_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_CASING), MYCO_BIOREACTOR_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_GLASS), MYCO_BIOREACTOR_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_VALVE), MYCO_BIOREACTOR_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_INTAKE_VALVE), MYCO_BIOREACTOR_TYPE);
        if (ModList.get().isLoaded("jei_mekanism_multiblocks")) {
            MycoBioreactorJemmCompat.registerCatalysts(registration);
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                GuiPyrolyticRetort.class,
                GuiPyrolyticRetort.PROGRESS_X,
                GuiPyrolyticRetort.PROGRESS_Y,
                GuiPyrolyticRetort.PROGRESS_WIDTH,
                GuiPyrolyticRetort.PROGRESS_HEIGHT,
                PYROLYTIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiMicrobialFermenter.class,
                GuiMicrobialFermenter.PROGRESS_X,
                GuiMicrobialFermenter.PROGRESS_Y,
                GuiMicrobialFermenter.PROGRESS_WIDTH,
                GuiMicrobialFermenter.PROGRESS_HEIGHT,
                FERMENTER_TYPE
        );
        registration.addRecipeClickArea(
                GuiHydroponicChamber.class,
                GuiHydroponicChamber.PROGRESS_X,
                GuiHydroponicChamber.PROGRESS_Y,
                GuiHydroponicChamber.PROGRESS_WIDTH,
                GuiHydroponicChamber.PROGRESS_HEIGHT,
                HYDROPONIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiNitrogenFixer.class,
                GuiNitrogenFixer.PROGRESS_X,
                GuiNitrogenFixer.PROGRESS_Y,
                GuiNitrogenFixer.PROGRESS_WIDTH,
                GuiNitrogenFixer.PROGRESS_HEIGHT,
                NITROGEN_FIXER_TYPE
        );
        registration.addRecipeClickArea(
                GuiAdvancedPyrolyticRetort.class,
                GuiAdvancedPyrolyticRetort.PROGRESS_X,
                GuiAdvancedPyrolyticRetort.PROGRESS_Y,
                GuiAdvancedPyrolyticRetort.PROGRESS_WIDTH,
                GuiAdvancedPyrolyticRetort.PROGRESS_HEIGHT,
                PYROLYTIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiAdvancedMicrobialFermenter.class,
                GuiAdvancedMicrobialFermenter.PROGRESS_X,
                GuiAdvancedMicrobialFermenter.PROGRESS_Y,
                GuiAdvancedMicrobialFermenter.PROGRESS_WIDTH,
                GuiAdvancedMicrobialFermenter.PROGRESS_HEIGHT,
                FERMENTER_TYPE
        );
        registration.addRecipeClickArea(
                GuiAdvancedHydroponicChamber.class,
                GuiAdvancedHydroponicChamber.PROGRESS_X,
                GuiAdvancedHydroponicChamber.PROGRESS_Y,
                GuiAdvancedHydroponicChamber.PROGRESS_WIDTH,
                GuiAdvancedHydroponicChamber.PROGRESS_HEIGHT,
                HYDROPONIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiAdvancedNitrogenFixer.class,
                GuiAdvancedNitrogenFixer.PROGRESS_X,
                GuiAdvancedNitrogenFixer.PROGRESS_Y,
                GuiAdvancedNitrogenFixer.PROGRESS_WIDTH,
                GuiAdvancedNitrogenFixer.PROGRESS_HEIGHT,
                NITROGEN_FIXER_TYPE
        );
        registration.addRecipeClickArea(
                GuiElitePyrolyticRetort.class,
                GuiElitePyrolyticRetort.PROGRESS_X,
                GuiElitePyrolyticRetort.PROGRESS_Y,
                GuiElitePyrolyticRetort.PROGRESS_WIDTH,
                GuiElitePyrolyticRetort.PROGRESS_HEIGHT,
                PYROLYTIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiEliteMicrobialFermenter.class,
                GuiEliteMicrobialFermenter.PROGRESS_X,
                GuiEliteMicrobialFermenter.PROGRESS_Y,
                GuiEliteMicrobialFermenter.PROGRESS_WIDTH,
                GuiEliteMicrobialFermenter.PROGRESS_HEIGHT,
                FERMENTER_TYPE
        );
        registration.addRecipeClickArea(
                GuiEliteHydroponicChamber.class,
                GuiEliteHydroponicChamber.PROGRESS_X,
                GuiEliteHydroponicChamber.PROGRESS_Y,
                GuiEliteHydroponicChamber.PROGRESS_WIDTH,
                GuiEliteHydroponicChamber.PROGRESS_HEIGHT,
                HYDROPONIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiEliteNitrogenFixer.class,
                GuiEliteNitrogenFixer.PROGRESS_X,
                GuiEliteNitrogenFixer.PROGRESS_Y,
                GuiEliteNitrogenFixer.PROGRESS_WIDTH,
                GuiEliteNitrogenFixer.PROGRESS_HEIGHT,
                NITROGEN_FIXER_TYPE
        );
        registration.addRecipeClickArea(
                GuiUltimatePyrolyticRetort.class,
                GuiUltimatePyrolyticRetort.PROGRESS_X,
                GuiUltimatePyrolyticRetort.PROGRESS_Y,
                GuiUltimatePyrolyticRetort.PROGRESS_WIDTH,
                GuiUltimatePyrolyticRetort.PROGRESS_HEIGHT,
                PYROLYTIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiUltimateMicrobialFermenter.class,
                GuiUltimateMicrobialFermenter.PROGRESS_X,
                GuiUltimateMicrobialFermenter.PROGRESS_Y,
                GuiUltimateMicrobialFermenter.PROGRESS_WIDTH,
                GuiUltimateMicrobialFermenter.PROGRESS_HEIGHT,
                FERMENTER_TYPE
        );
        registration.addRecipeClickArea(
                GuiUltimateHydroponicChamber.class,
                GuiUltimateHydroponicChamber.PROGRESS_X,
                GuiUltimateHydroponicChamber.PROGRESS_Y,
                GuiUltimateHydroponicChamber.PROGRESS_WIDTH,
                GuiUltimateHydroponicChamber.PROGRESS_HEIGHT,
                HYDROPONIC_TYPE
        );
        registration.addRecipeClickArea(
                GuiUltimateNitrogenFixer.class,
                GuiUltimateNitrogenFixer.PROGRESS_X,
                GuiUltimateNitrogenFixer.PROGRESS_Y,
                GuiUltimateNitrogenFixer.PROGRESS_WIDTH,
                GuiUltimateNitrogenFixer.PROGRESS_HEIGHT,
                NITROGEN_FIXER_TYPE
        );
        registration.addRecipeClickArea(
                GuiMycoBioreactor.class,
                GuiMycoBioreactor.PROGRESS_X,
                GuiMycoBioreactor.PROGRESS_Y,
                GuiMycoBioreactor.PROGRESS_WIDTH,
                GuiMycoBioreactor.PROGRESS_HEIGHT,
                MYCO_BIOREACTOR_TYPE
        );
    }

    private static <I extends RecipeInput, R extends Recipe<I>> void addTypedRecipes(
            IRecipeRegistration registration,
            RecipeManager manager,
            RecipeType<RecipeHolder<R>> jeiType,
            net.minecraft.world.item.crafting.RecipeType<R> mcType
    ) {
        registration.addRecipes(jeiType, manager.getAllRecipesFor(mcType));
    }

    static List<ItemStack> expandIngredient(Ingredient ingredient, int count) {
        if (ingredient.isEmpty() || count <= 0) {
            return List.of();
        }
        return Arrays.stream(ingredient.getItems())
                .map(stack -> stack.copyWithCount(count))
                .toList();
    }

    static void drawTankFrame(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF8B8B8B);
        guiGraphics.fill(x, y, x + width, y + height, 0xFF373737);
    }

    static Component formatTicks(int ticks) {
        return Component.literal(String.format(Locale.ROOT, "%dt (%.1fs)", ticks, ticks / 20.0F));
    }
}
