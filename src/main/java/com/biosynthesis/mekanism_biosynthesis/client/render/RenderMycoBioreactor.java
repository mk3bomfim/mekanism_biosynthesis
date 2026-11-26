package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorCasing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.FluidTextureType;
import mekanism.client.render.MekanismRenderer.Model3D;
import mekanism.client.render.RenderResizableCuboid.FaceDisplay;
import mekanism.client.render.tileentity.MultiblockTileEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

/**
 * Full 3D renderer for the formed Myco-Bioreactor (3x3x3 to 7x7x7):
 * 1. Neutralized Ash recovery trays + rising ash deposits on the floor (Diagram C).
 * 2. Procedural bioluminescent voxel mycelium scaling with interior volume & post-construction growth.
 * 3. Glowing Bio-Resin droplets & nodes attached to hyphae in Mode A (Diagram A).
 * 4. PneumaticCraft Pressure-Chamber-style 3D floating items (substrates, biochar, fiber, ash).
 * 5. Smooth translucent bio-fluid volume with Mode A/B color interpolation & surface ripple.
 * 6. Pulsing emerald radiation-scrubbing glow overlay on active Intake Valves (Diagram B).
 */
public class RenderMycoBioreactor extends MultiblockTileEntityRenderer<MycoBioreactorMultiblockData, TileEntityBioreactorCasing> {

    // Guaranteed vanilla block atlas sprites (tinted dynamically so there are never missing textures)
    private static final ResourceLocation SPRITE_MYCELIUM = ResourceLocation.fromNamespaceAndPath("mekanism_biosynthesis", "block/bioreactor_mycelium");
    private static final ResourceLocation SPRITE_TRAY_METAL = ResourceLocation.fromNamespaceAndPath("mekanism_biosynthesis", "block/bioreactor_ash_tray");
    private static final ResourceLocation SPRITE_ASH_POWDER = ResourceLocation.withDefaultNamespace("block/white_concrete_powder");

    // Color palettes (0xAARRGGBB)
    private static final int TRAY_FRAME_ARGB = 0xFF565E66;
    private static final int TRAY_INNER_ARGB = 0xFF333940;
    private static final int ASH_LAYER_ARGB = 0xFFAEB5BC;
    private static final int RESIN_NODE_ARGB = 0xFFE2FF44;

