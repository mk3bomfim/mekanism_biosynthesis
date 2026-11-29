// language: Java, file: XRayWorldRenderer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.xray;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.content.gear.XRayScannerModule;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioModules;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Pure NeoForge/Minecraft through-walls block & ore highlight renderer (PotionsMaster-style OreSight effect).
 */
@EventBusSubscriber(modid = MekaBioSynthesis.MOD_ID, value = Dist.CLIENT)
public final class XRayWorldRenderer {

    private static final int SCAN_INTERVAL_TICKS = 10;
    private static final List<TargetHit> CACHED_HITS = new ArrayList<>();
    private static long lastScanTick = -1L;
    private static BlockPos lastScanOrigin = BlockPos.ZERO;
    private static int lastScanRadius = -1;

    private XRayWorldRenderer() {
    }

    public static void invalidateCache() {
        lastScanTick = -1L;
        CACHED_HITS.clear();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null) {
            return;
        }

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        IModule<XRayScannerModule> module = IModuleHelper.INSTANCE.getIfEnabled(helmet, BioModules.MODULE_XRAY_SCANNER_UNIT);
        if (module == null) {
            return;
        }

        XRayScannerModule.ScanRadius scanRadius = XRayScannerModule.getScanRadius(module);
        XRayScannerModule.RenderMode renderMode = XRayScannerModule.getRenderMode(module);

        long joulesNeeded = EnergyUnit.FORGE_ENERGY.convertFrom(scanRadius.fePerTick());
        if (!module.canUseEnergy(player, helmet, joulesNeeded)) {
            return;
        }

        int radius = scanRadius.blocks();
        long gameTime = level.getGameTime();
        BlockPos playerPos = player.blockPosition();
        if (lastScanTick < 0
                || gameTime - lastScanTick >= SCAN_INTERVAL_TICKS
                || lastScanRadius != radius
                || playerPos.distSqr(lastScanOrigin) > 4.0D) {
            rescan(level, playerPos, radius);
            lastScanTick = gameTime;
            lastScanOrigin = playerPos;
            lastScanRadius = radius;
        }

        if (CACHED_HITS.isEmpty()) {
            return;
        }

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f matrix = poseStack.last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        if (renderMode.drawFill()) {
            renderFaces(matrix);
        }
        if (renderMode.drawOutline()) {
            renderOutlines(matrix);
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static void rescan(Level level, BlockPos origin, int radius) {
        CACHED_HITS.clear();
        XRayTargetManager.ensureLoaded();
        int rSq = radius * radius;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = Math.max(level.getMinBuildHeight(), origin.getY() - radius);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, origin.getY() + radius);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int horizSq = dx * dx + dz * dz;
                if (horizSq > rSq) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    int dy = y - origin.getY();
                    if (horizSq + dy * dy > rSq) {
                        continue;
                    }
                    cursor.set(origin.getX() + dx, y, origin.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (!state.isAir()) {
                        int color = XRayTargetManager.getMatchColor(state);
                        if (color != 0) {
                            CACHED_HITS.add(new TargetHit(cursor.immutable(), color));
                        }
                    }
                }
            }
        }
    }

    private static void renderFaces(Matrix4f matrix) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (TargetHit hit : CACHED_HITS) {
            float r = ((hit.argb >> 16) & 0xFF) / 255.0F;
            float g = ((hit.argb >> 8) & 0xFF) / 255.0F;
            float b = (hit.argb & 0xFF) / 255.0F;
            float a = 0.22F;
            float x0 = hit.pos.getX();
            float y0 = hit.pos.getY();
            float z0 = hit.pos.getZ();
            float x1 = x0 + 1.0F;
            float y1 = y0 + 1.0F;
            float z1 = z0 + 1.0F;

            // Bottom (-Y)
            quad(buffer, matrix, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, b, a);
            // Top (+Y)
            quad(buffer, matrix, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b, a);
            // North (-Z)
            quad(buffer, matrix, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, r, g, b, a);
            // South (+Z)
            quad(buffer, matrix, x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1, r, g, b, a);
            // West (-X)
            quad(buffer, matrix, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0, r, g, b, a);
            // East (+X)
            quad(buffer, matrix, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, r, g, b, a);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private static void renderOutlines(Matrix4f matrix) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        for (TargetHit hit : CACHED_HITS) {
            float r = ((hit.argb >> 16) & 0xFF) / 255.0F;
            float g = ((hit.argb >> 8) & 0xFF) / 255.0F;
            float b = (hit.argb & 0xFF) / 255.0F;
            float a = 0.95F;
            float x0 = hit.pos.getX();
            float y0 = hit.pos.getY();
            float z0 = hit.pos.getZ();
            float x1 = x0 + 1.0F;
            float y1 = y0 + 1.0F;
            float z1 = z0 + 1.0F;

            // Bottom edges
            line(buffer, matrix, x0, y0, z0, x1, y0, z0, r, g, b, a);
            line(buffer, matrix, x1, y0, z0, x1, y0, z1, r, g, b, a);
            line(buffer, matrix, x1, y0, z1, x0, y0, z1, r, g, b, a);
            line(buffer, matrix, x0, y0, z1, x0, y0, z0, r, g, b, a);
            // Top edges
            line(buffer, matrix, x0, y1, z0, x1, y1, z0, r, g, b, a);
            line(buffer, matrix, x1, y1, z0, x1, y1, z1, r, g, b, a);
            line(buffer, matrix, x1, y1, z1, x0, y1, z1, r, g, b, a);
            line(buffer, matrix, x0, y1, z1, x0, y1, z0, r, g, b, a);
            // Vertical edges
            line(buffer, matrix, x0, y0, z0, x0, y1, z0, r, g, b, a);
            line(buffer, matrix, x1, y0, z0, x1, y1, z0, r, g, b, a);
            line(buffer, matrix, x1, y0, z1, x1, y1, z1, r, g, b, a);
            line(buffer, matrix, x0, y0, z1, x0, y1, z1, r, g, b, a);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private static void quad(
            BufferBuilder buf, Matrix4f m,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float r, float g, float b, float a
    ) {
        buf.addVertex(m, x0, y0, z0).setColor(r, g, b, a);
        buf.addVertex(m, x1, y1, z1).setColor(r, g, b, a);
        buf.addVertex(m, x2, y2, z2).setColor(r, g, b, a);
        buf.addVertex(m, x3, y3, z3).setColor(r, g, b, a);
    }

    private static void line(
            BufferBuilder buf, Matrix4f m,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float r, float g, float b, float a
    ) {
        buf.addVertex(m, x0, y0, z0).setColor(r, g, b, a);
        buf.addVertex(m, x1, y1, z1).setColor(r, g, b, a);
    }

    private record TargetHit(BlockPos pos, int argb) {
    }
}
