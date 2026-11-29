// language: Java, file: TileEntityTieredHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.BioMachineUpgradeData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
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
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import mekanism.common.tile.interfaces.IBoundingBlock;
import mekanism.common.tile.prefab.TileEntityConfigurableMachine;
import mekanism.common.upgrade.IUpgradeData;
import mekanism.common.util.MekanismUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared parallel Hydroponic Chamber (1x2x1) parameterized for Advanced (3 lanes, 25% recycle),
 * Elite (5 lanes, 50% recycle), and Ultimate (7 lanes, 75% recycle) tiers.
 */
public abstract class TileEntityTieredHydroponicChamber extends TileEntityConfigurableMachine implements IBoundingBlock {

    public static final int BASE_TICKS_REQUIRED = TileEntityHydroponicChamber.BASE_TICKS_REQUIRED;
    public static final int WATER_COST_PER_CYCLE = TileEntityHydroponicChamber.WATER_COST_PER_CYCLE;
    public static final int NPK_COST_PER_CYCLE = TileEntityHydroponicChamber.NPK_COST_PER_CYCLE;
    public static final int NPK_SPEED_MULTIPLIER = TileEntityHydroponicChamber.NPK_SPEED_MULTIPLIER;
    public static final float NPK_YIELD_MULTIPLIER = TileEntityHydroponicChamber.NPK_YIELD_MULTIPLIER;
    private static final int MAX_RECIPE_OUTPUTS = 4;

    private static final String NBT_PROGRESS = "progress";
    private static final String NBT_TICKS_REQUIRED = "ticksRequired";
    private static final String NBT_TOTAL_CYCLES = "totalCycles";
    private static final String NBT_RECYCLED_CYCLES = "recycledCycles";
    private static final String NBT_REMAINDERS = "yieldRemainders";

    protected FactoryTier tier;
    protected int lanes;
    protected int outputSlotCount;
    protected int fluidCapacity;
    protected int recycleKeepEveryN;

    protected MachineEnergyContainer<TileEntityTieredHydroponicChamber> energyContainer;
    protected BasicFluidTank fluidTank;
    protected List<InputInventorySlot> seedSlots;
    protected InputInventorySlot bulbSlot;
    protected List<OutputInventorySlot> outputSlots;
    protected EnergyInventorySlot energySlot;

    protected int[] operatingTicks;
    protected int[] baseRecipeTicks;
    protected int[] ticksRequired;
    protected int speedMultiplier;
    protected float yieldMultiplier;
    protected int installedBulbOrdinal;
    protected boolean npkActive;
    protected int totalCyclesCompleted;
    protected int totalRecycledCycles;

    protected float[][] outputRemainders;
    protected int[] plannedOutputCounts;
    protected int[] simulatedSlotCounts;
    protected ItemStack[] simulatedSlotItems;

    protected HydroponicRecipe[] cachedRecipes;
    protected Item[] cachedSeedItems;
    protected boolean[] recipeCacheDirty;
    protected boolean dirtyRenderSync;

    protected TileEntityTieredHydroponicChamber(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
        List<IInventorySlot> seedConfigSlots = List.copyOf(seedSlots);
        List<IInventorySlot> outputConfigSlots = List.copyOf(outputSlots);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(seedConfigSlots, outputConfigSlots, energySlot, false);
        if (itemConfig != null) {
            itemConfig.addSlotInfo(DataType.EXTRA, new InventorySlotInfo(true, true, bulbSlot));
            itemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.LEFT);
            itemConfig.setDataType(DataType.INPUT, RelativeSide.FRONT);
            itemConfig.setDataType(DataType.EXTRA, RelativeSide.BACK);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
            itemConfig.setDataType(DataType.OUTPUT, RelativeSide.BOTTOM);
        }

        ConfigInfo fluidConfig = configComponent.setupInputConfig(TransmissionType.FLUID, fluidTank);
        if (fluidConfig != null) {
            for (RelativeSide side : RelativeSide.values()) {
                fluidConfig.setDataType(DataType.INPUT, side);
            }
        }

