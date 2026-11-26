// language: Java, file: NitrogenFixerRecipe.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.recipe;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Haber-Bosch chemical synthesis recipe converting feedstock gas and atmospheric nitrogen into output chemicals.
 */
public final class NitrogenFixerRecipe implements Recipe<NitrogenFixerRecipe.Input> {

    private final ChemicalStack chemicalInput;
    private final ChemicalStack chemicalOutput;
    private final int ticks;

    public NitrogenFixerRecipe(ChemicalStack chemicalInput, ChemicalStack chemicalOutput, int ticks) {
        Objects.requireNonNull(chemicalInput, "chemicalInput must not be null");
        Objects.requireNonNull(chemicalOutput, "chemicalOutput must not be null");
        if (chemicalInput.isEmpty() || chemicalOutput.isEmpty()) {
            throw new IllegalArgumentException("NitrogenFixerRecipe input and output must be non-empty");
        }
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be >= 1");
        }
        this.chemicalInput = chemicalInput.copy();
        this.chemicalOutput = chemicalOutput.copy();
        this.ticks = ticks;
    }

    public ChemicalStack getChemicalInput() {
        return chemicalInput.copy();
    }

    public ChemicalStack getChemicalOutput() {
        return chemicalOutput.copy();
    }

    public int getTicks() {
        return ticks;
    }

    public boolean matches(ChemicalStack stack) {
        return !stack.isEmpty()
                && ChemicalStack.isSameChemical(stack, chemicalInput)
                && stack.getAmount() >= chemicalInput.getAmount();
    }

    @Override
    public boolean matches(Input recipeInput, Level level) {
        return matches(recipeInput.chemical());
    }

    @Override
    public ItemStack assemble(Input recipeInput, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(BioBlocks.NITROGEN_FIXER);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BioRecipeTypes.NITROGEN_FIXER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return BioRecipeTypes.NITROGEN_FIXER.get();
    }

    public record Input(ChemicalStack chemical) implements RecipeInput {

        @Override
        public ItemStack getItem(int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return chemical.isEmpty();
        }
    }

    public static final class Serializer implements RecipeSerializer<NitrogenFixerRecipe> {

        public static final MapCodec<NitrogenFixerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ChemicalStack.CODEC.fieldOf("chemical_input").forGetter(r -> r.chemicalInput),
                ChemicalStack.CODEC.fieldOf("chemical_output").forGetter(r -> r.chemicalOutput),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("ticks", 100).forGetter(NitrogenFixerRecipe::getTicks)
        ).apply(instance, NitrogenFixerRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, NitrogenFixerRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork,
                Serializer::fromNetwork
        );

        private static void toNetwork(RegistryFriendlyByteBuf buf, NitrogenFixerRecipe recipe) {
            ChemicalStack.STREAM_CODEC.encode(buf, recipe.chemicalInput);
            ChemicalStack.STREAM_CODEC.encode(buf, recipe.chemicalOutput);
            buf.writeVarInt(recipe.ticks);
        }

        private static NitrogenFixerRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            ChemicalStack input = ChemicalStack.STREAM_CODEC.decode(buf);
            ChemicalStack output = ChemicalStack.STREAM_CODEC.decode(buf);
            int ticks = buf.readVarInt();
            return new NitrogenFixerRecipe(input, output, ticks);
        }

        @Override
        public MapCodec<NitrogenFixerRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, NitrogenFixerRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
