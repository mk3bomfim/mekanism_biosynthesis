// language: Java, file: TileEntityUltimateMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredMicrobialFermenter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ultimate Microbial Fermenter (7 parallel lanes, 100,000 mB tanks, Culture Matrix >= 45% saves 50% fluid and 4x byproduct odds).
 */
public class TileEntityUltimateMicrobialFermenter extends TileEntityTieredMicrobialFermenter {

    public static final int LANES = 7;
    public static final int FLUID_CAPACITY = 100_000;

    public TileEntityUltimateMicrobialFermenter(BlockPos pos, BlockState state) {
        super(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER, pos, state);
    }
}
