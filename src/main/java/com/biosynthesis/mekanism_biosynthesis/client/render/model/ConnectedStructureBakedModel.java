// language: Java, file: ConnectedStructureBakedModel.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.client.render.model;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Native 4-quadrant CTM baked model for Myco-Bioreactor structural glass, casings, and valves.
 * Uses a base 16x16 isolated sprite paired with a 32x32 2x2 CTM sprite (open interior, vertical edge,
 * horizontal edge, concave inner corner) stitched on the block atlas — no external CTM mod required.
 */
public final class ConnectedStructureBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {

    public static final ModelProperty<Long> FACE_MASKS_PROPERTY = new ModelProperty<>();

    // Per-face 8-bit neighbor flags in screen orientation (Up, Down, Left, Right, UpLeft, UpRight, DownLeft, DownRight)
    private static final int BIT_UP = 1 << 0;
    private static final int BIT_DOWN = 1 << 1;
    private static final int BIT_LEFT = 1 << 2;
    private static final int BIT_RIGHT = 1 << 3;
    private static final int BIT_UP_LEFT = 1 << 4;
    private static final int BIT_UP_RIGHT = 1 << 5;
    private static final int BIT_DOWN_LEFT = 1 << 6;
    private static final int BIT_DOWN_RIGHT = 1 << 7;

    private static final Direction[] DIRECTIONS = Direction.values();

    private final TextureAtlasSprite baseSprite;
    private final TextureAtlasSprite ctmSprite;
    private final boolean glassMode;
    private final ChunkRenderTypeSet renderTypes;

    // Cache key packs (face.ordinal() << 8) | (faceMask8Bit & 0xFF)
    private final Int2ObjectMap<List<BakedQuad>> quadCache = new Int2ObjectOpenHashMap<>();

    public ConnectedStructureBakedModel(
            BakedModel originalModel,
            TextureAtlasSprite baseSprite,
            TextureAtlasSprite ctmSprite,
            boolean glassMode
    ) {
        super(originalModel);
        this.baseSprite = Objects.requireNonNull(baseSprite, "baseSprite");
        this.ctmSprite = Objects.requireNonNull(ctmSprite, "ctmSprite");
        this.glassMode = glassMode;
        this.renderTypes = ChunkRenderTypeSet.of(glassMode ? RenderType.cutout() : RenderType.solid());
    }

    @Override
    public @NotNull ModelData getModelData(
            @NotNull BlockAndTintGetter level,
            @NotNull BlockPos pos,
            @NotNull BlockState state,
            @NotNull ModelData modelData
    ) {
        long packedMasks = 0L;
        for (Direction face : DIRECTIONS) {
            int mask = computeFaceMask(level, pos, state, face);
            packedMasks |= ((long) (mask & 0xFF)) << (face.ordinal() * 8);
        }
        return modelData.derive().with(FACE_MASKS_PROPERTY, packedMasks).build();
    }

    private int computeFaceMask(BlockAndTintGetter level, BlockPos pos, BlockState selfState, Direction face) {
        FaceBasis basis = FaceBasis.of(face);
        // right = tangent +U on screen; down = tangent +V on screen; up = -down
        int rx = basis.rx, ry = basis.ry, rz = basis.rz;
        int ux = -basis.dx, uy = -basis.dy, uz = -basis.dz;
        int dx = basis.dx, dy = basis.dy, dz = basis.dz;
        int lx = -rx, ly = -ry, lz = -rz;

        boolean up = connectsAt(level, pos.offset(ux, uy, uz), selfState);
        boolean down = connectsAt(level, pos.offset(dx, dy, dz), selfState);
        boolean left = connectsAt(level, pos.offset(lx, ly, lz), selfState);
        boolean right = connectsAt(level, pos.offset(rx, ry, rz), selfState);

        int mask = 0;
        if (up) mask |= BIT_UP;
        if (down) mask |= BIT_DOWN;
        if (left) mask |= BIT_LEFT;
        if (right) mask |= BIT_RIGHT;
        if (up && left && connectsAt(level, pos.offset(ux + lx, uy + ly, uz + lz), selfState)) mask |= BIT_UP_LEFT;
        if (up && right && connectsAt(level, pos.offset(ux + rx, uy + ry, uz + rz), selfState)) mask |= BIT_UP_RIGHT;
        if (down && left && connectsAt(level, pos.offset(dx + lx, dy + ly, dz + lz), selfState)) mask |= BIT_DOWN_LEFT;
        if (down && right && connectsAt(level, pos.offset(dx + rx, dy + ry, dz + rz), selfState)) mask |= BIT_DOWN_RIGHT;
        return mask;
    }

