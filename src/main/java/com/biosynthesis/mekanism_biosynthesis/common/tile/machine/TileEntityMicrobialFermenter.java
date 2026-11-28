// language: Java, file: TileEntityMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine;

import com.biosynthesis.mekanism_biosynthesis.common.recipe.FermenterRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import java.util.List;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.fluid.BasicFluidTank;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.fluid.FluidTankHelper;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableFloat;
import mekanism.common.inventory.container.sync.SyncableInt;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Microbial Fermenter: combines two solid substrates and a liquid input into biological slurries and chance-rolled byproducts.
 */
public class TileEntityMicrobialFermenter extends TileEntityConfigurableMachine {

    public static final int BASE_TICKS_REQUIRED = 300;
    public static final int FLUID_CAPACITY = 10_000;

    private static final String NBT_PROGRESS = "progress";
    private static final String NBT_TICKS_REQUIRED = "ticksRequired";

    private MachineEnergyContainer<TileEntityMicrobialFermenter> energyContainer;
    private BasicFluidTank inputFluidTank;
    private BasicFluidTank outputFluidTank;
    private InputInventorySlot primaryInputSlot;
    private InputInventorySlot secondaryInputSlot;
    private OutputInventorySlot outputSlot;
    private EnergyInventorySlot energySlot;

    private int operatingTicks;
    private int baseRecipeTicks = BASE_TICKS_REQUIRED;
    private int ticksRequired = BASE_TICKS_REQUIRED;
    private float activeSecondaryChance;

    @Nullable
    private RecipeHolder<FermenterRecipe> cachedRecipe;
    private boolean recipeCacheDirty = true;

