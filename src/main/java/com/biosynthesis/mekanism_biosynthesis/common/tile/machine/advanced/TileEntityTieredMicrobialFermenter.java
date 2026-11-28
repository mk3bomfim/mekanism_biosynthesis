// language: Java, file: TileEntityTieredMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.FermenterRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.BioMachineUpgradeData;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableBoolean;
import mekanism.common.inventory.container.sync.SyncableFloat;
import mekanism.common.inventory.container.sync.SyncableInt;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared parallel Microbial Fermenter parameterized for Advanced (3), Elite (5), and Ultimate (7) lanes.
 */
public abstract class TileEntityTieredMicrobialFermenter extends TileEntityConfigurableMachine implements ISortableMachine {

    public static final int BASE_TICKS_REQUIRED = 300;
    public static final int MATURITY_MAX = 100;
    public static final int MATURITY_GAIN_PER_CYCLE = 10;

    private static final String NBT_PROGRESS = "progress";
    private static final String NBT_TICKS_REQUIRED = "ticksRequired";
    private static final String NBT_MATURITY = "cultureMaturity";
    private static final String NBT_SORTING = "sorting";

    protected FactoryTier tier;
    protected int lanes;
    protected int fluidCapacity;
    protected int highMaturityThreshold;
    protected float highMaturityFluidFactor;
    protected float highMaturitySpeedMultiplier;
    protected float byproductChanceMultiplier;

    protected MachineEnergyContainer<TileEntityTieredMicrobialFermenter> energyContainer;
    protected BasicFluidTank inputFluidTank;
    protected BasicFluidTank outputFluidTank;
    protected List<InputInventorySlot> primaryInputSlots;
    protected List<InputInventorySlot> secondaryInputSlots;
    protected List<OutputInventorySlot> outputSlots;
    protected EnergyInventorySlot energySlot;

    protected int[] operatingTicks;
    protected int[] baseRecipeTicks;
    protected int[] ticksRequired;
    protected int cultureMaturity;
    protected int idleDecayCounter;
    protected boolean sorting;
    protected float activeSecondaryChance;

    protected RecipeHolder<FermenterRecipe>[] cachedRecipes;
    protected boolean[] recipeCacheDirty;