        ConfigInfo energyConfig = configComponent.setupInputConfig(TransmissionType.ENERGY, energyContainer);
        if (energyConfig != null) {
            for (RelativeSide side : RelativeSide.values()) {
                energyConfig.setDataType(DataType.INPUT, side);
            }
        }

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM);
    }

    @Override
    protected void presetVariables() {
        super.presetVariables();
        tier = resolveFactoryTier();
        switch (tier) {
            case ULTIMATE -> {
                lanes = 7;
                fluidCapacity = 100_000;
                recycleKeepEveryN = 4; // pays fluid only on every 4th cycle -> 75% recycled
            }
            case ELITE -> {
                lanes = 5;
                fluidCapacity = 50_000;
                recycleKeepEveryN = 2; // 50% recycled
            }
            default -> {
                lanes = 3;
                fluidCapacity = 30_000;
                recycleKeepEveryN = 4; // recycled every 4th cycle -> 25% recycled
            }
        }
        outputSlotCount = lanes * 2;
        operatingTicks = new int[lanes];
        baseRecipeTicks = new int[lanes];
        ticksRequired = new int[lanes];
        speedMultiplier = 1;
        yieldMultiplier = 1.0F;
        installedBulbOrdinal = -1;
        outputRemainders = new float[lanes][MAX_RECIPE_OUTPUTS];
        plannedOutputCounts = new int[MAX_RECIPE_OUTPUTS];
        simulatedSlotCounts = new int[outputSlotCount];
        simulatedSlotItems = new ItemStack[outputSlotCount];
        cachedRecipes = new HydroponicRecipe[lanes];
        cachedSeedItems = new Item[lanes];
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

    private boolean isCycleRecycled(int cycleIndex) {
        if (tier == FactoryTier.ULTIMATE) {
            return (cycleIndex % recycleKeepEveryN) != (recycleKeepEveryN - 1);
        }
        return (cycleIndex % recycleKeepEveryN) == (recycleKeepEveryN - 1);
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
        builder.addTank(fluidTank = BasicFluidTank.input(fluidCapacity, this::isValidInputFluid, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        IContentsListener bulbListener = () -> {
            for (int i = 0; i < lanes; i++) {
                recipeCacheDirty[i] = true;
            }
            dirtyRenderSync = true;
            listener.onContentsChanged();
        };

        int xStart = tier == FactoryTier.ULTIMATE ? 51 : (tier == FactoryTier.ELITE ? 54 : 55);
        int xPitch = tier == FactoryTier.ULTIMATE ? 26 : 28;
        List<InputInventorySlot> seeds = new ArrayList<>(lanes);
        for (int i = 0; i < lanes; i++) {
            final int lane = i;
            int x = xStart + i * xPitch;
            IContentsListener seedListener = () -> {
                recipeCacheDirty[lane] = true;
                dirtyRenderSync = true;
                listener.onContentsChanged();
            };
            InputInventorySlot slot = InputInventorySlot.at(stack -> HydroponicCropResolver.isValidSeedInput(getLevel(), stack), seedListener, x, 15);
            seeds.add(slot);
            builder.addSlot(slot);
        }
        seedSlots = List.copyOf(seeds);
        builder.addSlot(bulbSlot = InputInventorySlot.at(stack -> stack.getItem() instanceof SpectrumGrowBulbItem, bulbListener, 8, 15));

        List<OutputInventorySlot> outs = new ArrayList<>(outputSlotCount);
        for (int row = 0; row < 2; row++) {
            int y = row == 0 ? 53 : 71;
            for (int col = 0; col < lanes; col++) {
                OutputInventorySlot out = OutputInventorySlot.at(listener, xStart + col * xPitch, y);
                outs.add(out);
                builder.addSlot(out);
            }
        }
        outputSlots = List.copyOf(outs);
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 8, 71));
        return builder.build();
    }

    @Override
    public boolean isOffsetCapabilityDisabled(@NotNull BlockCapability<?, Direction> capability, Direction side, @NotNull Vec3i offset) {
        return !(offset.getX() == 0 && offset.getY() == 1 && offset.getZ() == 0 && (side == Direction.UP || side == null));
    }

    private boolean isValidInputFluid(FluidStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getFluid().isSame(Fluids.WATER) || stack.getFluid().isSame(BioFluids.LIQUID_NPK.get());
    }

    @Nullable
    public BulbTier getInstalledBulbTier() {
        ItemStack stack = bulbSlot.getStack();
        if (stack.getItem() instanceof SpectrumGrowBulbItem bulbItem) {
            return bulbItem.getTier();
        }
        return null;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.fillContainerOrConvert();

        if (dirtyRenderSync) {
            sendUpdatePacket = true;
            dirtyRenderSync = false;
        }

        BulbTier installedTier = getInstalledBulbTier();
        installedBulbOrdinal = installedTier == null ? -1 : installedTier.ordinal();

        FluidStack fluid = fluidTank.getFluid();
        boolean isNpkFluid = !fluid.isEmpty() && fluid.getFluid().isSame(BioFluids.LIQUID_NPK.get());
        boolean isWaterFluid = !fluid.isEmpty() && fluid.getFluid().isSame(Fluids.WATER);
        npkActive = isNpkFluid;
        speedMultiplier = isNpkFluid ? NPK_SPEED_MULTIPLIER : 1;
        float fluidYieldMultiplier = isNpkFluid ? NPK_YIELD_MULTIPLIER : 1.0F;
        yieldMultiplier = installedTier == null ? 0.0F : installedTier.getYieldMultiplier() * fluidYieldMultiplier;

        long perLaneCost = Math.max(1L, Math.round(energyContainer.getEnergyPerTick() / (double) lanes));
        boolean anyActive = false;
        boolean canRun = canFunction();

        for (int i = 0; i < lanes; i++) {
            HydroponicRecipe recipe = resolveActiveRecipe(i, installedTier);
            if (recipe == null) {
                if (operatingTicks[i] > 0) {
                    operatingTicks[i] = 0;
                    sendUpdatePacket = true;
                }
                continue;
            }

            boolean nextCycleRecycled = isCycleRecycled(totalCyclesCompleted);
            int requiredFluid = nextCycleRecycled ? 1 : (isNpkFluid ? NPK_COST_PER_CYCLE : WATER_COST_PER_CYCLE);
            boolean hasFluid = (isNpkFluid || isWaterFluid) && fluidTank.getFluidAmount() >= requiredFluid;

            if (!hasFluid || !canRun || !planAndCheckOutputSpace(i, recipe, yieldMultiplier)) {
                continue;
            }
            if (energyContainer.extract(perLaneCost, Action.SIMULATE, AutomationType.INTERNAL) < perLaneCost) {
                continue;
            }

            energyContainer.extract(perLaneCost, Action.EXECUTE, AutomationType.INTERNAL);
            anyActive = true;
            operatingTicks[i] += speedMultiplier;
            if (operatingTicks[i] % 5 == 0) {
                sendUpdatePacket = true;
            }

            if (operatingTicks[i] >= ticksRequired[i]) {
                boolean recycled = isCycleRecycled(totalCyclesCompleted);
                int fluidCost = isNpkFluid ? NPK_COST_PER_CYCLE : WATER_COST_PER_CYCLE;
                completeCycle(i, recipe, recycled ? 0 : fluidCost, yieldMultiplier);
                totalCyclesCompleted++;
                if (recycled) {
                    totalRecycledCycles++;
                }
                operatingTicks[i] = 0;
                sendUpdatePacket = true;
                setChanged();
            }
        }

        setActive(anyActive);
        return sendUpdatePacket;
    }

    @Nullable
    private HydroponicRecipe resolveActiveRecipe(int lane, @Nullable BulbTier installedTier) {
        if (installedTier == null || level == null) {
            cachedRecipes[lane] = null;
            recipeCacheDirty[lane] = false;
            return null;
        }
        ItemStack seedStack = seedSlots.get(lane).getStack();
        if (seedStack.isEmpty()) {
            cachedRecipes[lane] = null;
            cachedSeedItems[lane] = null;
            recipeCacheDirty[lane] = false;
            updateTicksRequired(lane, BASE_TICKS_REQUIRED);
            return null;
        }
        if (!recipeCacheDirty[lane] && cachedRecipes[lane] != null && seedStack.getItem() == cachedSeedItems[lane]) {
            if (cachedRecipes[lane].matches(seedStack, installedTier)) {
                return cachedRecipes[lane];
            }
        }
        recipeCacheDirty[lane] = false;
        cachedSeedItems[lane] = seedStack.getItem();
        HydroponicRecipe resolved = HydroponicCropResolver.resolveRecipe(level, worldPosition, seedStack, installedTier, BASE_TICKS_REQUIRED, MAX_RECIPE_OUTPUTS);
        cachedRecipes[lane] = resolved;
        updateTicksRequired(lane, resolved == null ? BASE_TICKS_REQUIRED : resolved.getTicks());
        return resolved;
    }

    private boolean planAndCheckOutputSpace(int lane, HydroponicRecipe recipe, float totalYieldMultiplier) {
        List<ItemStack> outputs = recipe.getOutputs();
        int count = Math.min(MAX_RECIPE_OUTPUTS, outputs.size());

        for (int s = 0; s < outputSlotCount; s++) {
            ItemStack current = outputSlots.get(s).getStack();
            simulatedSlotItems[s] = current;
            simulatedSlotCounts[s] = current.getCount();
        }

        for (int i = 0; i < count; i++) {
            ItemStack template = outputs.get(i);
            int planned = computeYieldCount(lane, i, template.getCount(), totalYieldMultiplier, false);
            plannedOutputCounts[i] = planned;
            if (planned <= 0) {
                continue;
            }

            int remaining = planned;
            int maxStack = template.getMaxStackSize();
            for (int s = 0; s < outputSlotCount && remaining > 0; s++) {
                if (simulatedSlotCounts[s] > 0 && ItemStack.isSameItemSameComponents(simulatedSlotItems[s], template)) {
                    int limit = Math.min(maxStack, outputSlots.get(s).getLimit(template));
                    int space = Math.max(0, limit - simulatedSlotCounts[s]);
                    if (space > 0) {
                        int add = Math.min(remaining, space);
                        simulatedSlotCounts[s] += add;
                        remaining -= add;
                    }
                }
            }
            for (int s = 0; s < outputSlotCount && remaining > 0; s++) {
                if (simulatedSlotCounts[s] == 0) {
                    int limit = Math.min(maxStack, outputSlots.get(s).getLimit(template));
                    int add = Math.min(remaining, limit);
                    if (add > 0) {
                        simulatedSlotItems[s] = template;
                        simulatedSlotCounts[s] = add;
                        remaining -= add;
                    }
                }
            }
            if (remaining > 0) {
                return false;
            }
        }
        return true;
    }

    private void completeCycle(int lane, HydroponicRecipe recipe, int fluidCost, float totalYieldMultiplier) {
        if (fluidCost > 0) {
            fluidTank.extract(fluidCost, Action.EXECUTE, AutomationType.INTERNAL);
        }

        List<ItemStack> outputs = recipe.getOutputs();
        int count = Math.min(MAX_RECIPE_OUTPUTS, outputs.size());
        for (int i = 0; i < count; i++) {
            ItemStack template = outputs.get(i);
            int toInsert = computeYieldCount(lane, i, template.getCount(), totalYieldMultiplier, true);
            if (toInsert <= 0) {
                continue;
            }
            int remaining = toInsert;
            int maxStack = template.getMaxStackSize();
            while (remaining > 0) {
                int batch = Math.min(remaining, maxStack);
                ItemStack leftover = insertIntoOutputSlots(template.copyWithCount(batch));
                int inserted = batch - leftover.getCount();
                if (inserted <= 0) {
                    break;
                }
                remaining -= inserted;
            }
        }
    }

    private ItemStack insertIntoOutputSlots(ItemStack stack) {
        ItemStack remaining = stack;
        for (int s = 0; s < outputSlotCount && !remaining.isEmpty(); s++) {
            OutputInventorySlot slot = outputSlots.get(s);
            if (!slot.isEmpty()) {
                remaining = slot.insertItem(remaining, Action.EXECUTE, AutomationType.INTERNAL);
            }
        }
        for (int s = 0; s < outputSlotCount && !remaining.isEmpty(); s++) {
            OutputInventorySlot slot = outputSlots.get(s);
            if (slot.isEmpty()) {
                remaining = slot.insertItem(remaining, Action.EXECUTE, AutomationType.INTERNAL);
            }
        }
        return remaining;
    }

    private int computeYieldCount(int lane, int outputIndex, int baseCount, float multiplier, boolean commitRemainder) {
        float exact = baseCount * multiplier + outputRemainders[lane][outputIndex];
        int whole = (int) Math.floor(exact + 1.0E-4F);
        if (commitRemainder) {
            outputRemainders[lane][outputIndex] = Math.max(0.0F, exact - whole);
        }
        return whole;
    }

    private void updateTicksRequired(int lane, int recipeBaseTicks) {
        baseRecipeTicks[lane] = Math.max(1, recipeBaseTicks);
        ticksRequired[lane] = MekanismUtils.getTicks(this, baseRecipeTicks[lane]);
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
        nbtTags.putInt(NBT_TOTAL_CYCLES, totalCyclesCompleted);
        nbtTags.putInt(NBT_RECYCLED_CYCLES, totalRecycledCycles);
        for (int l = 0; l < lanes; l++) {
            for (int i = 0; i < MAX_RECIPE_OUTPUTS; i++) {
                nbtTags.putFloat(NBT_REMAINDERS + l + "_" + i, outputRemainders[l][i]);
            }
        }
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
        totalCyclesCompleted = Math.max(0, nbtTags.getInt(NBT_TOTAL_CYCLES));
        totalRecycledCycles = Math.max(0, nbtTags.getInt(NBT_RECYCLED_CYCLES));
        for (int l = 0; l < lanes; l++) {
            for (int i = 0; i < MAX_RECIPE_OUTPUTS; i++) {
                outputRemainders[l][i] = nbtTags.getFloat(NBT_REMAINDERS + l + "_" + i);
            }
        }
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        for (int i = 0; i < lanes; i++) {
            final int lane = i;
            container.track(SyncableInt.create(() -> operatingTicks[lane], value -> operatingTicks[lane] = value));
            container.track(SyncableInt.create(() -> ticksRequired[lane], value -> ticksRequired[lane] = value));
        }
        container.track(SyncableInt.create(() -> speedMultiplier, value -> speedMultiplier = value));
        container.track(SyncableFloat.create(() -> yieldMultiplier, value -> yieldMultiplier = value));
        container.track(SyncableInt.create(() -> installedBulbOrdinal, value -> installedBulbOrdinal = value));
        container.track(SyncableBoolean.create(() -> npkActive, value -> npkActive = value));
        container.track(SyncableInt.create(() -> totalRecycledCycles, value -> totalRecycledCycles = value));
    }

    @Override
    public @NotNull CompoundTag getReducedUpdateTag(@NotNull HolderLookup.Provider provider) {
        CompoundTag updateTag = super.getReducedUpdateTag(provider);
        updateTag.putIntArray("operatingTicks", operatingTicks);
        updateTag.putIntArray("ticksRequired", ticksRequired);
        updateTag.putInt("speedMultiplier", speedMultiplier);
        updateTag.putInt("bulbOrdinal", installedBulbOrdinal);
        for (int i = 0; i < lanes; i++) {
            ItemStack seed = seedSlots.get(i).getStack();
            if (!seed.isEmpty()) {
                updateTag.put("seedRender" + i, seed.save(provider));
            }
        }
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        if (tag.contains("operatingTicks")) {
            int[] loaded = tag.getIntArray("operatingTicks");
            for (int i = 0; i < Math.min(lanes, loaded.length); i++) {
                operatingTicks[i] = Math.max(0, loaded[i]);
            }
        }
        if (tag.contains("ticksRequired")) {
            int[] loaded = tag.getIntArray("ticksRequired");
            for (int i = 0; i < Math.min(lanes, loaded.length); i++) {
                ticksRequired[i] = Math.max(1, loaded[i]);
            }
        }
        if (tag.contains("speedMultiplier")) {
            speedMultiplier = Math.max(1, tag.getInt("speedMultiplier"));
        }
        if (tag.contains("bulbOrdinal")) {
            installedBulbOrdinal = tag.getInt("bulbOrdinal");
        }
        for (int i = 0; i < lanes; i++) {
            String key = "seedRender" + i;
            if (tag.contains(key)) {
                seedSlots.get(i).setStack(ItemStack.parseOptional(provider, tag.getCompound(key)));
            } else {
                seedSlots.get(i).setStack(ItemStack.EMPTY);
            }
        }
    }

    protected BioMachineUpgradeData buildTierUpgradeData(HolderLookup.Provider provider) {
        List<ItemStack> seeds = new ArrayList<>(lanes);
        List<ItemStack> outs = new ArrayList<>(outputSlotCount);
        for (int i = 0; i < lanes; i++) {
            seeds.add(seedSlots.get(i).getStack());
        }
        for (int i = 0; i < outputSlotCount; i++) {
            outs.add(outputSlots.get(i).getStack());
        }
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(fluidTank.getFluid()),
                List.of(),
                operatingTicks,
                seeds,
                List.of(),
                outs,
                bulbSlot.getStack(),
                energySlot.getStack(),
                0.0D,
                0,
                totalCyclesCompleted,
                totalRecycledCycles,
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
        if (!bioData.fluids.isEmpty()) {
            fluidTank.setStack(bioData.fluids.getFirst().copy());
        }
        for (int i = 0; i < Math.min(lanes, bioData.laneOperatingTicks.length); i++) {
            operatingTicks[i] = Math.max(0, bioData.laneOperatingTicks[i]);
        }
        for (int i = 0; i < Math.min(lanes, bioData.inputStacks.size()); i++) {
            seedSlots.get(i).setStack(bioData.inputStacks.get(i).copy());
        }
        bulbSlot.setStack(bioData.extraStack.copy());
        for (int i = 0; i < Math.min(outputSlotCount, bioData.outputStacks.size()); i++) {
            outputSlots.get(i).setStack(bioData.outputStacks.get(i).copy());
        }
        energySlot.setStack(bioData.energySlotStack.copy());
        totalCyclesCompleted = bioData.totalCycles;
        totalRecycledCycles = bioData.recycledCycles;
        for (ITileComponent component : getComponents()) {
            component.read(bioData.components, provider);
        }
        for (int i = 0; i < lanes; i++) {
            recipeCacheDirty[i] = true;
        }
        dirtyRenderSync = true;
        setChanged();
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

    public double getScaledProgress(int lane) {
        if (lane < 0 || lane >= lanes || ticksRequired[lane] <= 0) {
            return 0.0D;
        }
        return Math.min(1.0D, (double) operatingTicks[lane] / ticksRequired[lane]);
    }

    public int getSpeedMultiplier() {
        return speedMultiplier;
    }

    public float getYieldMultiplier() {
        return yieldMultiplier;
    }

    public boolean isNpkActive() {
        return npkActive;
    }

    public int getTotalRecycledCycles() {
        return totalRecycledCycles;
    }

    public MachineEnergyContainer<TileEntityTieredHydroponicChamber> getEnergyContainer() {
        return energyContainer;
    }

    public IExtendedFluidTank getFluidTank() {
        return fluidTank;
    }

    public List<InputInventorySlot> getSeedSlots() {
        return seedSlots;
    }

    public InputInventorySlot getBulbSlot() {
        return bulbSlot;
    }

    public List<OutputInventorySlot> getOutputSlots() {
        return outputSlots;
    }
}
