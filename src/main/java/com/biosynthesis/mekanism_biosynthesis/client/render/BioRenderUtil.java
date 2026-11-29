// language: Java, file: BioRenderUtil.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mekanism.common.block.attribute.Attribute;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Shared 3D BER rendering utilities for Bio-Synthesis animated machines.
 */
public final class BioRenderUtil {

    private BioRenderUtil() {
    }

    public static void applyFacingRotation(PoseStack poseStack, BlockState state) {
        Direction facing = Attribute.getFacing(state);
        int yRot = switch (facing == null ? Direction.NORTH : facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        if (yRot != 0) {
            poseStack.translate(0.5D, 0.0D, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
            poseStack.translate(-0.5D, 0.0D, -0.5D);
        }
    }

    public static TextureAtlasSprite getBlockSprite(ResourceLocation location) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(location);
    }

    public static void renderTintedBox(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            RenderType renderType,
            TextureAtlasSprite sprite,
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            float r, float g, float b, float a,
            int light, int overlay
    ) {
        VertexConsumer vc = bufferSource.getBuffer(renderType);
        PoseStack.Pose pose = poseStack.last();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        // Down (-Y)
        addQuad(vc, pose, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, u0, v0, u1, v1, r, g, b, a, light, overlay, 0, -1, 0);
        // Up (+Y)
        addQuad(vc, pose, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, minX, maxY, minZ, u0, v0, u1, v1, r, g, b, a, light, overlay, 0, 1, 0);
        // North (-Z)
        addQuad(vc, pose, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, u0, v0, u1, v1, r, g, b, a, light, overlay, 0, 0, -1);
        // South (+Z)
        addQuad(vc, pose, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, u0, v0, u1, v1, r, g, b, a, light, overlay, 0, 0, 1);
        // West (-X)
        addQuad(vc, pose, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, u0, v0, u1, v1, r, g, b, a, light, overlay, -1, 0, 0);
        // East (+X)
        addQuad(vc, pose, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, u0, v0, u1, v1, r, g, b, a, light, overlay, 1, 0, 0);
    }

    private static void addQuad(
            VertexConsumer vc, PoseStack.Pose pose,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float u0, float v0, float u1, float v1,
            float r, float g, float b, float a,
            int light, int overlay,
            float nx, float ny, float nz
    ) {
        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(u1, v0).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }

    public static void renderGrowingSeed(
            ItemStack seedStack,
            float progress,
            boolean active,
            float time,
            double offsetX,
            double baseY,
            double offsetZ,
            float maxScale,
            Level level,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            int overlay
    ) {
        if (seedStack.isEmpty()) {
            return;
        }
        float sway = active ? 2.0F * Mth.sin(time * 0.09F + (float) (offsetX * 5.0D)) : 0.0F;

        if (seedStack.is(Items.MELON_SEEDS)) {
            BlockState state = progress >= 0.85F
                    ? Blocks.MELON.defaultBlockState()
                    : Blocks.MELON_STEM.defaultBlockState().setValue(BlockStateProperties.AGE_7, Mth.clamp(Math.round(progress * 7.0F), 0, 7));
            float scale = (progress >= 0.85F ? Mth.lerp(progress, 0.36F, 0.56F) : 0.68F) * maxScale;
            renderBlockCrop(state, scale, sway, offsetX, baseY, offsetZ, poseStack, bufferSource, light, overlay);
            return;
        }
        if (seedStack.is(Items.PUMPKIN_SEEDS)) {
            BlockState state = progress >= 0.85F
                    ? Blocks.PUMPKIN.defaultBlockState()
                    : Blocks.PUMPKIN_STEM.defaultBlockState().setValue(BlockStateProperties.AGE_7, Mth.clamp(Math.round(progress * 7.0F), 0, 7));
            float scale = (progress >= 0.85F ? Mth.lerp(progress, 0.36F, 0.56F) : 0.68F) * maxScale;
            renderBlockCrop(state, scale, sway, offsetX, baseY, offsetZ, poseStack, bufferSource, light, overlay);
            return;
        }

        if (seedStack.getItem() instanceof BlockItem blockItem) {
            BlockState state = resolveGrowthStageState(blockItem.getBlock().defaultBlockState(), progress);
            float baseScale = (state.getBlock() instanceof CropBlock || state.hasProperty(BlockStateProperties.AGE_7))
                    ? Mth.lerp(progress, 0.48F, 0.72F)
                    : Mth.lerp(progress, 0.24F, 0.68F);
            renderBlockCrop(state, baseScale * maxScale, sway, offsetX, baseY, offsetZ, poseStack, bufferSource, light, overlay);
        } else {
            float scale = Mth.lerp(progress, 0.28F, 0.72F) * maxScale;
            ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
            for (int i = 0; i < 2; i++) {
                poseStack.pushPose();
                poseStack.translate(offsetX, baseY + scale * 0.38D, offsetZ);
                poseStack.mulPose(Axis.YP.rotationDegrees(45.0F + i * 90.0F + sway));
                poseStack.scale(scale, scale, scale);
                itemRenderer.renderStatic(seedStack, ItemDisplayContext.FIXED, light, overlay, poseStack, bufferSource, level, 0);
                poseStack.popPose();
            }
        }
    }

    private static void renderBlockCrop(
            BlockState state,
            float scale,
            float sway,
            double offsetX,
            double baseY,
            double offsetZ,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            int overlay
    ) {
        poseStack.pushPose();
        poseStack.translate(offsetX, baseY, offsetZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(sway));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        dispatcher.renderSingleBlock(state, poseStack, bufferSource, light, overlay, ModelData.EMPTY, null);
        poseStack.popPose();
    }

    private static BlockState resolveGrowthStageState(BlockState state, float progress) {
        if (state.getBlock() instanceof CropBlock crop) {
            int maxAge = crop.getMaxAge();
            return crop.getStateForAge(Mth.clamp(Math.round(progress * maxAge), 0, maxAge));
        }
        if (state.hasProperty(BlockStateProperties.AGE_15)) {
            return state.setValue(BlockStateProperties.AGE_15, Mth.clamp(Math.round(progress * 15.0F), 0, 15));
        }
        if (state.hasProperty(BlockStateProperties.AGE_7)) {
            return state.setValue(BlockStateProperties.AGE_7, Mth.clamp(Math.round(progress * 7.0F), 0, 7));
        }
        if (state.hasProperty(BlockStateProperties.AGE_5)) {
            return state.setValue(BlockStateProperties.AGE_5, Mth.clamp(Math.round(progress * 5.0F), 0, 5));
        }
        if (state.hasProperty(BlockStateProperties.AGE_4)) {
            return state.setValue(BlockStateProperties.AGE_4, Mth.clamp(Math.round(progress * 4.0F), 0, 4));
        }
        if (state.hasProperty(BlockStateProperties.AGE_3)) {
            return state.setValue(BlockStateProperties.AGE_3, Mth.clamp(Math.round(progress * 3.0F), 0, 3));
        }
        if (state.hasProperty(BlockStateProperties.AGE_2)) {
            return state.setValue(BlockStateProperties.AGE_2, Mth.clamp(Math.round(progress * 2.0F), 0, 2));
        }
        if (state.hasProperty(BlockStateProperties.AGE_1)) {
            return state.setValue(BlockStateProperties.AGE_1, progress >= 0.5F ? 1 : 0);
        }
        return state;
    }
}
