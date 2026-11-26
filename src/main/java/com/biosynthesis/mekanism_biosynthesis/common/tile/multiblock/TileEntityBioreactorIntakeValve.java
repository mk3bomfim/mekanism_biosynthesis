// language: Java, file: TileEntityBioreactorIntakeValve.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Specialized Myco-Bioreactor intake port that enables ambient chunk radiation drawing during Mode B remediation.
 */
public class TileEntityBioreactorIntakeValve extends TileEntityBioreactorCasing {

    public TileEntityBioreactorIntakeValve(BlockPos pos, BlockState state) {
        super(BioBlocks.BIOREACTOR_INTAKE_VALVE, pos, state);
    }
}
