// language: Java, file: TileEntityEliteMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredMicrobialFermenter;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Elite Microbial Fermenter (5 parallel lanes, 50,000 mB tanks, Culture Matrix >= 60% saves 40% fluid and 3x byproduct odds).
 */
public class TileEntityEliteMicrobialFermenter extends TileEntityTieredMicrobialFermenter {

    public static final int LANES = 5;
    public static final int FLUID_CAPACITY = 50_000;

    public TileEntityEliteMicrobialFermenter(BlockPos pos, BlockState state) {
        super(BioBlocks.ELITE_MICROBIAL_FERMENTER, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider);
    }
}
