// language: Java, file: PyrolyticRecipe.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.recipe;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Thermal pyrolysis recipe converting organic solids into biochar, fluid, and syngas.
 */
public final class PyrolyticRecipe implements Recipe<PyrolyticRecipe.Input> {

    private final Ingredient input;
    private final int inputCount;
    private final ItemStack itemOutput;
    private final FluidStack fluidOutput;
    private final ChemicalStack chemicalOutput;
    private final int ticks;

    public PyrolyticRecipe(
            Ingredient input,
            int inputCount,
            ItemStack itemOutput,
            FluidStack fluidOutput,
            ChemicalStack chemicalOutput,
            int ticks
    ) {
        this.input = Objects.requireNonNull(input, "input must not be null");
        if (inputCount < 1) {
            throw new IllegalArgumentException("inputCount must be >= 1");
        }
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be >= 1");
        }
        this.inputCount = inputCount;
        this.itemOutput = itemOutput == null || itemOutput.isEmpty() ? ItemStack.EMPTY : itemOutput.copy();
        this.fluidOutput = fluidOutput == null || fluidOutput.isEmpty() ? FluidStack.EMPTY : fluidOutput.copy();
        this.chemicalOutput = chemicalOutput == null || chemicalOutput.isEmpty() ? ChemicalStack.EMPTY : chemicalOutput.copy();
        this.ticks = ticks;
    }

    public Ingredient getInput() {
        return input;
    }

    public int getInputCount() {
        return inputCount;
    }

    public ItemStack getItemOutput() {
        return itemOutput.copy();
    }

    public FluidStack getFluidOutput() {
        return fluidOutput.copy();
    }

    public ChemicalStack getChemicalOutput() {
        return chemicalOutput.copy();
    }

    public int getTicks() {
        return ticks;
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && input.test(stack) && stack.getCount() >= inputCount;
    }

    @Override
    public boolean matches(Input recipeInput, Level level) {
        return matches(recipeInput.item());
    }

    @Override
    public ItemStack assemble(Input recipeInput, HolderLookup.Provider registries) {
        return itemOutput.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return itemOutput.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, input);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(BioBlocks.PYROLYTIC_RETORT);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BioRecipeTypes.PYROLYTIC_RETORT_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return BioRecipeTypes.PYROLYTIC_RETORT.get();
    }

    public record Input(ItemStack item) implements RecipeInput {

        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? item : ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return item.isEmpty();
        }
    }

    public static final class Serializer implements RecipeSerializer<PyrolyticRecipe> {

        public static final MapCodec<PyrolyticRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(PyrolyticRecipe::getInput),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("input_count", 1).forGetter(PyrolyticRecipe::getInputCount),
                ItemStack.lenientOptionalFieldOf("item_output").forGetter(r -> r.itemOutput),
                FluidStack.lenientOtionalFieldOf("fluid_output").forGetter(r -> r.fluidOutput),
                BioRecipeCodecs.optionalChemicalField("chemical_output").forGetter(r -> r.chemicalOutput),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("ticks", 200).forGetter(PyrolyticRecipe::getTicks)
        ).apply(instance, PyrolyticRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, PyrolyticRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork,
                Serializer::fromNetwork
        );

        private static void toNetwork(RegistryFriendlyByteBuf buf, PyrolyticRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.input);
            buf.writeVarInt(recipe.inputCount);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.itemOutput);
            FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.fluidOutput);
            ChemicalStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.chemicalOutput);
            buf.writeVarInt(recipe.ticks);
        }

        private static PyrolyticRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            Ingredient input = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            int inputCount = buf.readVarInt();
            ItemStack itemOutput = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            FluidStack fluidOutput = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
            ChemicalStack chemicalOutput = ChemicalStack.OPTIONAL_STREAM_CODEC.decode(buf);
            int ticks = buf.readVarInt();
            return new PyrolyticRecipe(input, inputCount, itemOutput, fluidOutput, chemicalOutput, ticks);
        }

        @Override
        public MapCodec<PyrolyticRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PyrolyticRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
