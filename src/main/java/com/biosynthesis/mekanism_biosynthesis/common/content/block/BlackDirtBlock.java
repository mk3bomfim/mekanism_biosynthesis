// language: Java, file: BlackDirtBlock.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.content.block;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.TriState;

/**
 * Permanently hydrated, trample-proof engineered living soil (Black Dirt) that sustains and accelerates crops,
 * saplings, fungi, and tall plants without requiring adjacent water.
 */
public class BlackDirtBlock extends FarmBlock {

    private static final int MAX_VERTICAL_GROWTH_HEIGHT = 4;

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

        int multiplier = BioConfig.getInt(BioConfig.BLACK_DIRT_TICK_MULTIPLIER);
        if (multiplier <= 1 || !level.isAreaLoaded(pos, 1)) {
            return;
        }

        BlockPos basePos = pos.above();
        BlockState baseState = level.getBlockState(basePos);
        if (baseState.isAir()) {
            return;
        }

        boolean tallFamily = isTallPlantBlock(baseState.getBlock());
        int maxScan = tallFamily ? MAX_VERTICAL_GROWTH_HEIGHT : 1;

        // Extra (multiplier - 1) random ticks because vanilla already schedules the base tick on the plant.
        for (int offset = 0; offset < maxScan; offset++) {
            BlockPos targetPos = basePos.above(offset);
            BlockState targetState = level.getBlockState(targetPos);
            if (offset > 0 && !isTallPlantBlock(targetState.getBlock())) {
                break;
            }
            if (!targetState.isRandomlyTicking()) {
                continue;
            }
            for (int i = 1; i < multiplier; i++) {
                BlockState current = level.getBlockState(targetPos);
                if (!current.isRandomlyTicking()) {
                    break;
                }
                current.randomTick(level, targetPos, random);
            }
        }
    }

    private static boolean isTallPlantBlock(Block block) {
        return block instanceof SugarCaneBlock
                || block instanceof CactusBlock
                || block instanceof BambooStalkBlock
                || block instanceof BambooSaplingBlock
                || block instanceof GrowingPlantBlock
                || block instanceof DoublePlantBlock
                || block instanceof ChorusFlowerBlock;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(12) == 0 && level.getBlockState(pos.above()).isRandomlyTicking()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.7D;
            double y = pos.getY() + 1.02D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.7D;
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, BlockState plantable) {
        if (facing == Direction.UP) {
            Block plant = plantable.getBlock();
            if (plantable.is(BlockTags.CROPS)
                    || plantable.is(BlockTags.SAPLINGS)
                    || plantable.is(BlockTags.FLOWERS)
                    || plantable.is(BlockTags.BEE_GROWABLES)
                    || plant instanceof CropBlock
                    || plant instanceof BushBlock
                    || plant instanceof SaplingBlock
                    || plant instanceof StemBlock
                    || plant instanceof FungusBlock
                    || plant instanceof MushroomBlock
                    || plant instanceof SugarCaneBlock
                    || plant instanceof CactusBlock
                    || plant instanceof BambooStalkBlock
                    || plant instanceof BambooSaplingBlock
                    || plant instanceof NetherWartBlock
                    || plant instanceof GrowingPlantBlock) {
                return TriState.TRUE;
            }
        }
        return super.canSustainPlant(state, level, pos, facing, plantable);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int multiplier = BioConfig.getInt(BioConfig.BLACK_DIRT_TICK_MULTIPLIER);
        tooltip.add(Component.translatable("tooltip.mekanism_biosynthesis.black_dirt.growth", multiplier)
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.mekanism_biosynthesis.black_dirt.traits")
                .withStyle(ChatFormatting.GRAY));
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
