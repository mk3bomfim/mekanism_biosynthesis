package com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableBoolean;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.tile.interfaces.IHasMode;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base casing and structural frame tile entity for the Myco-Bioreactor multiblock.
 * Drives client-side formation animations, particle streams, and dynamic spatial audio on the master tile.
 */
public class TileEntityBioreactorCasing extends TileEntityMultiblock<MycoBioreactorMultiblockData> implements IHasMode {

    public static final MultiblockManager<MycoBioreactorMultiblockData> MANAGER = new MultiblockManager<>(
            "mycoBioreactor",
            MycoBioreactorMultiblockData.Cache::new,
            MycoBioreactorValidator::new
    );

    public TileEntityBioreactorCasing(BlockPos pos, BlockState state) {
        this(BioBlocks.BIOREACTOR_CASING, pos, state);
    }

    public TileEntityBioreactorCasing(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    public MycoBioreactorMultiblockData createMultiblock() {
        return new MycoBioreactorMultiblockData(this);
    }

    @Override
    public MultiblockManager<MycoBioreactorMultiblockData> getManager() {
        return MANAGER;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        if (isMaster() && getMultiblock().isFormed()) {
            getMultiblock().setRedstoneEnabled(canFunction());
        }
        return sendUpdatePacket;
    }

    @Override
    protected void onUpdateClient() {
        super.onUpdateClient();
        if (isMaster() && level != null && getMultiblock().isFormed()) {
            getMultiblock().tickClient(level);
        }
    }

    /**
     * Disabled here because dynamic dual-mode looping audio (Mode A Synthesis vs Mode B Remediation,
     * pitch-scaled by 3x3x3 to 7x7x7 volume) is managed directly by BioBioreactorClientAudio.
     */
    @Override
    protected boolean canPlaySound() {
        return false;
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(
                () -> getMultiblock().getMode().ordinal(),
                ordinal -> {
                    BioreactorMode[] values = BioreactorMode.values();
                    if (ordinal >= 0 && ordinal < values.length) {
                        getMultiblock().setMode(values[ordinal]);
                    }
                }
        ));
        container.track(SyncableInt.create(
                () -> getMultiblock().getOperatingTicks(),
                ticks -> getMultiblock().setOperatingTicks(ticks)
        ));
        container.track(SyncableBoolean.create(
                () -> getMultiblock().isActive(),
                active -> getMultiblock().setActive(active)
        ));
    }

    @Override
    public void nextMode() {
        if (!isRemote() && getMultiblock().isFormed()) {
            getMultiblock().toggleMode();
            sendUpdatePacket();
        }
    }

    @Override
    public void previousMode() {
        nextMode();
    }
}