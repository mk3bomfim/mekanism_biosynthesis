// language: Java, file: XRayScannerModule.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.content.gear;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import mekanism.api.annotations.ParametersAreNotNullByDefault;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.config.ModuleConfig;
import mekanism.api.text.IHasTextComponent;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * MekaSuit Helmet module that enables configurable through-walls block & ore scanning.
 */
@ParametersAreNotNullByDefault
public class XRayScannerModule implements ICustomModule<XRayScannerModule> {

    public static final ResourceLocation CONFIG_SCAN_RADIUS =
            ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "xray_radius");
    public static final ResourceLocation CONFIG_RENDER_MODE =
            ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "xray_render_mode");

    public XRayScannerModule(IModule<XRayScannerModule> module) {
    }

    @Override
    public void tickServer(
            IModule<XRayScannerModule> module,
            IModuleContainer moduleContainer,
            ItemStack stack,
            Player player
    ) {
        if (!module.isEnabled()) {
            return;
        }
        long fePerTick = getScanRadius(module).fePerTick();
        long joulesNeeded = EnergyUnit.FORGE_ENERGY.convertFrom(fePerTick);
        if (module.canUseEnergy(player, stack, joulesNeeded)) {
            module.useEnergy(player, stack, joulesNeeded);
        }
    }

    public static ScanRadius getScanRadius(IModule<XRayScannerModule> module) {
        ModuleConfig<ScanRadius> cfg = module.getConfig(CONFIG_SCAN_RADIUS);
        return cfg != null ? cfg.get() : ScanRadius.R_24;
    }

    public static RenderMode getRenderMode(IModule<XRayScannerModule> module) {
        ModuleConfig<RenderMode> cfg = module.getConfig(CONFIG_RENDER_MODE);
        return cfg != null ? cfg.get() : RenderMode.OUTLINE_AND_FILL;
    }

    public enum ScanRadius implements IHasTextComponent, StringRepresentable {
        R_8(8, 50L, "r_8", "8 Blocks"),
        R_16(16, 100L, "r_16", "16 Blocks"),
        R_24(24, 175L, "r_24", "24 Blocks"),
        R_32(32, 250L, "r_32", "32 Blocks"),
        R_48(48, 500L, "r_48", "48 Blocks");

        public static final IntFunction<ScanRadius> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        public static final Codec<ScanRadius> CODEC = StringRepresentable.fromEnum(ScanRadius::values);
        public static final StreamCodec<ByteBuf, ScanRadius> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

        private final int blocks;
        private final long fePerTick;
        private final String name;
        private final Component label;

        ScanRadius(int blocks, long fePerTick, String name, String label) {
            this.blocks = blocks;
            this.fePerTick = fePerTick;
            this.name = name;
            this.label = Component.literal(label);
        }

        public int blocks() {
            return blocks;
        }

        public long fePerTick() {
            return fePerTick;
        }

        @Override
        public Component getTextComponent() {
            return label;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public enum RenderMode implements IHasTextComponent, StringRepresentable {
        OUTLINE_AND_FILL(true, true, "outline_and_fill", "Outline + Fill"),
        OUTLINE_ONLY(true, false, "outline_only", "Outline Only"),
        FILL_ONLY(false, true, "fill_only", "Fill Only");

        public static final IntFunction<RenderMode> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        public static final Codec<RenderMode> CODEC = StringRepresentable.fromEnum(RenderMode::values);
        public static final StreamCodec<ByteBuf, RenderMode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

        private final boolean outline;
        private final boolean fill;
        private final String name;
        private final Component label;

        RenderMode(boolean outline, boolean fill, String name, String label) {
            this.outline = outline;
            this.fill = fill;
            this.name = name;
            this.label = Component.literal(label);
        }

        public boolean drawOutline() {
            return outline;
        }

        public boolean drawFill() {
            return fill;
        }

        @Override
        public Component getTextComponent() {
            return label;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
