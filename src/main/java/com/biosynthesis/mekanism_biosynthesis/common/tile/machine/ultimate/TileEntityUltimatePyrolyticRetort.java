// language: Java, file: TileEntityUltimatePyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredPyrolyticRetort;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ultimate Pyrolytic Retort (7 parallel lanes, 100,000 mB/L capacity, Hyper-Thermal Overdrive +150% speed / +100% recovery above 500 K).
 */
public class TileEntityUltimatePyrolyticRetort extends TileEntityTieredPyrolyticRetort {

    public static final int LANES = 7;
    public static final int FLUID_CAPACITY = 100_000;
    public static final long CHEMICAL_CAPACITY = 100_000L;
    public static final double HEAT_CAPACITY = 300.0;

    public TileEntityUltimatePyrolyticRetort(BlockPos pos, BlockState state) {
        super(BioBlocks.ULTIMATE_PYROLYTIC_RETORT, pos, state);
    }
}
