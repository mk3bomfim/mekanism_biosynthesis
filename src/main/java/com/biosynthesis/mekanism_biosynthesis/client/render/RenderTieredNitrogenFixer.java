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
    private static final ResourceLocation ADV_GLOW = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/advanced/advanced_led");
    private static final ResourceLocation ELITE_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/elite/elite_chassis");
    private static final ResourceLocation ELITE_GLOW = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/elite/elite_led");
    private static final ResourceLocation ULT_CHASSIS = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/ultimate/ultimate_chassis");
    private static final ResourceLocation ULT_GLOW = ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "block/ultimate/ultimate_led");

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
        TextureAtlasSprite glow = BioRenderUtil.getBlockSprite(ultimate ? ULT_GLOW : (elite ? ELITE_GLOW : ADV_GLOW));
        RenderType cutout = RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS);
        RenderType translucent = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);

        poseStack.pushPose();
        BioRenderUtil.applyFacingRotation(poseStack, tile.getBlockState());

        float ringHeight = rings >= 7 ? 0.65F / 16.0F : (rings >= 5 ? 0.8F / 16.0F : 1.1F / 16.0F);
        float pitch = rings >= 7 ? 1.25F / 16.0F : (rings >= 5 ? 1.7F / 16.0F : 2.5F / 16.0F);
        float startY = (rings >= 7 ? 4.7F : (rings >= 5 ? 5.0F : 6.0F)) / 16.0F;
        for (int i = 0; i < rings; i++) {
            float stroke = active ? Mth.sin(time * 0.28F * speed + i * ((float) (Math.PI * 2.0D) / rings)) * 0.04F : 0.0F;
            float baseY = startY + i * pitch + stroke;
            BioRenderUtil.renderTintedBox(poseStack, bufferSource, cutout, chassis,
                    3.2F / 16.0F, baseY, 3.2F / 16.0F,
                    12.8F / 16.0F, baseY + ringHeight, 12.8F / 16.0F,
                    ultimate ? 0.72F : (elite ? 0.18F : 0.82F),
                    ultimate ? 0.36F : (elite ? 0.82F : 0.16F),
                    ultimate ? 0.86F : (elite ? 0.88F : 0.22F),
                    1.0F, packedLight, packedOverlay);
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