    private boolean connectsAt(BlockAndTintGetter level, BlockPos neighborPos, BlockState selfState) {
        Block neighborBlock = level.getBlockState(neighborPos).getBlock();
        if (glassMode) {
            return neighborBlock == BioBlocks.BIOREACTOR_GLASS.get();
        }
        return neighborBlock == BioBlocks.BIOREACTOR_CASING.get()
                || neighborBlock == BioBlocks.BIOREACTOR_VALVE.get()
                || neighborBlock == BioBlocks.BIOREACTOR_INTAKE_VALVE.get();
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            @NotNull RandomSource rand,
            @NotNull ModelData extraData,
            @Nullable RenderType renderType
    ) {
        if (side == null) {
            return List.of();
        }
        if (renderType != null && !renderTypes.contains(renderType)) {
            return List.of();
        }

        Long packed = extraData.get(FACE_MASKS_PROPERTY);
        if (packed == null) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }

        int faceMask = (int) ((packed >>> (side.ordinal() * 8)) & 0xFFL);
        if (faceMask == 0) {
            // Isolated face: delegate straight to the baked base model (single 16x16 quad)
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }

        int cacheKey = (side.ordinal() << 8) | faceMask;
        synchronized (quadCache) {
            List<BakedQuad> cached = quadCache.get(cacheKey);
            if (cached != null) {
                return cached;
            }
            List<BakedQuad> built = buildFaceQuadrants(side, faceMask);
            quadCache.put(cacheKey, built);
            return built;
        }
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(
            @NotNull BlockState state,
            @NotNull RandomSource rand,
            @NotNull ModelData data
    ) {
        return renderTypes;
    }

    private List<BakedQuad> buildFaceQuadrants(Direction side, int mask) {
        List<BakedQuad> quads = new ArrayList<>(4);
        boolean up = (mask & BIT_UP) != 0;
        boolean down = (mask & BIT_DOWN) != 0;
        boolean left = (mask & BIT_LEFT) != 0;
        boolean right = (mask & BIT_RIGHT) != 0;

        // Top-Left (col 0, row 0)
        quads.add(buildQuadrantQuad(side, 0, 0, left, up, (mask & BIT_UP_LEFT) != 0));
        // Top-Right (col 1, row 0)
        quads.add(buildQuadrantQuad(side, 1, 0, right, up, (mask & BIT_UP_RIGHT) != 0));
        // Bottom-Left (col 0, row 1)
        quads.add(buildQuadrantQuad(side, 0, 1, left, down, (mask & BIT_DOWN_LEFT) != 0));
        // Bottom-Right (col 1, row 1)
        quads.add(buildQuadrantQuad(side, 1, 1, right, down, (mask & BIT_DOWN_RIGHT) != 0));

        return List.copyOf(quads);
    }

