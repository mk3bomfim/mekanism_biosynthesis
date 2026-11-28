// language: Java, file: TileEntityAdvancedNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Atmospheric Nitrogen Fixer (3 cores, 100%-200% intake speed, 1x Humic Compost per 8 cycles).
 */
public class TileEntityAdvancedNitrogenFixer extends TileEntityTieredNitrogenFixer {

    public static final int LANES = 3;
    public static final long TANK_CAPACITY = 30_000L;
    public static final int CYCLES_PER_BONUS_COMPOST = 8;

    public TileEntityAdvancedNitrogenFixer(BlockPos pos, BlockState state) {
        super(BioBlocks.ADVANCED_NITROGEN_FIXER, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider);
    }
}