    public RenderMycoBioreactor(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected String getProfilerSection() {
        return "mycoBioreactor";
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    protected void render(
            TileEntityBioreactorCasing tile,
            MycoBioreactorMultiblockData multiblock,
            float partialTick,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource bufferSource,
            int light,
            int overlayLight,
            ProfilerFiller profiler
    ) {
        BlockPos minPos = multiblock.getMinPos();
        BlockPos maxPos = multiblock.getMaxPos();
        Level level = tile.getLevel();
        if (minPos == null || maxPos == null || level == null) {
            return;
        }

        int innerX = Math.max(1, multiblock.length() - 2);
        int innerY = Math.max(1, multiblock.height() - 2);
        int innerZ = Math.max(1, multiblock.width() - 2);

        float time = (level.getGameTime() + partialTick);
        float growth = multiblock.getFormationProgress(partialTick);
        float modeBlend = multiblock.getModeBlend(partialTick);
        float fluidScale = multiblock.getSmoothFluidScale(partialTick);
        float batchPulse = multiblock.getBatchPulse(partialTick);
        boolean active = multiblock.isActive();

        BlockPos tilePos = tile.getBlockPos();

        // Translate origin to the inner minimum corner (minPos + 1, 1, 1)
        poseStack.pushPose();
        poseStack.translate(
                (minPos.getX() + 1) - tilePos.getX(),
                (minPos.getY() + 1) - tilePos.getY(),
                (minPos.getZ() + 1) - tilePos.getZ()
        );

        // --- LAYER 1: Opaque Ash Recovery Trays & Procedural Voxel Mycelium ---
        VertexConsumer solidBuffer = bufferSource.getBuffer(Sheets.solidBlockSheet());

        renderAshRecoveryTrays(poseStack, solidBuffer, multiblock, innerX, innerZ, light, overlayLight);

        if (growth > 0.01F) {
            renderProceduralMycelium(
                    poseStack,
                    solidBuffer,
                    minPos,
                    innerX,
                    innerY,
                    innerZ,
                    time,
                    growth,
                    modeBlend,
                    batchPulse,
                    active,
                    overlayLight
            );
        }

        // --- LAYER 2: Floating 3D Items (PneumaticCraft Pressure Chamber style) ---
        renderFloatingChamberItems(
                tile,
                multiblock,
                poseStack,
                bufferSource,
                innerX,
                innerY,
                innerZ,
                time,
                fluidScale,
                light,
                overlayLight
        );

        // --- LAYER 3: Translucent Bio-Fluid Volume (drawn AFTER opaque items for proper depth) ---
        if (fluidScale > 0.01F) {
            renderBioFluidVolume(
                    poseStack,
                    bufferSource,
                    multiblock,
                    innerX,
                    innerY,
                    innerZ,
                    time,
                    fluidScale,
                    modeBlend,
                    batchPulse,
                    active,
                    light,
                    overlayLight
            );
        }

        poseStack.popPose();

        // --- LAYER 4: Intake Valve Emerald Radiation Scrubbing Glow Overlay (Mode B) ---
        if (modeBlend > 0.05F) {
            renderIntakeValveGlows(
                    poseStack,
                    bufferSource,
                    multiblock,
                    tilePos,
                    minPos,
                    maxPos,
                    time,
                    modeBlend,
                    overlayLight
            );
        }
    }

    /**
     * Renders metallic Neutralized Ash recovery trays along the floor of the hollow chamber,
     * filling visually with ash as Mode B produces Neutralized Ash.
     */
    private void renderAshRecoveryTrays(
            PoseStack poseStack,
            VertexConsumer solidBuffer,
            MycoBioreactorMultiblockData multiblock,
            int innerX,
            int innerZ,
            int light,
            int overlayLight
    ) {
        TextureAtlasSprite metalSprite = getBlockSprite(SPRITE_TRAY_METAL);
        TextureAtlasSprite ashSprite = getBlockSprite(SPRITE_ASH_POWDER);

        ItemStack outStack = multiblock.getVisualOutputStack();
        float ashFill = 0.0F;
        if (!outStack.isEmpty() && outStack.is(BioItems.NEUTRALIZED_ASH.get())) {
            ashFill = Mth.clamp(outStack.getCount() / 32.0F, 0.15F, 1.0F);
        }

        // One tray per floor cell (up to 5x5 on a 7x7x7)
        for (int gx = 0; gx < innerX; gx++) {
            for (int gz = 0; gz < innerZ; gz++) {
                float x0 = gx + 0.08F;
                float x1 = gx + 0.92F;
                float z0 = gz + 0.08F;
                float z1 = gz + 0.92F;

                // Outer tray rim
                renderBox(poseStack, solidBuffer, metalSprite, x0, 0.004F, z0, x1, 0.045F, z1, TRAY_FRAME_ARGB, light, overlayLight);
                // Recessed inner plate
                renderBox(poseStack, solidBuffer, metalSprite, x0 + 0.07F, 0.045F, z0 + 0.07F, x1 - 0.07F, 0.055F, z1 - 0.07F, TRAY_INNER_ARGB, light, overlayLight);

                // Deposited Neutralized Ash mound
                if (ashFill > 0.01F) {
                    float ashHeight = 0.056F + 0.055F * ashFill;
                    renderBox(
                            poseStack,
                            solidBuffer,
                            ashSprite,
                            x0 + 0.09F,
                            0.055F,
                            z0 + 0.09F,
                            x1 - 0.09F,
                            ashHeight,
                            z1 - 0.09F,
                            ASH_LAYER_ARGB,
                            light,
                            overlayLight
                    );
                }
            }
        }
    }

    /**
     * Generates deterministic, glowing voxel-art mycelium colonies matching the Concept Sheet:
     * - 3x3x3: compact central bioluminescent shoots.
     * - 5x5x5 & 7x7x7: lush perimeter/corner hyphae climbing walls while keeping a hollow viewing core (Diagram C).
     * - Mode A: adds pulsing golden-green Bio-Resin droplets & nodes along the tips.
     */
    private void renderProceduralMycelium(
            PoseStack poseStack,
            VertexConsumer solidBuffer,
            BlockPos seedPos,
            int innerX,
            int innerY,
            int innerZ,
            float time,
            float growth,
            float modeBlend,
            float batchPulse,
            boolean active,
            int overlayLight
    ) {
        TextureAtlasSprite sprite = getBlockSprite(SPRITE_MYCELIUM);
        long seed = seedPos.asLong() ^ 0x5EEDB10L;
        RandomSource rand = RandomSource.create(seed);

        float pulseSpeed = active ? 0.11F : 0.045F;
        float globalBreath = 0.5F + 0.5F * Mth.sin(time * pulseSpeed);
        float glowBoost = Mth.clamp(0.72F + 0.22F * globalBreath + 0.25F * batchPulse, 0.0F, 1.0F);

        // Mode A: bright emerald-cyan mycelium; Mode B: slightly warmer chartreuse-emerald radiation-absorbing mycelium
        int baseMycoColor = lerpArgb(
                packArgb(1.0F, 0.14F * glowBoost + 0.06F, 0.96F * glowBoost, 0.62F * glowBoost),
                packArgb(1.0F, 0.36F * glowBoost, 0.95F * glowBoost, 0.36F * glowBoost),
                modeBlend
        );
        int tipMycoColor = lerpArgb(
                packArgb(1.0F, 0.38F, 1.0F, 0.78F),
                packArgb(1.0F, 0.72F, 1.0F, 0.38F),
                modeBlend
        );

        boolean largeChamber = innerX >= 3 && innerZ >= 3;

        // 1. Floor root mat & upward branching stalks
        for (int gx = 0; gx < innerX; gx++) {
            for (int gz = 0; gz < innerZ; gz++) {
                boolean isPerimeter = gx == 0 || gx == innerX - 1 || gz == 0 || gz == innerZ - 1;
                // Keep the center cells lower on 5x5x5 / 7x7x7 to preserve the hollow Cutaway window
                int stalksInCell = !largeChamber ? 4 : (isPerimeter ? 3 : 1);

                for (int s = 0; s < stalksInCell; s++) {
                    float localPhase = rand.nextFloat() * Mth.TWO_PI;
                    float localBreath = 1.0F + 0.045F * Mth.sin(time * pulseSpeed + localPhase);

                    float baseX = gx + 0.14F + rand.nextFloat() * 0.72F;
                    float baseZ = gz + 0.14F + rand.nextFloat() * 0.72F;
                    float thickness = 0.08F + rand.nextFloat() * 0.06F;

                    float maxStalkHeight = !largeChamber
                            ? (0.35F + rand.nextFloat() * 0.42F) * innerY
                            : (isPerimeter ? (0.32F + rand.nextFloat() * 0.50F) * innerY : (0.14F + rand.nextFloat() * 0.18F) * innerY);

                    float stalkHeight = Math.max(0.06F, maxStalkHeight * growth * localBreath);
                    float yStart = 0.055F;
                    float yEnd = Math.min(innerY - 0.08F, yStart + stalkHeight);

                    float half = thickness * 0.5F;
                    float x0 = Mth.clamp(baseX - half, 0.04F, innerX - 0.04F - thickness);
                    float z0 = Mth.clamp(baseZ - half, 0.04F, innerZ - 0.04F - thickness);
                    float x1 = x0 + thickness;
                    float z1 = z0 + thickness;

                    // Main vertical voxel hypha stalk
                    renderBox(poseStack, solidBuffer, sprite, x0, yStart, z0, x1, yEnd, z1, baseMycoColor, LightTexture.FULL_BRIGHT, overlayLight);

                    // Horizontal voxel elbow branch (Concept Sheet blocky organic silhouette)
                    if (stalkHeight > 0.25F) {
                        float branchDirX = (rand.nextBoolean() ? 1.0F : -1.0F) * (0.14F + rand.nextFloat() * 0.18F) * growth;
                        float branchDirZ = (rand.nextBoolean() ? 1.0F : -1.0F) * (0.14F + rand.nextFloat() * 0.18F) * growth;
                        float branchY = yStart + stalkHeight * (0.45F + rand.nextFloat() * 0.35F);

                        float bx0 = Mth.clamp(Math.min(x0, x0 + branchDirX), 0.04F, innerX - 0.12F);
                        float bx1 = Mth.clamp(Math.max(x1, x1 + branchDirX), bx0 + 0.06F, innerX - 0.04F);
                        float bz0 = Mth.clamp(Math.min(z0, z0 + branchDirZ), 0.04F, innerZ - 0.12F);
                        float bz1 = Mth.clamp(Math.max(z1, z1 + branchDirZ), bz0 + 0.06F, innerZ - 0.04F);

                        renderBox(poseStack, solidBuffer, sprite, bx0, branchY, z0, bx1, branchY + 0.065F, z1, tipMycoColor, LightTexture.FULL_BRIGHT, overlayLight);
                        // Small upturned tip on the branch
                        float tipX0 = branchDirX > 0 ? bx1 - 0.065F : bx0;
                        float tipTop = Math.min(innerY - 0.06F, branchY + 0.065F + 0.16F * growth);
                        renderBox(poseStack, solidBuffer, sprite, tipX0, branchY + 0.065F, bz0, tipX0 + 0.065F, tipTop, bz0 + 0.065F, tipMycoColor, LightTexture.FULL_BRIGHT, overlayLight);

                        // Mode A: Glowing Bio-Resin droplet node pulsing on branch tip (Diagram A)
                        if (modeBlend < 0.75F && s % 2 == 0) {
                            float resinVis = (1.0F - modeBlend) * growth;
                            float nodeScale = (0.045F + 0.025F * Mth.sin(time * 0.14F + localPhase)) * resinVis;
                            float ny = tipTop + 0.02F;
                            float ncx = tipX0 + 0.032F;
                            float ncz = bz0 + 0.032F;
                            renderBox(
                                    poseStack,
                                    solidBuffer,
                                    sprite,
                                    ncx - nodeScale,
                                    ny,
                                    ncz - nodeScale,
                                    ncx + nodeScale,
                                    ny + nodeScale * 2.1F,
                                    ncz + nodeScale,
                                    RESIN_NODE_ARGB,
                                    LightTexture.FULL_BRIGHT,
                                    overlayLight
                            );
                        }
                    }
                }
            }
        }

        // 2. Corner/Wall Organic Mycelium Crust on 5x5x5 and 7x7x7 (Diagram C - Cutaway)
        if (largeChamber && growth > 0.25F) {
            float wallGrowth = Mth.clamp((growth - 0.25F) / 0.75F, 0.0F, 1.0F);
            int cornerRibs = 4;
            for (int c = 0; c < cornerRibs; c++) {
                float cx = (c == 0 || c == 2) ? 0.03F : (innerX - 0.24F);
                float cz = (c < 2) ? 0.03F : (innerZ - 0.24F);
                float ribHeight = (innerY - 0.12F) * wallGrowth;
                renderBox(
                        poseStack,
                        solidBuffer,
                        sprite,
                        cx,
                        0.06F,
                        cz,
                        cx + 0.21F,
                        0.06F + ribHeight,
                        cz + 0.21F,
                        baseMycoColor,
                        LightTexture.FULL_BRIGHT,
                        overlayLight
                );
            }
        }
    }

    /**
     * PneumaticCraft Pressure-Chamber-style 3D floating item rendering inside the reactor volume.
     * - Input items (Substrates / Biochar) gently orbit and bob suspended in the bio-fluid.
     * - Output items (Mycelial Fiber / Neutralized Ash) drift near the mycelium or settle over the trays.
     */
    private void renderFloatingChamberItems(
            TileEntityBioreactorCasing tile,
            MycoBioreactorMultiblockData multiblock,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int innerX,
            int innerY,
            int innerZ,
            float time,
            float fluidScale,
            int light,
            int overlayLight
    ) {
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        Level level = tile.getLevel();
        ItemStack inputStack = multiblock.getVisualInputStack();
        ItemStack outputStack = multiblock.getVisualOutputStack();

        float centerX = innerX * 0.5F;
        float centerZ = innerZ * 0.5F;
        float maxRadiusX = Math.max(0.18F, innerX * 0.30F);
        float maxRadiusZ = Math.max(0.18F, innerZ * 0.30F);
        float fluidSurfaceY = Math.max(0.24F, innerY * Math.max(0.18F, fluidScale));
        boolean suspendedInFluid = fluidScale > 0.14F;
        int itemLight = LightTexture.pack(Math.max(11, LightTexture.block(light)), LightTexture.sky(light));

        // 1. Render Input Stack (Substrates or Activated Biochar)
        if (!inputStack.isEmpty()) {
            int visualCopies = computeVisualItemCount(inputStack.getCount());
            float orbitSpeed = multiblock.isActive() ? 0.032F : 0.012F;

            for (int i = 0; i < visualCopies; i++) {
                float angle = (Mth.TWO_PI * i / visualCopies) + time * orbitSpeed;
                float radiusFactor = visualCopies == 1 ? 0.15F : (0.45F + 0.50F * ((i % 3) / 2.0F));
                float ix = centerX + Mth.cos(angle) * maxRadiusX * radiusFactor;
                float iz = centerZ + Mth.sin(angle) * maxRadiusZ * radiusFactor;

                float baseY = suspendedInFluid
                        ? Mth.clamp(0.28F + (fluidSurfaceY - 0.38F) * (0.35F + 0.50F * ((i % 4) / 3.0F)), 0.24F, innerY - 0.35F)
                        : 0.16F;
                float bob = suspendedInFluid ? 0.065F * Mth.sin(time * 0.075F + i * 1.37F) : 0.0F;

                poseStack.pushPose();
                poseStack.translate(ix, baseY + bob, iz);
                poseStack.mulPose(Axis.YP.rotationDegrees(time * (1.2F + (i % 3) * 0.45F) + i * 53.0F));
                if (suspendedInFluid) {
                    poseStack.mulPose(Axis.XP.rotationDegrees(14.0F * Mth.sin(time * 0.05F + i)));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(11.0F * Mth.cos(time * 0.045F + i * 2.1F)));
                }
                float scale = innerX == 1 ? 0.58F : 0.78F;
                poseStack.scale(scale, scale, scale);

                itemRenderer.renderStatic(
                        inputStack,
                        ItemDisplayContext.GROUND,
                        itemLight,
                        overlayLight,
                        poseStack,
                        bufferSource,
                        level,
                        i + 100
                );
                poseStack.popPose();
            }
        }

        // 2. Render Output Stack (Mycelial Fiber drifting high, or Neutralized Ash resting on trays)
        if (!outputStack.isEmpty()) {
            boolean isAsh = outputStack.is(BioItems.NEUTRALIZED_ASH.get());
            int visualCopies = computeVisualItemCount(outputStack.getCount());

            for (int i = 0; i < visualCopies; i++) {
                float angle = -(Mth.TWO_PI * i / visualCopies) + (isAsh ? 0.4F : time * 0.018F);
                float radiusFactor = visualCopies == 1 ? 0.22F : (0.35F + 0.55F * ((i % 2) == 0 ? 0.4F : 0.95F));
                float ox = centerX + Mth.cos(angle) * maxRadiusX * radiusFactor;
                float oz = centerZ + Mth.sin(angle) * maxRadiusZ * radiusFactor;

                float oy;
                if (isAsh) {
                    // Neutralized Ash settles directly above the recovery trays
                    oy = 0.12F + (i % 2) * 0.02F;
                } else {
                    // Mycelial Fiber floats gently near the upper fluid zone
                    oy = Mth.clamp(fluidSurfaceY * 0.72F + 0.05F * Mth.sin(time * 0.06F + i * 1.9F), 0.28F, innerY - 0.30F);
                }

                poseStack.pushPose();
                poseStack.translate(ox, oy, oz);
                poseStack.mulPose(Axis.YP.rotationDegrees(isAsh ? (i * 67.0F) : (time * -1.4F + i * 41.0F)));
                if (isAsh) {
                    poseStack.mulPose(Axis.XP.rotationDegrees(85.0F));
                }
                float scale = innerX == 1 ? 0.55F : 0.74F;
                poseStack.scale(scale, scale, scale);

                itemRenderer.renderStatic(
                        outputStack,
                        ItemDisplayContext.GROUND,
                        itemLight,
                        overlayLight,
                        poseStack,
                        bufferSource,
                        level,
                        i + 200
                );
                poseStack.popPose();
            }
        }
    }

    /**
     * Maps stack size (1..64) to a crisp, lag-free number of 3D floating items (1..8).
     */
    private static int computeVisualItemCount(int stackCount) {
        if (stackCount <= 1) return 1;
        if (stackCount <= 4) return 2;
        if (stackCount <= 12) return 3;
        if (stackCount <= 24) return 4;
        if (stackCount <= 36) return 5;
        if (stackCount <= 48) return 6;
        if (stackCount <= 58) return 7;
        return 8;
    }

    /**
     * Renders the translucent bio-fluid volume inside the glass chamber,
     * smoothly transitioning color between Mode A (emerald-cyan) and Mode B (amber-gold scrubbing into emerald).
     */
    private void renderBioFluidVolume(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            MycoBioreactorMultiblockData multiblock,
            int innerX,
            int innerY,
            int innerZ,
            float time,
            float fluidScale,
            float modeBlend,
            float batchPulse,
            boolean active,
            int light,
            int overlayLight
    ) {
        FluidStack primaryFluid = multiblock.getPrimaryVisualFluid();
        if (primaryFluid.isEmpty()) {
            return;
        }

        TextureAtlasSprite fluidSprite = MekanismRenderer.getFluidTexture(primaryFluid, FluidTextureType.STILL);
        float margin = 0.018F;
        float ripple = active ? 0.014F * Mth.sin(time * 0.15F) : 0.0F;
        float fluidTop = Mth.clamp(innerY * fluidScale + ripple, 0.08F, innerY - margin);

        // Mode A: luminous translucent cyan-emerald bio-broth
        // Mode B: amber-gold contaminated mixture shifting toward clean emerald as scrubbing runs
        int synthesisTint = packArgb(0.56F, 0.18F, 0.94F, 0.68F);
        float cleanShift = active ? (0.45F + 0.25F * Mth.sin(time * 0.07F) + 0.30F * batchPulse) : 0.15F;
        int remediationAmber = packArgb(0.60F, 0.96F, 0.68F, 0.18F);
        int remediationEmerald = packArgb(0.58F, 0.22F, 0.92F, 0.56F);
        int remediationTint = lerpArgb(remediationAmber, remediationEmerald, Mth.clamp(cleanShift, 0.0F, 1.0F));
        int finalFluidColor = lerpArgb(synthesisTint, remediationTint, modeBlend);

        int glowLight = MekanismRenderer.calculateGlowLight(light, primaryFluid);
        int combinedLight = LightTexture.pack(Math.max(12, LightTexture.block(glowLight)), LightTexture.sky(glowLight));

        Model3D fluidModel = new Model3D()
                .setTexture(fluidSprite)
                .xBounds(margin, innerX - margin)
                .yBounds(margin, fluidTop)
                .zBounds(margin, innerZ - margin);

        VertexConsumer translucentBuffer = bufferSource.getBuffer(Sheets.translucentCullBlockSheet());
        MekanismRenderer.renderObject(
                fluidModel,
                poseStack,
                translucentBuffer,
                finalFluidColor,
                combinedLight,
                overlayLight,
                FaceDisplay.FRONT,
                Minecraft.getInstance().gameRenderer.getMainCamera(),
                multiblock.renderLocation
        );
    }

    /**
     * Renders an emissive emerald glow plate on the exterior aperture of every Intake Valve during Mode B,
     * visually expressing "Intake Valve with emerald radiation scrubbing glow" (Concept Sheet Diagram B).
     */
    private void renderIntakeValveGlows(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            MycoBioreactorMultiblockData multiblock,
            BlockPos tilePos,
            BlockPos minPos,
            BlockPos maxPos,
            float time,
            float modeBlend,
            int overlayLight
    ) {
        List<BlockPos> valves = multiblock.getIntakeValvePositions();
        if (valves.isEmpty()) {
            return;
        }

        TextureAtlasSprite glowSprite = getBlockSprite(SPRITE_MYCELIUM);
        VertexConsumer translucentBuffer = bufferSource.getBuffer(Sheets.translucentCullBlockSheet());

        float pulse = 0.65F + 0.35F * Mth.sin(time * 0.18F);
        float intensity = modeBlend * (multiblock.isActive() ? 0.85F : 0.42F) * pulse;
        int glowArgb = packArgb(Mth.clamp(intensity, 0.08F, 0.88F), 0.10F, 1.0F, 0.52F);

        for (BlockPos valvePos : valves) {
            Direction outward = MycoBioreactorMultiblockData.findOutwardFace(valvePos, minPos, maxPos);
            if (outward == null) {
                continue;
            }

            poseStack.pushPose();
            poseStack.translate(
                    valvePos.getX() - tilePos.getX(),
                    valvePos.getY() - tilePos.getY(),
                    valvePos.getZ() - tilePos.getZ()
            );

            // Thin glowing emerald aperture flush just outside the valve face
            float minX = 0.24F, maxX = 0.76F;
            float minY = 0.24F, maxY = 0.76F;
            float minZ = 0.24F, maxZ = 0.76F;
            switch (outward) {
                case NORTH -> { minZ = -0.018F; maxZ = -0.002F; }
                case SOUTH -> { minZ = 1.002F; maxZ = 1.018F; }
                case WEST -> { minX = -0.018F; maxX = -0.002F; }
                case EAST -> { minX = 1.002F; maxX = 1.018F; }
                case DOWN -> { minY = -0.018F; maxY = -0.002F; }
                case UP -> { minY = 1.002F; maxY = 1.018F; }
            }

            renderBox(
                    poseStack,
                    translucentBuffer,
                    glowSprite,
                    minX,
                    minY,
                    minZ,
                    maxX,
                    maxY,
                    maxZ,
                    glowArgb,
                    LightTexture.FULL_BRIGHT,
                    overlayLight
            );
            poseStack.popPose();
        }
    }

    private static void renderBox(
            PoseStack poseStack,
            VertexConsumer buffer,
            TextureAtlasSprite sprite,
            float minX,
            float minY,
            float minZ,
            float maxX,
            float maxY,
            float maxZ,
            int argb,
            int light,
            int overlayLight
    ) {
        if (maxX <= minX || maxY <= minY || maxZ <= minZ) {
            return;
        }
        Model3D box = new Model3D()
                .setTexture(sprite)
                .xBounds(minX, maxX)
                .yBounds(minY, maxY)
                .zBounds(minZ, maxZ);
        MekanismRenderer.renderObject(
                box,
                poseStack,
                buffer,
                argb,
                light,
                overlayLight,
                FaceDisplay.FRONT,
                Minecraft.getInstance().gameRenderer.getMainCamera(),
                BlockPos.ZERO
        );
    }

    private static TextureAtlasSprite getBlockSprite(ResourceLocation location) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(location);
    }

    private static int packArgb(float a, float r, float g, float b) {
        int ai = Mth.clamp((int) (a * 255.0F), 0, 255);
        int ri = Mth.clamp((int) (r * 255.0F), 0, 255);
        int gi = Mth.clamp((int) (g * 255.0F), 0, 255);
        int bi = Mth.clamp((int) (b * 255.0F), 0, 255);
        return (ai << 24) | (ri << 16) | (gi << 8) | bi;
    }

    private static int lerpArgb(int c1, int c2, float t) {
        float clamped = Mth.clamp(t, 0.0F, 1.0F);
        int a = (int) Mth.lerp(clamped, (c1 >>> 24) & 0xFF, (c2 >>> 24) & 0xFF);
        int r = (int) Mth.lerp(clamped, (c1 >>> 16) & 0xFF, (c2 >>> 16) & 0xFF);
        int g = (int) Mth.lerp(clamped, (c1 >>> 8) & 0xFF, (c2 >>> 8) & 0xFF);
        int b = (int) Mth.lerp(clamped, c1 & 0xFF, c2 & 0xFF);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}