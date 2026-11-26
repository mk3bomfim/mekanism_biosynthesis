// language: Java, file: TileEntityBioreactorValve.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import java.util.Collections;
import mekanism.api.IContentsListener;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Myco-Bioreactor I/O port exposing Item, Fluid, Chemical, and Energy capabilities of the formed multiblock.
 */
public class TileEntityBioreactorValve extends TileEntityBioreactorCasing {

    public TileEntityBioreactorValve(BlockPos pos, BlockState state) {
        super(BioBlocks.BIOREACTOR_VALVE, pos, state);
    }

    @NotNull
    @Override
    protected IFluidTankHolder getInitialFluidTanks(IContentsListener listener) {
        return side -> getMultiblock().isFormed() ? getMultiblock().getFluidTanks(side) : Collections.emptyList();
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        return side -> getMultiblock().isFormed() ? getMultiblock().getChemicalTanks(side) : Collections.emptyList();
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        return side -> getMultiblock().isFormed() ? getMultiblock().getEnergyContainers(side) : Collections.emptyList();
    }

    @Override
    public boolean persists(ContainerType<?, ?, ?> type) {
        if (type == ContainerType.FLUID || type == ContainerType.CHEMICAL || type == ContainerType.ENERGY) {
            return false;
        }
        return super.persists(type);
    }

    @Override
    public int getRedstoneLevel() {
        return getMultiblock().getCurrentRedstoneLevel();
    }
}
