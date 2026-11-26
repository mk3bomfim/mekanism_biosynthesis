// language: Java, file: HydroponicRecipe.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.recipe;

import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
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
import org.jetbrains.annotations.Nullable;

/**
 * Closed-loop hydroponic cultivation recipe. Seed acts as a non-consumed catalyst gated by Spectrum Grow Bulb tier.
 */
public final class HydroponicRecipe implements Recipe<HydroponicRecipe.Input> {

    private final Ingredient seed;
    private final BulbTier minTier;
    private final List<ItemStack> outputs;
    private final int ticks;

    public HydroponicRecipe(Ingredient seed, BulbTier minTier, List<ItemStack> outputs, int ticks) {
        this.seed = Objects.requireNonNull(seed, "seed must not be null");
        this.minTier = Objects.requireNonNull(minTier, "minTier must not be null");
        Objects.requireNonNull(outputs, "outputs must not be null");
        if (outputs.isEmpty()) {
            throw new IllegalArgumentException("outputs must contain at least one ItemStack");
        }
        if (ticks < 1) {
            throw new IllegalArgumentException("ticks must be >= 1");
        }
        this.outputs = outputs.stream()
                .filter(stack -> stack != null && !stack.isEmpty())
                .limit(4)
                .map(ItemStack::copy)
                .toList();
        if (this.outputs.isEmpty()) {
            throw new IllegalArgumentException("outputs must contain at least one non-empty ItemStack");
        }
        this.ticks = ticks;
    }

    public Ingredient getSeed() {
        return seed;
    }

    public BulbTier getMinTier() {
        return minTier;
    }

    public List<ItemStack> getOutputs() {
        return outputs.stream().map(ItemStack::copy).toList();
    }

    public int getTicks() {
        return ticks;
    }

    public boolean matches(ItemStack seedStack, @Nullable BulbTier installedTier) {
        return installedTier != null
                && installedTier.ordinal() >= minTier.ordinal()
                && !seedStack.isEmpty()
                && seed.test(seedStack);
    }

    @Override
    public boolean matches(Input recipeInput, Level level) {
        return matches(recipeInput.seed(), recipeInput.installedTier());
    }

    @Override
    public ItemStack assemble(Input recipeInput, HolderLookup.Provider registries) {
        return outputs.getFirst().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputs.getFirst().copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, seed);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(BioBlocks.HYDROPONIC_CHAMBER);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BioRecipeTypes.HYDROPONIC_CHAMBER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return BioRecipeTypes.HYDROPONIC_CHAMBER.get();
    }

    public record Input(ItemStack seed, @Nullable BulbTier installedTier) implements RecipeInput {

        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? seed : ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return seed.isEmpty();
        }
    }

    public static final class Serializer implements RecipeSerializer<HydroponicRecipe> {

        public static final MapCodec<HydroponicRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("seed").forGetter(HydroponicRecipe::getSeed),
                BulbTier.CODEC.optionalFieldOf("min_tier", BulbTier.BASIC).forGetter(HydroponicRecipe::getMinTier),
                ItemStack.CODEC.listOf(1, 4).fieldOf("outputs").forGetter(r -> r.outputs),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("ticks", 400).forGetter(HydroponicRecipe::getTicks)
        ).apply(instance, HydroponicRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, HydroponicRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork,
                Serializer::fromNetwork
        );

        private static void toNetwork(RegistryFriendlyByteBuf buf, HydroponicRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.seed);
            BulbTier.STREAM_CODEC.encode(buf, recipe.minTier);
            ItemStack.LIST_STREAM_CODEC.encode(buf, recipe.outputs);
            buf.writeVarInt(recipe.ticks);
        }

        private static HydroponicRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            Ingredient seed = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            BulbTier minTier = BulbTier.STREAM_CODEC.decode(buf);
            List<ItemStack> outputs = ItemStack.LIST_STREAM_CODEC.decode(buf);
            int ticks = buf.readVarInt();
            return new HydroponicRecipe(seed, minTier, outputs, ticks);
        }

        @Override
        public MapCodec<HydroponicRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, HydroponicRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
