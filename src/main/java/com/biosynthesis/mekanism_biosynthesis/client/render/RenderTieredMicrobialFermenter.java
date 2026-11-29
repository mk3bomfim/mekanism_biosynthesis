// language: Java, file: RenderTieredMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredMicrobialFermenter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.common.tier.FactoryTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

/**
 * Renders dynamic fluid column, spinning culture agitator, and orbiting bio-spores for Advanced, Elite & Ultimate Fermenters.
 */
public class RenderTieredMicrobialFermenter<T extends TileEntityTieredMicrobialFermenter> implements BlockEntityRenderer<T> {

    private static final ResourceLocation ADV_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/advanced/advanced_chassis");
    private static final ResourceLocation ELITE_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/elite/elite_chassis");
    private static final ResourceLocation ULT_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/ultimate/ultimate_chassis");
    private static final ResourceLocation GLOW_CORE = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/tier_glow_core");

    public RenderTieredMicrobialFermenter(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            @NotNull T tile,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        boolean active = tile.getActive();
        FactoryTier tier = tile.getTier();
        boolean elite = tier == FactoryTier.ELITE;
        boolean ultimate = tier == FactoryTier.ULTIMATE;
        long gameTime = tile.getLevel() == null ? 0L : tile.getLevel().getGameTime();
        float time = gameTime + partialTick;

        TextureAtlasSprite chassis = BioRenderUtil.getBlockSprite(ultimate ? ULT_CHASSIS : (elite ? ELITE_CHASSIS : ADV_CHASSIS));
        TextureAtlasSprite glow = BioRenderUtil.getBlockSprite(GLOW_CORE);
        RenderType cutout = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        RenderType translucent = Sheets.translucentCullBlockSheet();

        poseStack.pushPose();
        BioRenderUtil.applyFacingRotation(poseStack, tile.getBlockState());

        // 1. Agitator (cutout)
        float spinAngle = active ? time * (ultimate ? 14.0F : (elite ? 10.5F : 7.5F)) : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.5D, 8.5D / 16.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));
        // Central hub [-0.03..0.03]
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                -0.03F, -0.22F, -0.03F, 0.03F, 0.22F, 0.03F,
                0.70F, 0.72F, 0.76F, 1.0F, packedLight, packedOverlay);
        // 4 separate non-overlapping blades
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                0.03F, -0.04F, -0.02F, 0.18F, 0.04F, 0.02F,
                0.82F, 0.84F, 0.88F, 1.0F, packedLight, packedOverlay);
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                -0.18F, -0.04F, -0.02F, -0.03F, 0.04F, 0.02F,
                0.82F, 0.84F, 0.88F, 1.0F, packedLight, packedOverlay);
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                -0.02F, -0.04F, 0.03F, 0.02F, 0.04F, 0.18F,
                0.82F, 0.84F, 0.88F, 1.0F, packedLight, packedOverlay);
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                -0.02F, -0.04F, -0.18F, 0.02F, 0.04F, -0.03F,
                0.82F, 0.84F, 0.88F, 1.0F, packedLight, packedOverlay);
        poseStack.popPose();

        // 2. Bio-spores (tier_glow_core)
        if (active) {
            int spores = ultimate ? 8 : (elite ? 6 : 4);
            for (int i = 0; i < spores; i++) {
                float orbit = time * (ultimate ? 0.22F : (elite ? 0.18F : 0.14F)) + i * ((float) (Math.PI * 2.0D) / spores);
                float radius = 0.16F;
                float px = 0.5F + radius * Mth.cos(orbit);
                float pz = 0.5F + radius * Mth.sin(orbit);
                float py = (6.0F + 4.5F * (0.5F + 0.5F * Mth.sin(time * 0.11F + i * 1.3F))) / 16.0F;
                BioRenderUtil.renderTintedBox(poseStack, bufferSource, translucent, glow,
                        px - 0.024F, py, pz - 0.024F,
                        px + 0.024F, py + 0.048F, pz + 0.024F,
                        ultimate ? 0.92F : (elite ? 0.30F : 0.45F),
                        ultimate ? 0.55F : 0.95F,
                        ultimate ? 0.96F : (elite ? 0.98F : 0.42F),
                        0.92F, LightTexture.FULL_BRIGHT, packedOverlay);
            }
        }

        // 3. Translucent fluid column (last)
        FluidStack displayedFluid = !tile.getOutputFluidTank().isEmpty()
                ? tile.getOutputFluidTank().getFluid()
                : tile.getInputFluidTank().getFluid();
        if (!displayedFluid.isEmpty()) {
            int maxCap = Math.max(1, tile.getFluidCapacity());
            float fillRatio = Mth.clamp((float) displayedFluid.getAmount() / maxCap, 0.12F, 1.0F);
            IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(displayedFluid.getFluid());
            TextureAtlasSprite fluidSprite = Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ext.getStillTexture(displayedFluid));
            int tint = ext.getTintColor(displayedFluid);
            float r = ((tint >> 16) & 0xFF) / 255.0F;
            float g = ((tint >> 8) & 0xFF) / 255.0F;
            float b = (tint & 0xFF) / 255.0F;
            float topY = Mth.lerp(fillRatio, 5.2F / 16.0F, 13.8F / 16.0F);
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, translucent, fluidSprite,
                    4.2F / 16.0F, 4.6F / 16.0F, 4.2F / 16.0F,
                    11.8F / 16.0F, topY, 11.8F / 16.0F,
                    r, g, b, 0.85F, packedLight, packedOverlay);
        }

        poseStack.popPose();
    }
}
