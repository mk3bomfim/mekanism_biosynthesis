// language: Java, file: TileEntityTieredPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.PyrolyticRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.BioMachineUpgradeData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityPyrolyticRetort;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.heat.HeatAPI;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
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
import mekanism.common.inventory.container.sync.SyncableBoolean;
import mekanism.common.inventory.container.sync.SyncableDouble;
import mekanism.common.inventory.container.sync.SyncableInt;
import mekanism.common.inventory.container.sync.SyncableLong;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.component.ITileComponent;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import mekanism.common.upgrade.IUpgradeData;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
 * Shared parallel Pyrolytic Retort parameterized for Advanced (3), Elite (5), and Ultimate (7) lanes.
 */
public abstract class TileEntityTieredPyrolyticRetort extends TileEntityConfigurableMachine implements ISortableMachine {

    public static final int BASE_TICKS = TileEntityPyrolyticRetort.BASE_TICKS;
    public static final double INVERSE_CONDUCTION = 5.0;
    public static final double INVERSE_INSULATION = 100.0;
    public static final double OVERDRIVE_TEMP_THRESHOLD = 500.0;

    private static final String NBT_OPERATING_TICKS = "operating_ticks";
    private static final String NBT_SORTING = "sorting";

    protected FactoryTier tier;
    protected int lanes;
    protected int fluidCapacity;
    protected long chemicalCapacity;
    protected double heatCapacity;
    protected double overdriveMaxSpeedBonus;
    protected double fluidChemicalRecoveryMultiplier;

    protected MachineEnergyContainer<TileEntityTieredPyrolyticRetort> energyContainer;
    protected List<InputInventorySlot> inputSlots;
    protected List<OutputInventorySlot> outputSlots;
    protected EnergyInventorySlot energySlot;
    protected BasicFluidTank fluidTank;
    protected IChemicalTank chemicalTank;
    protected BasicHeatCapacitor heatCapacitor;

    protected int[] operatingTicks;
    protected int[] ticksRequired;
    protected boolean sorting;
    protected long clientEnergyUsed;
    protected double clientTemperature;
    protected double lastEnvironmentLoss;
    protected double lastTransferLoss;

    protected PyrolyticRecipe[] cachedRecipes;
    protected ItemStack[] cachedInputItems;
    protected boolean[] recipeCacheDirty;

