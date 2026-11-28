// language: Java, file: TileEntityUltimateNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredNitrogenFixer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ultimate Atmospheric Nitrogen Fixer (7 compression cores, 100,000 L tanks, 200%-300% intake speed, 1x Humic Compost per 2 cycles).
 */
public class TileEntityUltimateNitrogenFixer extends TileEntityTieredNitrogenFixer {

    public static final int LANES = 7;
    public static final long TANK_CAPACITY = 100_000L;
    public static final int CYCLES_PER_BONUS_COMPOST = 2;

    public TileEntityUltimateNitrogenFixer(BlockPos pos, BlockState state) {
        super(BioBlocks.ULTIMATE_NITROGEN_FIXER, pos, state);
    }
}
