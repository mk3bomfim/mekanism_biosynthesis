// language: Java, file: BioRecipeTypes.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.FermenterRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.NitrogenFixerRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.PyrolyticRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom machine RecipeType and RecipeSerializer registrations.
 */
public final class BioRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, MekaBioSynthesis.MOD_ID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, MekaBioSynthesis.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<PyrolyticRecipe>> PYROLYTIC_RETORT =
            RECIPE_TYPES.register("pyrolytic_retort", () -> RecipeType.simple(id("pyrolytic_retort")));

    public static final DeferredHolder<RecipeType<?>, RecipeType<FermenterRecipe>> MICROBIAL_FERMENTER =
            RECIPE_TYPES.register("microbial_fermenter", () -> RecipeType.simple(id("microbial_fermenter")));

    public static final DeferredHolder<RecipeType<?>, RecipeType<HydroponicRecipe>> HYDROPONIC_CHAMBER =
            RECIPE_TYPES.register("hydroponic_chamber", () -> RecipeType.simple(id("hydroponic_chamber")));

    public static final DeferredHolder<RecipeType<?>, RecipeType<NitrogenFixerRecipe>> NITROGEN_FIXER =
            RECIPE_TYPES.register("nitrogen_fixer", () -> RecipeType.simple(id("nitrogen_fixer")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PyrolyticRecipe>> PYROLYTIC_RETORT_SERIALIZER =
            RECIPE_SERIALIZERS.register("pyrolytic_retort", PyrolyticRecipe.Serializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FermenterRecipe>> MICROBIAL_FERMENTER_SERIALIZER =
            RECIPE_SERIALIZERS.register("microbial_fermenter", FermenterRecipe.Serializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HydroponicRecipe>> HYDROPONIC_CHAMBER_SERIALIZER =
            RECIPE_SERIALIZERS.register("hydroponic_chamber", HydroponicRecipe.Serializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NitrogenFixerRecipe>> NITROGEN_FIXER_SERIALIZER =
            RECIPE_SERIALIZERS.register("nitrogen_fixer", NitrogenFixerRecipe.Serializer::new);

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, path);
    }

    private BioRecipeTypes() {
    }
}
