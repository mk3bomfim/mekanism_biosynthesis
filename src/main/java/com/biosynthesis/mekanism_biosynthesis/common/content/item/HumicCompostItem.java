// language: Java, file: HumicCompostItem.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.content.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Concentrated organic fertilizer that applies bone-meal growth across a 3x3 horizontal area.
 */
public class HumicCompostItem extends Item {

    public HumicCompostItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        boolean appliedAny = false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                cursor.set(center.getX() + dx, center.getY(), center.getZ() + dz);
                if (applyGrowthAt(stack, level, cursor, player)) {
                    appliedAny = true;
                }
            }
        }

        if (!appliedAny) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            if (player != null) {
                player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            } else {
                stack.shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean applyGrowthAt(ItemStack stack, Level level, BlockPos targetPos, Player player) {
        // Pass a single-item copy because BoneMealItem.applyBonemeal shrinks the passed stack on success.
        ItemStack dummy = stack.copyWithCount(1);
        if (BoneMealItem.applyBonemeal(dummy, level, targetPos, player)) {
            if (!level.isClientSide) {
                level.levelEvent(1505, targetPos, 15);
            }
            return true;
        }
        return false;
    }
}
