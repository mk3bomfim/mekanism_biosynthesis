// language: Java, file: MycoDetoxModule.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.content.gear;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.radiation.IRadiationManager;
import mekanism.api.radiation.capability.IRadiationEntity;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * MekaSuit Chestplate module that consumes FE and Microbial Inoculant to scrub player radiation dosage.
 */
public class MycoDetoxModule implements ICustomModule<MycoDetoxModule> {

    public static final long FE_PER_TICK = 1_000L;
    public static final int INOCULANT_MB_PER_TICK = 5;
    public static final double RADIATION_SCRUB_PER_TICK = 0.25D / 20.0D;

    private static final int BUCKET_MB = 1_000;
    private static final String NBT_DETOX_BUFFER = "mekanism_biosynthesis:detox_inoculant_mb";

    public MycoDetoxModule() {
    }

    @Override
    public void tickServer(
            IModule<MycoDetoxModule> module,
            IModuleContainer moduleContainer,
            ItemStack stack,
            Player player
    ) {
        if (!module.isEnabled() || !IRadiationManager.INSTANCE.isRadiationEnabled()) {
            return;
        }
        IRadiationEntity radiationEntity = player.getCapability(Capabilities.RADIATION_ENTITY);
        if (radiationEntity == null) {
            return;
        }
        double currentRadiation = radiationEntity.getRadiation();
        if (currentRadiation <= IRadiationManager.INSTANCE.baselineRadiation()) {
            return;
        }

        long joulesNeeded = EnergyUnit.FORGE_ENERGY.convertFrom(FE_PER_TICK);
        if (!module.canUseEnergy(player, stack, joulesNeeded)) {
            return;
        }
        if (!consumeInoculant(player, stack, INOCULANT_MB_PER_TICK, false)) {
            return;
        }

        module.useEnergy(player, stack, joulesNeeded);
        consumeInoculant(player, stack, INOCULANT_MB_PER_TICK, true);
        radiationEntity.set(currentRadiation - RADIATION_SCRUB_PER_TICK);
    }

    private static boolean consumeInoculant(Player player, ItemStack chestplate, int amountMb, boolean execute) {
        if (tryDrainContainer(chestplate, amountMb, execute)) {
            return true;
        }

        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack candidate = inventory.getItem(i);
            if (!candidate.isEmpty() && !candidate.is(BioFluids.MICROBIAL_INOCULANT.getBucket())
                    && tryDrainContainer(candidate, amountMb, execute)) {
                return true;
            }
        }

        CompoundTag persistent = player.getPersistentData();
        int buffered = persistent.getInt(NBT_DETOX_BUFFER);
        if (buffered >= amountMb) {
            if (execute) {
                persistent.putInt(NBT_DETOX_BUFFER, buffered - amountMb);
            }
            return true;
        }

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack candidate = inventory.getItem(i);
            if (candidate.is(BioFluids.MICROBIAL_INOCULANT.getBucket())) {
                if (execute) {
                    if (candidate.getCount() == 1) {
                        inventory.setItem(i, new ItemStack(Items.BUCKET));
                    } else {
                        candidate.shrink(1);
                        if (!inventory.add(new ItemStack(Items.BUCKET))) {
                            player.drop(new ItemStack(Items.BUCKET), false);
                        }
                    }
                    persistent.putInt(NBT_DETOX_BUFFER, buffered + BUCKET_MB - amountMb);
                }
                return true;
            }
        }

        return false;
    }

    private static boolean tryDrainContainer(ItemStack container, int amountMb, boolean execute) {
        IFluidHandlerItem handler = container.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM);
        if (handler == null) {
            return false;
        }
        FluidStack target = BioFluids.MICROBIAL_INOCULANT.asStack(amountMb);
        FluidStack simulated = handler.drain(target, FluidAction.SIMULATE);
        if (simulated.getAmount() < amountMb) {
            return false;
        }
        if (execute) {
            handler.drain(target, FluidAction.EXECUTE);
        }
        return true;
    }
}
