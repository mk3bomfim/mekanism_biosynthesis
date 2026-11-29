// language: Java, file: TileEntityHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.inventory.IInventorySlot;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import mekanism.common.util.MekanismUtils;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Hydroponic Growth Chamber (1x2x1): cultivates crops using a non-consumed seed catalyst,
 * a tiered Spectrum Grow Bulb, and Water or Liquid NPK Slurry.
 */
public class TileEntityHydroponicChamber extends TileEntityConfigurableMachine implements IBoundingBlock {

    public static final int BASE_TICKS_REQUIRED = 400;
    public static final int FLUID_CAPACITY = 10_000;
    public static final int WATER_COST_PER_CYCLE = 250;
    public static final int NPK_COST_PER_CYCLE = 100;
    public static final int NPK_SPEED_MULTIPLIER = 4;
    public static final float NPK_YIELD_MULTIPLIER = 2.0F;
    private static final int OUTPUT_SLOT_COUNT = 4;

    private static final String NBT_PROGRESS = "progress";
    private static final String NBT_TICKS_REQUIRED = "ticksRequired";
    private static final String NBT_REMAINDERS = "yieldRemainders";

    private MachineEnergyContainer<TileEntityHydroponicChamber> energyContainer;
    private BasicFluidTank fluidTank;
    private InputInventorySlot seedSlot;
    private InputInventorySlot bulbSlot;
    private List<OutputInventorySlot> outputSlots;
    private EnergyInventorySlot energySlot;

    private int operatingTicks;
    private int baseRecipeTicks = BASE_TICKS_REQUIRED;
    private int ticksRequired = BASE_TICKS_REQUIRED;
    private int speedMultiplier = 1;
    private float yieldMultiplier = 1.0F;
    private int installedBulbOrdinal = -1;
    private boolean npkActive;

    private final float[] outputRemainders = new float[OUTPUT_SLOT_COUNT];
    private final int[] plannedOutputCounts = new int[OUTPUT_SLOT_COUNT];
    private final int[] simulatedSlotCounts = new int[OUTPUT_SLOT_COUNT];
    private final ItemStack[] simulatedSlotItems = new ItemStack[OUTPUT_SLOT_COUNT];

    @Nullable
    private RecipeHolder<HydroponicRecipe> cachedRecipe;
    @Nullable
    private Item cachedDynamicSeedItem;
    @Nullable
    private HydroponicRecipe cachedDynamicRecipe;
    private boolean recipeCacheDirty = true;

    public TileEntityHydroponicChamber(BlockPos pos, BlockState state) {
        super(BioBlocks.HYDROPONIC_CHAMBER, pos, state);
        List<IInventorySlot> outputConfigSlots = List.copyOf(outputSlots);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(List.of(seedSlot), outputConfigSlots, energySlot, false);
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
        builder.addTank(fluidTank = BasicFluidTank.input(FLUID_CAPACITY, this::isValidInputFluid, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this);
        IContentsListener inputListener = () -> {
            recipeCacheDirty = true;
            listener.onContentsChanged();
        };
        builder.addSlot(seedSlot = InputInventorySlot.at(this::isValidSeedInput, inputListener, 34, 20));
        builder.addSlot(bulbSlot = InputInventorySlot.at(stack -> stack.getItem() instanceof SpectrumGrowBulbItem, inputListener, 34, 44));

        OutputInventorySlot out0 = OutputInventorySlot.at(listener, 97, 20);
        OutputInventorySlot out1 = OutputInventorySlot.at(listener, 117, 20);
        OutputInventorySlot out2 = OutputInventorySlot.at(listener, 97, 40);
        OutputInventorySlot out3 = OutputInventorySlot.at(listener, 117, 40);
        outputSlots = List.of(out0, out1, out2, out3);
        builder.addSlot(out0);
        builder.addSlot(out1);
        builder.addSlot(out2);
        builder.addSlot(out3);

        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 143, 32));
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

