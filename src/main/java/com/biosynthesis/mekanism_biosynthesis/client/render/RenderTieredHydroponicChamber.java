// language: Java, file: RenderTieredHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredHydroponicChamber;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

/**
 * Renders 3 crops (Advanced), 5 crops (Elite), or 7 crops (Ultimate) growing inside the 1x2x1 chamber.
 */
public class RenderTieredHydroponicChamber<T extends TileEntityTieredHydroponicChamber> implements BlockEntityRenderer<T> {

    private static final double SOIL_TOP_Y = 16.5D / 16.0D;
    private static final double[][] OFFSETS_3 = {
            { 0.30D, 0.33D },
            { 0.70D, 0.33D },
            { 0.50D, 0.68D }
    };
    private static final double[][] OFFSETS_5 = {
            { 0.28D, 0.28D },
            { 0.72D, 0.28D },
            { 0.50D, 0.50D },
            { 0.28D, 0.72D },
            { 0.72D, 0.72D }
    };
    private static final double[][] OFFSETS_7 = {
            { 0.33D, 0.28D },
            { 0.67D, 0.28D },
            { 0.28D, 0.50D },
            { 0.50D, 0.50D },
            { 0.72D, 0.50D },
            { 0.33D, 0.72D },
            { 0.67D, 0.72D }
    };

    public RenderTieredHydroponicChamber(BlockEntityRendererProvider.Context context) {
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
        long gameTime = tile.getLevel() == null ? 0L : tile.getLevel().getGameTime();
        float time = gameTime + partialTick;
        int renderLight = active
                ? LightTexture.FULL_BRIGHT
                : (tile.getLevel() != null ? LevelRenderer.getLightColor(tile.getLevel(), tile.getBlockPos().above()) : packedLight);

        int lanes = tile.getLaneCount();
        double[][] offsets = lanes >= 7 ? OFFSETS_7 : (lanes >= 5 ? OFFSETS_5 : OFFSETS_3);
        float maxScale = lanes >= 7 ? 0.28F : (lanes >= 5 ? 0.34F : 0.42F);

        poseStack.pushPose();
        BioRenderUtil.applyFacingRotation(poseStack, tile.getBlockState());

        for (int i = 0; i < Math.min(lanes, offsets.length); i++) {
            ItemStack seed = tile.getSeedSlots().get(i).getStack();
            if (!seed.isEmpty()) {
                float progress = (float) tile.getScaledProgress(i);
                BioRenderUtil.renderGrowingSeed(
                        seed,
                        progress,
                        active,
                        time,
                        offsets[i][0],
                        SOIL_TOP_Y,
                        offsets[i][1],
                        maxScale,
                        tile.getLevel(),
                        poseStack,
                        bufferSource,
                        renderLight,
                        packedOverlay
                );
            }
        }

        poseStack.popPose();
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(@NotNull T blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0D, pos.getY() + 2.0D, pos.getZ() + 1.0D);
    }
}
