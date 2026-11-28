// language: Java, file: TileEntityPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.PyrolyticRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.heat.HeatAPI;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.heat.BasicHeatCapacitor;
import mekanism.common.capabilities.heat.CachedAmbientTemperature;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.capabilities.holder.heat.HeatCapacitorHelper;
import mekanism.common.capabilities.holder.heat.IHeatCapacitorHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableDouble;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import mekanism.common.upgrade.IUpgradeData;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Thermal pyrolysis chamber converting organic solids into biochar, wood vinegar, and syngas.
 */
public class TileEntityPyrolyticRetort extends TileEntityConfigurableMachine {

    public static final int BASE_TICKS = 200;
    public static final int FLUID_CAPACITY = 10_000;
    public static final long CHEMICAL_CAPACITY = 10_000L;
    public static final double HEAT_CAPACITY = 100.0;
    public static final double INVERSE_CONDUCTION = 5.0;
    public static final double INVERSE_INSULATION = 100.0;

    private static final String NBT_OPERATING_TICKS = "operating_ticks";

    private MachineEnergyContainer<TileEntityPyrolyticRetort> energyContainer;
    private InputInventorySlot inputSlot;
    private OutputInventorySlot outputSlot;
    private EnergyInventorySlot energySlot;
    private BasicFluidTank fluidTank;
    private IChemicalTank chemicalTank;
    private BasicHeatCapacitor heatCapacitor;

    private int operatingTicks;
    private int ticksRequired = BASE_TICKS;
    private long clientEnergyUsed;
    private double clientTemperature = HeatAPI.AMBIENT_TEMP;
    private double lastEnvironmentLoss;
    private double lastTransferLoss;

    @Nullable
    private PyrolyticRecipe cachedRecipe;
    private ItemStack cachedInputItem = ItemStack.EMPTY;
    private ItemStack cachedItemOutput = ItemStack.EMPTY;
    private FluidStack cachedFluidOutput = FluidStack.EMPTY;
    private ChemicalStack cachedChemicalOutput = ChemicalStack.EMPTY;
    private boolean recipeCacheDirty = true;