    protected TileEntityTieredPyrolyticRetort(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
        List<IInventorySlot> inConfig = List.copyOf(inputSlots);
        List<IInventorySlot> outConfig = List.copyOf(outputSlots);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(inConfig, outConfig, energySlot, false);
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

    @Override
    protected void presetVariables() {
        super.presetVariables();
        tier = resolveFactoryTier();
        switch (tier) {
            case ULTIMATE -> {
                lanes = 7;
                fluidCapacity = 100_000;
                chemicalCapacity = 100_000L;
                heatCapacity = 300.0;
                overdriveMaxSpeedBonus = 1.50;
                fluidChemicalRecoveryMultiplier = 2.00;
            }
            case ELITE -> {
                lanes = 5;
                fluidCapacity = 50_000;
                chemicalCapacity = 50_000L;
                heatCapacity = 200.0;
                overdriveMaxSpeedBonus = 1.00;
                fluidChemicalRecoveryMultiplier = 1.50;
            }
            default -> {
                lanes = 3;
                fluidCapacity = 30_000;
                chemicalCapacity = 30_000L;
                heatCapacity = 150.0;
                overdriveMaxSpeedBonus = 0.50;
                fluidChemicalRecoveryMultiplier = 1.25;
            }
        }
        operatingTicks = new int[lanes];
        ticksRequired = new int[lanes];
        cachedRecipes = new PyrolyticRecipe[lanes];
        cachedInputItems = new ItemStack[lanes];
        recipeCacheDirty = new boolean[lanes];
        clientTemperature = HeatAPI.AMBIENT_TEMP;
        for (int i = 0; i < lanes; i++) {
            ticksRequired[i] = BASE_TICKS;
            cachedInputItems[i] = ItemStack.EMPTY;
            recipeCacheDirty[i] = true;
        }
    }

    private FactoryTier resolveFactoryTier() {
        if (Attribute.matches(getBlockHolder(), AttributeTier.class, attr -> attr.tier() == FactoryTier.ULTIMATE)) {
            return FactoryTier.ULTIMATE;
        }
        return Attribute.matches(getBlockHolder(), AttributeTier.class, attr -> attr.tier() == FactoryTier.ELITE)
                ? FactoryTier.ELITE
                : FactoryTier.ADVANCED;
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
        builder.addTank(fluidTank = BasicFluidTank.output(fluidCapacity, listener));
        return builder.build();
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        ChemicalTankHelper builder = ChemicalTankHelper.forSideWithConfig(this);
        builder.addTank(chemicalTank = BasicChemicalTank.output(chemicalCapacity, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IHeatCapacitorHolder getInitialHeatCapacitors(IContentsListener listener, CachedAmbientTemperature ambientTemperature) {
        HeatCapacitorHelper builder = HeatCapacitorHelper.forSide(this::getDirection);
        builder.addCapacitor(heatCapacitor = BasicHeatCapacitor.create(
                heatCapacity,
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
        List<InputInventorySlot> ins = new ArrayList<>(lanes);
        List<OutputInventorySlot> outs = new ArrayList<>(lanes);
        int xStart = tier == FactoryTier.ULTIMATE ? 32 : (tier == FactoryTier.ELITE ? 34 : 35);
        int xPitch = tier == FactoryTier.ULTIMATE ? 24 : (tier == FactoryTier.ELITE ? 26 : 28);
        for (int i = 0; i < lanes; i++) {
            int laneIndex = i;
            int x = xStart + i * xPitch;
            IContentsListener laneListener = () -> {
                recipeCacheDirty[laneIndex] = true;
                listener.onContentsChanged();
            };
            InputInventorySlot in = InputInventorySlot.at(this::isValidInputItem, laneListener, x, 14);
            OutputInventorySlot out = OutputInventorySlot.at(listener, x, 58);
            ins.add(in);
            outs.add(out);
            builder.addSlot(in);
            builder.addSlot(out);
        }
        inputSlots = List.copyOf(ins);
        outputSlots = List.copyOf(outs);
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 8, 58));
        return builder.build();
    }

    @Override
    public void onContentsChanged() {
        super.onContentsChanged();
        if (recipeCacheDirty != null) {
            for (int i = 0; i < lanes; i++) {
                recipeCacheDirty[i] = true;
            }
        }
    }

    private boolean isValidInputItem(ItemStack stack) {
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

    @Nullable
    private PyrolyticRecipe resolveActiveRecipe(int lane, ItemStack inputStack) {
        if (inputStack.isEmpty()) {
            cachedRecipes[lane] = null;
            cachedInputItems[lane] = ItemStack.EMPTY;
            recipeCacheDirty[lane] = false;
            return null;
        }
        if (!recipeCacheDirty[lane] && ItemStack.isSameItem(cachedInputItems[lane], inputStack)) {
            PyrolyticRecipe cached = cachedRecipes[lane];
            if (cached == null) {
                return null;
            }
            return inputStack.getCount() >= cached.getInputCount() ? cached : null;
        }
        if (level == null) {
            return null;
        }
        cachedInputItems[lane] = inputStack.copyWithCount(1);
        recipeCacheDirty[lane] = false;

        List<RecipeHolder<PyrolyticRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.PYROLYTIC_RETORT.get());
        PyrolyticRecipe matchedByItem = null;
        for (int i = 0; i < recipes.size(); i++) {
            PyrolyticRecipe candidate = recipes.get(i).value();
            if (candidate.getInput().test(inputStack)) {
                matchedByItem = candidate;
                break;
            }
        }
        cachedRecipes[lane] = matchedByItem;
        if (matchedByItem == null) {
            return null;
        }
        return inputStack.getCount() >= matchedByItem.getInputCount() ? matchedByItem : null;
    }

    private boolean canAcceptOutputs(int lane, PyrolyticRecipe recipe, double recoveryMultiplier) {
        ItemStack itemOutput = recipe.getItemOutput();
        if (!itemOutput.isEmpty()) {
            OutputInventorySlot slot = outputSlots.get(lane);
            if (!slot.isEmpty()) {
                ItemStack existing = slot.getStack();
                if (!ItemStack.isSameItemSameComponents(existing, itemOutput)
                        || existing.getCount() + itemOutput.getCount() > slot.getLimit(existing)) {
                    return false;
                }
            }
        }
        FluidStack fluidOut = recipe.getFluidOutput();
        if (!fluidOut.isEmpty()) {
            int amount = Math.max(1, (int) Math.round(fluidOut.getAmount() * recoveryMultiplier));
            if (fluidTank.isEmpty()) {
                if (amount > fluidTank.getCapacity()) {
                    return false;
                }
            } else if (!FluidStack.isSameFluidSameComponents(fluidTank.getFluid(), fluidOut)
                    || fluidTank.getFluidAmount() + amount > fluidTank.getCapacity()) {
                return false;
            }
        }
        ChemicalStack chemOut = recipe.getChemicalOutput();
        if (!chemOut.isEmpty()) {
            long amount = Math.max(1L, Math.round(chemOut.getAmount() * recoveryMultiplier));
            if (chemicalTank.isEmpty()) {
                if (amount > chemicalTank.getCapacity()) {
                    return false;
                }
            } else if (!ChemicalStack.isSameChemical(chemicalTank.getStack(), chemOut)
                    || chemicalTank.getStored() + amount > chemicalTank.getCapacity()) {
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

        if (sorting) {
            sortInputSlots();
        }

        double speedMultiplier = getHeatSpeedMultiplier();
        double recoveryMultiplier = getFluidRecoveryMultiplier();
        long perLaneCost = Math.max(1L, Math.round(getEffectiveEnergyPerTick() / (double) lanes));
        long totalEnergyConsumed = 0L;
        boolean anyActive = false;
        boolean canRun = canFunction();

        for (int i = 0; i < lanes; i++) {
            PyrolyticRecipe recipe = resolveActiveRecipe(i, inputSlots.get(i).getStack());
            if (recipe == null) {
                if (operatingTicks[i] != 0) {
                    operatingTicks[i] = 0;
                    setChanged();
                }
                ticksRequired[i] = BASE_TICKS;
                continue;
            }

            int upgradedBaseTicks = MekanismUtils.getTicks(this, recipe.getTicks());
            ticksRequired[i] = Math.max(1, (int) Math.round(upgradedBaseTicks / speedMultiplier));

            if (!canRun || !canAcceptOutputs(i, recipe, recoveryMultiplier)) {
                continue;
            }
            if (energyContainer.extract(perLaneCost, Action.SIMULATE, AutomationType.INTERNAL) < perLaneCost) {
                continue;
            }

            energyContainer.extract(perLaneCost, Action.EXECUTE, AutomationType.INTERNAL);
            totalEnergyConsumed += perLaneCost;
            anyActive = true;
            operatingTicks[i]++;

            if (operatingTicks[i] >= ticksRequired[i]) {
                completeLaneCycle(i, recipe, recoveryMultiplier);
                operatingTicks[i] = 0;
                recipeCacheDirty[i] = true;
                setChanged();
            }
        }

        clientEnergyUsed = totalEnergyConsumed;
        setActive(anyActive);
        return sendUpdatePacket;
    }

    private void completeLaneCycle(int lane, PyrolyticRecipe recipe, double recoveryMultiplier) {
        inputSlots.get(lane).shrinkStack(recipe.getInputCount(), Action.EXECUTE);
        ItemStack itemOut = recipe.getItemOutput();
        if (!itemOut.isEmpty()) {
            outputSlots.get(lane).insertItem(itemOut.copy(), Action.EXECUTE, AutomationType.INTERNAL);
        }
        FluidStack fluidOut = recipe.getFluidOutput();
        if (!fluidOut.isEmpty()) {
            int scaledAmount = Math.max(1, (int) Math.round(fluidOut.getAmount() * recoveryMultiplier));
            fluidTank.insert(fluidOut.copyWithAmount(scaledAmount), Action.EXECUTE, AutomationType.INTERNAL);
        }
        ChemicalStack chemOut = recipe.getChemicalOutput();
        if (!chemOut.isEmpty()) {
            long scaledAmount = Math.max(1L, Math.round(chemOut.getAmount() * recoveryMultiplier));
            chemicalTank.insert(chemOut.copyWithAmount(scaledAmount), Action.EXECUTE, AutomationType.INTERNAL);
        }
    }

    private void sortInputSlots() {
        for (int from = 0; from < lanes; from++) {
            ItemStack source = inputSlots.get(from).getStack();
            if (source.getCount() <= 1) {
                continue;
            }
            for (int to = 0; to < lanes; to++) {
                if (from == to) {
                    continue;
                }
                ItemStack target = inputSlots.get(to).getStack();
                if (target.isEmpty()) {
                    int move = source.getCount() / 2;
                    if (move > 0) {
                        inputSlots.get(to).setStack(source.copyWithCount(move));
                        inputSlots.get(from).shrinkStack(move, Action.EXECUTE);
                        source = inputSlots.get(from).getStack();
                        recipeCacheDirty[from] = true;
                        recipeCacheDirty[to] = true;
                    }
                } else if (ItemStack.isSameItemSameComponents(source, target) && source.getCount() - target.getCount() > 1) {
                    int diff = (source.getCount() - target.getCount()) / 2;
                    int space = Math.min(diff, target.getMaxStackSize() - target.getCount());
                    if (space > 0) {
                        inputSlots.get(to).growStack(space, Action.EXECUTE);
                        inputSlots.get(from).shrinkStack(space, Action.EXECUTE);
                        source = inputSlots.get(from).getStack();
                        recipeCacheDirty[from] = true;
                        recipeCacheDirty[to] = true;
                    }
                }
            }
        }
    }

    @Override
    public void toggleSorting() {
        sorting = !sorting;
        if (sorting) {
            sortInputSlots();
        }
        setChanged();
    }

    @Override
    public boolean isSorting() {
        return sorting;
    }

    public FactoryTier getTier() {
        return tier;
    }

    public boolean isEliteTier() {
        return tier == FactoryTier.ELITE;
    }

    public boolean isUltimateTier() {
        return tier == FactoryTier.ULTIMATE;
    }

    public int getLaneCount() {
        return lanes;
    }

    public int getRecoveryBonusPercent() {
        return (int) Math.round((fluidChemicalRecoveryMultiplier - 1.0) * 100.0);
    }

    public double getTemperature() {
        if (level != null && !level.isClientSide && heatCapacitor != null) {
            return heatCapacitor.getTemperature();
        }
        return clientTemperature;
    }

    public boolean isOverdriveActive() {
        return getTemperature() >= OVERDRIVE_TEMP_THRESHOLD;
    }

    public double getHeatSpeedMultiplier() {
        double temp = getTemperature();
        if (temp <= 300.0) {
            return 1.0;
        }
        double baseHeat = 1.0 + Math.min(3.0, (temp - 300.0) / 300.0);
        if (temp <= OVERDRIVE_TEMP_THRESHOLD) {
            return baseHeat;
        }
        double overdrive = 1.0 + Math.min(overdriveMaxSpeedBonus, ((temp - OVERDRIVE_TEMP_THRESHOLD) / 500.0) * overdriveMaxSpeedBonus);
        return baseHeat * overdrive;
    }

    public double getFluidRecoveryMultiplier() {
        return isOverdriveActive() ? fluidChemicalRecoveryMultiplier : 1.0;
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

    public double getScaledProgress(int lane) {
        if (lane < 0 || lane >= lanes || ticksRequired[lane] <= 0) {
            return 0.0;
        }
        return Math.min(1.0, Math.max(0.0, (double) operatingTicks[lane] / ticksRequired[lane]));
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

    public MachineEnergyContainer<TileEntityTieredPyrolyticRetort> getEnergyContainer() {
        return energyContainer;
    }

    public List<InputInventorySlot> getInputSlots() {
        return inputSlots;
    }

    public List<OutputInventorySlot> getOutputSlots() {
        return outputSlots;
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
        nbtTags.putIntArray(NBT_OPERATING_TICKS, operatingTicks);
        nbtTags.putBoolean(NBT_SORTING, sorting);
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.loadAdditional(nbtTags, provider);
        if (nbtTags.contains(NBT_OPERATING_TICKS)) {
            int[] loaded = nbtTags.getIntArray(NBT_OPERATING_TICKS);
            for (int i = 0; i < Math.min(lanes, loaded.length); i++) {
                operatingTicks[i] = Math.max(0, loaded[i]);
            }
        }
        sorting = nbtTags.getBoolean(NBT_SORTING);
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        for (int i = 0; i < lanes; i++) {
            final int lane = i;
            container.track(SyncableInt.create(() -> operatingTicks[lane], value -> operatingTicks[lane] = value));
            container.track(SyncableInt.create(() -> ticksRequired[lane], value -> ticksRequired[lane] = value));
        }
        container.track(SyncableDouble.create(this::getTemperature, value -> clientTemperature = value));
        container.track(SyncableLong.create(() -> clientEnergyUsed, value -> clientEnergyUsed = value));
        container.track(SyncableDouble.create(() -> lastEnvironmentLoss, value -> lastEnvironmentLoss = value));
        container.track(SyncableDouble.create(() -> lastTransferLoss, value -> lastTransferLoss = value));
        container.track(SyncableBoolean.create(() -> sorting, value -> sorting = value));
    }

    @Override
    public @NotNull CompoundTag getReducedUpdateTag(@NotNull HolderLookup.Provider provider) {
        CompoundTag updateTag = super.getReducedUpdateTag(provider);
        updateTag.putDouble("temperature", heatCapacitor != null ? heatCapacitor.getTemperature() : clientTemperature);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        if (tag.contains("temperature")) {
            clientTemperature = tag.getDouble("temperature");
        }
    }

    protected BioMachineUpgradeData buildTierUpgradeData(HolderLookup.Provider provider, double sourceHeatCapacity) {
        List<ItemStack> ins = new ArrayList<>(lanes);
        List<ItemStack> outs = new ArrayList<>(lanes);
        for (int i = 0; i < lanes; i++) {
            ins.add(inputSlots.get(i).getStack());
            outs.add(outputSlots.get(i).getStack());
        }
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(fluidTank.getFluid()),
                List.of(chemicalTank.getStack()),
                operatingTicks,
                ins,
                List.of(),
                outs,
                ItemStack.EMPTY,
                energySlot.getStack(),
                heatCapacitor.getHeat() / sourceHeatCapacity,
                0,
                0,
                0,
                sorting,
                getComponents()
        );
    }

    @Override
    public void parseUpgradeData(HolderLookup.Provider provider, IUpgradeData data) {
        if (!(data instanceof BioMachineUpgradeData bioData)) {
            super.parseUpgradeData(provider, data);
            return;
        }
        redstone = bioData.redstone;
        setControlType(bioData.controlType);
        energyContainer.setEnergy(bioData.energy);
        if (!bioData.fluids.isEmpty()) {
            fluidTank.setStack(bioData.fluids.getFirst().copy());
        }
        if (!bioData.chemicals.isEmpty()) {
            chemicalTank.setStack(bioData.chemicals.getFirst().copy());
        }
        for (int i = 0; i < Math.min(lanes, bioData.laneOperatingTicks.length); i++) {
            operatingTicks[i] = Math.max(0, bioData.laneOperatingTicks[i]);
        }
        for (int i = 0; i < Math.min(lanes, bioData.inputStacks.size()); i++) {
            inputSlots.get(i).setStack(bioData.inputStacks.get(i).copy());
        }
        for (int i = 0; i < Math.min(lanes, bioData.outputStacks.size()); i++) {
            outputSlots.get(i).setStack(bioData.outputStacks.get(i).copy());
        }
        energySlot.setStack(bioData.energySlotStack.copy());
        sorting = bioData.sorting;
        if (bioData.heat > 0.0D) {
            double sourceCap = bioData.inputStacks.size() > 1 ? 1.0 : TileEntityPyrolyticRetort.HEAT_CAPACITY;
            double scaledHeat = bioData.inputStacks.size() > 1 ? bioData.heat * heatCapacity : bioData.heat * (heatCapacity / sourceCap);
            heatCapacitor.setHeat(scaledHeat);
            clientTemperature = heatCapacitor.getTemperature();
        }
        for (ITileComponent component : getComponents()) {
            component.read(bioData.components, provider);
        }
        onContentsChanged();
        setChanged();
    }
}
