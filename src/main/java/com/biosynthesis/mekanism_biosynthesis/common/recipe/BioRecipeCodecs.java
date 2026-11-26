// language: Java, file: BioRecipeCodecs.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.recipe;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Shared codec and network serialization helpers for Bio-Synthesis machine recipes.
 */
final class BioRecipeCodecs {

    private BioRecipeCodecs() {
    }

    static MapCodec<ChemicalStack> optionalChemicalField(String fieldName) {
        return ChemicalStack.CODEC.lenientOptionalFieldOf(fieldName)
                .xmap(opt -> opt.orElse(ChemicalStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
    }

    static MapCodec<Ingredient> optionalIngredientField(String fieldName) {
        return Ingredient.CODEC_NONEMPTY.lenientOptionalFieldOf(fieldName)
                .xmap(opt -> opt.orElse(Ingredient.EMPTY), ing -> ing.isEmpty() ? Optional.empty() : Optional.of(ing));
    }

    static void writeOptionalIngredient(RegistryFriendlyByteBuf buf, Ingredient ingredient) {
        boolean present = !ingredient.isEmpty();
        buf.writeBoolean(present);
        if (present) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    static Ingredient readOptionalIngredient(RegistryFriendlyByteBuf buf) {
        return buf.readBoolean() ? Ingredient.CONTENTS_STREAM_CODEC.decode(buf) : Ingredient.EMPTY;
    }
}
