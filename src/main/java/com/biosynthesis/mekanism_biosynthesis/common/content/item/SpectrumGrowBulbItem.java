// language: Java, file: SpectrumGrowBulbItem.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.content.item;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioDataComponents;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Spectrum Grow Bulb installed in the Hydroponic Growth Chamber to unlock crop tiers and scale yield.
 */
public class SpectrumGrowBulbItem extends Item {

    private final BulbTier tier;

    public SpectrumGrowBulbItem(BulbTier tier, Properties properties) {
        super(properties.component(BioDataComponents.GROW_BULB_TIER, tier));
        this.tier = tier;
    }

    public BulbTier getTier() {
        return tier;
    }

    public static BulbTier getTier(ItemStack stack) {
        BulbTier stored = stack.get(BioDataComponents.GROW_BULB_TIER);
        if (stored != null) {
            return stored;
        }
        if (stack.getItem() instanceof SpectrumGrowBulbItem bulb) {
            return bulb.getTier();
        }
        return BulbTier.BASIC;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        BulbTier effectiveTier = getTier(stack);
        tooltipComponents.add(Component.translatable(
                "tooltip.mekanism_biosynthesis.grow_bulb.yield",
                effectiveTier.getYieldMultiplier()
        ).withStyle(ChatFormatting.GREEN));
        tooltipComponents.add(Component.translatable(
                "tooltip.mekanism_biosynthesis.grow_bulb.tier." + effectiveTier.getSerializedName()
        ).withStyle(ChatFormatting.GRAY));
    }

    public enum BulbTier implements StringRepresentable {
        BASIC(1.0F, false, false, false),
        ADVANCED(1.5F, true, false, false),
        ELITE(2.0F, true, true, false),
        ULTIMATE(3.0F, true, true, true);

        public static final Codec<BulbTier> CODEC = StringRepresentable.fromEnum(BulbTier::values);
        public static final StreamCodec<ByteBuf, BulbTier> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
                index -> values()[Math.max(0, Math.min(index, values().length - 1))],
                Enum::ordinal
        );

        private final float yieldMultiplier;
        private final boolean allowsNether;
        private final boolean allowsAquaticAndCave;
        private final boolean allowsEndAndModded;

        BulbTier(float yieldMultiplier, boolean allowsNether, boolean allowsAquaticAndCave, boolean allowsEndAndModded) {
            this.yieldMultiplier = yieldMultiplier;
            this.allowsNether = allowsNether;
            this.allowsAquaticAndCave = allowsAquaticAndCave;
            this.allowsEndAndModded = allowsEndAndModded;
        }

        public float getYieldMultiplier() {
            return yieldMultiplier;
        }

        public boolean allowsNether() {
            return allowsNether;
        }

        public boolean allowsAquaticAndCave() {
            return allowsAquaticAndCave;
        }

        public boolean allowsEndAndModded() {
            return allowsEndAndModded;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
