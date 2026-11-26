// language: Java, file: PhotosyntheticModule.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.content.gear;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * MekaSuit Helmet/Chestplate module that harvests sunlight (+50 FE/t/unit) and boosts passive healing on grass or Black Dirt.
 */
public class PhotosyntheticModule implements ICustomModule<PhotosyntheticModule> {

    public static final long FE_PER_UNIT = 50L;
    public static final float REGEN_PER_UNIT_PER_SECOND = 0.1F;

    public PhotosyntheticModule() {
    }

    @Override
    public void tickServer(
            IModule<PhotosyntheticModule> module,
            IModuleContainer moduleContainer,
            ItemStack stack,
            Player player
    ) {
        if (!module.isEnabled()) {
            return;
        }
        Level level = player.level();
        int installed = module.getInstalledCount();
        if (installed <= 0) {
            return;
        }

        if (hasDirectSunlight(level, player)) {
            IEnergyContainer energyContainer = module.getEnergyContainer(stack);
            if (energyContainer != null && energyContainer.getNeeded() > 0L) {
                long joules = EnergyUnit.FORGE_ENERGY.convertFrom(FE_PER_UNIT * installed);
                energyContainer.insert(joules, Action.EXECUTE, AutomationType.MANUAL);
            }
        }

        if (player.tickCount % 20 == 0
                && player.isAlive()
                && player.getHealth() < player.getMaxHealth()
                && isStandingOnBioSoil(level, player)) {
            player.heal(REGEN_PER_UNIT_PER_SECOND * installed);
        }
    }

    private static boolean hasDirectSunlight(Level level, Player player) {
        if (!level.dimensionType().hasSkyLight() || !level.isDay()) {
            return false;
        }
        return level.canSeeSky(player.blockPosition().above());
    }

    private static boolean isStandingOnBioSoil(Level level, Player player) {
        // Black Dirt uses farmland height (15px), so the player feet position itself may be inside its block space.
        BlockPos feetPos = player.blockPosition();
        if (isBioSoil(level.getBlockState(feetPos))) {
            return true;
        }
        BlockPos belowPos = player.getBlockPosBelowThatAffectsMyMovement();
        return isBioSoil(level.getBlockState(belowPos)) || isBioSoil(level.getBlockState(feetPos.below()));
    }

    private static boolean isBioSoil(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(BioBlocks.BLACK_DIRT.get());
    }
}
