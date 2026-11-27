// language: Java, file: RenderHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

/**
 * Botany Pots-style 3D crop growth renderer for the 1x2 Hydroponic Growth Chamber.
 */
public class RenderHydroponicChamber implements BlockEntityRenderer<TileEntityHydroponicChamber> {

    private static final float SOIL_TOP_Y = 16.5F / 16.0F;

    public RenderHydroponicChamber(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            @NotNull TileEntityHydroponicChamber tile,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack seedStack = tile.getSeedSlot().getStack();
        if (seedStack.isEmpty()) {
            return;
        }

        boolean active = tile.getActive();
        long gameTime = tile.getLevel() == null ? 0L : tile.getLevel().getGameTime();
        float time = gameTime + partialTick;
        float progress = (float) tile.getScaledProgress();
        int renderLight = active ? LightTexture.FULL_BRIGHT : packedLight;

        if (seedStack.is(Items.MELON_SEEDS)) {
            BlockState state = progress >= 0.85F
                    ? Blocks.MELON.defaultBlockState()
                    : Blocks.MELON_STEM.defaultBlockState().setValue(BlockStateProperties.AGE_7, Mth.clamp(Math.round(progress * 7.0F), 0, 7));
            renderCropState(state, progress >= 0.85F ? Mth.lerp(progress, 0.36F, 0.56F) : 0.68F, active, time, poseStack, bufferSource, renderLight, packedOverlay);
            return;
        }

        if (seedStack.is(Items.PUMPKIN_SEEDS)) {
            BlockState state = progress >= 0.85F
                    ? Blocks.PUMPKIN.defaultBlockState()
                    : Blocks.PUMPKIN_STEM.defaultBlockState().setValue(BlockStateProperties.AGE_7, Mth.clamp(Math.round(progress * 7.0F), 0, 7));
            renderCropState(state, progress >= 0.85F ? Mth.lerp(progress, 0.36F, 0.56F) : 0.68F, active, time, poseStack, bufferSource, renderLight, packedOverlay);
            return;
        }

        if (seedStack.getItem() instanceof BlockItem blockItem) {
            BlockState state = resolveGrowthStageState(blockItem.getBlock().defaultBlockState(), progress);
            boolean isAgeCrop = state.getBlock() instanceof CropBlock
                    || state.hasProperty(BlockStateProperties.AGE_7)
                    || state.hasProperty(BlockStateProperties.AGE_5)
                    || state.hasProperty(BlockStateProperties.AGE_4)
                    || state.hasProperty(BlockStateProperties.AGE_3)
                    || state.hasProperty(BlockStateProperties.AGE_2)
                    || state.hasProperty(BlockStateProperties.AGE_1);
            float scale = isAgeCrop ? Mth.lerp(progress, 0.48F, 0.72F) : Mth.lerp(progress, 0.24F, 0.68F);
            renderCropState(state, scale, active, time, poseStack, bufferSource, renderLight, packedOverlay);
        } else {
            renderFallbackItemSprout(seedStack, progress, active, time, tile, poseStack, bufferSource, renderLight, packedOverlay);
        }
    }

    private static void renderCropState(
            BlockState state,
            float scale,
            boolean active,
            float time,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            int overlay
    ) {
        float sway = active ? 1.8F * Mth.sin(time * 0.08F) : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.5D, SOIL_TOP_Y, 0.5D);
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

    private static void renderFallbackItemSprout(
            ItemStack seedStack,
            float progress,
            boolean active,
            float time,
            TileEntityHydroponicChamber tile,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            int overlay
    ) {
        float scale = Mth.lerp(progress, 0.28F, 0.72F);
        float sway = active ? 2.5F * Mth.sin(time * 0.08F) : 0.0F;
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.translate(0.5D, SOIL_TOP_Y + scale * 0.38D, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(45.0F + i * 90.0F + sway));
            poseStack.scale(scale, scale, scale);
            itemRenderer.renderStatic(seedStack, ItemDisplayContext.FIXED, light, overlay, poseStack, bufferSource, tile.getLevel(), 0);
            poseStack.popPose();
        }
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(@NotNull TileEntityHydroponicChamber blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0D, pos.getY() + 2.0D, pos.getZ() + 1.0D);
    }
}
