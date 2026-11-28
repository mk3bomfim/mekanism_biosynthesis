// language: Java, file: TileEntityEliteHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredHydroponicChamber;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Elite Penta-Rack Hydroponic Chamber (1x2x1, 5 parallel crop lanes, 10 outputs, 50% fluid cycle recycle).
 */
public class TileEntityEliteHydroponicChamber extends TileEntityTieredHydroponicChamber {

    public static final int LANES = 5;
    public static final int OUTPUT_SLOT_COUNT = 10;
    public static final int FLUID_CAPACITY = 50_000;

    public TileEntityEliteHydroponicChamber(BlockPos pos, BlockState state) {
        super(BioBlocks.ELITE_HYDROPONIC_CHAMBER, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider);
    }
}
