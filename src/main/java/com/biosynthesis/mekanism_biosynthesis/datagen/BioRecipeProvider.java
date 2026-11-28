// language: Java, file: BioRecipeProvider.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.FermenterRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.NitrogenFixerRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.PyrolyticRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioChemicals;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import mekanism.api.datagen.recipe.builder.FluidToFluidRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackChemicalToItemStackRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackToChemicalRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.datagen.recipe.builder.PressurizedReactionRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.registries.MekanismItems;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import mekanism.common.tags.MekanismTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Vanilla crafting, Mekanism 10.7 integration, and custom Bio-Synthesis machine recipe provider.
 */
public class BioRecipeProvider extends RecipeProvider {

    public BioRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        buildVanillaRecipes(output);
        buildMekanismRecipes(output);
        buildMachineRecipes(output);
    }

    private void buildVanillaRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BioBlocks.BIOREACTOR_CASING, 4)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('B', MekanismTags.Items.INGOTS_STEEL)
                .define('C', MekanismBlocks.STEEL_CASING)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BioBlocks.BIOREACTOR_GLASS, 4)
                .pattern("AGA")
                .pattern("GCG")
                .pattern("AGA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('G', MekanismBlocks.STRUCTURAL_GLASS)
                .define('C', BioBlocks.BIOREACTOR_CASING)
                .unlockedBy("has_bioreactor_casing", has(BioBlocks.BIOREACTOR_CASING))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BioBlocks.BIOREACTOR_VALVE, 2)
                .pattern("ACA")
                .pattern("RHR")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', BioBlocks.BIOREACTOR_CASING)
                .define('R', MekanismTags.Items.CIRCUITS_BASIC)
                .define('H', Items.HOPPER)
                .unlockedBy("has_bioreactor_casing", has(BioBlocks.BIOREACTOR_CASING))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, BioBlocks.BIOREACTOR_INTAKE_VALVE)
                .pattern("FBF")
                .pattern("IVI")
                .pattern("FBF")
                .define('F', BioItems.MYCELIAL_FIBER)
                .define('B', BioItems.ACTIVATED_BIOCHAR)
                .define('I', Items.IRON_BARS)
                .define('V', BioBlocks.BIOREACTOR_VALVE)
                .unlockedBy("has_bioreactor_valve", has(BioBlocks.BIOREACTOR_VALVE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.PYROLYTIC_RETORT)
                .pattern("ACA")
                .pattern("FST")
                .pattern("ABA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_BASIC)
                .define('F', Items.BLAST_FURNACE)
                .define('S', MekanismBlocks.STEEL_CASING)
                .define('T', MekanismBlocks.BASIC_CHEMICAL_TANK)
                .define('B', BioItems.ACTIVATED_BIOCHAR)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.MICROBIAL_FERMENTER)
                .pattern("ACA")
                .pattern("TST")
                .pattern("AGA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_BASIC)
                .define('T', MekanismBlocks.BASIC_FLUID_TANK)
                .define('S', MekanismBlocks.STEEL_CASING)
                .define('G', MekanismBlocks.STRUCTURAL_GLASS)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.HYDROPONIC_CHAMBER)
                .pattern("GBG")
                .pattern("TST")
                .pattern("ACA")
                .define('G', MekanismBlocks.STRUCTURAL_GLASS)
                .define('B', BioItems.SPECTRUM_GROW_BULB_BASIC)
                .define('T', MekanismBlocks.BASIC_FLUID_TANK)
                .define('S', MekanismBlocks.STEEL_CASING)
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .unlockedBy("has_basic_grow_bulb", has(BioItems.SPECTRUM_GROW_BULB_BASIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.NITROGEN_FIXER)
                .pattern("ACA")
                .pattern("ISO")
                .pattern("ATA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .define('I', Items.IRON_BARS)
                .define('S', MekanismBlocks.STEEL_CASING)
                .define('O', MekanismBlocks.BASIC_CHEMICAL_TANK)
                .define('T', MekanismTags.Items.ALLOYS_INFUSED)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ADVANCED_PYROLYTIC_RETORT)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .define('I', MekanismTags.Items.ALLOYS_INFUSED)
                .define('M', BioBlocks.PYROLYTIC_RETORT)
                .unlockedBy("has_pyrolytic_retort", has(BioBlocks.PYROLYTIC_RETORT))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ADVANCED_MICROBIAL_FERMENTER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .define('I', MekanismTags.Items.ALLOYS_INFUSED)
                .define('M', BioBlocks.MICROBIAL_FERMENTER)
                .unlockedBy("has_microbial_fermenter", has(BioBlocks.MICROBIAL_FERMENTER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ADVANCED_HYDROPONIC_CHAMBER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.BIO_POLYMER_SHEET)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .define('I', MekanismTags.Items.ALLOYS_INFUSED)
                .define('M', BioBlocks.HYDROPONIC_CHAMBER)
                .unlockedBy("has_hydroponic_chamber", has(BioBlocks.HYDROPONIC_CHAMBER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ADVANCED_NITROGEN_FIXER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .define('I', MekanismTags.Items.ALLOYS_INFUSED)
                .define('M', BioBlocks.NITROGEN_FIXER)
                .unlockedBy("has_nitrogen_fixer", has(BioBlocks.NITROGEN_FIXER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ELITE_PYROLYTIC_RETORT)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ELITE)
                .define('I', MekanismTags.Items.ALLOYS_REINFORCED)
                .define('M', BioBlocks.ADVANCED_PYROLYTIC_RETORT)
                .unlockedBy("has_advanced_pyrolytic_retort", has(BioBlocks.ADVANCED_PYROLYTIC_RETORT))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ELITE_MICROBIAL_FERMENTER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ELITE)
                .define('I', MekanismTags.Items.ALLOYS_REINFORCED)
                .define('M', BioBlocks.ADVANCED_MICROBIAL_FERMENTER)
                .unlockedBy("has_advanced_microbial_fermenter", has(BioBlocks.ADVANCED_MICROBIAL_FERMENTER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ELITE_HYDROPONIC_CHAMBER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.BIO_POLYMER_SHEET)
                .define('C', MekanismTags.Items.CIRCUITS_ELITE)
                .define('I', MekanismTags.Items.ALLOYS_REINFORCED)
                .define('M', BioBlocks.ADVANCED_HYDROPONIC_CHAMBER)
                .unlockedBy("has_advanced_hydroponic_chamber", has(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ELITE_NITROGEN_FIXER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ELITE)
                .define('I', MekanismTags.Items.ALLOYS_REINFORCED)
                .define('M', BioBlocks.ADVANCED_NITROGEN_FIXER)
                .unlockedBy("has_advanced_nitrogen_fixer", has(BioBlocks.ADVANCED_NITROGEN_FIXER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ULTIMATE_PYROLYTIC_RETORT)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ULTIMATE)
                .define('I', MekanismTags.Items.ALLOYS_ATOMIC)
                .define('M', BioBlocks.ELITE_PYROLYTIC_RETORT)
                .unlockedBy("has_elite_pyrolytic_retort", has(BioBlocks.ELITE_PYROLYTIC_RETORT))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ULTIMATE_MICROBIAL_FERMENTER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ULTIMATE)
                .define('I', MekanismTags.Items.ALLOYS_ATOMIC)
                .define('M', BioBlocks.ELITE_MICROBIAL_FERMENTER)
                .unlockedBy("has_elite_microbial_fermenter", has(BioBlocks.ELITE_MICROBIAL_FERMENTER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.BIO_POLYMER_SHEET)
                .define('C', MekanismTags.Items.CIRCUITS_ULTIMATE)
                .define('I', MekanismTags.Items.ALLOYS_ATOMIC)
                .define('M', BioBlocks.ELITE_HYDROPONIC_CHAMBER)
                .unlockedBy("has_elite_hydroponic_chamber", has(BioBlocks.ELITE_HYDROPONIC_CHAMBER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioBlocks.ULTIMATE_NITROGEN_FIXER)
                .pattern("ACA")
                .pattern("IMI")
                .pattern("ACA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_ULTIMATE)
                .define('I', MekanismTags.Items.ALLOYS_ATOMIC)
                .define('M', BioBlocks.ELITE_NITROGEN_FIXER)
                .unlockedBy("has_elite_nitrogen_fixer", has(BioBlocks.ELITE_NITROGEN_FIXER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, BioItems.BOTANICAL_SCANNER)
                .pattern("AGA")
                .pattern("CEC")
                .pattern("ABA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('G', Tags.Items.GLASS_PANES)
                .define('C', MekanismTags.Items.CIRCUITS_BASIC)
                .define('E', MekanismItems.ENERGY_TABLET)
                .define('B', BioItems.ACTIVATED_BIOCHAR)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, BioItems.NUTRIENT_CAPSULE)
                .pattern("APA")
                .pattern("GTG")
                .pattern("APA")
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('P', BioTagProvider.HDPE_SHEETS)
                .define('G', Tags.Items.GLASS_PANES)
                .define('T', MekanismBlocks.BASIC_FLUID_TANK)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioItems.SPECTRUM_GROW_BULB_BASIC)
                .pattern(" G ")
                .pattern("GLG")
                .pattern("ACA")
                .define('G', Tags.Items.GLASS_BLOCKS)
                .define('L', Items.GLOWSTONE_DUST)
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('C', MekanismTags.Items.CIRCUITS_BASIC)
                .unlockedBy("has_alloy_biocarbon", has(BioItems.ALLOY_BIOCARBON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioItems.SPECTRUM_GROW_BULB_ADVANCED)
                .pattern("IWI")
                .pattern("CBC")
                .pattern("IWI")
                .define('I', MekanismTags.Items.ALLOYS_INFUSED)
                .define('W', Items.NETHER_WART)
                .define('C', MekanismTags.Items.CIRCUITS_ADVANCED)
                .define('B', BioItems.SPECTRUM_GROW_BULB_BASIC)
                .unlockedBy("has_basic_grow_bulb", has(BioItems.SPECTRUM_GROW_BULB_BASIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioItems.SPECTRUM_GROW_BULB_ELITE)
                .pattern("RGR")
                .pattern("CBC")
                .pattern("RGR")
                .define('R', MekanismTags.Items.ALLOYS_REINFORCED)
                .define('G', Items.GLOW_BERRIES)
                .define('C', MekanismTags.Items.CIRCUITS_ELITE)
                .define('B', BioItems.SPECTRUM_GROW_BULB_ADVANCED)
                .unlockedBy("has_advanced_grow_bulb", has(BioItems.SPECTRUM_GROW_BULB_ADVANCED))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioItems.SPECTRUM_GROW_BULB_ULTIMATE)
                .pattern("UFU")
                .pattern("CBC")
                .pattern("UFU")
                .define('U', MekanismTags.Items.ALLOYS_ATOMIC)
                .define('F', Items.CHORUS_FRUIT)
                .define('C', MekanismTags.Items.CIRCUITS_ULTIMATE)
                .define('B', BioItems.SPECTRUM_GROW_BULB_ELITE)
                .unlockedBy("has_elite_grow_bulb", has(BioItems.SPECTRUM_GROW_BULB_ELITE))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, BioItems.HUMIC_COMPOST, 2)
                .requires(Items.BONE_MEAL, 2)
                .requires(BioItems.ACTIVATED_BIOCHAR)
                .requires(MekanismItems.BIO_FUEL)
                .unlockedBy("has_activated_biochar", has(BioItems.ACTIVATED_BIOCHAR))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 4)
                .requires(BioItems.NEUTRALIZED_ASH)
                .unlockedBy("has_neutralized_ash", has(BioItems.NEUTRALIZED_ASH))
                .save(output, id("bone_meal_from_neutralized_ash"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioItems.MODULE_PHOTOSYNTHETIC_UNIT)
                .pattern("GBG")
                .pattern("AMA")
                .pattern("CEC")
                .define('G', MekanismBlocks.STRUCTURAL_GLASS)
                .define('B', BioItems.SPECTRUM_GROW_BULB_ADVANCED)
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('M', MekanismItems.MODULE_BASE)
                .define('C', MekanismTags.Items.CIRCUITS_ELITE)
                .define('E', MekanismItems.ENERGY_TABLET)
                .unlockedBy("has_module_base", has(MekanismItems.MODULE_BASE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BioItems.MODULE_MYCO_DETOX_UNIT)
                .pattern("FNF")
                .pattern("AMA")
                .pattern("CUC")
                .define('F', BioItems.MYCELIAL_FIBER)
                .define('N', BioFluids.MICROBIAL_INOCULANT.getBucket())
                .define('A', BioItems.ALLOY_BIOCARBON)
                .define('M', MekanismItems.MODULE_BASE)
                .define('C', MekanismTags.Items.CIRCUITS_ULTIMATE)
                .define('U', MekanismTags.Items.ALLOYS_ATOMIC)
                .unlockedBy("has_module_base", has(MekanismItems.MODULE_BASE))
                .save(output);
    }

    private void buildMekanismRecipes(RecipeOutput output) {
        // Bootstrap chain (expensive traditional Mekanism PRC): 8x Charcoal + 500 mB Water + 100 mB Oxygen -> 1x Activated Biochar
        PressurizedReactionRecipeBuilder.reaction(
                        IngredientCreatorAccess.item().from(Items.CHARCOAL, 8),
                        IngredientCreatorAccess.fluid().from(FluidTags.WATER, 500),
                        IngredientCreatorAccess.chemicalStack().fromHolder(MekanismChemicals.OXYGEN, 100L),
                        400,
                        BioItems.ACTIVATED_BIOCHAR.asStack(1)
                )
                .energyRequired(2000L)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL))
                .build(output, id("reaction/activated_biochar_bootstrap"));

        // Activated Biochar -> 20 mB Biochar infuse chemical
        ItemStackToChemicalRecipeBuilder.chemicalConversion(
                        IngredientCreatorAccess.item().from(BioItems.ACTIVATED_BIOCHAR),
                        BioChemicals.BIOCHAR.asStack(20)
                )
                .unlockedBy("has_activated_biochar", has(BioItems.ACTIVATED_BIOCHAR))
                .build(output, id("infusion_conversion/biochar/from_activated_biochar"));

        // #c:ingots/steel + 20 mB Biochar -> Bio-Carbon Alloy
        ItemStackChemicalToItemStackRecipeBuilder.metallurgicInfusing(
                        IngredientCreatorAccess.item().from(MekanismTags.Items.INGOTS_STEEL),
                        IngredientCreatorAccess.chemicalStack().fromHolder(BioChemicals.BIOCHAR, 20L),
                        BioItems.ALLOY_BIOCARBON.asStack(),
                        false
                )
                .unlockedBy("has_activated_biochar", has(BioItems.ACTIVATED_BIOCHAR))
                .build(output, id("metallurgic_infusing/alloy_biocarbon"));

        // Dirt + 250 mB Microbial Inoculant + 20 mB Biochar -> Black Dirt
        PressurizedReactionRecipeBuilder.reaction(
                        IngredientCreatorAccess.item().from(Items.DIRT),
                        IngredientCreatorAccess.fluid().fromHolder(BioFluids.MICROBIAL_INOCULANT, 250),
                        IngredientCreatorAccess.chemicalStack().fromHolder(BioChemicals.BIOCHAR, 20L),
                        100,
                        new ItemStack(BioBlocks.BLACK_DIRT)
                )
                .energyRequired(1000L)
                .unlockedBy("has_activated_biochar", has(BioItems.ACTIVATED_BIOCHAR))
                .build(output, id("reaction/black_dirt"));

        // Loop 2: Bone Meal + Water + Ammonia -> 4x Humic Compost (high-efficiency nitrogen enrichment)
        PressurizedReactionRecipeBuilder.reaction(
                        IngredientCreatorAccess.item().from(Items.BONE_MEAL),
                        IngredientCreatorAccess.fluid().from(FluidTags.WATER, 250),
                        IngredientCreatorAccess.chemicalStack().fromHolder(BioChemicals.AMMONIA, 200L),
                        80,
                        BioItems.HUMIC_COMPOST.asStack(4)
                )
                .energyRequired(800L)
                .unlockedBy("has_nitrogen_fixer", has(BioBlocks.NITROGEN_FIXER))
                .build(output, id("reaction/humic_compost_from_ammonia"));

        // Mycelial Fiber + 250 mB Bio-Resin + 50 mB Hydrogen -> 2x Bio-Polymer Sheet
        PressurizedReactionRecipeBuilder.reaction(
                        IngredientCreatorAccess.item().from(BioItems.MYCELIAL_FIBER),
                        IngredientCreatorAccess.fluid().fromHolder(BioFluids.BIO_RESIN, 250),
                        IngredientCreatorAccess.chemicalStack().fromHolder(MekanismChemicals.HYDROGEN, 50L),
                        100,
                        BioItems.BIO_POLYMER_SHEET.asStack(2)
                )
                .energyRequired(1000L)
                .unlockedBy("has_mycelial_fiber", has(BioItems.MYCELIAL_FIBER))
                .build(output, id("reaction/bio_polymer_sheet"));

        // Thermal Evaporation fallback for concentrating Wood Vinegar -> Liquid NPK Slurry
        FluidToFluidRecipeBuilder.evaporating(
                        IngredientCreatorAccess.fluid().fromHolder(BioFluids.WOOD_VINEGAR, 200),
                        BioFluids.LIQUID_NPK.asStack(100)
                )
                .unlockedBy("has_wood_vinegar", has(BioFluids.WOOD_VINEGAR.getBucket()))
                .build(output, id("evaporating/liquid_npk"));

        // Neutralized Ash recovery: Enricher -> Fluorite Gem, Crusher -> Lead Dust
        ItemStackToItemStackRecipeBuilder.enriching(
                        IngredientCreatorAccess.item().from(BioItems.NEUTRALIZED_ASH),
                        MekanismItems.FLUORITE_GEM.asStack()
                )
                .unlockedBy("has_neutralized_ash", has(BioItems.NEUTRALIZED_ASH))
                .build(output, id("enriching/fluorite_from_neutralized_ash"));

        ItemStackToItemStackRecipeBuilder.crushing(
                        IngredientCreatorAccess.item().from(BioItems.NEUTRALIZED_ASH),
                        MekanismItems.PROCESSED_RESOURCES.get(ResourceType.DUST, PrimaryResource.LEAD).asStack()
                )
                .unlockedBy("has_neutralized_ash", has(BioItems.NEUTRALIZED_ASH))
                .build(output, id("crushing/lead_dust_from_neutralized_ash"));
    }

    private void buildMachineRecipes(RecipeOutput output) {
        buildPyrolyticRecipes(output);
        buildFermenterRecipes(output);
        buildHydroponicRecipes(output);
        buildNitrogenFixerRecipes(output);
    }

    private void buildPyrolyticRecipes(RecipeOutput output) {
        output.accept(id("pyrolytic_retort/logs"), new PyrolyticRecipe(
                Ingredient.of(ItemTags.LOGS),
                4,
                BioItems.ACTIVATED_BIOCHAR.asStack(2),
                BioFluids.WOOD_VINEGAR.asStack(250),
                BioChemicals.SYNGAS.asStack(500),
                200
        ), null);

        // Loop 1: Hydroponic Spruce Saplings -> Syngas + Biochar + Wood Vinegar
        output.accept(id("pyrolytic_retort/saplings"), new PyrolyticRecipe(
                Ingredient.of(ItemTags.SAPLINGS),
                4,
                BioItems.ACTIVATED_BIOCHAR.asStack(2),
                BioFluids.WOOD_VINEGAR.asStack(250),
                BioChemicals.SYNGAS.asStack(500),
                200
        ), null);

        output.accept(id("pyrolytic_retort/leaves"), new PyrolyticRecipe(
                Ingredient.of(ItemTags.LEAVES),
                8,
                BioItems.ACTIVATED_BIOCHAR.asStack(1),
                BioFluids.WOOD_VINEGAR.asStack(100),
                BioChemicals.SYNGAS.asStack(200),
                160
        ), null);

        output.accept(id("pyrolytic_retort/bio_fuel"), new PyrolyticRecipe(
                Ingredient.of(MekanismItems.BIO_FUEL),
                4,
                BioItems.ACTIVATED_BIOCHAR.asStack(1),
                BioFluids.WOOD_VINEGAR.asStack(150),
                BioChemicals.SYNGAS.asStack(400),
                160
        ), null);

        output.accept(id("pyrolytic_retort/bamboo"), new PyrolyticRecipe(
                Ingredient.of(Items.BAMBOO),
                4,
                BioItems.ACTIVATED_BIOCHAR.asStack(1),
                BioFluids.WOOD_VINEGAR.asStack(150),
                BioChemicals.SYNGAS.asStack(300),
                180
        ), null);

        output.accept(id("pyrolytic_retort/wheat"), new PyrolyticRecipe(
                Ingredient.of(Items.WHEAT),
                2,
                BioItems.ACTIVATED_BIOCHAR.asStack(1),
                BioFluids.WOOD_VINEGAR.asStack(100),
                BioChemicals.SYNGAS.asStack(200),
                160
        ), null);
    }

    private void buildFermenterRecipes(RecipeOutput output) {
        // Spec: 2x Bio-Fuel + 1x Activated Biochar + 1000 mB Water -> 1000 mB Microbial Inoculant + Humic Compost (50%)
        output.accept(id("microbial_fermenter/microbial_inoculant"), new FermenterRecipe(
                Ingredient.of(MekanismItems.BIO_FUEL),
                2,
                Ingredient.of(BioItems.ACTIVATED_BIOCHAR),
                1,
                new FluidStack(Fluids.WATER, 1000),
                BioItems.HUMIC_COMPOST.asStack(1),
                0.50F,
                BioFluids.MICROBIAL_INOCULANT.asStack(1000),
                300
        ), null);

        // Loop 2: 2x Humic Compost (from Ammonia PRC or crafting) + Bio-Fuel + Wood Vinegar -> Liquid NPK Slurry
        output.accept(id("microbial_fermenter/liquid_npk_from_compost"), new FermenterRecipe(
                Ingredient.of(BioItems.HUMIC_COMPOST),
                2,
                Ingredient.of(MekanismItems.BIO_FUEL),
                1,
                BioFluids.WOOD_VINEGAR.asStack(500),
                BioItems.ACTIVATED_BIOCHAR.asStack(1),
                0.25F,
                BioFluids.LIQUID_NPK.asStack(1000),
                300
        ), null);

        // Bone Meal fermentation route for Liquid NPK Slurry
        output.accept(id("microbial_fermenter/liquid_npk_from_bone_meal"), new FermenterRecipe(
                Ingredient.of(Items.BONE_MEAL),
                4,
                Ingredient.of(BioItems.ACTIVATED_BIOCHAR),
                2,
                new FluidStack(Fluids.WATER, 1000),
                BioItems.HUMIC_COMPOST.asStack(1),
                0.50F,
                BioFluids.LIQUID_NPK.asStack(500),
                320
        ), null);

        // Fungal Bio-Resin cultivation
        output.accept(id("microbial_fermenter/bio_resin"), new FermenterRecipe(
                Ingredient.of(ItemTags.LOGS),
                2,
                Ingredient.of(BioItems.MYCELIAL_FIBER),
                1,
                BioFluids.MICROBIAL_INOCULANT.asStack(500),
                BioItems.HUMIC_COMPOST.asStack(2),
                0.75F,
                BioFluids.BIO_RESIN.asStack(250),
                360
        ), null);
    }

    private void buildHydroponicRecipes(RecipeOutput output) {
        // Basic Tier — Overworld crops & saplings (seed acts as catalyst)
        addHydroponic(output, "wheat", Items.WHEAT_SEEDS, BulbTier.BASIC, List.of(new ItemStack(Items.WHEAT, 2), new ItemStack(Items.WHEAT_SEEDS, 1)));
        addHydroponic(output, "carrot", Items.CARROT, BulbTier.BASIC, List.of(new ItemStack(Items.CARROT, 3)));
        addHydroponic(output, "potato", Items.POTATO, BulbTier.BASIC, List.of(new ItemStack(Items.POTATO, 3)));
        addHydroponic(output, "beetroot", Items.BEETROOT_SEEDS, BulbTier.BASIC, List.of(new ItemStack(Items.BEETROOT, 2), new ItemStack(Items.BEETROOT_SEEDS, 1)));
        addHydroponic(output, "sugar_cane", Items.SUGAR_CANE, BulbTier.BASIC, List.of(new ItemStack(Items.SUGAR_CANE, 3)));
        addHydroponic(output, "bamboo", Items.BAMBOO, BulbTier.BASIC, List.of(new ItemStack(Items.BAMBOO, 4)));
        addHydroponic(output, "spruce_sapling", Items.SPRUCE_SAPLING, BulbTier.BASIC, List.of(new ItemStack(Items.SPRUCE_LOG, 4), new ItemStack(Items.SPRUCE_SAPLING, 2)));
        addHydroponic(output, "oak_sapling", Items.OAK_SAPLING, BulbTier.BASIC, List.of(new ItemStack(Items.OAK_LOG, 4), new ItemStack(Items.OAK_SAPLING, 2), new ItemStack(Items.APPLE, 1)));
        addHydroponic(output, "birch_sapling", Items.BIRCH_SAPLING, BulbTier.BASIC, List.of(new ItemStack(Items.BIRCH_LOG, 4), new ItemStack(Items.BIRCH_SAPLING, 2)));
        addHydroponic(output, "melon", Items.MELON_SEEDS, BulbTier.BASIC, List.of(new ItemStack(Items.MELON, 1)));
        addHydroponic(output, "pumpkin", Items.PUMPKIN_SEEDS, BulbTier.BASIC, List.of(new ItemStack(Items.PUMPKIN, 1)));
        addHydroponic(output, "sweet_berries", Items.SWEET_BERRIES, BulbTier.BASIC, List.of(new ItemStack(Items.SWEET_BERRIES, 3)));
        addHydroponic(output, "red_mushroom", Items.RED_MUSHROOM, BulbTier.BASIC, List.of(new ItemStack(Items.RED_MUSHROOM, 2)));
        addHydroponic(output, "brown_mushroom", Items.BROWN_MUSHROOM, BulbTier.BASIC, List.of(new ItemStack(Items.BROWN_MUSHROOM, 2)));

        // Advanced Tier — Nether crops & fungi
        addHydroponic(output, "nether_wart", Items.NETHER_WART, BulbTier.ADVANCED, List.of(new ItemStack(Items.NETHER_WART, 3)));
        addHydroponic(output, "crimson_fungus", Items.CRIMSON_FUNGUS, BulbTier.ADVANCED, List.of(new ItemStack(Items.CRIMSON_STEM, 4), new ItemStack(Items.NETHER_WART_BLOCK, 2), new ItemStack(Items.CRIMSON_FUNGUS, 1)));
        addHydroponic(output, "warped_fungus", Items.WARPED_FUNGUS, BulbTier.ADVANCED, List.of(new ItemStack(Items.WARPED_STEM, 4), new ItemStack(Items.WARPED_WART_BLOCK, 2), new ItemStack(Items.WARPED_FUNGUS, 1)));

        // Elite Tier — Aquatic & Cave crops
        addHydroponic(output, "kelp", Items.KELP, BulbTier.ELITE, List.of(new ItemStack(Items.KELP, 4)));
        addHydroponic(output, "glow_berries", Items.GLOW_BERRIES, BulbTier.ELITE, List.of(new ItemStack(Items.GLOW_BERRIES, 3)));
        addHydroponic(output, "big_dripleaf", Items.BIG_DRIPLEAF, BulbTier.ELITE, List.of(new ItemStack(Items.BIG_DRIPLEAF, 2)));
        addHydroponic(output, "sea_pickle", Items.SEA_PICKLE, BulbTier.ELITE, List.of(new ItemStack(Items.SEA_PICKLE, 2)));
        addHydroponic(output, "moss_block", Items.MOSS_BLOCK, BulbTier.ELITE, List.of(new ItemStack(Items.MOSS_BLOCK, 2), new ItemStack(Items.AZALEA, 1)));

        // Ultimate Tier — End & specialty crops
        addHydroponic(output, "chorus_flower", Items.CHORUS_FLOWER, BulbTier.ULTIMATE, List.of(new ItemStack(Items.CHORUS_FRUIT, 3), new ItemStack(Items.CHORUS_FLOWER, 1)));
        addHydroponic(output, "chorus_fruit", Items.CHORUS_FRUIT, BulbTier.ULTIMATE, List.of(new ItemStack(Items.CHORUS_FRUIT, 2)));
        addHydroponic(output, "torchflower", Items.TORCHFLOWER_SEEDS, BulbTier.ULTIMATE, List.of(new ItemStack(Items.TORCHFLOWER, 1)));
        addHydroponic(output, "pitcher_pod", Items.PITCHER_POD, BulbTier.ULTIMATE, List.of(new ItemStack(Items.PITCHER_PLANT, 1)));
    }

    private void addHydroponic(RecipeOutput output, String name, ItemLike seed, BulbTier minTier, List<ItemStack> outputs) {
        output.accept(
                id("hydroponic_chamber/" + name),
                new HydroponicRecipe(Ingredient.of(seed), minTier, outputs, 400),
                null
        );
    }

    private void buildNitrogenFixerRecipes(RecipeOutput output) {
        output.accept(id("nitrogen_fixer/ammonia"), new NitrogenFixerRecipe(
                MekanismChemicals.HYDROGEN.asStack(300),
                BioChemicals.AMMONIA.asStack(200),
                100
        ), null);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, path);
    }
}
