// language: Java, file: BioGameTests.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.gametest;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.content.block.BlackDirtBlock;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioChemicals;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioModules;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorValve;
import java.util.concurrent.atomic.AtomicBoolean;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.radiation.IRadiationManager;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Automated NeoForge GameTests covering all four Bio-Synthesis machines and Black Dirt mechanics.
 */
@GameTestHolder(MekaBioSynthesis.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BioGameTests {

    private static final BlockPos CENTER_POS = new BlockPos(3, 2, 3);

    private BioGameTests() {
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void pyrolyticRetortProcessesLogs(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.PYROLYTIC_RETORT.get());
        TileEntityPyrolyticRetort tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 30_000);
        IItemHandler itemHandler = requireCap(helper, level.getCapability(Capabilities.ItemHandler.BLOCK, absPos, Direction.UP), "PyrolyticRetort ItemHandler");
        ItemStack leftover = insertAnywhere(itemHandler, new ItemStack(Items.OAK_LOG, 4));
        helper.assertTrue(leftover.isEmpty(), "Failed to insert 4 oak logs into Pyrolytic Retort");

        helper.succeedWhen(() -> {
            ItemStack itemOut = tile.getOutputSlot().getStack();
            helper.assertTrue(
                    itemOut.is(BioItems.ACTIVATED_BIOCHAR.get()) && itemOut.getCount() >= 2,
                    "Expected >= 2 Activated Biochar output, got " + itemOut
            );
            FluidStack fluidOut = tile.getFluidTank().getFluid();
            helper.assertTrue(
                    fluidOut.getFluid().isSame(BioFluids.WOOD_VINEGAR.get()) && fluidOut.getAmount() >= 250,
                    "Expected >= 250 mB Wood Vinegar output, got " + fluidOut
            );
            ChemicalStack chemOut = tile.getChemicalTank().getStack();
            helper.assertTrue(
                    chemOut.is(BioChemicals.SYNGAS.get()) && chemOut.getAmount() >= 500L,
                    "Expected >= 500 mB Syngas output, got " + chemOut
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void microbialFermenterProducesInoculant(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.MICROBIAL_FERMENTER.get());
        TileEntityMicrobialFermenter tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 20_000);

        IItemHandler itemHandler = requireCap(helper, level.getCapability(Capabilities.ItemHandler.BLOCK, absPos, Direction.UP), "Fermenter ItemHandler");
        ItemStack leftoverBio = insertAnywhere(itemHandler, MekanismItems.BIO_FUEL.asStack(2));
        ItemStack leftoverChar = insertAnywhere(itemHandler, BioItems.ACTIVATED_BIOCHAR.asStack(1));
        helper.assertTrue(leftoverBio.isEmpty() && leftoverChar.isEmpty(), "Failed to insert solid inputs into Microbial Fermenter");

        IFluidHandler fluidHandler = requireCap(helper, level.getCapability(Capabilities.FluidHandler.BLOCK, absPos, Direction.UP), "Fermenter FluidHandler");
        int filledWater = fluidHandler.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE);
        helper.assertTrue(filledWater == 1000, "Expected 1000 mB water accepted, got " + filledWater);

        helper.succeedWhen(() -> {
            FluidStack outFluid = tile.getOutputFluidTank().getFluid();
            helper.assertTrue(
                    outFluid.getFluid().isSame(BioFluids.MICROBIAL_INOCULANT.get()) && outFluid.getAmount() >= 1000,
                    "Expected >= 1000 mB Microbial Inoculant output, got " + outFluid
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 250)
    public static void hydroponicChamberGrowsWithNpk(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.HYDROPONIC_CHAMBER.get());
        TileEntityHydroponicChamber tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        helper.assertBlockPresent(MekanismBlocks.BOUNDING_BLOCK.get(), CENTER_POS.above());
        IFluidHandler topFluid = level.getCapability(Capabilities.FluidHandler.BLOCK, absPos.above(), Direction.UP);
        helper.assertTrue(topFluid != null, "Expected BoundingBlock above Hydroponic Chamber to delegate FluidHandler");

        injectEnergy(helper, level, absPos, 40_000);

        int filledNpk = topFluid.fill(BioFluids.LIQUID_NPK.asStack(1000), FluidAction.EXECUTE);
        helper.assertTrue(filledNpk == 1000, "Expected 1000 mB Liquid NPK accepted, got " + filledNpk);

        IItemHandler seedHandler = requireCap(helper, level.getCapability(Capabilities.ItemHandler.BLOCK, absPos, Direction.NORTH), "Hydroponic Seed ItemHandler");
        ItemStack leftoverSeed = insertAnywhere(seedHandler, new ItemStack(Items.WHEAT_SEEDS, 1));
        IItemHandler bulbHandler = requireCap(helper, level.getCapability(Capabilities.ItemHandler.BLOCK, absPos, Direction.SOUTH), "Hydroponic Bulb ItemHandler");
        ItemStack leftoverBulb = insertAnywhere(bulbHandler, BioItems.SPECTRUM_GROW_BULB_BASIC.asStack());
        helper.assertTrue(leftoverSeed.isEmpty() && leftoverBulb.isEmpty(), "Failed to insert seed and grow bulb into Hydroponic Chamber");

        helper.succeedWhen(() -> {
            helper.assertTrue(tile.getSeedSlot().getStack().is(Items.WHEAT_SEEDS), "Seed catalyst should not be consumed");
            int wheatCount = countOutputItem(tile, Items.WHEAT);
            int seedCount = countOutputItem(tile, Items.WHEAT_SEEDS);
            helper.assertTrue(wheatCount >= 4, "Expected >= 4 Wheat (2x NPK yield), got " + wheatCount);
            helper.assertTrue(seedCount >= 2, "Expected >= 2 Wheat Seeds (2x NPK yield), got " + seedCount);
        });
    }

    @GameTest(template = "empty", timeoutTicks = 250)
    public static void nitrogenFixerSynthesizesAmmonia(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.NITROGEN_FIXER.get());
        TileEntityNitrogenFixer tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        helper.assertValueEqual(4, tile.getOpenSides(), "openSides");
        helper.assertValueEqual(100, tile.getAirEfficiencyPercent(), "airEfficiencyPercent");

        injectEnergy(helper, level, absPos, 60_000);

        IChemicalHandler chemHandler = requireCap(
                helper,
                level.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), absPos, Direction.UP),
                "NitrogenFixer ChemicalHandler"
        );
        ChemicalStack leftoverGas = chemHandler.insertChemical(MekanismChemicals.HYDROGEN.asStack(1000), Action.EXECUTE);
        helper.assertTrue(leftoverGas.isEmpty(), "Expected 1000 mB Hydrogen accepted, leftover=" + leftoverGas);

        helper.succeedWhen(() -> {
            ChemicalStack ammonia = tile.getOutputTank().getStack();
            helper.assertTrue(
                    ammonia.is(BioChemicals.AMMONIA.get()) && ammonia.getAmount() >= 200L,
                    "Expected >= 200 mB Ammonia output, got " + ammonia
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void blackDirtAcceleratesCrop(GameTestHelper helper) {
        BlockPos soilPos = CENTER_POS;
        BlockPos cropPos = soilPos.above();
        helper.setBlock(soilPos, BioBlocks.BLACK_DIRT.get().defaultBlockState());
        helper.setBlock(cropPos, Blocks.WHEAT.defaultBlockState());

        BlockPos absSoil = helper.absolutePos(soilPos);
        ServerLevel level = helper.getLevel();
        BlockState soilState = helper.getBlockState(soilPos);
        helper.assertValueEqual(BlackDirtBlock.MAX_MOISTURE, soilState.getValue(BlackDirtBlock.MOISTURE), "blackDirtMoisture");
        helper.assertTrue(soilState.isFertile(level, absSoil), "Black Dirt must be fertile");
        helper.assertTrue(
                soilState.canSustainPlant(level, absSoil, net.minecraft.core.Direction.UP, Blocks.SUGAR_CANE.defaultBlockState()).isTrue(),
                "Black Dirt must sustain Sugar Cane without adjacent water"
        );
        helper.assertTrue(
                soilState.canSustainPlant(level, absSoil, net.minecraft.core.Direction.UP, Blocks.OAK_SAPLING.defaultBlockState()).isTrue(),
                "Black Dirt must sustain Oak Sapling"
        );
        helper.assertTrue(
                soilState.canSustainPlant(level, absSoil, net.minecraft.core.Direction.UP, Blocks.NETHER_WART.defaultBlockState()).isTrue(),
                "Black Dirt must sustain Nether Wart"
        );

        Sheep sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, cropPos);
        soilState.getBlock().fallOn(level, soilState, absSoil, sheep, 6.0F);
        helper.assertBlockPresent(BioBlocks.BLACK_DIRT.get(), soilPos);
        helper.assertValueEqual(BlackDirtBlock.MAX_MOISTURE, helper.getBlockState(soilPos).getValue(BlackDirtBlock.MOISTURE), "blackDirtMoistureAfterFall");

        for (int i = 0; i < 30; i++) {
            helper.randomTick(soilPos);
        }
        int wheatAge = helper.getBlockState(cropPos).getValue(CropBlock.AGE);
        helper.assertTrue(wheatAge > 0, "Expected Black Dirt random ticks to advance Wheat age above 0, got " + wheatAge);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 250)
    public static void mycoBioreactorFormsAndRunsModeA(GameTestHelper helper) {
        BlockPos valveRel = new BlockPos(3, 2, 2);
        BlockPos absValvePos = buildThreeByThreeBioreactor(helper, valveRel);
        TileEntityBioreactorValve valve = helper.getBlockEntity(valveRel);
        ServerLevel level = helper.getLevel();
        AtomicBoolean injected = new AtomicBoolean(false);

        helper.succeedWhen(() -> {
            MycoBioreactorMultiblockData multiblock = valve.getMultiblock();
            helper.assertTrue(multiblock.isFormed(), "Myco-Bioreactor failed to form");
            helper.assertValueEqual(1, multiblock.getInteriorVolume(), "interiorVolume");
            helper.assertValueEqual(MycoBioreactorMultiblockData.CAPACITY_PER_INTERIOR_BLOCK, multiblock.getFluidTankCapacity(), "fluidCapacity");
            helper.assertValueEqual(1, multiblock.getParallelOperations(), "parallelOperations");

            if (!injected.getAndSet(true)) {
                injectEnergy(helper, level, absValvePos, 45_000, Direction.NORTH);
                IFluidHandler fluidHandler = requireCap(helper, level.getCapability(Capabilities.FluidHandler.BLOCK, absValvePos, Direction.NORTH), "Bioreactor FluidHandler");
                int inocFilled = fluidHandler.fill(BioFluids.MICROBIAL_INOCULANT.asStack(500), FluidAction.EXECUTE);
                int vinFilled = fluidHandler.fill(BioFluids.WOOD_VINEGAR.asStack(250), FluidAction.EXECUTE);
                helper.assertTrue(inocFilled == 500 && vinFilled == 250, "Failed to fill Mode A fluids into Bioreactor");

                IItemHandler itemHandler = requireCap(helper, level.getCapability(Capabilities.ItemHandler.BLOCK, absValvePos, Direction.NORTH), "Bioreactor ItemHandler");
                ItemStack leftover = insertAnywhere(itemHandler, new ItemStack(Items.OAK_LOG, 2));
                helper.assertTrue(leftover.isEmpty(), "Failed to insert 2 oak logs into Bioreactor");
            }

            ItemStack fiberOut = multiblock.outputSlot.getStack();
            helper.assertTrue(
                    fiberOut.is(BioItems.MYCELIAL_FIBER.get()) && fiberOut.getCount() >= 2,
                    "Expected >= 2 Mycelial Fiber output, got " + fiberOut
            );
            FluidStack resinOut = multiblock.outputBioResinTank.getFluid();
            helper.assertTrue(
                    resinOut.getFluid().isSame(BioFluids.BIO_RESIN.get()) && resinOut.getAmount() >= 500,
                    "Expected >= 500 mB Bio-Resin output, got " + resinOut
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 250)
    public static void mycoBioreactorModeBRemediation(GameTestHelper helper) {
        BlockPos valveRel = new BlockPos(3, 2, 2);
        BlockPos absValvePos = buildThreeByThreeBioreactor(helper, valveRel);
        TileEntityBioreactorValve valve = helper.getBlockEntity(valveRel);
        ServerLevel level = helper.getLevel();
        AtomicBoolean injected = new AtomicBoolean(false);

        helper.succeedWhen(() -> {
            MycoBioreactorMultiblockData multiblock = valve.getMultiblock();
            helper.assertTrue(multiblock.isFormed(), "Myco-Bioreactor failed to form");

            if (!injected.getAndSet(true)) {
                multiblock.setMode(BioreactorMode.MYCO_REMEDIATION);

                IFluidHandler fluidHandler = requireCap(helper, level.getCapability(Capabilities.FluidHandler.BLOCK, absValvePos, Direction.NORTH), "Bioreactor FluidHandler");
                int inocFilled = fluidHandler.fill(BioFluids.MICROBIAL_INOCULANT.asStack(250), FluidAction.EXECUTE);
                helper.assertTrue(inocFilled == 250, "Failed to fill Mode B Microbial Inoculant");

                IItemHandler itemHandler = requireCap(helper, level.getCapability(Capabilities.ItemHandler.BLOCK, absValvePos, Direction.NORTH), "Bioreactor ItemHandler");
                ItemStack leftover = insertAnywhere(itemHandler, BioItems.ACTIVATED_BIOCHAR.asStack(2));
                helper.assertTrue(leftover.isEmpty(), "Failed to insert 2 Activated Biochar into Bioreactor");

                IChemicalHandler chemHandler = requireCap(
                        helper,
                        level.getCapability(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), absValvePos, Direction.NORTH),
                        "Bioreactor ChemicalHandler"
                );
                ChemicalStack leftoverWaste = chemHandler.insertChemical(MekanismChemicals.SPENT_NUCLEAR_WASTE.asStack(100), Action.EXECUTE);
                helper.assertTrue(leftoverWaste.isEmpty(), "Failed to insert 100 mB Spent Nuclear Waste, leftover=" + leftoverWaste);
            }

            // Mode B draws 800 FE/t * 100t = 80,000 FE (> 3x3x3 51,200 FE buffer), so keep feeding power via the valve.
            IEnergyStorage energy = requireCap(helper, level.getCapability(Capabilities.EnergyStorage.BLOCK, absValvePos, Direction.NORTH), "Bioreactor EnergyStorage");
            energy.receiveEnergy(20_000, false);

            ItemStack ashOut = multiblock.outputSlot.getStack();
            helper.assertTrue(
                    ashOut.is(BioItems.NEUTRALIZED_ASH.get()) && ashOut.getCount() >= 1,
                    "Expected >= 1 Neutralized Ash output, got " + ashOut
            );
            helper.assertTrue(multiblock.wasteChemicalTank.isEmpty(), "Expected Spent Nuclear Waste tank to be consumed");
            helper.assertTrue(
                    IRadiationManager.INSTANCE.getRadiationLevel(level, absValvePos) <= IRadiationManager.INSTANCE.baselineRadiation(),
                    "Mode B remediation must not release radiation"
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void mekaSuitModulesRegistered(GameTestHelper helper) {
        helper.assertValueEqual(4, BioModules.MODULE_PHOTOSYNTHETIC_UNIT.get().getMaxStackSize(), "photosyntheticMaxStack");
        helper.assertValueEqual(1, BioModules.MODULE_MYCO_DETOX_UNIT.get().getMaxStackSize(), "mycoDetoxMaxStack");

        helper.assertTrue(
                IModuleHelper.INSTANCE.supports(MekanismItems.MEKASUIT_HELMET, BioModules.MODULE_PHOTOSYNTHETIC_UNIT),
                "MekaSuit Helmet should support Photosynthetic Unit"
        );
        helper.assertTrue(
                IModuleHelper.INSTANCE.supports(MekanismItems.MEKASUIT_BODYARMOR, BioModules.MODULE_PHOTOSYNTHETIC_UNIT),
                "MekaSuit Bodyarmor should support Photosynthetic Unit"
        );
        helper.assertTrue(
                IModuleHelper.INSTANCE.supports(MekanismItems.MEKASUIT_BODYARMOR, BioModules.MODULE_MYCO_DETOX_UNIT),
                "MekaSuit Bodyarmor should support Myco-Detox Unit"
        );
        helper.assertFalse(
                IModuleHelper.INSTANCE.supports(MekanismItems.MEKASUIT_HELMET, BioModules.MODULE_MYCO_DETOX_UNIT),
                "MekaSuit Helmet must not support Chestplate-only Myco-Detox Unit"
        );
        helper.succeed();
    }

    private static BlockPos buildThreeByThreeBioreactor(GameTestHelper helper, BlockPos valveRel) {
        BlockPos intakeRel = new BlockPos(3, 2, 4);
        BlockPos topGlassRel = new BlockPos(3, 3, 3);
        BlockPos westGlassRel = new BlockPos(2, 2, 3);
        BlockPos interiorRel = new BlockPos(3, 2, 3);

        for (int x = 2; x <= 4; x++) {
            for (int y = 1; y <= 3; y++) {
                for (int z = 2; z <= 4; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (pos.equals(interiorRel)) {
                        helper.setBlock(pos, Blocks.AIR.defaultBlockState());
                    } else if (pos.equals(valveRel)) {
                        placeMachine(helper, pos, BioBlocks.BIOREACTOR_VALVE.get());
                    } else if (pos.equals(intakeRel)) {
                        placeMachine(helper, pos, BioBlocks.BIOREACTOR_INTAKE_VALVE.get());
                    } else if (pos.equals(topGlassRel) || pos.equals(westGlassRel)) {
                        placeMachine(helper, pos, BioBlocks.BIOREACTOR_GLASS.get());
                    } else {
                        placeMachine(helper, pos, BioBlocks.BIOREACTOR_CASING.get());
                    }
                }
            }
        }
        return helper.absolutePos(valveRel);
    }

    private static BlockPos placeMachine(GameTestHelper helper, BlockPos relPos, Block block) {
        helper.setBlock(relPos, block.defaultBlockState());
        BlockPos absPos = helper.absolutePos(relPos);
        BlockState placed = helper.getBlockState(relPos);
        placed.getBlock().setPlacedBy(helper.getLevel(), absPos, placed, null, new ItemStack(block));
        return absPos;
    }

    private static void injectEnergy(GameTestHelper helper, ServerLevel level, BlockPos absPos, int minFe) {
        injectEnergy(helper, level, absPos, minFe, Direction.DOWN);
    }

    private static void injectEnergy(GameTestHelper helper, ServerLevel level, BlockPos absPos, int minFe, Direction side) {
        IEnergyStorage energy = requireCap(helper, level.getCapability(Capabilities.EnergyStorage.BLOCK, absPos, side), "EnergyStorage");
        for (int i = 0; i < 16 && energy.getEnergyStored() < minFe; i++) {
            int accepted = energy.receiveEnergy(minFe, false);
            if (accepted <= 0) {
                break;
            }
        }
        helper.assertTrue(energy.getEnergyStored() >= minFe, "Expected >= " + minFe + " FE stored, got " + energy.getEnergyStored());
    }

    private static ItemStack insertAnywhere(IItemHandler handler, ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < handler.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = handler.insertItem(slot, remaining, false);
        }
        return remaining;
    }

    private static int countOutputItem(TileEntityHydroponicChamber tile, Item item) {
        int total = 0;
        for (var slot : tile.getOutputSlots()) {
            ItemStack stack = slot.getStack();
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static <T> T requireCap(GameTestHelper helper, T cap, String name) {
        helper.assertTrue(cap != null, "Missing capability: " + name);
        return cap;
    }
}
