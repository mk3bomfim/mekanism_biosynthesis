// language: Java, file: BioDataComponents.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * NeoForge DataComponentType registrations replacing legacy item NBT.
 */
public final class BioDataComponents {

    public static final String MOD_ID = "mekanism_biosynthesis";

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SCANNER_ENERGY =
            DATA_COMPONENTS.registerComponentType(
                    "scanner_energy",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> CAPSULE_FLUID =
            DATA_COMPONENTS.registerComponentType(
                    "capsule_fluid",
                    builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CAPSULE_NUTRITION =
            DATA_COMPONENTS.registerComponentType(
                    "capsule_nutrition",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SpectrumGrowBulbItem.BulbTier>> GROW_BULB_TIER =
            DATA_COMPONENTS.registerComponentType(
                    "grow_bulb_tier",
                    builder -> builder
                            .persistent(SpectrumGrowBulbItem.BulbTier.CODEC)
                            .networkSynchronized(SpectrumGrowBulbItem.BulbTier.STREAM_CODEC)
            );

    private BioDataComponents() {
    }
}