    private BakedQuad buildQuadrantQuad(
            Direction side,
            int col,
            int row,
            boolean connH,
            boolean connV,
            boolean connDiag
    ) {
        TextureAtlasSprite sprite;
        float tileU0;
        float tileV0;
        float tileScale;

        if (!connH && !connV) {
            sprite = baseSprite;
            tileU0 = 0.0F;
            tileV0 = 0.0F;
            tileScale = 1.0F;
        } else {
            sprite = ctmSprite;
            tileScale = 0.5F;
            if (connH && !connV) {
                // Bottom-left 16x16 sub-tile of 32x32 sheet: horizontal top/bottom borders only
                tileU0 = 0.0F;
                tileV0 = 0.5F;
            } else if (!connH && connV) {
                // Top-right 16x16 sub-tile of 32x32 sheet: vertical left/right borders only
                tileU0 = 0.5F;
                tileV0 = 0.0F;
            } else if (!connDiag) {
                // Bottom-right 16x16 sub-tile of 32x32 sheet: 4 corner pips (concave L-corners)
                tileU0 = 0.5F;
                tileV0 = 0.5F;
            } else {
                // Top-left 16x16 sub-tile of 32x32 sheet: borderless interior
                tileU0 = 0.0F;
                tileV0 = 0.0F;
            }
        }

        float localU0 = col * 0.5F;
        float localU1 = localU0 + 0.5F;
        float localV0 = row * 0.5F;
        float localV1 = localV0 + 0.5F;

        float u0 = sprite.getU(tileU0 + localU0 * tileScale);
        float u1 = sprite.getU(tileU0 + localU1 * tileScale);
        float v0 = sprite.getV(tileV0 + localV0 * tileScale);
        float v1 = sprite.getV(tileV0 + localV1 * tileScale);

        FaceBasis b = FaceBasis.of(side);
        float qx0 = col * 0.5F;
        float qx1 = qx0 + 0.5F;
        float qy0 = row * 0.5F;
        float qy1 = qy0 + 0.5F;

        float nx = side.getStepX();
        float ny = side.getStepY();
        float nz = side.getStepZ();

        QuadBakingVertexConsumer consumer = new QuadBakingVertexConsumer();
        consumer.setDirection(side);
        consumer.setSprite(sprite);
        consumer.setTintIndex(-1);
        consumer.setShade(true);
        consumer.setHasAmbientOcclusion(!glassMode);

        // CCW vertex loop as seen from outside: p00 -> p01 -> p11 -> p10
        emitVertex(consumer, b, qx0, qy0, u0, v0, nx, ny, nz);
        emitVertex(consumer, b, qx0, qy1, u0, v1, nx, ny, nz);
        emitVertex(consumer, b, qx1, qy1, u1, v1, nx, ny, nz);
        emitVertex(consumer, b, qx1, qy0, u1, v0, nx, ny, nz);
        return consumer.bakeQuad();
    }

    private static void emitVertex(
            QuadBakingVertexConsumer consumer,
            FaceBasis b,
            float s,
            float t,
            float u,
            float v,
            float nx,
            float ny,
            float nz
    ) {
        float x = b.ox + b.rx * s + b.dx * t;
        float y = b.oy + b.ry * s + b.dy * t;
        float z = b.oz + b.rz * s + b.dz * t;
        consumer.addVertex(x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setNormal(nx, ny, nz);
    }

    private enum FaceBasis {
        DOWN(0, 0, 1, 1, 0, 0, 0, 0, -1),
        UP(0, 1, 0, 1, 0, 0, 0, 0, 1),
        NORTH(1, 1, 0, -1, 0, 0, 0, -1, 0),
        SOUTH(0, 1, 1, 1, 0, 0, 0, -1, 0),
        WEST(0, 1, 0, 0, 0, 1, 0, -1, 0),
        EAST(1, 1, 1, 0, 0, -1, 0, -1, 0);

        final int ox, oy, oz;
        final int rx, ry, rz;
        final int dx, dy, dz;

        FaceBasis(int ox, int oy, int oz, int rx, int ry, int rz, int dx, int dy, int dz) {
            this.ox = ox;
            this.oy = oy;
            this.oz = oz;
            this.rx = rx;
            this.ry = ry;
            this.rz = rz;
            this.dx = dx;
            this.dy = dy;
            this.dz = dz;
        }

        static FaceBasis of(Direction dir) {
            return switch (dir) {
                case DOWN -> DOWN;
                case UP -> UP;
                case NORTH -> NORTH;
                case SOUTH -> SOUTH;
                case WEST -> WEST;
                case EAST -> EAST;
            };
        }
    }
}
