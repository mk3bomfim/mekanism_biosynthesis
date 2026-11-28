// language: Java, file: BioMachineUpgradeData.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.tile.component.ITileComponent;
import mekanism.common.tile.interfaces.IRedstoneControl.RedstoneControl;
import mekanism.common.upgrade.IUpgradeData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Upgrade payload transferring stored energy, fluids, chemicals, heat, parallel lane state, inventory items,
 * and tile components when upgrading Basic -> Advanced or Advanced -> Elite via a Tier Installer.
 */
public final class BioMachineUpgradeData implements IUpgradeData {

    public final boolean redstone;
    public final RedstoneControl controlType;
    public final long energy;
    public final List<FluidStack> fluids;
    public final List<ChemicalStack> chemicals;
    public final int operatingTicks;
    public final int[] laneOperatingTicks;
    public final List<ItemStack> inputStacks;
    public final List<ItemStack> secondaryStacks;
    public final List<ItemStack> outputStacks;
    public final ItemStack extraStack;
    public final ItemStack energySlotStack;
    public final double heat;
    public final int cultureMaturity;
    public final int totalCycles;
    public final int recycledCycles;
    public final boolean sorting;
    public final CompoundTag components;

    public BioMachineUpgradeData(
            HolderLookup.Provider provider,
            boolean redstone,
            RedstoneControl controlType,
            long energy,
            List<FluidStack> fluids,
            List<ChemicalStack> chemicals,
            int operatingTicks,
            List<ItemStack> inputStacks,
            List<ItemStack> outputStacks,
            ItemStack extraStack,
            ItemStack energySlotStack,
            double heat,
            List<ITileComponent> tileComponents
    ) {
        this(
                provider,
                redstone,
                controlType,
                energy,
                fluids,
                chemicals,
                new int[]{operatingTicks},
                inputStacks,
                List.of(),
                outputStacks,
                extraStack,
                energySlotStack,
                heat,
                0,
                0,
                0,
                false,
                tileComponents
        );
    }

    public BioMachineUpgradeData(
            HolderLookup.Provider provider,
            boolean redstone,
            RedstoneControl controlType,
            long energy,
            List<FluidStack> fluids,
            List<ChemicalStack> chemicals,
            int[] laneOperatingTicks,
            List<ItemStack> inputStacks,
            List<ItemStack> secondaryStacks,
            List<ItemStack> outputStacks,
            ItemStack extraStack,
            ItemStack energySlotStack,
            double heat,
            int cultureMaturity,
            int totalCycles,
            int recycledCycles,
            boolean sorting,
            List<ITileComponent> tileComponents
    ) {
        this.redstone = redstone;
        this.controlType = controlType;
        this.energy = Math.max(0L, energy);
        this.fluids = copyFluids(fluids);
        this.chemicals = copyChemicals(chemicals);
        this.laneOperatingTicks = laneOperatingTicks == null ? new int[0] : Arrays.copyOf(laneOperatingTicks, laneOperatingTicks.length);
        this.operatingTicks = this.laneOperatingTicks.length > 0 ? Math.max(0, this.laneOperatingTicks[0]) : 0;
        this.inputStacks = copyItems(inputStacks);
        this.secondaryStacks = copyItems(secondaryStacks);
        this.outputStacks = copyItems(outputStacks);
        this.extraStack = extraStack == null || extraStack.isEmpty() ? ItemStack.EMPTY : extraStack.copy();
        this.energySlotStack = energySlotStack == null || energySlotStack.isEmpty() ? ItemStack.EMPTY : energySlotStack.copy();
        this.heat = heat;
        this.cultureMaturity = Math.max(0, cultureMaturity);
        this.totalCycles = Math.max(0, totalCycles);
        this.recycledCycles = Math.max(0, recycledCycles);
        this.sorting = sorting;
        this.components = new CompoundTag();
        if (tileComponents != null) {
            for (ITileComponent component : tileComponents) {
                component.write(this.components, provider);
            }
        }
    }

    private static List<FluidStack> copyFluids(List<FluidStack> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        List<FluidStack> copy = new ArrayList<>(source.size());
        for (FluidStack stack : source) {
            copy.add(stack == null || stack.isEmpty() ? FluidStack.EMPTY : stack.copy());
        }
        return List.copyOf(copy);
    }

    private static List<ChemicalStack> copyChemicals(List<ChemicalStack> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        List<ChemicalStack> copy = new ArrayList<>(source.size());
        for (ChemicalStack stack : source) {
            copy.add(stack == null || stack.isEmpty() ? ChemicalStack.EMPTY : stack.copy());
        }
        return List.copyOf(copy);
    }

    private static List<ItemStack> copyItems(List<ItemStack> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        List<ItemStack> copy = new ArrayList<>(source.size());
        for (ItemStack stack : source) {
            copy.add(stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return List.copyOf(copy);
    }
}
