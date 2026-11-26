// language: Java, file: BlackDirtBlock.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.content.block;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Permanently hydrated, trample-proof engineered living soil (Black Dirt) that accelerates crop growth above it.
 */
public class BlackDirtBlock extends FarmBlock {

    public BlackDirtBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(MOISTURE, MAX_MOISTURE));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(MOISTURE) != MAX_MOISTURE) {
            level.setBlock(pos, state.setValue(MOISTURE, MAX_MOISTURE), 2);
        }

        int multiplier = BioConfig.BLACK_DIRT_TICK_MULTIPLIER.get();
        if (multiplier <= 1 || !level.isAreaLoaded(pos, 1)) {
            return;
        }

        BlockPos abovePos = pos.above();
        // Extra (multiplier - 1) random ticks because vanilla already schedules the base tick on the crop.
        for (int i = 1; i < multiplier; i++) {
            BlockState aboveState = level.getBlockState(abovePos);
            if (!aboveState.isRandomlyTicking()) {
                break;
            }
            aboveState.randomTick(level, abovePos, random);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Black Dirt never decays to regular dirt even if a solid block is placed above it temporarily.
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // Apply fall damage as normal soil without trampling into dirt.
        entity.causeFallDamage(fallDistance, 1.0F, level.damageSources().fall());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
