// language: Java, file: TileEntityTieredNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.NitrogenFixerRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.BioMachineUpgradeData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityNitrogenFixer;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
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
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.inventory.slot.chemical.ChemicalInventorySlot;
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
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared parallel Nitrogen Fixer parameterized for Advanced (3 cores, 8-cycle compost),
 * Elite (5 cores, 4-cycle compost), and Ultimate (7 cores, 200%-300% intake, 2-cycle compost) tiers.
 */
public abstract class TileEntityTieredNitrogenFixer extends TileEntityConfigurableMachine {

    public static final int BASE_TICKS = TileEntityNitrogenFixer.BASE_TICKS;
    private static final String NBT_OPERATING_TICKS = "operating_ticks";
    private static final String NBT_TOTAL_CYCLES = "total_cycles";
    private static final Direction[] HORIZONTAL_SIDES = {
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    protected FactoryTier tier;
    protected int lanes;
    protected long tankCapacity;
    protected int baseEffectiveSides;
    protected int cyclesPerBonusCompost;

    protected MachineEnergyContainer<TileEntityTieredNitrogenFixer> energyContainer;
    protected IChemicalTank inputTank;
    protected IChemicalTank outputTank;
    protected ChemicalInventorySlot inputSlot;
    protected ChemicalInventorySlot outputSlot;
    protected OutputInventorySlot bonusOutputSlot;
    protected EnergyInventorySlot energySlot;

    protected int[] operatingTicks;
    protected int[] ticksRequired;
    protected int openSides;
    protected int totalCyclesCompleted;
    protected long clientEnergyUsed;

    @Nullable
    protected NitrogenFixerRecipe cachedRecipe;
    protected ChemicalStack cachedInputChemical;
    protected ChemicalStack cachedOutputChemical;
    protected boolean recipeCacheDirty;

    protected TileEntityTieredNitrogenFixer(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
        ConfigInfo chemConfig = configComponent.setupIOConfig(TransmissionType.CHEMICAL, inputTank, outputTank, RelativeSide.RIGHT);
        if (chemConfig != null) {
            chemConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            chemConfig.setDataType(DataType.INPUT, RelativeSide.BACK);
            chemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            chemConfig.setDataType(DataType.INPUT, RelativeSide.BOTTOM);
            chemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        }
        List<IInventorySlot> outputs = List.of(outputSlot, bonusOutputSlot);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(List.of(inputSlot), outputs, energySlot, false);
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

    @Override
    protected void presetVariables() {
        super.presetVariables();
        tier = resolveFactoryTier();
        switch (tier) {
            case ULTIMATE -> {
                lanes = 7;
                tankCapacity = 100_000L;
                baseEffectiveSides = 8;
                cyclesPerBonusCompost = 2;
            }
            case ELITE -> {
                lanes = 5;
                tankCapacity = 50_000L;
                baseEffectiveSides = 6;
                cyclesPerBonusCompost = 4;
            }
            default -> {
                lanes = 3;
                tankCapacity = 30_000L;
                baseEffectiveSides = 4;
                cyclesPerBonusCompost = 8;
            }
        }
        operatingTicks = new int[lanes];
        ticksRequired = new int[lanes];
        for (int i = 0; i < lanes; i++) {
            ticksRequired[i] = BASE_TICKS;
        }
        cachedInputChemical = ChemicalStack.EMPTY;
        cachedOutputChemical = ChemicalStack.EMPTY;
        recipeCacheDirty = true;
    }

    private FactoryTier resolveFactoryTier() {
        if (Attribute.matches(getBlockHolder(), AttributeTier.class, attr -> attr.tier() == FactoryTier.ULTIMATE)) {
            return FactoryTier.ULTIMATE;
        }
        return Attribute.matches(getBlockHolder(), AttributeTier.class, attr -> attr.tier() == FactoryTier.ELITE)
                ? FactoryTier.ELITE
                : FactoryTier.ADVANCED;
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
        builder.addTank(inputTank = BasicChemicalTank.inputModern(tankCapacity, this::isValidInputChemical, listener));
        builder.addTank(outputTank = BasicChemicalTank.output(tankCapacity, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        int slotY = tier == FactoryTier.ULTIMATE ? 74 : (tier == FactoryTier.ELITE ? 65 : 53);
        int outX = tier == FactoryTier.ULTIMATE ? 138 : (tier == FactoryTier.ELITE ? 126 : 114);
        int bonusX = tier == FactoryTier.ULTIMATE ? 95 : (tier == FactoryTier.ELITE ? 89 : 83);
        builder.addSlot(inputSlot = ChemicalInventorySlot.fillOrConvert(inputTank, this::getLevel, listener, 52, slotY));
        builder.addSlot(outputSlot = ChemicalInventorySlot.drain(outputTank, listener, outX, slotY));
        builder.addSlot(bonusOutputSlot = OutputInventorySlot.at(listener, bonusX, slotY));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 8, slotY));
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
        cachedRecipe = matched;
        cachedOutputChemical = matched == null ? ChemicalStack.EMPTY : matched.getChemicalOutput();
        if (matched == null) {
            return null;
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

        NitrogenFixerRecipe recipe = resolveActiveRecipe(inputTank.getStack());
        if (recipe == null) {
            for (int i = 0; i < lanes; i++) {
                if (operatingTicks[i] != 0) {
                    operatingTicks[i] = 0;
                    setChanged();
                }
                ticksRequired[i] = BASE_TICKS;
            }
            clientEnergyUsed = 0L;
            setActive(false);
            return sendUpdatePacket;
        }

        double speedMultiplier = getEffectiveSpeedMultiplier();
        int upgradedTicks = MekanismUtils.getTicks(this, recipe.getTicks());
        int targetTicks = Math.max(1, (int) Math.round(upgradedTicks / speedMultiplier));
        long perLaneCost = Math.max(1L, Math.round(energyContainer.getEnergyPerTick() / (double) lanes));
        long inputPerCycle = getEffectiveInputAmount(recipe);

        boolean canRun = canFunction();
        boolean anyActive = false;
        long totalEnergyConsumed = 0L;

        for (int i = 0; i < lanes; i++) {
            ticksRequired[i] = targetTicks;
            if (!canRun || !canAcceptOutput() || inputTank.getStored() < inputPerCycle) {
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
                inputTank.extract(inputPerCycle, Action.EXECUTE, AutomationType.INTERNAL);
                outputTank.insert(cachedOutputChemical.copy(), Action.EXECUTE, AutomationType.INTERNAL);
                operatingTicks[i] = 0;
                totalCyclesCompleted++;
                if (totalCyclesCompleted % cyclesPerBonusCompost == 0) {
                    bonusOutputSlot.insertItem(BioItems.HUMIC_COMPOST.asStack(1), Action.EXECUTE, AutomationType.INTERNAL);
                }
                setChanged();
            }
        }

        clientEnergyUsed = totalEnergyConsumed;
        setActive(anyActive);
        return sendUpdatePacket;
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

    public int getOpenSides() {
        return openSides;
    }

    public int getEffectiveIntakeSides() {
        return baseEffectiveSides + openSides;
    }

    public double getEffectiveSpeedMultiplier() {
        return (baseEffectiveSides + openSides) * 0.25;
    }

    public int getAirEfficiencyPercent() {
        return (baseEffectiveSides + openSides) * 25;
    }

    public int getTotalCyclesCompleted() {
        return totalCyclesCompleted;
    }

    public int getCyclesUntilBonus() {
        int rem = totalCyclesCompleted % cyclesPerBonusCompost;
        return rem == 0 && totalCyclesCompleted > 0 ? cyclesPerBonusCompost : cyclesPerBonusCompost - rem;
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

    public MachineEnergyContainer<TileEntityTieredNitrogenFixer> getEnergyContainer() {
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

    public OutputInventorySlot getBonusOutputSlot() {
        return bonusOutputSlot;
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(nbtTags, provider);
        nbtTags.putIntArray(NBT_OPERATING_TICKS, operatingTicks);
        nbtTags.putInt(NBT_TOTAL_CYCLES, totalCyclesCompleted);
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
        totalCyclesCompleted = Math.max(0, nbtTags.getInt(NBT_TOTAL_CYCLES));
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        for (int i = 0; i < lanes; i++) {
            final int lane = i;
            container.track(SyncableInt.create(() -> operatingTicks[lane], value -> operatingTicks[lane] = value));
            container.track(SyncableInt.create(() -> ticksRequired[lane], value -> ticksRequired[lane] = value));
        }
        container.track(SyncableInt.create(() -> openSides, value -> openSides = value));
        container.track(SyncableInt.create(() -> totalCyclesCompleted, value -> totalCyclesCompleted = value));
        container.track(SyncableLong.create(() -> clientEnergyUsed, value -> clientEnergyUsed = value));
    }

    @Override
    public @NotNull CompoundTag getReducedUpdateTag(@NotNull HolderLookup.Provider provider) {
        CompoundTag updateTag = super.getReducedUpdateTag(provider);
        updateTag.putInt("openSides", openSides);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        if (tag.contains("openSides")) {
            openSides = Math.max(0, tag.getInt("openSides"));
        }
    }

    protected BioMachineUpgradeData buildTierUpgradeData(HolderLookup.Provider provider) {
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(),
                List.of(inputTank.getStack(), outputTank.getStack()),
                operatingTicks,
                List.of(inputSlot.getStack()),
                List.of(),
                List.of(outputSlot.getStack(), bonusOutputSlot.getStack()),
                ItemStack.EMPTY,
                energySlot.getStack(),
                0.0D,
                0,
                totalCyclesCompleted,
                0,
                false,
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
        if (!bioData.chemicals.isEmpty()) {
            inputTank.setStack(bioData.chemicals.get(0).copy());
        }
        if (bioData.chemicals.size() > 1) {
            outputTank.setStack(bioData.chemicals.get(1).copy());
        }
        for (int i = 0; i < Math.min(lanes, bioData.laneOperatingTicks.length); i++) {
            operatingTicks[i] = Math.max(0, bioData.laneOperatingTicks[i]);
        }
        if (!bioData.inputStacks.isEmpty()) {
            inputSlot.setStack(bioData.inputStacks.get(0).copy());
        }
        if (!bioData.outputStacks.isEmpty()) {
            outputSlot.setStack(bioData.outputStacks.get(0).copy());
        }
        if (bioData.outputStacks.size() > 1) {
            bonusOutputSlot.setStack(bioData.outputStacks.get(1).copy());
        }
        energySlot.setStack(bioData.energySlotStack.copy());
        totalCyclesCompleted = bioData.totalCycles;
        for (ITileComponent component : getComponents()) {
            component.read(bioData.components, provider);
        }
        recipeCacheDirty = true;
        setChanged();
    }
}
