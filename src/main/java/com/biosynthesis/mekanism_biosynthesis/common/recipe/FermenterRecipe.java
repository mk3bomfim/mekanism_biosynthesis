// language: Java, file: FermenterRecipe.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.recipe;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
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
 * Microbial fermentation recipe combining two solids and a fluid into biological slurries and compost byproducts.
 */
public final class FermenterRecipe implements Recipe<FermenterRecipe.Input> {

    private final Ingredient primaryInput;
    private final int primaryCount;
    private final Ingredient secondaryInput;
    private final int secondaryCount;
    private final FluidStack fluidInput;
    private final ItemStack itemOutput;
    private final float secondaryChance;
    private final FluidStack fluidOutput;
    private final int ticks;

    public FermenterRecipe(
            Ingredient primaryInput,
            int primaryCount,
            Ingredient secondaryInput,
            int secondaryCount,
            FluidStack fluidInput,
            ItemStack itemOutput,
            float secondaryChance,
            FluidStack fluidOutput,
            int ticks
    ) {
        this.primaryInput = Objects.requireNonNull(primaryInput, "primaryInput must not be null");
        this.secondaryInput = secondaryInput == null ? Ingredient.EMPTY : secondaryInput;
        if (primaryCount < 1) {
            throw new IllegalArgumentException("primaryCount must be >= 1");
        }
        if (secondaryCount < 0) {
            throw new IllegalArgumentException("secondaryCount must be >= 0");
        }
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be >= 1");
        }
        this.primaryCount = primaryCount;
        this.secondaryCount = this.secondaryInput.isEmpty() ? 0 : secondaryCount;
        this.fluidInput = fluidInput == null || fluidInput.isEmpty() ? FluidStack.EMPTY : fluidInput.copy();
        this.itemOutput = itemOutput == null || itemOutput.isEmpty() ? ItemStack.EMPTY : itemOutput.copy();
        this.secondaryChance = Math.max(0.0F, Math.min(1.0F, secondaryChance));
        this.fluidOutput = fluidOutput == null || fluidOutput.isEmpty() ? FluidStack.EMPTY : fluidOutput.copy();
        this.ticks = ticks;
    }

    public Ingredient getPrimaryInput() {
        return primaryInput;
    }

    public int getPrimaryCount() {
        return primaryCount;
    }

    public Ingredient getSecondaryInput() {
        return secondaryInput;
    }

    public int getSecondaryCount() {
        return secondaryCount;
    }

    public FluidStack getFluidInput() {
        return fluidInput.copy();
    }

    public ItemStack getItemOutput() {
        return itemOutput.copy();
    }

    public float getSecondaryChance() {
        return secondaryChance;
    }

    public FluidStack getFluidOutput() {
        return fluidOutput.copy();
    }

    public int getTicks() {
        return ticks;
    }

    public boolean matchesOrdered(ItemStack first, ItemStack second, FluidStack fluid) {
        if (!matchesFluid(fluid)) {
            return false;
        }
        if (first.isEmpty() || !primaryInput.test(first) || first.getCount() < primaryCount) {
            return false;
        }
        if (secondaryInput.isEmpty() || secondaryCount <= 0) {
            return true;
        }
        return !second.isEmpty() && secondaryInput.test(second) && second.getCount() >= secondaryCount;
    }

    public boolean matches(ItemStack slot0, ItemStack slot1, FluidStack fluid) {
        if (matchesOrdered(slot0, slot1, fluid)) {
            return true;
        }
        return !secondaryInput.isEmpty() && secondaryCount > 0 && matchesOrdered(slot1, slot0, fluid);
    }

    private boolean matchesFluid(FluidStack fluid) {
        if (fluidInput.isEmpty()) {
            return true;
        }
        return !fluid.isEmpty()
                && FluidStack.isSameFluidSameComponents(fluid, fluidInput)
                && fluid.getAmount() >= fluidInput.getAmount();
    }

    @Override
    public boolean matches(Input recipeInput, Level level) {
        return matches(recipeInput.primary(), recipeInput.secondary(), recipeInput.fluid());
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
        return secondaryInput.isEmpty()
                ? NonNullList.of(Ingredient.EMPTY, primaryInput)
                : NonNullList.of(Ingredient.EMPTY, primaryInput, secondaryInput);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(BioBlocks.MICROBIAL_FERMENTER);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BioRecipeTypes.MICROBIAL_FERMENTER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return BioRecipeTypes.MICROBIAL_FERMENTER.get();
    }

    public record Input(ItemStack primary, ItemStack secondary, FluidStack fluid) implements RecipeInput {

        @Override
        public ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> primary;
                case 1 -> secondary;
                default -> ItemStack.EMPTY;
            };
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public boolean isEmpty() {
            return primary.isEmpty() && secondary.isEmpty() && fluid.isEmpty();
        }
    }

    public static final class Serializer implements RecipeSerializer<FermenterRecipe> {

        public static final MapCodec<FermenterRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("primary_input").forGetter(FermenterRecipe::getPrimaryInput),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("primary_count", 1).forGetter(FermenterRecipe::getPrimaryCount),
                BioRecipeCodecs.optionalIngredientField("secondary_input").forGetter(FermenterRecipe::getSecondaryInput),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("secondary_count", 0).forGetter(FermenterRecipe::getSecondaryCount),
                FluidStack.lenientOtionalFieldOf("fluid_input").forGetter(r -> r.fluidInput),
                ItemStack.lenientOptionalFieldOf("item_output").forGetter(r -> r.itemOutput),
                Codec.floatRange(0.0F, 1.0F).optionalFieldOf("secondary_chance", 1.0F).forGetter(FermenterRecipe::getSecondaryChance),
                FluidStack.lenientOtionalFieldOf("fluid_output").forGetter(r -> r.fluidOutput),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("ticks", 300).forGetter(FermenterRecipe::getTicks)
        ).apply(instance, FermenterRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, FermenterRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork,
                Serializer::fromNetwork
        );

        private static void toNetwork(RegistryFriendlyByteBuf buf, FermenterRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.primaryInput);
            buf.writeVarInt(recipe.primaryCount);
            BioRecipeCodecs.writeOptionalIngredient(buf, recipe.secondaryInput);
            buf.writeVarInt(recipe.secondaryCount);
            FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.fluidInput);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.itemOutput);
            buf.writeFloat(recipe.secondaryChance);
            FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.fluidOutput);
            buf.writeVarInt(recipe.ticks);
        }

        private static FermenterRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            Ingredient primaryInput = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            int primaryCount = buf.readVarInt();
            Ingredient secondaryInput = BioRecipeCodecs.readOptionalIngredient(buf);
            int secondaryCount = buf.readVarInt();
            FluidStack fluidInput = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
            ItemStack itemOutput = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            float secondaryChance = buf.readFloat();
            FluidStack fluidOutput = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
            int ticks = buf.readVarInt();
            return new FermenterRecipe(
                    primaryInput,
                    primaryCount,
                    secondaryInput,
                    secondaryCount,
                    fluidInput,
                    itemOutput,
                    secondaryChance,
                    fluidOutput,
                    ticks
            );
        }

        @Override
        public MapCodec<FermenterRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FermenterRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
