// language: Java, file: RenderTieredNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredNitrogenFixer;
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
 * Animates 3 (Advanced), 5 (Elite), or 7 (Ultimate) reciprocating compressor rings and the central spinning core.
 */
public class RenderTieredNitrogenFixer<T extends TileEntityTieredNitrogenFixer> implements BlockEntityRenderer<T> {

    private static final ResourceLocation ADV_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/advanced/advanced_chassis");
    private static final ResourceLocation ELITE_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/elite/elite_chassis");
    private static final ResourceLocation ULT_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/ultimate/ultimate_chassis");
    private static final ResourceLocation GLOW_CORE = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/tier_glow_core");

    public RenderTieredNitrogenFixer(BlockEntityRendererProvider.Context context) {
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
        int rings = tile.getLaneCount();
        long gameTime = tile.getLevel() == null ? 0L : tile.getLevel().getGameTime();
        float time = gameTime + partialTick;
        float speed = active ? (float) tile.getEffectiveSpeedMultiplier() : 0.0F;

        TextureAtlasSprite chassis = BioRenderUtil.getBlockSprite(ultimate ? ULT_CHASSIS : (elite ? ELITE_CHASSIS : ADV_CHASSIS));
        TextureAtlasSprite glow = BioRenderUtil.getBlockSprite(GLOW_CORE);
        RenderType cutout = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        RenderType translucent = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);

        poseStack.pushPose();
        BioRenderUtil.applyFacingRotation(poseStack, tile.getBlockState());

        float ringHeight = rings >= 7 ? 0.65F / 16.0F : (rings >= 5 ? 0.8F / 16.0F : 1.1F / 16.0F);
        float pitch = rings >= 7 ? 1.25F / 16.0F : (rings >= 5 ? 1.7F / 16.0F : 2.5F / 16.0F);
        float startY = (rings >= 7 ? 4.7F : (rings >= 5 ? 5.0F : 6.0F)) / 16.0F;
        float maxStroke = rings >= 7 ? 0.024F : 0.04F;
        float rr = ultimate ? 0.72F : (elite ? 0.18F : 0.82F);
        float rg = ultimate ? 0.36F : (elite ? 0.82F : 0.16F);
        float rb = ultimate ? 0.86F : (elite ? 0.88F : 0.22F);
        for (int i = 0; i < rings; i++) {
            float stroke = active ? Mth.sin(time * 0.28F * speed + i * ((float) (Math.PI * 2.0D) / rings)) * maxStroke : 0.0F;
            float baseY = startY + i * pitch + stroke;
            float topY = baseY + ringHeight;
            // 4 hollow frame bars (outer 4.2..11.8, inner 5.6..10.4)
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                    4.2F / 16.0F, baseY, 4.2F / 16.0F, 11.8F / 16.0F, topY, 5.6F / 16.0F,
                    rr, rg, rb, 1.0F, packedLight, packedOverlay);
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                    4.2F / 16.0F, baseY, 10.4F / 16.0F, 11.8F / 16.0F, topY, 11.8F / 16.0F,
                    rr, rg, rb, 1.0F, packedLight, packedOverlay);
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                    4.2F / 16.0F, baseY, 5.6F / 16.0F, 5.6F / 16.0F, topY, 10.4F / 16.0F,
                    rr, rg, rb, 1.0F, packedLight, packedOverlay);
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                    10.4F / 16.0F, baseY, 5.6F / 16.0F, 11.8F / 16.0F, topY, 10.4F / 16.0F,
                    rr, rg, rb, 1.0F, packedLight, packedOverlay);
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 9.5D / 16.0D, 0.5D);
        if (active) {
            poseStack.mulPose(Axis.YP.rotationDegrees(time * (ultimate ? 10.5F : (elite ? 8.0F : 6.0F)) * speed));
        }
        BioRenderUtil.renderTintedBox(poseStack, bufferSource, translucent, glow,
                -0.11F, -0.18F, -0.11F,
                0.11F, 0.18F, 0.11F,
                ultimate ? (active ? 0.94F : 0.62F) : (elite ? (active ? 0.55F : 0.18F) : (active ? 0.25F : 0.45F)),
                ultimate ? (active ? 0.55F : 0.28F) : (active ? 0.92F : (elite ? 0.72F : 0.12F)),
                ultimate ? (active ? 0.98F : 0.70F) : (active ? 1.0F : (elite ? 0.78F : 0.16F)),
                active ? 0.88F : 0.45F,
                active ? LightTexture.FULL_BRIGHT : packedLight,
                packedOverlay);
        poseStack.popPose();

        poseStack.popPose();
    }
}
