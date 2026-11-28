// language: Java, file: TileEntityEliteNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredNitrogenFixer;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Elite Atmospheric Nitrogen Fixer (5 compression cores, 50,000 L tanks, 150%-250% intake speed, 1x Humic Compost per 4 cycles).
 */
public class TileEntityEliteNitrogenFixer extends TileEntityTieredNitrogenFixer {

    public static final int LANES = 5;
    public static final long TANK_CAPACITY = 50_000L;
    public static final int CYCLES_PER_BONUS_COMPOST = 4;

    public TileEntityEliteNitrogenFixer(BlockPos pos, BlockState state) {
        super(BioBlocks.ELITE_NITROGEN_FIXER, pos, state);
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return buildTierUpgradeData(provider);
    }
}