    public TileEntityPyrolyticRetort(BlockPos pos, BlockState state) {
        super(BioBlocks.PYROLYTIC_RETORT, pos, state);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(inputSlot, outputSlot, energySlot);
        if (itemConfig != null) {
            itemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.BACK);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.BOTTOM);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        }
        ConfigInfo fluidConfig = configComponent.setupOutputConfig(TransmissionType.FLUID, fluidTank, RelativeSide.RIGHT);
        setAllNonFrontSides(fluidConfig, DataType.OUTPUT);
        ConfigInfo chemConfig = configComponent.setupOutputConfig(TransmissionType.CHEMICAL, chemicalTank, RelativeSide.RIGHT);
        setAllNonFrontSides(chemConfig, DataType.OUTPUT);
        ConfigInfo energyConfig = configComponent.setupInputConfig(TransmissionType.ENERGY, energyContainer);
        setAllSides(energyConfig, DataType.INPUT);
        ConfigInfo heatConfig = configComponent.setupInputConfig(TransmissionType.HEAT, heatCapacitor);
        setAllSides(heatConfig, DataType.INPUT);

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM, TransmissionType.FLUID, TransmissionType.CHEMICAL);
    }

    private static void setAllSides(@Nullable ConfigInfo info, DataType type) {
        if (info == null) {
            return;
        }
        for (RelativeSide side : RelativeSide.values()) {
            info.setDataType(type, side);
        }
    }

    private static void setAllNonFrontSides(@Nullable ConfigInfo info, DataType type) {
        if (info == null) {
            return;
        }
        for (RelativeSide side : RelativeSide.values()) {
            if (side != RelativeSide.FRONT) {
                info.setDataType(type, side);
            }
        }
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
    protected IFluidTankHolder getInitialFluidTanks(IContentsListener listener) {
        FluidTankHelper builder = FluidTankHelper.forSideWithConfig(this);
        builder.addTank(fluidTank = BasicFluidTank.output(FLUID_CAPACITY, listener));
        return builder.build();
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        ChemicalTankHelper builder = ChemicalTankHelper.forSideWithConfig(this);
        builder.addTank(chemicalTank = BasicChemicalTank.output(CHEMICAL_CAPACITY, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IHeatCapacitorHolder getInitialHeatCapacitors(IContentsListener listener, CachedAmbientTemperature ambientTemperature) {
        HeatCapacitorHelper builder = HeatCapacitorHelper.forSideWithConfig(this);
        builder.addCapacitor(heatCapacitor = BasicHeatCapacitor.create(
                HEAT_CAPACITY,
                INVERSE_CONDUCTION,
                INVERSE_INSULATION,
                ambientTemperature,
                listener
        ));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        builder.addSlot(inputSlot = InputInventorySlot.at(this::isValidInput, listener, 40, 35));
        builder.addSlot(outputSlot = OutputInventorySlot.at(listener, 99, 35));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 12, 35));
        return builder.build();
    }

    private boolean isValidInput(ItemStack stack) {
        if (stack.isEmpty() || level == null) {
            return false;
        }
        List<RecipeHolder<PyrolyticRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.PYROLYTIC_RETORT.get());
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).value().getInput().test(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onContentsChanged() {
        super.onContentsChanged();
        recipeCacheDirty = true;
    }

    @Nullable
    private PyrolyticRecipe resolveActiveRecipe(ItemStack inputStack) {
        if (inputStack.isEmpty()) {
            clearCachedRecipe();
            return null;
        }
        if (!recipeCacheDirty && ItemStack.isSameItemSameComponents(cachedInputItem, inputStack)) {
            if (cachedRecipe == null) {
                return null;
            }
            return inputStack.getCount() >= cachedRecipe.getInputCount() ? cachedRecipe : null;
        }
        if (level == null) {
            return null;
        }
        cachedInputItem = inputStack.copyWithCount(1);
        recipeCacheDirty = false;

        List<RecipeHolder<PyrolyticRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.PYROLYTIC_RETORT.get());
        PyrolyticRecipe matchedByItem = null;
        for (int i = 0; i < recipes.size(); i++) {
            PyrolyticRecipe candidate = recipes.get(i).value();
            if (candidate.getInput().test(inputStack)) {
                matchedByItem = candidate;
                break;
            }
        }
        if (matchedByItem == null) {
            cachedRecipe = null;
            cachedItemOutput = ItemStack.EMPTY;
            cachedFluidOutput = FluidStack.EMPTY;
            cachedChemicalOutput = ChemicalStack.EMPTY;
            return null;
        }
        if (cachedRecipe != matchedByItem) {
            cachedRecipe = matchedByItem;
            cachedItemOutput = matchedByItem.getItemOutput();
            cachedFluidOutput = matchedByItem.getFluidOutput();
            cachedChemicalOutput = matchedByItem.getChemicalOutput();
        }
        return inputStack.getCount() >= matchedByItem.getInputCount() ? matchedByItem : null;
    }

    private void clearCachedRecipe() {
        cachedRecipe = null;
        cachedInputItem = ItemStack.EMPTY;
        cachedItemOutput = ItemStack.EMPTY;
        cachedFluidOutput = FluidStack.EMPTY;
        cachedChemicalOutput = ChemicalStack.EMPTY;
        recipeCacheDirty = false;
    }

    private boolean canAcceptOutputs() {
        if (!cachedItemOutput.isEmpty()) {
            if (!outputSlot.isEmpty()) {
                ItemStack existing = outputSlot.getStack();
                if (!ItemStack.isSameItemSameComponents(existing, cachedItemOutput)
                        || existing.getCount() + cachedItemOutput.getCount() > outputSlot.getLimit(existing)) {
                    return false;
                }
            }
        }
        if (!cachedFluidOutput.isEmpty()) {
            if (fluidTank.isEmpty()) {
                if (cachedFluidOutput.getAmount() > fluidTank.getCapacity()) {
                    return false;
                }
            } else if (!FluidStack.isSameFluidSameComponents(fluidTank.getFluid(), cachedFluidOutput)
                    || fluidTank.getFluidAmount() + cachedFluidOutput.getAmount() > fluidTank.getCapacity()) {
                return false;
            }
        }
        if (!cachedChemicalOutput.isEmpty()) {
            if (chemicalTank.isEmpty()) {
                if (cachedChemicalOutput.getAmount() > chemicalTank.getCapacity()) {
                    return false;
                }
            } else if (!ChemicalStack.isSameChemical(chemicalTank.getStack(), cachedChemicalOutput)
                    || chemicalTank.getStored() + cachedChemicalOutput.getAmount() > chemicalTank.getCapacity()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.fillContainerOrConvert();

        HeatAPI.HeatTransfer transfer = simulate();
        lastEnvironmentLoss = transfer.environmentTransfer();
        lastTransferLoss = transfer.adjacentTransfer();
        clientTemperature = heatCapacitor.getTemperature();

        PyrolyticRecipe recipe = resolveActiveRecipe(inputSlot.getStack());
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

        int upgradedBaseTicks = MekanismUtils.getTicks(this, recipe.getTicks());
        ticksRequired = Math.max(1, (int) Math.round(upgradedBaseTicks / getHeatSpeedMultiplier()));

        if (!canFunction() || !canAcceptOutputs()) {
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        long effectiveEnergyCost = getEffectiveEnergyPerTick();
        if (energyContainer.extract(effectiveEnergyCost, Action.SIMULATE, AutomationType.INTERNAL) < effectiveEnergyCost) {
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        energyContainer.extract(effectiveEnergyCost, Action.EXECUTE, AutomationType.INTERNAL);
        clientEnergyUsed = effectiveEnergyCost;
        setActive(true);
        operatingTicks++;

        if (operatingTicks >= ticksRequired) {
            inputSlot.shrinkStack(recipe.getInputCount(), Action.EXECUTE);
            if (!cachedItemOutput.isEmpty()) {
                outputSlot.insertItem(cachedItemOutput.copy(), Action.EXECUTE, AutomationType.INTERNAL);
            }
            if (!cachedFluidOutput.isEmpty()) {
                fluidTank.insert(cachedFluidOutput.copy(), Action.EXECUTE, AutomationType.INTERNAL);
            }
            if (!cachedChemicalOutput.isEmpty()) {
                chemicalTank.insert(cachedChemicalOutput.copy(), Action.EXECUTE, AutomationType.INTERNAL);
            }
            operatingTicks = 0;
            setChanged();
        }

        return sendUpdatePacket;
    }

    public double getTemperature() {
        if (level != null && !level.isClientSide && heatCapacitor != null) {
            return heatCapacitor.getTemperature();
        }
        return clientTemperature;
    }

    public double getHeatSpeedMultiplier() {
        double temp = getTemperature();
        if (temp <= 300.0) {
            return 1.0;
        }
        return 1.0 + Math.min(3.0, (temp - 300.0) / 300.0);
    }

    public double getHeatEnergyReduction() {
        double temp = getTemperature();
        if (temp <= 600.0) {
            return 0.0;
        }
        return Math.min(0.75, ((temp - 600.0) / 600.0) * 0.75);
    }

    public int getEnergyCostPercent() {
        return (int) Math.round((1.0 - getHeatEnergyReduction()) * 100.0);
    }

    public long getEffectiveEnergyPerTick() {
        long baseUsage = energyContainer.getEnergyPerTick();
        return Math.max(1L, Math.round(baseUsage * (1.0 - getHeatEnergyReduction())));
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

    public double getLastEnvironmentLoss() {
        return lastEnvironmentLoss;
    }

    public double getLastTransferLoss() {
        return lastTransferLoss;
    }

    public MachineEnergyContainer<TileEntityPyrolyticRetort> getEnergyContainer() {
        return energyContainer;
    }

    public InputInventorySlot getInputSlot() {
        return inputSlot;
    }

    public OutputInventorySlot getOutputSlot() {
        return outputSlot;
    }

    public BasicFluidTank getFluidTank() {
        return fluidTank;
    }

    public IChemicalTank getChemicalTank() {
        return chemicalTank;
    }

    public BasicHeatCapacitor getHeatCapacitor() {
        return heatCapacitor;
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
        container.track(SyncableDouble.create(this::getTemperature, value -> clientTemperature = value));
        container.track(SyncableLong.create(() -> clientEnergyUsed, value -> clientEnergyUsed = value));
        container.track(SyncableDouble.create(() -> lastEnvironmentLoss, value -> lastEnvironmentLoss = value));
        container.track(SyncableDouble.create(() -> lastTransferLoss, value -> lastTransferLoss = value));
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(fluidTank.getFluid()),
                List.of(chemicalTank.getStack()),
                operatingTicks,
                List.of(inputSlot.getStack()),
                List.of(outputSlot.getStack()),
                ItemStack.EMPTY,
                energySlot.getStack(),
                heatCapacitor.getHeat(),
                getComponents()
        );
    }
}