    private boolean isValidSeedInput(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return true;
        }
        if (!isSeedAllowedByConfig(stack, null)) {
            return false;
        }
        List<RecipeHolder<HydroponicRecipe>> recipes = currentLevel.getRecipeManager().getAllRecipesFor(BioRecipeTypes.HYDROPONIC_CHAMBER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            if (recipes.get(i).value().getSeed().test(stack)) {
                return true;
            }
        }
        return isDynamicPlantCandidate(stack);
    }

    private static boolean isSeedAllowedByConfig(ItemStack stack, @Nullable BulbTier installedTier) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String idString = itemId.toString();
        List<? extends String> blacklist = BioConfig.HYDROPONIC_CROP_BLACKLIST.get();
        for (int i = 0, size = blacklist.size(); i < size; i++) {
            if (idString.equals(blacklist.get(i))) {
                return false;
            }
        }
        if (installedTier != null && !BioConfig.getBoolean(BioConfig.HYDROPONIC_ALLOW_MODDED_CROPS)) {
            if (!"minecraft".equals(itemId.getNamespace())) {
                List<? extends String> whitelist = BioConfig.HYDROPONIC_CROP_WHITELIST.get();
                boolean whitelisted = false;
                for (int i = 0, size = whitelist.size(); i < size; i++) {
                    if (idString.equals(whitelist.get(i))) {
                        whitelisted = true;
                        break;
                    }
                }
                if (!whitelisted) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isDynamicPlantCandidate(ItemStack stack) {
        if (stack.is(Tags.Items.SEEDS)
                || stack.is(Tags.Items.CROPS)
                || stack.is(Tags.Items.MUSHROOMS)
                || stack.is(ItemTags.SAPLINGS)
                || stack.is(ItemTags.FLOWERS)
                || stack.is(ItemTags.SMALL_FLOWERS)
                || stack.is(ItemTags.TALL_FLOWERS)
                || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            BlockState defaultState = block.defaultBlockState();
            if (defaultState.is(BlockTags.CROPS)
                    || defaultState.is(BlockTags.SAPLINGS)
                    || defaultState.is(BlockTags.FLOWERS)
                    || defaultState.is(BlockTags.BEE_GROWABLES)) {
                return true;
            }
            return block instanceof CropBlock
                    || block instanceof BushBlock
                    || block instanceof SaplingBlock
                    || block instanceof StemBlock
                    || block instanceof FungusBlock
                    || block instanceof MushroomBlock
                    || block instanceof CactusBlock
                    || block instanceof SugarCaneBlock
                    || block instanceof BambooStalkBlock
                    || block instanceof BambooSaplingBlock
                    || block instanceof NetherWartBlock
                    || block instanceof VineBlock
                    || block instanceof CocoaBlock
                    || block instanceof GrowingPlantBlock;
        }
        return false;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.fillContainerOrConvert();

        BulbTier installedTier = getInstalledBulbTier();
        installedBulbOrdinal = installedTier == null ? -1 : installedTier.ordinal();

        FluidStack fluid = fluidTank.getFluid();
        boolean usingNpk = !fluid.isEmpty() && fluid.getFluid().isSame(BioFluids.LIQUID_NPK.get()) && fluid.getAmount() >= NPK_COST_PER_CYCLE;
        boolean usingWater = !usingNpk && !fluid.isEmpty() && fluid.getFluid().isSame(Fluids.WATER) && fluid.getAmount() >= WATER_COST_PER_CYCLE;
        boolean hasEnoughFluid = usingNpk || usingWater;

        npkActive = !fluid.isEmpty() && fluid.getFluid().isSame(BioFluids.LIQUID_NPK.get());
        speedMultiplier = usingNpk ? NPK_SPEED_MULTIPLIER : 1;
        float fluidYieldMultiplier = usingNpk ? NPK_YIELD_MULTIPLIER : 1.0F;
        yieldMultiplier = installedTier == null ? 0.0F : installedTier.getYieldMultiplier() * fluidYieldMultiplier;

        HydroponicRecipe recipe = resolveActiveRecipe(installedTier);
        if (recipe == null || !hasEnoughFluid || !canFunction() || !planAndCheckOutputSpace(recipe, yieldMultiplier)) {
            if (recipe == null && operatingTicks > 0) {
                operatingTicks = 0;
            }
            setActive(false);
            return sendUpdatePacket;
        }

        long energyPerTick = energyContainer.getEnergyPerTick();
        if (energyContainer.extract(energyPerTick, Action.SIMULATE, AutomationType.INTERNAL) < energyPerTick) {
            setActive(false);
            return sendUpdatePacket;
        }

        energyContainer.extract(energyPerTick, Action.EXECUTE, AutomationType.INTERNAL);
        setActive(true);
        operatingTicks += speedMultiplier;
        if (operatingTicks % 5 == 0) {
            sendUpdatePacket = true;
        }

        if (operatingTicks >= ticksRequired) {
            int fluidCost = usingNpk ? NPK_COST_PER_CYCLE : WATER_COST_PER_CYCLE;
            completeCycle(recipe, fluidCost, yieldMultiplier);
            operatingTicks = 0;
            sendUpdatePacket = true;
        }

        return sendUpdatePacket;
    }

    @Nullable
    private HydroponicRecipe resolveActiveRecipe(@Nullable BulbTier installedTier) {
        Level currentLevel = getLevel();
        if (currentLevel == null || installedTier == null) {
            cachedRecipe = null;
            recipeCacheDirty = false;
            updateTicksRequired(BASE_TICKS_REQUIRED);
            return null;
        }

        ItemStack seedStack = seedSlot.getStack();
        if (seedStack.isEmpty()) {
            cachedRecipe = null;
            recipeCacheDirty = false;
            updateTicksRequired(BASE_TICKS_REQUIRED);
            return null;
        }

        if (!recipeCacheDirty && cachedRecipe != null) {
            HydroponicRecipe recipe = cachedRecipe.value();
            if (recipe.matches(seedStack, installedTier)) {
                return recipe;
            }
        }
        if (!recipeCacheDirty && cachedDynamicRecipe != null && cachedDynamicSeedItem == seedStack.getItem()) {
            if (cachedDynamicRecipe.matches(seedStack, installedTier)) {
                return cachedDynamicRecipe;
            }
        }

        recipeCacheDirty = false;
        cachedRecipe = null;
        cachedDynamicRecipe = null;
        cachedDynamicSeedItem = null;
        if (!isSeedAllowedByConfig(seedStack, installedTier)) {
            updateTicksRequired(BASE_TICKS_REQUIRED);
            return null;
        }

        List<RecipeHolder<HydroponicRecipe>> recipes = currentLevel.getRecipeManager().getAllRecipesFor(BioRecipeTypes.HYDROPONIC_CHAMBER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            RecipeHolder<HydroponicRecipe> holder = recipes.get(i);
            HydroponicRecipe recipe = holder.value();
            if (recipe.matches(seedStack, installedTier)) {
                cachedRecipe = holder;
                updateTicksRequired(recipe.getTicks());
                return recipe;
            }
        }

        if (currentLevel instanceof ServerLevel serverLevel && isDynamicPlantCandidate(seedStack)) {
            HydroponicRecipe dynamicRecipe = buildDynamicPlantRecipe(serverLevel, seedStack);
            if (dynamicRecipe.matches(seedStack, installedTier)) {
                cachedDynamicSeedItem = seedStack.getItem();
                cachedDynamicRecipe = dynamicRecipe;
                updateTicksRequired(dynamicRecipe.getTicks());
                return dynamicRecipe;
            }
        }

        updateTicksRequired(BASE_TICKS_REQUIRED);
        return null;
    }

    private HydroponicRecipe buildDynamicPlantRecipe(ServerLevel serverLevel, ItemStack seedStack) {
        List<ItemStack> outputs = new ArrayList<>();
        if (seedStack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            if (block instanceof SaplingBlock) {
                ResourceLocation saplingId = BuiltInRegistries.BLOCK.getKey(block);
                if (saplingId.getPath().endsWith("_sapling")) {
                    String logPath = saplingId.getPath().substring(0, saplingId.getPath().length() - "_sapling".length()) + "_log";
                    Block logBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(saplingId.getNamespace(), logPath));
                    if (logBlock != Blocks.AIR) {
                        outputs.add(new ItemStack(logBlock, 4));
                    }
                }
                outputs.add(seedStack.copyWithCount(2));
            } else {
                BlockState matureState = resolveMatureBlockState(block);
                List<ItemStack> drops = Block.getDrops(matureState, serverLevel, worldPosition, null, null, ItemStack.EMPTY);
                Map<Item, ItemStack> merged = new LinkedHashMap<>();
                for (ItemStack drop : drops) {
                    if (!drop.isEmpty()) {
                        merged.merge(drop.getItem(), drop.copy(), (existing, added) -> {
                            existing.grow(added.getCount());
                            return existing;
                        });
                    }
                }
                if (!merged.isEmpty()) {
                    for (ItemStack drop : merged.values()) {
                        if (outputs.size() >= OUTPUT_SLOT_COUNT) {
                            break;
                        }
                        outputs.add(drop);
                    }
                    if (outputs.size() == 1 && outputs.getFirst().is(seedStack.getItem()) && outputs.getFirst().getCount() <= 1) {
                        outputs.getFirst().setCount(2);
                    }
                }
            }
        }
        if (outputs.isEmpty()) {
            outputs.add(seedStack.copyWithCount(2));
        }
        return new HydroponicRecipe(Ingredient.of(seedStack.getItem()), BulbTier.BASIC, outputs, BASE_TICKS_REQUIRED);
    }

    private static BlockState resolveMatureBlockState(Block block) {
        BlockState state = block.defaultBlockState();
        if (block instanceof CropBlock crop) {
            return crop.getStateForAge(crop.getMaxAge());
        }
        if (state.hasProperty(BlockStateProperties.AGE_7)) {
            return state.setValue(BlockStateProperties.AGE_7, 7);
        }
        if (state.hasProperty(BlockStateProperties.AGE_5)) {
            return state.setValue(BlockStateProperties.AGE_5, 5);
        }
        if (state.hasProperty(BlockStateProperties.AGE_4)) {
            return state.setValue(BlockStateProperties.AGE_4, 4);
        }
        if (state.hasProperty(BlockStateProperties.AGE_3)) {
            return state.setValue(BlockStateProperties.AGE_3, 3);
        }
        if (state.hasProperty(BlockStateProperties.AGE_2)) {
            return state.setValue(BlockStateProperties.AGE_2, 2);
        }
        if (state.hasProperty(BlockStateProperties.AGE_1)) {
            return state.setValue(BlockStateProperties.AGE_1, 1);
        }
        return state;
    }

    private boolean planAndCheckOutputSpace(HydroponicRecipe recipe, float totalYieldMultiplier) {
        List<ItemStack> outputs = recipe.getOutputs();
        int count = Math.min(OUTPUT_SLOT_COUNT, outputs.size());

        for (int s = 0; s < OUTPUT_SLOT_COUNT; s++) {
            ItemStack current = outputSlots.get(s).getStack();
            simulatedSlotItems[s] = current;
            simulatedSlotCounts[s] = current.getCount();
        }

        for (int i = 0; i < count; i++) {
            ItemStack template = outputs.get(i);
            int planned = computeYieldCount(i, template.getCount(), totalYieldMultiplier, false);
            plannedOutputCounts[i] = planned;
            if (planned <= 0) {
                continue;
            }

            int remaining = planned;
            int maxStack = template.getMaxStackSize();

            // First fill existing matching stacks
            for (int s = 0; s < OUTPUT_SLOT_COUNT && remaining > 0; s++) {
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

            // Then spill into empty output slots
            for (int s = 0; s < OUTPUT_SLOT_COUNT && remaining > 0; s++) {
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

    private void completeCycle(HydroponicRecipe recipe, int fluidCost, float totalYieldMultiplier) {
        fluidTank.extract(fluidCost, Action.EXECUTE, AutomationType.INTERNAL);

        List<ItemStack> outputs = recipe.getOutputs();
        int count = Math.min(OUTPUT_SLOT_COUNT, outputs.size());
        for (int i = 0; i < count; i++) {
            ItemStack template = outputs.get(i);
            int toInsert = computeYieldCount(i, template.getCount(), totalYieldMultiplier, true);
            if (toInsert <= 0) {
                continue;
            }

            int remaining = toInsert;
            int maxStack = template.getMaxStackSize();
            while (remaining > 0) {
                int batch = Math.min(remaining, maxStack);
                ItemStack stackToInsert = template.copyWithCount(batch);
                ItemStack leftover = insertIntoOutputSlots(stackToInsert);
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
        // Pass 1: merge into matching stacks first
        for (int s = 0; s < OUTPUT_SLOT_COUNT && !remaining.isEmpty(); s++) {
            OutputInventorySlot slot = outputSlots.get(s);
            if (!slot.isEmpty()) {
                remaining = slot.insertItem(remaining, Action.EXECUTE, AutomationType.INTERNAL);
            }
        }
        // Pass 2: place remainder into empty slots
        for (int s = 0; s < OUTPUT_SLOT_COUNT && !remaining.isEmpty(); s++) {
            OutputInventorySlot slot = outputSlots.get(s);
            if (slot.isEmpty()) {
                remaining = slot.insertItem(remaining, Action.EXECUTE, AutomationType.INTERNAL);
            }
        }
        return remaining;
    }

    private int computeYieldCount(int outputIndex, int baseCount, float multiplier, boolean commitRemainder) {
        float exact = baseCount * multiplier + outputRemainders[outputIndex];
        int whole = (int) Math.floor(exact + 1.0E-4F);
        if (commitRemainder) {
            outputRemainders[outputIndex] = Math.max(0.0F, exact - whole);
        }
        return whole;
    }

    private void updateTicksRequired(int recipeBaseTicks) {
        int clampedBase = Math.max(1, recipeBaseTicks);
        if (baseRecipeTicks != clampedBase) {
            baseRecipeTicks = clampedBase;
        }
        ticksRequired = MekanismUtils.getTicks(this, baseRecipeTicks);
    }

    @Override
    public void recalculateUpgrades(Upgrade upgrade) {
        super.recalculateUpgrades(upgrade);
        if (upgrade == Upgrade.SPEED) {
            ticksRequired = MekanismUtils.getTicks(this, baseRecipeTicks);
        }
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);
        operatingTicks = nbt.getInt(NBT_PROGRESS);
        if (nbt.contains(NBT_TICKS_REQUIRED)) {
            ticksRequired = Math.max(1, nbt.getInt(NBT_TICKS_REQUIRED));
        }
        if (nbt.contains(NBT_REMAINDERS)) {
            int[] saved = nbt.getIntArray(NBT_REMAINDERS);
            for (int i = 0; i < Math.min(OUTPUT_SLOT_COUNT, saved.length); i++) {
                outputRemainders[i] = Float.intBitsToFloat(saved[i]);
            }
        }
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);
        nbt.putInt(NBT_PROGRESS, operatingTicks);
        nbt.putInt(NBT_TICKS_REQUIRED, ticksRequired);
        int[] packed = new int[OUTPUT_SLOT_COUNT];
        for (int i = 0; i < OUTPUT_SLOT_COUNT; i++) {
            packed[i] = Float.floatToRawIntBits(outputRemainders[i]);
        }
        nbt.putIntArray(NBT_REMAINDERS, packed);
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(() -> operatingTicks, value -> operatingTicks = value));
        container.track(SyncableInt.create(() -> ticksRequired, value -> ticksRequired = Math.max(1, value)));
        container.track(SyncableInt.create(() -> speedMultiplier, value -> speedMultiplier = value));
        container.track(SyncableFloat.create(() -> yieldMultiplier, value -> yieldMultiplier = value));
        container.track(SyncableInt.create(() -> installedBulbOrdinal, value -> installedBulbOrdinal = value));
        container.track(SyncableBoolean.create(() -> npkActive, value -> npkActive = value));
    }

    @Nullable
    public BulbTier getInstalledBulbTier() {
        ItemStack stack = bulbSlot.getStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof SpectrumGrowBulbItem)) {
            return null;
        }
        return SpectrumGrowBulbItem.getTier(stack);
    }

    @Nullable
    public BulbTier getSyncedBulbTier() {
        if (installedBulbOrdinal < 0 || installedBulbOrdinal >= BulbTier.values().length) {
            return null;
        }
        return BulbTier.values()[installedBulbOrdinal];
    }

    public double getScaledProgress() {
        return ticksRequired <= 0 ? 0.0D : Math.min(1.0D, (double) operatingTicks / ticksRequired);
    }

    public int getOperatingTicks() {
        return operatingTicks;
    }

    public int getTicksRequired() {
        return ticksRequired;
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

    public MachineEnergyContainer<TileEntityHydroponicChamber> getEnergyContainer() {
        return energyContainer;
    }

    public IExtendedFluidTank getFluidTank() {
        return fluidTank;
    }

    public InputInventorySlot getSeedSlot() {
        return seedSlot;
    }

    public InputInventorySlot getBulbSlot() {
        return bulbSlot;
    }

    public List<OutputInventorySlot> getOutputSlots() {
        return outputSlots;
    }

    @Override
    public net.minecraft.nbt.CompoundTag getReducedUpdateTag(net.minecraft.core.HolderLookup.Provider provider) {
        net.minecraft.nbt.CompoundTag updateTag = super.getReducedUpdateTag(provider);
        updateTag.putInt("operatingTicks", operatingTicks);
        updateTag.putInt("ticksRequired", ticksRequired);
        updateTag.putInt("speedMultiplier", speedMultiplier);
        updateTag.putInt("bulbOrdinal", installedBulbOrdinal);
        ItemStack seed = seedSlot.getStack();
        if (!seed.isEmpty()) {
            updateTag.put("seedRender", seed.save(provider));
        }
        return updateTag;
    }

    @Override
    public void handleUpdateTag(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        if (tag.contains("operatingTicks")) {
            operatingTicks = tag.getInt("operatingTicks");
        }
        if (tag.contains("ticksRequired")) {
            ticksRequired = Math.max(1, tag.getInt("ticksRequired"));
        }
        if (tag.contains("speedMultiplier")) {
            speedMultiplier = Math.max(1, tag.getInt("speedMultiplier"));
        }
        if (tag.contains("bulbOrdinal")) {
            installedBulbOrdinal = tag.getInt("bulbOrdinal");
        }
        if (tag.contains("seedRender")) {
            seedSlot.setStack(ItemStack.parseOptional(provider, tag.getCompound("seedRender")));
        } else {
            seedSlot.setStack(ItemStack.EMPTY);
        }
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        List<ItemStack> outputs = new ArrayList<>(outputSlots.size());
        for (OutputInventorySlot slot : outputSlots) {
            outputs.add(slot.getStack());
        }
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(fluidTank.getFluid()),
                List.of(),
                operatingTicks,
                List.of(seedSlot.getStack()),
                outputs,
                bulbSlot.getStack(),
                energySlot.getStack(),
                0.0D,
                getComponents()
        );
    }
}