    protected TileEntityTieredMicrobialFermenter(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
        List<IInventorySlot> itemInputs = new ArrayList<>(lanes * 2);
        itemInputs.addAll(primaryInputSlots);
        itemInputs.addAll(secondaryInputSlots);
        List<IInventorySlot> itemOutputs = List.copyOf(outputSlots);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(itemInputs, itemOutputs, energySlot, false);
        if (itemConfig != null) {
            itemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.FRONT);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.BACK);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.BOTTOM);
        }

        ConfigInfo fluidConfig = configComponent.setupIOConfig(TransmissionType.FLUID, inputFluidTank, outputFluidTank, RelativeSide.RIGHT, false);
        if (fluidConfig != null) {
            fluidConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            fluidConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            fluidConfig.setDataType(DataType.INPUT, RelativeSide.FRONT);
            fluidConfig.setDataType(DataType.INPUT, RelativeSide.BACK);
            fluidConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
            fluidConfig.setDataType(DataType.OUTPUT, RelativeSide.BOTTOM);
        }

        ConfigInfo energyConfig = configComponent.setupInputConfig(TransmissionType.ENERGY, energyContainer);
        if (energyConfig != null) {
            for (RelativeSide side : RelativeSide.values()) {
                energyConfig.setDataType(DataType.INPUT, side);
            }
        }

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM, TransmissionType.FLUID);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void presetVariables() {
        super.presetVariables();
        tier = resolveFactoryTier();
        switch (tier) {
            case ULTIMATE -> {
                lanes = 7;
                fluidCapacity = 100_000;
                highMaturityThreshold = 45;
                highMaturityFluidFactor = 0.50F;
                highMaturitySpeedMultiplier = 1.65F;
                byproductChanceMultiplier = 4.0F;
            }
            case ELITE -> {
                lanes = 5;
                fluidCapacity = 50_000;
                highMaturityThreshold = 60;
                highMaturityFluidFactor = 0.60F;
                highMaturitySpeedMultiplier = 1.35F;
                byproductChanceMultiplier = 3.0F;
            }
            default -> {
                lanes = 3;
                fluidCapacity = 30_000;
                highMaturityThreshold = 75;
                highMaturityFluidFactor = 0.75F;
                highMaturitySpeedMultiplier = 1.15F;
                byproductChanceMultiplier = 2.0F;
            }
        }
        operatingTicks = new int[lanes];
        baseRecipeTicks = new int[lanes];
        ticksRequired = new int[lanes];
        cachedRecipes = new RecipeHolder[lanes];
        recipeCacheDirty = new boolean[lanes];
        for (int i = 0; i < lanes; i++) {
            baseRecipeTicks[i] = BASE_TICKS_REQUIRED;
            ticksRequired[i] = BASE_TICKS_REQUIRED;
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
        IContentsListener inputListener = () -> {
            invalidateAllCaches();
            listener.onContentsChanged();
        };
        builder.addTank(inputFluidTank = BasicFluidTank.input(fluidCapacity, this::isValidInputFluid, inputListener));
        builder.addTank(outputFluidTank = BasicFluidTank.output(fluidCapacity, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        List<InputInventorySlot> primaries = new ArrayList<>(lanes);
        List<InputInventorySlot> secondaries = new ArrayList<>(lanes);
        List<OutputInventorySlot> outs = new ArrayList<>(lanes);
        int xStart = tier == FactoryTier.ULTIMATE ? 49 : (tier == FactoryTier.ELITE ? 52 : 53);
        int xPitch = tier == FactoryTier.ULTIMATE ? 24 : (tier == FactoryTier.ELITE ? 26 : 28);
        for (int i = 0; i < lanes; i++) {
            final int lane = i;
            int x = xStart + i * xPitch;
            IContentsListener laneListener = () -> {
                recipeCacheDirty[lane] = true;
                listener.onContentsChanged();
            };
            InputInventorySlot p = InputInventorySlot.at(this::isValidInputItem, laneListener, x, 15);
            InputInventorySlot s = InputInventorySlot.at(this::isValidInputItem, laneListener, x, 34);
            OutputInventorySlot o = OutputInventorySlot.at(listener, x, 74);
            primaries.add(p);
            secondaries.add(s);
            outs.add(o);
            builder.addSlot(p);
            builder.addSlot(s);
            builder.addSlot(o);
        }
        primaryInputSlots = List.copyOf(primaries);
        secondaryInputSlots = List.copyOf(secondaries);
        outputSlots = List.copyOf(outs);
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 6, 74));
        return builder.build();
    }

    protected void invalidateAllCaches() {
        if (recipeCacheDirty != null) {
            for (int i = 0; i < lanes; i++) {
                recipeCacheDirty[i] = true;
            }
        }
    }

    private boolean isValidInputItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return true;
        }
        List<RecipeHolder<FermenterRecipe>> recipes = currentLevel.getRecipeManager().getAllRecipesFor(BioRecipeTypes.MICROBIAL_FERMENTER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            FermenterRecipe recipe = recipes.get(i).value();
            if (recipe.getPrimaryInput().test(stack) || recipe.getSecondaryInput().test(stack)) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidInputFluid(FluidStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return true;
        }
        List<RecipeHolder<FermenterRecipe>> recipes = currentLevel.getRecipeManager().getAllRecipesFor(BioRecipeTypes.MICROBIAL_FERMENTER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            FluidStack recipeFluid = recipes.get(i).value().getFluidInput();
            if (!recipeFluid.isEmpty() && FluidStack.isSameFluidSameComponents(stack, recipeFluid)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.fillContainerOrConvert();

        if (sorting) {
            sortInputLanes();
        }

        long perLaneCost = Math.max(1L, Math.round(energyContainer.getEnergyPerTick() / (double) lanes));
        boolean anyActive = false;
        float topChance = 0.0F;
        boolean canRun = canFunction();

        for (int i = 0; i < lanes; i++) {
            FermenterRecipe recipe = resolveActiveRecipe(i);
            if (recipe == null) {
                if (operatingTicks[i] != 0) {
                    operatingTicks[i] = 0;
                    setChanged();
                }
                continue;
            }
            topChance = Math.max(topChance, getEffectiveSecondaryChance(recipe));
            updateTicksRequired(i, recipe.getTicks());

            if (!canRun || !hasOutputSpace(i, recipe)) {
                continue;
            }
            if (energyContainer.extract(perLaneCost, Action.SIMULATE, AutomationType.INTERNAL) < perLaneCost) {
                continue;
            }

            energyContainer.extract(perLaneCost, Action.EXECUTE, AutomationType.INTERNAL);
            anyActive = true;
            operatingTicks[i]++;

            if (operatingTicks[i] >= ticksRequired[i]) {
                completeCycle(i, recipe);
                operatingTicks[i] = 0;
                recipeCacheDirty[i] = true;
                setChanged();
            }
        }

        activeSecondaryChance = topChance;
        if (!anyActive) {
            idleDecayCounter++;
            if (idleDecayCounter >= 40 && cultureMaturity > 0) {
                cultureMaturity--;
                idleDecayCounter = 0;
                setChanged();
            }
        } else {
            idleDecayCounter = 0;
        }
        setActive(anyActive);
        return sendUpdatePacket;
    }

    @Nullable
    private FermenterRecipe resolveActiveRecipe(int lane) {
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return null;
        }
        ItemStack first = primaryInputSlots.get(lane).getStack();
        ItemStack second = secondaryInputSlots.get(lane).getStack();
        FluidStack fluid = inputFluidTank.getFluid();

        if (!recipeCacheDirty[lane] && cachedRecipes[lane] != null) {
            FermenterRecipe cached = cachedRecipes[lane].value();
            if (matchesWithMaturityFluid(cached, first, second, fluid)) {
                return cached;
            }
        }

        recipeCacheDirty[lane] = false;
        cachedRecipes[lane] = null;
        if (first.isEmpty() && second.isEmpty()) {
            updateTicksRequired(lane, BASE_TICKS_REQUIRED);
            return null;
        }

        List<RecipeHolder<FermenterRecipe>> recipes = currentLevel.getRecipeManager().getAllRecipesFor(BioRecipeTypes.MICROBIAL_FERMENTER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            RecipeHolder<FermenterRecipe> holder = recipes.get(i);
            FermenterRecipe recipe = holder.value();
            if (matchesWithMaturityFluid(recipe, first, second, fluid)) {
                cachedRecipes[lane] = holder;
                updateTicksRequired(lane, recipe.getTicks());
                return recipe;
            }
        }

        updateTicksRequired(lane, BASE_TICKS_REQUIRED);
        return null;
    }

    private boolean matchesWithMaturityFluid(FermenterRecipe recipe, ItemStack first, ItemStack second, FluidStack fluid) {
        int neededFluid = getEffectiveFluidCost(recipe);
        FluidStack recipeFluid = recipe.getFluidInput();
        if (!recipeFluid.isEmpty()) {
            if (fluid.isEmpty() || !FluidStack.isSameFluidSameComponents(fluid, recipeFluid) || fluid.getAmount() < neededFluid) {
                return false;
            }
        }
        return matchesSolidsOrdered(recipe, first, second)
                || (recipe.getSecondaryCount() > 0 && !recipe.getSecondaryInput().isEmpty() && matchesSolidsOrdered(recipe, second, first));
    }

    private static boolean matchesSolidsOrdered(FermenterRecipe recipe, ItemStack slotA, ItemStack slotB) {
        if (slotA.isEmpty() || !recipe.getPrimaryInput().test(slotA) || slotA.getCount() < recipe.getPrimaryCount()) {
            return false;
        }
        if (recipe.getSecondaryInput().isEmpty() || recipe.getSecondaryCount() <= 0) {
            return true;
        }
        return !slotB.isEmpty() && recipe.getSecondaryInput().test(slotB) && slotB.getCount() >= recipe.getSecondaryCount();
    }

    private boolean hasOutputSpace(int lane, FermenterRecipe recipe) {
        FluidStack fluidOutput = recipe.getFluidOutput();
        if (!fluidOutput.isEmpty() && !outputFluidTank.insert(fluidOutput, Action.SIMULATE, AutomationType.INTERNAL).isEmpty()) {
            return false;
        }
        ItemStack itemOutput = recipe.getItemOutput();
        if (!itemOutput.isEmpty() && recipe.getSecondaryChance() > 0.0F) {
            return outputSlots.get(lane).insertItem(itemOutput, Action.SIMULATE, AutomationType.INTERNAL).isEmpty();
        }
        return true;
    }

    private void completeCycle(int lane, FermenterRecipe recipe) {
        InputInventorySlot primary = primaryInputSlots.get(lane);
        InputInventorySlot secondary = secondaryInputSlots.get(lane);
        if (matchesSolidsOrdered(recipe, primary.getStack(), secondary.getStack())) {
            primary.extractItem(recipe.getPrimaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            if (recipe.getSecondaryCount() > 0) {
                secondary.extractItem(recipe.getSecondaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            }
        } else {
            secondary.extractItem(recipe.getPrimaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            if (recipe.getSecondaryCount() > 0) {
                primary.extractItem(recipe.getSecondaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            }
        }

        int fluidCost = getEffectiveFluidCost(recipe);
        if (fluidCost > 0) {
            inputFluidTank.extract(fluidCost, Action.EXECUTE, AutomationType.INTERNAL);
        }

        FluidStack fluidOutput = recipe.getFluidOutput();
        if (!fluidOutput.isEmpty()) {
            outputFluidTank.insert(fluidOutput, Action.EXECUTE, AutomationType.INTERNAL);
        }

        ItemStack itemOutput = recipe.getItemOutput();
        float rawChance = getRawByproductScore(recipe);
        Level currentLevel = getLevel();
        if (!itemOutput.isEmpty() && rawChance > 0.0F && currentLevel != null) {
            int guaranteed = (int) Math.floor(rawChance);
            float remainder = rawChance - guaranteed;
            int totalRolls = guaranteed + ((remainder > 0.0F && currentLevel.random.nextFloat() < remainder) ? 1 : 0);
            for (int r = 0; r < totalRolls; r++) {
                outputSlots.get(lane).insertItem(itemOutput.copy(), Action.EXECUTE, AutomationType.INTERNAL);
            }
        }

        cultureMaturity = Math.min(MATURITY_MAX, cultureMaturity + MATURITY_GAIN_PER_CYCLE);
    }

    private void sortInputLanes() {
        balanceSlotList(primaryInputSlots);
        balanceSlotList(secondaryInputSlots);
    }

    private void balanceSlotList(List<InputInventorySlot> slots) {
        for (int from = 0; from < lanes; from++) {
            ItemStack source = slots.get(from).getStack();
            if (source.getCount() <= 1) {
                continue;
            }
            for (int to = 0; to < lanes; to++) {
                if (from == to) {
                    continue;
                }
                ItemStack target = slots.get(to).getStack();
                if (target.isEmpty()) {
                    int move = source.getCount() / 2;
                    if (move > 0) {
                        slots.get(to).setStack(source.copyWithCount(move));
                        slots.get(from).shrinkStack(move, Action.EXECUTE);
                        source = slots.get(from).getStack();
                        recipeCacheDirty[from] = true;
                        recipeCacheDirty[to] = true;
                    }
                } else if (ItemStack.isSameItemSameComponents(source, target) && source.getCount() - target.getCount() > 1) {
                    int diff = (source.getCount() - target.getCount()) / 2;
                    int space = Math.min(diff, target.getMaxStackSize() - target.getCount());
                    if (space > 0) {
                        slots.get(to).growStack(space, Action.EXECUTE);
                        slots.get(from).shrinkStack(space, Action.EXECUTE);
                        source = slots.get(from).getStack();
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
            sortInputLanes();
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

    public int getByproductMultiplierInt() {
        return Math.round(byproductChanceMultiplier);
    }

    public int getLaneCount() {
        return lanes;
    }

    public int getFluidCapacity() {
        return fluidCapacity;
    }

    public int getHighMaturityThreshold() {
        return highMaturityThreshold;
    }

    public int getFluidSavedPercent() {
        return Math.round((1.0F - highMaturityFluidFactor) * 100.0F);
    }

    public int getCultureMaturity() {
        return cultureMaturity;
    }

    public boolean isHighMaturityActive() {
        return cultureMaturity >= highMaturityThreshold;
    }

    public int getEffectiveFluidCost(FermenterRecipe recipe) {
        FluidStack input = recipe.getFluidInput();
        if (input.isEmpty()) {
            return 0;
        }
        if (isHighMaturityActive()) {
            return Math.max(1, (int) Math.ceil(input.getAmount() * highMaturityFluidFactor));
        }
        return input.getAmount();
    }

    private float getRawByproductScore(FermenterRecipe recipe) {
        float base = recipe.getSecondaryChance();
        return isHighMaturityActive() ? base * byproductChanceMultiplier : base;
    }

    public float getEffectiveSecondaryChance(FermenterRecipe recipe) {
        return Math.min(1.0F, getRawByproductScore(recipe));
    }

    private void updateTicksRequired(int lane, int recipeBaseTicks) {
        baseRecipeTicks[lane] = Math.max(1, recipeBaseTicks);
        int baseScaled = MekanismUtils.getTicks(this, baseRecipeTicks[lane]);
        if (isHighMaturityActive()) {
            ticksRequired[lane] = Math.max(1, Math.round(baseScaled / highMaturitySpeedMultiplier));
        } else {
            ticksRequired[lane] = baseScaled;
        }
    }

    @Override
    public void recalculateUpgrades(Upgrade upgrade) {
        super.recalculateUpgrades(upgrade);
        if (upgrade == Upgrade.SPEED) {
            for (int i = 0; i < lanes; i++) {
                updateTicksRequired(i, baseRecipeTicks[i]);
            }
        }
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(nbtTags, provider);
        nbtTags.putIntArray(NBT_PROGRESS, operatingTicks);
        nbtTags.putIntArray(NBT_TICKS_REQUIRED, ticksRequired);
        nbtTags.putInt(NBT_MATURITY, cultureMaturity);
        nbtTags.putBoolean(NBT_SORTING, sorting);
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.loadAdditional(nbtTags, provider);
        if (nbtTags.contains(NBT_PROGRESS)) {
            int[] loaded = nbtTags.getIntArray(NBT_PROGRESS);
            for (int i = 0; i < Math.min(lanes, loaded.length); i++) {
                operatingTicks[i] = Math.max(0, loaded[i]);
            }
        }
        if (nbtTags.contains(NBT_TICKS_REQUIRED)) {
            int[] loaded = nbtTags.getIntArray(NBT_TICKS_REQUIRED);
            for (int i = 0; i < Math.min(lanes, loaded.length); i++) {
                ticksRequired[i] = Math.max(1, loaded[i]);
            }
        }
        cultureMaturity = Math.max(0, Math.min(MATURITY_MAX, nbtTags.getInt(NBT_MATURITY)));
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
        container.track(SyncableInt.create(() -> cultureMaturity, value -> cultureMaturity = value));
        container.track(SyncableBoolean.create(() -> sorting, value -> sorting = value));
        container.track(SyncableFloat.create(() -> activeSecondaryChance, value -> activeSecondaryChance = value));
    }

    @Override
    public @NotNull CompoundTag getReducedUpdateTag(@NotNull HolderLookup.Provider provider) {
        CompoundTag updateTag = super.getReducedUpdateTag(provider);
        updateTag.putInt("maturity", cultureMaturity);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        if (tag.contains("maturity")) {
            cultureMaturity = Math.max(0, Math.min(MATURITY_MAX, tag.getInt("maturity")));
        }
    }

    protected BioMachineUpgradeData buildTierUpgradeData(HolderLookup.Provider provider) {
        List<ItemStack> primaries = new ArrayList<>(lanes);
        List<ItemStack> secondaries = new ArrayList<>(lanes);
        List<ItemStack> outs = new ArrayList<>(lanes);
        for (int i = 0; i < lanes; i++) {
            primaries.add(primaryInputSlots.get(i).getStack());
            secondaries.add(secondaryInputSlots.get(i).getStack());
            outs.add(outputSlots.get(i).getStack());
        }
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(inputFluidTank.getFluid(), outputFluidTank.getFluid()),
                List.of(),
                operatingTicks,
                primaries,
                secondaries,
                outs,
                ItemStack.EMPTY,
                energySlot.getStack(),
                0.0D,
                cultureMaturity,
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
            inputFluidTank.setStack(bioData.fluids.get(0).copy());
        }
        if (bioData.fluids.size() > 1) {
            outputFluidTank.setStack(bioData.fluids.get(1).copy());
        }
        for (int i = 0; i < Math.min(lanes, bioData.laneOperatingTicks.length); i++) {
            operatingTicks[i] = Math.max(0, bioData.laneOperatingTicks[i]);
        }
        if (bioData.secondaryStacks.isEmpty()) {
            if (!bioData.inputStacks.isEmpty()) {
                primaryInputSlots.get(0).setStack(bioData.inputStacks.get(0).copy());
            }
            if (bioData.inputStacks.size() > 1) {
                secondaryInputSlots.get(0).setStack(bioData.inputStacks.get(1).copy());
            }
        } else {
            for (int i = 0; i < Math.min(lanes, bioData.inputStacks.size()); i++) {
                primaryInputSlots.get(i).setStack(bioData.inputStacks.get(i).copy());
            }
            for (int i = 0; i < Math.min(lanes, bioData.secondaryStacks.size()); i++) {
                secondaryInputSlots.get(i).setStack(bioData.secondaryStacks.get(i).copy());
            }
        }
        for (int i = 0; i < Math.min(lanes, bioData.outputStacks.size()); i++) {
            outputSlots.get(i).setStack(bioData.outputStacks.get(i).copy());
        }
        energySlot.setStack(bioData.energySlotStack.copy());
        cultureMaturity = Math.min(MATURITY_MAX, bioData.cultureMaturity);
        sorting = bioData.sorting;
        for (ITileComponent component : getComponents()) {
            component.read(bioData.components, provider);
        }
        invalidateAllCaches();
        setChanged();
    }

    public double getScaledProgress(int lane) {
        if (lane < 0 || lane >= lanes || ticksRequired[lane] <= 0) {
            return 0.0D;
        }
        return Math.min(1.0D, (double) operatingTicks[lane] / ticksRequired[lane]);
    }

    public float getActiveSecondaryChance() {
        return activeSecondaryChance;
    }

    public MachineEnergyContainer<TileEntityTieredMicrobialFermenter> getEnergyContainer() {
        return energyContainer;
    }

    public IExtendedFluidTank getInputFluidTank() {
        return inputFluidTank;
    }

    public IExtendedFluidTank getOutputFluidTank() {
        return outputFluidTank;
    }

    public List<InputInventorySlot> getPrimaryInputSlots() {
        return primaryInputSlots;
    }

    public List<InputInventorySlot> getSecondaryInputSlots() {
        return secondaryInputSlots;
    }

    public List<OutputInventorySlot> getOutputSlots() {
        return outputSlots;
    }
}
