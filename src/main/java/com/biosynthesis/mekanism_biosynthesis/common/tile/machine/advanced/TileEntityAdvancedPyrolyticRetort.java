// language: Java, file: TileEntityAdvancedPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Pyrolytic Retort (3 lanes, Regenerative Overdrive +50% speed / +25% recovery above 500 K).
 */
public class TileEntityAdvancedPyrolyticRetort extends TileEntityTieredPyrolyticRetort {

    public static final int LANES = 3;
    public static final int FLUID_CAPACITY = 30_000;
    public static final long CHEMICAL_CAPACITY = 30_000L;
    public static final double HEAT_CAPACITY = 150.0;

    public TileEntityAdvancedPyrolyticRetort(BlockPos pos, BlockState state) {
        super(BioBlocks.ADVANCED_PYROLYTIC_RETORT, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider, HEAT_CAPACITY);
    }
}
