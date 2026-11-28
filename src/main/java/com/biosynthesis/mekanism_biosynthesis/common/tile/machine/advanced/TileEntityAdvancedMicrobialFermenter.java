// language: Java, file: TileEntityAdvancedMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Microbial Fermenter (3 lanes, Continuous Culture Matrix >= 75% saves 25% fluid and 2x byproduct odds).
 */
public class TileEntityAdvancedMicrobialFermenter extends TileEntityTieredMicrobialFermenter {

    public static final int LANES = 3;
    public static final int FLUID_CAPACITY = 30_000;

    public TileEntityAdvancedMicrobialFermenter(BlockPos pos, BlockState state) {
        super(BioBlocks.ADVANCED_MICROBIAL_FERMENTER, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider);
    }
}
