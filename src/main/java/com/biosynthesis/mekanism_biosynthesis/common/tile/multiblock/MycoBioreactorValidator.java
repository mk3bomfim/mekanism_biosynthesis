// language: Java, file: MycoBioreactorValidator.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlockTypes;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.math.voxel.VoxelCuboid;
import mekanism.common.lib.multiblock.CuboidStructureValidator;
import mekanism.common.lib.multiblock.FormationProtocol.CasingType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cuboid validator for the Myco-Bioreactor: hollow 3x3x3 to 7x7x7 prism with casing edges/corners
 * and casing/glass/valve/intake-valve faces.
 */
public class MycoBioreactorValidator extends CuboidStructureValidator<MycoBioreactorMultiblockData> {

    public MycoBioreactorValidator() {
        super(new VoxelCuboid(3, 3, 3), new VoxelCuboid(7, 7, 7));
    }

    @Override
    protected CasingType getCasingType(BlockState state) {
        Block block = state.getBlock();
        if (BlockType.is(block, BioBlockTypes.BIOREACTOR_CASING)) {
            return CasingType.FRAME;
        }
        if (BlockType.is(block, BioBlockTypes.BIOREACTOR_VALVE, BioBlockTypes.BIOREACTOR_INTAKE_VALVE)) {
            return CasingType.VALVE;
        }
        if (BlockType.is(block, BioBlockTypes.BIOREACTOR_GLASS)) {
            return CasingType.OTHER;
        }
        return CasingType.INVALID;
    }
}
