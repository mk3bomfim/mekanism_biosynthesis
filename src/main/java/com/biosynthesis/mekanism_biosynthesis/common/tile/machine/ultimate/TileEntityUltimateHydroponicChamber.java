// language: Java, file: TileEntityUltimateHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredHydroponicChamber;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ultimate Hepta-Rack Hydroponic Chamber (1x2x1, 7 parallel crop lanes, 14 outputs, 75% fluid cycle recycle).
 */
public class TileEntityUltimateHydroponicChamber extends TileEntityTieredHydroponicChamber {

    public static final int LANES = 7;
    public static final int OUTPUT_SLOT_COUNT = 14;
    public static final int FLUID_CAPACITY = 100_000;

    public TileEntityUltimateHydroponicChamber(BlockPos pos, BlockState state) {
        super(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER, pos, state);
    }
}
