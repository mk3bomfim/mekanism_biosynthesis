// language: Java, file: RenderTieredPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredPyrolyticRetort;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.common.tier.FactoryTier;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;

/**
 * Animates top heat impeller and active furnace/plasma embers for Advanced, Elite, and Ultimate Pyrolytic Retorts.
 */
public class RenderTieredPyrolyticRetort<T extends TileEntityTieredPyrolyticRetort> implements BlockEntityRenderer<T> {

    private static final ResourceLocation ADV_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/advanced/advanced_chassis");
    private static final ResourceLocation ADV_GLOW = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/advanced/advanced_led");
    private static final ResourceLocation ELITE_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/elite/elite_chassis");
    private static final ResourceLocation ELITE_GLOW = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/elite/elite_led");
    private static final ResourceLocation ULT_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/ultimate/ultimate_chassis");
    private static final ResourceLocation ULT_GLOW = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/ultimate/ultimate_led");

    public RenderTieredPyrolyticRetort(BlockEntityRendererProvider.Context context) {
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
        boolean overdrive = tile.isOverdriveActive();
        FactoryTier tier = tile.getTier();
        boolean elite = tier == FactoryTier.ELITE;
        boolean ultimate = tier == FactoryTier.ULTIMATE;
        long gameTime = tile.getLevel() == null ? 0L : tile.getLevel().getGameTime();
        float time = gameTime + partialTick;

        TextureAtlasSprite chassis = BioRenderUtil.getBlockSprite(ultimate ? ULT_CHASSIS : (elite ? ELITE_CHASSIS : ADV_CHASSIS));
        TextureAtlasSprite glow = BioRenderUtil.getBlockSprite(ultimate ? ULT_GLOW : (elite ? ELITE_GLOW : ADV_GLOW));
        RenderType cutout = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        RenderType translucent = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);

        poseStack.pushPose();
        BioRenderUtil.applyFacingRotation(poseStack, tile.getBlockState());

        // Rotating top thermal impeller
        float spinRate = active ? (float) (4.0D * tile.getHeatSpeedMultiplier()) : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.5D, 14.5D / 16.0D, 0.5D);
        if (spinRate > 0.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(time * spinRate));
        }
        float br = ultimate ? 0.72F : (elite ? 0.24F : 0.78F);
        float bg = ultimate ? 0.34F : (elite ? 0.78F : 0.22F);
        float bb = ultimate ? 0.86F : (elite ? 0.85F : 0.24F);
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                -0.22F, -0.025F, -0.04F, 0.22F, 0.025F, 0.04F,
                br, bg, bb, 1.0F, packedLight, packedOverlay);
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                -0.04F, -0.025F, -0.22F, 0.04F, 0.025F, 0.22F,
                br, bg, bb, 1.0F, packedLight, packedOverlay);
        poseStack.popPose();

        // Active combustion / plasma glow & rising embers
        if (active || overdrive) {
            float pulse = 0.72F + 0.28F * Mth.sin(time * 0.24F);
            float r = ultimate ? (overdrive ? 0.96F : 0.78F) : (elite ? (overdrive ? 0.55F : 0.20F) : (overdrive ? 1.0F : 0.92F));
            float g = ultimate ? (0.48F * pulse) : (elite ? (0.85F * pulse) : (overdrive ? 0.42F * pulse : 0.16F * pulse));
            float b = ultimate ? 0.98F : (elite ? 1.0F : (overdrive ? 0.12F : 0.18F));
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, translucent, glow,
                    4.5F / 16.0F, 5.5F / 16.0F, 1.0F / 16.0F,
                    11.5F / 16.0F, 10.5F / 16.0F, 2.2F / 16.0F,
                    r, g, b, 0.85F, LightTexture.FULL_BRIGHT, packedOverlay);

            int sparks = tile.getLaneCount();
            for (int i = 0; i < sparks; i++) {
                float cycle = (time * 0.05F + i * (1.0F / sparks)) % 1.0F;
                float x = (4.8F + i * (6.4F / sparks) + Mth.sin(time * 0.2F + i) * 0.35F) / 16.0F;
                float y = (5.5F + cycle * 4.5F) / 16.0F;
                BioRenderUtil.renderTintedBox(poseStack, bufferSource, translucent, glow,
                        x - 0.022F, y, 0.9F / 16.0F,
                        x + 0.022F, y + 0.045F, 1.4F / 16.0F,
                        ultimate ? 0.96F : (elite ? 0.72F : 1.0F),
                        ultimate ? 0.74F : (elite ? 0.96F : 0.65F),
                        ultimate ? 1.0F : (elite ? 1.0F : 0.20F),
                        0.95F - cycle * 0.6F, LightTexture.FULL_BRIGHT, packedOverlay);
            }
        }

        poseStack.popPose();
    }
}