    public TileEntityMicrobialFermenter(BlockPos pos, BlockState state) {
        super(BioBlocks.MICROBIAL_FERMENTER, pos, state);
        ConfigInfo itemConfig = configComponent.setupItemIOConfig(List.of(primaryInputSlot, secondaryInputSlot), List.of(outputSlot), energySlot, false);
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
            recipeCacheDirty = true;
            listener.onContentsChanged();
        };
        builder.addTank(inputFluidTank = BasicFluidTank.input(FLUID_CAPACITY, this::isValidInputFluid, inputListener));
        builder.addTank(outputFluidTank = BasicFluidTank.output(FLUID_CAPACITY, listener));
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
        builder.addSlot(primaryInputSlot = InputInventorySlot.at(this::isValidInputItem, inputListener, 34, 20));
        builder.addSlot(secondaryInputSlot = InputInventorySlot.at(this::isValidInputItem, inputListener, 34, 44));
        builder.addSlot(outputSlot = OutputInventorySlot.at(listener, 98, 32));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 144, 32));
        return builder.build();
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
            FluidStack required = recipes.get(i).value().getFluidInput();
            if (!required.isEmpty() && FluidStack.isSameFluidSameComponents(stack, required)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean onUpdateServer() {
        boolean sendUpdatePacket = super.onUpdateServer();
        energySlot.fillContainerOrConvert();

        FermenterRecipe recipe = resolveActiveRecipe();
        if (recipe == null || !canFunction() || !hasOutputSpace(recipe)) {
            if (recipe == null && operatingTicks > 0) {
                operatingTicks = 0;
            }
            activeSecondaryChance = recipe == null ? 0.0F : recipe.getSecondaryChance();
            setActive(false);
            return sendUpdatePacket;
        }

        activeSecondaryChance = recipe.getSecondaryChance();
        long energyPerTick = energyContainer.getEnergyPerTick();
        if (energyContainer.extract(energyPerTick, Action.SIMULATE, AutomationType.INTERNAL) < energyPerTick) {
            setActive(false);
            return sendUpdatePacket;
        }

        energyContainer.extract(energyPerTick, Action.EXECUTE, AutomationType.INTERNAL);
        setActive(true);
        operatingTicks++;

        if (operatingTicks >= ticksRequired) {
            completeCycle(recipe);
            operatingTicks = 0;
            recipeCacheDirty = true;
        }

        return sendUpdatePacket;
    }

    @Nullable
    private FermenterRecipe resolveActiveRecipe() {
        Level currentLevel = getLevel();
        if (currentLevel == null) {
            return null;
        }
        ItemStack first = primaryInputSlot.getStack();
        ItemStack second = secondaryInputSlot.getStack();
        FluidStack fluid = inputFluidTank.getFluid();

        if (!recipeCacheDirty && cachedRecipe != null) {
            FermenterRecipe recipe = cachedRecipe.value();
            if (recipe.matches(first, second, fluid)) {
                return recipe;
            }
        }

        recipeCacheDirty = false;
        cachedRecipe = null;
        if (first.isEmpty() && second.isEmpty()) {
            updateTicksRequired(BASE_TICKS_REQUIRED);
            return null;
        }

        List<RecipeHolder<FermenterRecipe>> recipes = currentLevel.getRecipeManager().getAllRecipesFor(BioRecipeTypes.MICROBIAL_FERMENTER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            RecipeHolder<FermenterRecipe> holder = recipes.get(i);
            FermenterRecipe recipe = holder.value();
            if (recipe.matches(first, second, fluid)) {
                cachedRecipe = holder;
                updateTicksRequired(recipe.getTicks());
                return recipe;
            }
        }

        updateTicksRequired(BASE_TICKS_REQUIRED);
        return null;
    }

    private boolean hasOutputSpace(FermenterRecipe recipe) {
        FluidStack fluidOutput = recipe.getFluidOutput();
        if (!fluidOutput.isEmpty() && !outputFluidTank.insert(fluidOutput, Action.SIMULATE, AutomationType.INTERNAL).isEmpty()) {
            return false;
        }
        ItemStack itemOutput = recipe.getItemOutput();
        if (!itemOutput.isEmpty() && recipe.getSecondaryChance() > 0.0F) {
            return outputSlot.insertItem(itemOutput, Action.SIMULATE, AutomationType.INTERNAL).isEmpty();
        }
        return true;
    }

    private void completeCycle(FermenterRecipe recipe) {
        ItemStack first = primaryInputSlot.getStack();
        ItemStack second = secondaryInputSlot.getStack();
        FluidStack fluid = inputFluidTank.getFluid();

        if (recipe.matchesOrdered(first, second, fluid)) {
            primaryInputSlot.extractItem(recipe.getPrimaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            if (recipe.getSecondaryCount() > 0) {
                secondaryInputSlot.extractItem(recipe.getSecondaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            }
        } else {
            secondaryInputSlot.extractItem(recipe.getPrimaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            if (recipe.getSecondaryCount() > 0) {
                primaryInputSlot.extractItem(recipe.getSecondaryCount(), Action.EXECUTE, AutomationType.INTERNAL);
            }
        }

        FluidStack fluidInput = recipe.getFluidInput();
        if (!fluidInput.isEmpty()) {
            inputFluidTank.extract(fluidInput.getAmount(), Action.EXECUTE, AutomationType.INTERNAL);
        }

        FluidStack fluidOutput = recipe.getFluidOutput();
        if (!fluidOutput.isEmpty()) {
            outputFluidTank.insert(fluidOutput, Action.EXECUTE, AutomationType.INTERNAL);
        }

        ItemStack itemOutput = recipe.getItemOutput();
        if (!itemOutput.isEmpty()) {
            float chance = recipe.getSecondaryChance();
            Level currentLevel = getLevel();
            if (chance >= 1.0F || (currentLevel != null && currentLevel.random.nextFloat() < chance)) {
                outputSlot.insertItem(itemOutput, Action.EXECUTE, AutomationType.INTERNAL);
            }
        }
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
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);
        nbt.putInt(NBT_PROGRESS, operatingTicks);
        nbt.putInt(NBT_TICKS_REQUIRED, ticksRequired);
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableInt.create(() -> operatingTicks, value -> operatingTicks = value));
        container.track(SyncableInt.create(() -> ticksRequired, value -> ticksRequired = Math.max(1, value)));
        container.track(SyncableFloat.create(() -> activeSecondaryChance, value -> activeSecondaryChance = value));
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

    public float getActiveSecondaryChance() {
        return activeSecondaryChance;
    }

    public MachineEnergyContainer<TileEntityMicrobialFermenter> getEnergyContainer() {
        return energyContainer;
    }

    public IExtendedFluidTank getInputFluidTank() {
        return inputFluidTank;
    }

    public IExtendedFluidTank getOutputFluidTank() {
        return outputFluidTank;
    }

    public InputInventorySlot getPrimaryInputSlot() {
        return primaryInputSlot;
    }

    public InputInventorySlot getSecondaryInputSlot() {
        return secondaryInputSlot;
    }

    public OutputInventorySlot getOutputSlot() {
        return outputSlot;
    }

    @Override
    public IUpgradeData getUpgradeData(HolderLookup.Provider provider) {
        return new BioMachineUpgradeData(
                provider,
                redstone,
                getControlType(),
                energyContainer.getEnergy(),
                List.of(inputFluidTank.getFluid(), outputFluidTank.getFluid()),
                List.of(),
                operatingTicks,
                List.of(primaryInputSlot.getStack(), secondaryInputSlot.getStack()),
                List.of(outputSlot.getStack()),
                ItemStack.EMPTY,
                energySlot.getStack(),
                0.0D,
                getComponents()
        );
    }
}
