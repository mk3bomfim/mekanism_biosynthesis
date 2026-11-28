// language: Java, file: TileEntityAdvancedHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Triple-Rack Hydroponic Chamber (1x2x1, 3 parallel lanes, 25% fluid cycle recycle).
 */
public class TileEntityAdvancedHydroponicChamber extends TileEntityTieredHydroponicChamber {

    public static final int LANES = 3;
    public static final int OUTPUT_SLOT_COUNT = 6;
    public static final int FLUID_CAPACITY = 30_000;

    public TileEntityAdvancedHydroponicChamber(BlockPos pos, BlockState state) {
        super(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider);
    }
}
