// language: Java, file: BioFluids.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidDeferredRegister.MekanismFluidType;
import mekanism.common.registration.impl.FluidRegistryObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * Custom liquids, fluid types, liquid blocks, and bucket items.
 */
public final class BioFluids {

    public static final FluidDeferredRegister FLUIDS =
            new FluidDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final FluidRegistryObject<MekanismFluidType, BaseFlowingFluid.Source, BaseFlowingFluid.Flowing, LiquidBlock, BucketItem> WOOD_VINEGAR =
            registerFluid("wood_vinegar", 1200, 1050);

    public static final FluidRegistryObject<MekanismFluidType, BaseFlowingFluid.Source, BaseFlowingFluid.Flowing, LiquidBlock, BucketItem> MICROBIAL_INOCULANT =
            registerFluid("microbial_inoculant", 1000, 1020);

    public static final FluidRegistryObject<MekanismFluidType, BaseFlowingFluid.Source, BaseFlowingFluid.Flowing, LiquidBlock, BucketItem> LIQUID_NPK =
            registerFluid("liquid_npk", 1500, 1150);

    public static final FluidRegistryObject<MekanismFluidType, BaseFlowingFluid.Source, BaseFlowingFluid.Flowing, LiquidBlock, BucketItem> BIO_RESIN =
            registerFluid("bio_resin", 2500, 1250);

    private static FluidRegistryObject<MekanismFluidType, BaseFlowingFluid.Source, BaseFlowingFluid.Flowing, LiquidBlock, BucketItem> registerFluid(
            String name,
            int viscosity,
            int density
    ) {
        ResourceLocation still = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/" + name + "_still");
        ResourceLocation flow = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/" + name + "_flow");
        return FLUIDS.register(
                name,
                properties -> properties.viscosity(viscosity).density(density),
                render -> render.texture(still, flow).tint(0xFFFFFFFF)
        );
    }

    private BioFluids() {
    }
}
