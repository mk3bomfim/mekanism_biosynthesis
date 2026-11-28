// language: Java, file: TileEntityNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.NitrogenFixerRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import mekanism.common.upgrade.IUpgradeData;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Haber-Bosch reactor fixing atmospheric nitrogen with feedstock gas into output chemicals.
 */
public class TileEntityNitrogenFixer extends TileEntityConfigurableMachine {

    public static final int BASE_TICKS = 100;
    public static final long TANK_CAPACITY = 10_000L;

    private static final String NBT_OPERATING_TICKS = "operating_ticks";
    private static final Direction[] HORIZONTAL_SIDES = {
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    private MachineEnergyContainer<TileEntityNitrogenFixer> energyContainer;
    private IChemicalTank inputTank;
    private IChemicalTank outputTank;
    private ChemicalInventorySlot inputSlot;
    private ChemicalInventorySlot outputSlot;
    private EnergyInventorySlot energySlot;

    private int operatingTicks;
    private int ticksRequired = BASE_TICKS;
    private int openSides;
    private long clientEnergyUsed;

    @Nullable
    private NitrogenFixerRecipe cachedRecipe;
    private ChemicalStack cachedInputChemical = ChemicalStack.EMPTY;
    private ChemicalStack cachedOutputChemical = ChemicalStack.EMPTY;
    private boolean recipeCacheDirty = true;

    public TileEntityNitrogenFixer(BlockPos pos, BlockState state) {
        super(BioBlocks.NITROGEN_FIXER, pos, state);
        ConfigInfo chemConfig = configComponent.setupIOConfig(TransmissionType.CHEMICAL, inputTank, outputTank, RelativeSide.RIGHT);
        if (chemConfig != null) {
            chemConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            chemConfig.setDataType(DataType.INPUT, RelativeSide.BACK);
            chemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            chemConfig.setDataType(DataType.INPUT, RelativeSide.BOTTOM);
            chemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        }
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(inputSlot, outputSlot, energySlot);
        if (itemConfig != null) {
            itemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.BACK);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.BOTTOM);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        }
        ConfigInfo energyConfig = configComponent.setupInputConfig(TransmissionType.ENERGY, energyContainer);
        if (energyConfig != null) {
            for (RelativeSide side : RelativeSide.values()) {
                energyConfig.setDataType(DataType.INPUT, side);
            }
        }

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.CHEMICAL, TransmissionType.ITEM);
        ejectorComponent.setCanTankEject(tank -> tank == outputTank);
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSideWithConfig(this);
        builder.addContainer(energyContainer = MachineEnergyContainer.input(this, listener));
        return builder.build();
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        ChemicalTankHelper builder = ChemicalTankHelper.forSideWithConfig(this);
        builder.addTank(inputTank = BasicChemicalTank.inputModern(TANK_CAPACITY, this::isValidInputChemical, listener));
        builder.addTank(outputTank = BasicChemicalTank.output(TANK_CAPACITY, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        builder.addSlot(inputSlot = ChemicalInventorySlot.fillOrConvert(inputTank, this::getLevel, listener, 56, 35));
        builder.addSlot(outputSlot = ChemicalInventorySlot.drain(outputTank, listener, 113, 35));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 12, 35));
        return builder.build();
    }

    private boolean isValidInputChemical(ChemicalStack stack) {
        if (stack.isEmpty() || level == null) {
            return false;
        }
        List<RecipeHolder<NitrogenFixerRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.NITROGEN_FIXER.get());
        for (int i = 0; i < recipes.size(); i++) {
            if (ChemicalStack.isSameChemical(stack, recipes.get(i).value().getChemicalInput())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateOpenSides();
    }

    @Override
    public void onAdded() {
        super.onAdded();
        updateOpenSides();
    }

    @Override
    public void onNeighborChange(Block block, BlockPos neighborPos) {
        super.onNeighborChange(block, neighborPos);
        updateOpenSides();
    }

    private void updateOpenSides() {
        if (level == null || level.isClientSide) {
            return;
        }
        int open = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction dir : HORIZONTAL_SIDES) {
            cursor.setWithOffset(worldPosition, dir);
            if (level.getBlockState(cursor).isAir()) {
                open++;
            }
        }
        if (openSides != open) {
            openSides = open;
            setChanged();
        }
    }

    @Override
    public void onContentsChanged() {
        super.onContentsChanged();
        recipeCacheDirty = true;
    }

    @Nullable
    private NitrogenFixerRecipe resolveActiveRecipe(ChemicalStack inputStack) {
        if (inputStack.isEmpty()) {
            clearCachedRecipe();
            return null;
        }
        if (!recipeCacheDirty && ChemicalStack.isSameChemical(cachedInputChemical, inputStack)) {
            if (cachedRecipe == null) {
                return null;
            }
            return inputStack.getAmount() >= getEffectiveInputAmount(cachedRecipe) ? cachedRecipe : null;
        }
        if (level == null) {
            return null;
        }
        cachedInputChemical = inputStack.copyWithAmount(1L);
        recipeCacheDirty = false;

        List<RecipeHolder<NitrogenFixerRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.NITROGEN_FIXER.get());
        NitrogenFixerRecipe matched = null;
        for (int i = 0; i < recipes.size(); i++) {
            NitrogenFixerRecipe candidate = recipes.get(i).value();
            if (ChemicalStack.isSameChemical(inputStack, candidate.getChemicalInput())) {
                matched = candidate;
                break;
            }
        }
        if (matched == null) {
            cachedRecipe = null;
            cachedOutputChemical = ChemicalStack.EMPTY;
            return null;
        }
        if (cachedRecipe != matched) {
            cachedRecipe = matched;
            cachedOutputChemical = matched.getChemicalOutput();
        }
        return inputStack.getAmount() >= getEffectiveInputAmount(matched) ? matched : null;
    }

    private void clearCachedRecipe() {
        cachedRecipe = null;
        cachedInputChemical = ChemicalStack.EMPTY;
        cachedOutputChemical = ChemicalStack.EMPTY;
        recipeCacheDirty = false;
    }

    private long getEffectiveInputAmount(NitrogenFixerRecipe recipe) {
        long baseAmount = recipe.getChemicalInput().getAmount();
        double chemicalFraction = MekanismUtils.fractionUpgrades(this, Upgrade.CHEMICAL);
        if (chemicalFraction <= 0.0) {
            return baseAmount;
        }
        return Math.max(1L, Math.round(baseAmount * (1.0 - 0.5 * chemicalFraction)));
    }

    private boolean canAcceptOutput() {
        if (cachedOutputChemical.isEmpty()) {
            return true;
        }
        if (outputTank.isEmpty()) {
            return cachedOutputChemical.getAmount() <= outputTank.getCapacity();
        }
        return ChemicalStack.isSameChemical(outputTank.getStack(), cachedOutputChemical)
                && outputTank.getStored() + cachedOutputChemical.getAmount() <= outputTank.getCapacity();
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        inputSlot.fillTankOrConvert();
        outputSlot.drainTank();
        energySlot.fillContainerOrConvert();

        if (openSides <= 0) {
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        NitrogenFixerRecipe recipe = resolveActiveRecipe(inputTank.getStack());
        if (recipe == null) {
            if (operatingTicks != 0) {
                operatingTicks = 0;
                setChanged();
            }
            ticksRequired = BASE_TICKS;
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        double efficiency = openSides * 0.25;
        int upgradedTicks = MekanismUtils.getTicks(this, recipe.getTicks());
        ticksRequired = Math.max(1, (int) Math.round(upgradedTicks / efficiency));

        if (!canFunction() || !canAcceptOutput()) {
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        long energyCost = energyContainer.getEnergyPerTick();
        if (energyContainer.extract(energyCost, Action.SIMULATE, AutomationType.INTERNAL) < energyCost) {
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        energyContainer.extract(energyCost, Action.EXECUTE, AutomationType.INTERNAL);
        clientEnergyUsed = energyCost;
        setActive(true);
        operatingTicks++;

        if (operatingTicks >= ticksRequired) {
            long inputConsumed = getEffectiveInputAmount(recipe);
            inputTank.extract(inputConsumed, Action.EXECUTE, AutomationType.INTERNAL);
            outputTank.insert(cachedOutputChemical.copy(), Action.EXECUTE, AutomationType.INTERNAL);
            operatingTicks = 0;
            setChanged();
        }

        return sendUpdatePacket;
    }

    public int getOpenSides() {
        return openSides;
    }

    public int getAirEfficiencyPercent() {
        return openSides * 25;
    }

    public double getScaledProgress() {
        if (ticksRequired <= 0) {
            return 0.0;
        }
        return Math.min(1.0, Math.max(0.0, (double) operatingTicks / ticksRequired));
    }

    public long getEnergyUsed() {
        return clientEnergyUsed;
    }

    public MachineEnergyContainer<TileEntityNitrogenFixer> getEnergyContainer() {
        return energyContainer;
    }

    public IChemicalTank getInputTank() {
        return inputTank;
    }

    public IChemicalTank getOutputTank() {
        return outputTank;
    }

    public ChemicalInventorySlot getInputSlot() {
        return inputSlot;
    }

    public ChemicalInventorySlot getOutputSlot() {
        return outputSlot;
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(nbtTags, provider);
        nbtTags.putInt(NBT_OPERATING_TICKS, operatingTicks);
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.loadAdditional(nbtTags, provider);
        if (nbtTags.contains(NBT_OPERATING_TICKS)) {
            operatingTicks = Math.max(0, nbtTags.getInt(NBT_OPERATING_TICKS));
        }
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(() -> operatingTicks, value -> operatingTicks = value));
        container.track(SyncableInt.create(() -> ticksRequired, value -> ticksRequired = value));
        container.track(SyncableInt.create(() -> openSides, value -> openSides = value));
        container.track(SyncableLong.create(() -> clientEnergyUsed, value -> clientEnergyUsed = value));
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(),
                List.of(inputTank.getStack(), outputTank.getStack()),
                operatingTicks,
                List.of(),
                List.of(),
                ItemStack.EMPTY,
                energySlot.getStack(),
                0.0D,
                getComponents()
        );
    }
}
