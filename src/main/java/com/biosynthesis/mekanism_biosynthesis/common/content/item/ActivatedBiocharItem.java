// language: Java, file: ActivatedBiocharItem.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.content.item;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

/**
 * High-surface-area activated carbon serving as furnace fuel, infuser material, and remediation sorbent.
 */
public class ActivatedBiocharItem extends Item {

    public static final int DEFAULT_BURN_TICKS = 3200;

    public ActivatedBiocharItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return BioConfig.SERVER_SPEC.isLoaded()
                ? BioConfig.ACTIVATED_BIOCHAR_BURN_TICKS.get()
                : DEFAULT_BURN_TICKS;
    }
}
