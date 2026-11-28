// language: Java, file: TileEntityElitePyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredPyrolyticRetort;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Elite Pyrolytic Retort (5 parallel lanes, 50,000 mB/L capacity, Regenerative Overdrive +100% speed / +50% recovery above 500 K).
 */
public class TileEntityElitePyrolyticRetort extends TileEntityTieredPyrolyticRetort {

    public static final int LANES = 5;
    public static final int FLUID_CAPACITY = 50_000;
    public static final long CHEMICAL_CAPACITY = 50_000L;
    public static final double HEAT_CAPACITY = 200.0;

    public TileEntityElitePyrolyticRetort(BlockPos pos, BlockState state) {
        super(BioBlocks.ELITE_PYROLYTIC_RETORT, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider, HEAT_CAPACITY);
    }
}
