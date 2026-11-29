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
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityElitePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimatePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorValve;
import java.util.concurrent.atomic.AtomicBoolean;
import mekanism.api.Action;
import mekanism.api.Upgrade;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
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

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void tierInstallerUpgradesPyrolyticToAdvanced(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.PYROLYTIC_RETORT.get());
        TileEntityPyrolyticRetort baseTile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 15_000);
        baseTile.getInputSlot().setStack(new ItemStack(Items.OAK_LOG, 10));
        baseTile.getFluidTank().setStack(BioFluids.WOOD_VINEGAR.asStack(1_500));
        baseTile.getChemicalTank().setStack(BioChemicals.SYNGAS.asStack(2_000L));
        baseTile.getHeatCapacitor().setHeat(65_000.0D);

        ItemStack installer = new ItemStack(MekanismItems.ADVANCED_TIER_INSTALLER.get());
        Player mockPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        mockPlayer.setItemInHand(InteractionHand.MAIN_HAND, installer);
        UseOnContext ctx = new UseOnContext(
                level,
                mockPlayer,
                InteractionHand.MAIN_HAND,
                installer,
                new BlockHitResult(Vec3.atCenterOf(absPos), Direction.NORTH, absPos, false)
        );
        installer.useOn(ctx);

        helper.succeedIf(() -> {
            helper.assertBlockPresent(BioBlocks.ADVANCED_PYROLYTIC_RETORT.get(), CENTER_POS);
            TileEntityAdvancedPyrolyticRetort advTile = helper.getBlockEntity(CENTER_POS);
            helper.assertTrue(advTile.getEnergyContainer().getEnergy() > 0L, "Expected energy preserved after upgrade");
            helper.assertValueEqual(1_500, advTile.getFluidTank().getFluidAmount(), "preservedFluidAmount");
            helper.assertValueEqual(2_000L, advTile.getChemicalTank().getStored(), "preservedChemicalAmount");
            helper.assertTrue(
                    advTile.getInputSlots().getFirst().getStack().getCount() == 10,
                    "Expected 10 oak logs preserved in lane 0"
            );
            helper.assertTrue(advTile.getTemperature() > 400.0D, "Expected heat preserved after upgrade");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void advancedPyrolyticRetortParallelAndThermalOverdrive(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ADVANCED_PYROLYTIC_RETORT.get());
        TileEntityAdvancedPyrolyticRetort tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 100_000);
        tile.getHeatCapacitor().setHeat(105_000.0D);
        for (int i = 0; i < TileEntityAdvancedPyrolyticRetort.LANES; i++) {
            tile.getInputSlots().get(i).setStack(new ItemStack(Items.OAK_LOG, 4));
        }

        helper.succeedWhen(() -> {
            for (int i = 0; i < TileEntityAdvancedPyrolyticRetort.LANES; i++) {
                ItemStack out = tile.getOutputSlots().get(i).getStack();
                helper.assertTrue(
                        out.is(BioItems.ACTIVATED_BIOCHAR.get()) && out.getCount() >= 2,
                        "Expected >= 2 Activated Biochar in lane " + i + ", got " + out
                );
            }
            helper.assertTrue(tile.isOverdriveActive(), "Expected Regenerative Overdrive active above 500 K");
            helper.assertTrue(
                    tile.getFluidTank().getFluidAmount() >= 936,
                    "Expected >= 936 mB Wood Vinegar (+25% overdrive across 3 lanes), got " + tile.getFluidTank().getFluidAmount()
            );
            helper.assertTrue(
                    tile.getChemicalTank().getStored() >= 1_875L,
                    "Expected >= 1875 mB Syngas (+25% overdrive across 3 lanes), got " + tile.getChemicalTank().getStored()
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void advancedMicrobialFermenterParallelAndCultureMaturity(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ADVANCED_MICROBIAL_FERMENTER.get());
        TileEntityAdvancedMicrobialFermenter tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        tile.getComponent().addUpgrades(Upgrade.SPEED, 8);
        tile.getComponent().addUpgrades(Upgrade.ENERGY, 8);
        injectEnergy(helper, level, absPos, 150_000);
        tile.getInputFluidTank().setStack(new FluidStack(Fluids.WATER, 20_000));

        // Put stacks into lane 0 and enable Auto-Sort to test balancing across lanes
        tile.getPrimaryInputSlots().get(0).setStack(MekanismItems.BIO_FUEL.asStack(24));
        tile.getSecondaryInputSlots().get(0).setStack(BioItems.ACTIVATED_BIOCHAR.asStack(12));
        tile.toggleSorting();

        helper.succeedWhen(() -> {
            helper.assertTrue(
                    tile.getCultureMaturity() >= 90 && tile.isHighMaturityActive(),
                    "Expected high Culture Maturity >= 90, got " + tile.getCultureMaturity()
            );
            int producedInoculant = tile.getOutputFluidTank().getFluidAmount();
            helper.assertTrue(
                    producedInoculant >= 10_000,
                    "Expected >= 10000 mB Microbial Inoculant across 4 waves, got " + producedInoculant
            );
            int consumedWater = 20_000 - tile.getInputFluidTank().getFluidAmount();
            helper.assertTrue(
                    consumedWater < producedInoculant,
                    "Expected water consumed (" + consumedWater + ") < produced inoculant (" + producedInoculant + ") due to 25% maturity savings"
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void advancedHydroponicChamberTripleRackAndRecycle(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ADVANCED_HYDROPONIC_CHAMBER.get());
        TileEntityAdvancedHydroponicChamber tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        helper.assertBlockPresent(MekanismBlocks.BOUNDING_BLOCK.get(), CENTER_POS.above());
        injectEnergy(helper, level, absPos, 150_000);
        tile.getFluidTank().setStack(BioFluids.LIQUID_NPK.asStack(10_000));
        tile.getBulbSlot().setStack(BioItems.SPECTRUM_GROW_BULB_BASIC.asStack());
        tile.getSeedSlots().get(0).setStack(new ItemStack(Items.WHEAT_SEEDS, 1));
        tile.getSeedSlots().get(1).setStack(new ItemStack(Items.CARROT, 1));
        tile.getSeedSlots().get(2).setStack(new ItemStack(Items.POTATO, 1));

        helper.succeedWhen(() -> {
            int totalWheat = countSlotItems(tile.getOutputSlots(), Items.WHEAT);
            int totalCarrots = countSlotItems(tile.getOutputSlots(), Items.CARROT);
            int totalPotatoes = countSlotItems(tile.getOutputSlots(), Items.POTATO);
            helper.assertTrue(totalWheat >= 4 && totalCarrots >= 6 && totalPotatoes >= 6,
                    "Expected all 3 hydroponic lanes producing, got wheat=" + totalWheat + " carrot=" + totalCarrots + " potato=" + totalPotatoes);
            helper.assertTrue(
                    tile.getTotalRecycledCycles() >= 1,
                    "Expected >= 1 recycled fluid cycle (25% closed loop), got " + tile.getTotalRecycledCycles()
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void advancedNitrogenFixerTurboAndEnclosedIntake(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ADVANCED_NITROGEN_FIXER.get());
        TileEntityAdvancedNitrogenFixer tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        // Enclose all 4 horizontal faces with solid stone to confirm zero wall-occlusion penalty
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            helper.setBlock(CENTER_POS.relative(dir), Blocks.STONE.defaultBlockState());
        }
        helper.assertValueEqual(0, tile.getOpenSides(), "enclosedOpenSides");
        helper.assertValueEqual(100, tile.getAirEfficiencyPercent(), "enclosedMinimumEfficiency");

        injectEnergy(helper, level, absPos, 300_000);
        tile.getInputTank().setStack(MekanismChemicals.HYDROGEN.asStack(6_000L));

        helper.succeedWhen(() -> {
            ChemicalStack ammonia = tile.getOutputTank().getStack();
            helper.assertTrue(
                    ammonia.is(BioChemicals.AMMONIA.get()) && ammonia.getAmount() >= 1_600L,
                    "Expected >= 1600 mB Ammonia (8+ cycles) even enclosed, got " + ammonia
            );
            ItemStack compost = tile.getBonusOutputSlot().getStack();
            helper.assertTrue(
                    compost.is(BioItems.HUMIC_COMPOST.get()) && compost.getCount() >= 1,
                    "Expected >= 1 bonus Humic Compost every 8 cycles, got " + compost
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void eliteTierInstallerUpgradesAdvancedToElite(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ADVANCED_PYROLYTIC_RETORT.get());
        TileEntityAdvancedPyrolyticRetort advTile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 35_000);
        advTile.getInputSlots().get(0).setStack(new ItemStack(Items.OAK_LOG, 4));
        advTile.getInputSlots().get(1).setStack(new ItemStack(Items.OAK_LOG, 5));
        advTile.getInputSlots().get(2).setStack(new ItemStack(Items.OAK_LOG, 6));
        advTile.getFluidTank().setStack(BioFluids.WOOD_VINEGAR.asStack(2_500));
        advTile.getChemicalTank().setStack(BioChemicals.SYNGAS.asStack(3_000L));
        advTile.getHeatCapacitor().setHeat(97_500.0D);
        advTile.toggleSorting();

        ItemStack installer = new ItemStack(MekanismItems.ELITE_TIER_INSTALLER.get());
        Player mockPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        mockPlayer.setItemInHand(InteractionHand.MAIN_HAND, installer);
        installer.useOn(new UseOnContext(
                level,
                mockPlayer,
                InteractionHand.MAIN_HAND,
                installer,
                new BlockHitResult(Vec3.atCenterOf(absPos), Direction.NORTH, absPos, false)
        ));

        helper.succeedIf(() -> {
            helper.assertBlockPresent(BioBlocks.ELITE_PYROLYTIC_RETORT.get(), CENTER_POS);
            TileEntityElitePyrolyticRetort eliteTile = helper.getBlockEntity(CENTER_POS);
            helper.assertValueEqual(5, eliteTile.getLaneCount(), "eliteLanes");
            helper.assertValueEqual(2_500, eliteTile.getFluidTank().getFluidAmount(), "preservedFluidAmount");
            helper.assertValueEqual(3_000L, eliteTile.getChemicalTank().getStored(), "preservedChemicalAmount");
            int totalLogs = 0;
            for (int i = 0; i < eliteTile.getLaneCount(); i++) {
                totalLogs += eliteTile.getInputSlots().get(i).getStack().getCount();
            }
            helper.assertValueEqual(15, totalLogs, "preservedTotalLogsAcrossLanes");
            helper.assertTrue(eliteTile.isSorting(), "Expected Auto-Sort preserved after Elite upgrade");
            helper.assertTrue(eliteTile.getTemperature() > 550.0D, "Expected temperature preserved after Elite upgrade");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void elitePyrolyticRetortFiveLanesAndOverdrive(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ELITE_PYROLYTIC_RETORT.get());
        TileEntityElitePyrolyticRetort tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 200_000);
        tile.getHeatCapacitor().setHeat(200_000.0D);
        for (int i = 0; i < TileEntityElitePyrolyticRetort.LANES; i++) {
            tile.getInputSlots().get(i).setStack(new ItemStack(Items.OAK_LOG, 4));
        }

        helper.succeedWhen(() -> {
            for (int i = 0; i < TileEntityElitePyrolyticRetort.LANES; i++) {
                ItemStack out = tile.getOutputSlots().get(i).getStack();
                helper.assertTrue(
                        out.is(BioItems.ACTIVATED_BIOCHAR.get()) && out.getCount() >= 2,
                        "Expected >= 2 Activated Biochar in Elite lane " + i + ", got " + out
                );
            }
            helper.assertTrue(
                    tile.getFluidTank().getFluidAmount() >= 1_875,
                    "Expected >= 1875 mB Wood Vinegar (+50% Elite overdrive across 5 lanes), got " + tile.getFluidTank().getFluidAmount()
            );
            helper.assertTrue(
                    tile.getChemicalTank().getStored() >= 3_750L,
                    "Expected >= 3750 mB Syngas (+50% Elite overdrive across 5 lanes), got " + tile.getChemicalTank().getStored()
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void eliteMicrobialFermenterFiveLanesAndMaturity(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ELITE_MICROBIAL_FERMENTER.get());
        TileEntityEliteMicrobialFermenter tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        tile.getComponent().addUpgrades(Upgrade.SPEED, 8);
        tile.getComponent().addUpgrades(Upgrade.ENERGY, 8);
        injectEnergy(helper, level, absPos, 350_000);
        tile.getInputFluidTank().setStack(new FluidStack(Fluids.WATER, 25_000));
        tile.getPrimaryInputSlots().get(0).setStack(MekanismItems.BIO_FUEL.asStack(40));
        tile.getSecondaryInputSlots().get(0).setStack(BioItems.ACTIVATED_BIOCHAR.asStack(20));
        tile.toggleSorting();

        helper.succeedWhen(() -> {
            helper.assertTrue(
                    tile.getCultureMaturity() >= 80 && tile.isHighMaturityActive(),
                    "Expected Elite high maturity >= 80, got " + tile.getCultureMaturity()
            );
            int producedInoculant = tile.getOutputFluidTank().getFluidAmount();
            helper.assertTrue(
                    producedInoculant >= 15_000,
                    "Expected >= 15000 mB Microbial Inoculant across 5 Elite lanes, got " + producedInoculant
            );
            int consumedWater = 25_000 - tile.getInputFluidTank().getFluidAmount();
            helper.assertTrue(
                    consumedWater < producedInoculant,
                    "Expected water consumed (" + consumedWater + ") < produced inoculant (" + producedInoculant + ") via 40% maturity savings"
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void eliteHydroponicChamberFiveRacksAndRecycle(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ELITE_HYDROPONIC_CHAMBER.get());
        TileEntityEliteHydroponicChamber tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        helper.assertBlockPresent(MekanismBlocks.BOUNDING_BLOCK.get(), CENTER_POS.above());
        injectEnergy(helper, level, absPos, 350_000);
        tile.getFluidTank().setStack(BioFluids.LIQUID_NPK.asStack(10_000));
        tile.getBulbSlot().setStack(BioItems.SPECTRUM_GROW_BULB_BASIC.asStack());
        tile.getSeedSlots().get(0).setStack(new ItemStack(Items.WHEAT_SEEDS, 1));
        tile.getSeedSlots().get(1).setStack(new ItemStack(Items.CARROT, 1));
        tile.getSeedSlots().get(2).setStack(new ItemStack(Items.POTATO, 1));
        tile.getSeedSlots().get(3).setStack(new ItemStack(Items.BEETROOT_SEEDS, 1));
        tile.getSeedSlots().get(4).setStack(new ItemStack(Items.SUGAR_CANE, 1));

        helper.succeedWhen(() -> {
            int wheat = countSlotItems(tile.getOutputSlots(), Items.WHEAT);
            int carrots = countSlotItems(tile.getOutputSlots(), Items.CARROT);
            int potatoes = countSlotItems(tile.getOutputSlots(), Items.POTATO);
            int beetroots = countSlotItems(tile.getOutputSlots(), Items.BEETROOT);
            int cane = countSlotItems(tile.getOutputSlots(), Items.SUGAR_CANE);
            helper.assertTrue(
                    wheat >= 4 && carrots >= 6 && potatoes >= 6 && beetroots >= 4 && cane >= 6,
                    "Expected all 5 Elite hydroponic lanes producing"
            );
            helper.assertTrue(
                    tile.getTotalRecycledCycles() >= 2,
                    "Expected >= 2 recycled cycles (50% closed-loop recycle), got " + tile.getTotalRecycledCycles()
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void eliteNitrogenFixerFiveCoresAndFastCompost(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ELITE_NITROGEN_FIXER.get());
        TileEntityEliteNitrogenFixer tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            helper.setBlock(CENTER_POS.relative(dir), Blocks.STONE.defaultBlockState());
        }
        helper.assertValueEqual(0, tile.getOpenSides(), "eliteEnclosedOpenSides");
        helper.assertValueEqual(150, tile.getAirEfficiencyPercent(), "eliteEnclosedMinimumEfficiency");

        injectEnergy(helper, level, absPos, 500_000);
        tile.getInputTank().setStack(MekanismChemicals.HYDROGEN.asStack(6_000L));

        helper.succeedWhen(() -> {
            ChemicalStack ammonia = tile.getOutputTank().getStack();
            helper.assertTrue(
                    ammonia.is(BioChemicals.AMMONIA.get()) && ammonia.getAmount() >= 2_000L,
                    "Expected >= 2000 mB Ammonia across 5 Elite cores, got " + ammonia
            );
            ItemStack compost = tile.getBonusOutputSlot().getStack();
            helper.assertTrue(
                    compost.is(BioItems.HUMIC_COMPOST.get()) && compost.getCount() >= 2,
                    "Expected >= 2 bonus Humic Compost every 4 cycles, got " + compost
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void ultimateTierInstallerUpgradesEliteToUltimate(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ELITE_PYROLYTIC_RETORT.get());
        TileEntityElitePyrolyticRetort eliteTile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 45_000);
        for (int i = 0; i < TileEntityElitePyrolyticRetort.LANES; i++) {
            eliteTile.getInputSlots().get(i).setStack(new ItemStack(Items.OAK_LOG, 3 + i));
        }
        eliteTile.getFluidTank().setStack(BioFluids.WOOD_VINEGAR.asStack(3_000));
        eliteTile.getChemicalTank().setStack(BioChemicals.SYNGAS.asStack(4_000L));
        eliteTile.getHeatCapacitor().setHeat(130_000.0D);
        eliteTile.toggleSorting();

        ItemStack installer = new ItemStack(MekanismItems.ULTIMATE_TIER_INSTALLER.get());
        Player mockPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        mockPlayer.setItemInHand(InteractionHand.MAIN_HAND, installer);
        installer.useOn(new UseOnContext(
                level,
                mockPlayer,
                InteractionHand.MAIN_HAND,
                installer,
                new BlockHitResult(Vec3.atCenterOf(absPos), Direction.NORTH, absPos, false)
        ));

        helper.succeedIf(() -> {
            helper.assertBlockPresent(BioBlocks.ULTIMATE_PYROLYTIC_RETORT.get(), CENTER_POS);
            TileEntityUltimatePyrolyticRetort ultTile = helper.getBlockEntity(CENTER_POS);
            helper.assertValueEqual(7, ultTile.getLaneCount(), "ultimateLanes");
            helper.assertValueEqual(3_000, ultTile.getFluidTank().getFluidAmount(), "preservedFluidAmount");
            helper.assertValueEqual(4_000L, ultTile.getChemicalTank().getStored(), "preservedChemicalAmount");
            int totalLogs = 0;
            for (int i = 0; i < ultTile.getLaneCount(); i++) {
                totalLogs += ultTile.getInputSlots().get(i).getStack().getCount();
            }
            helper.assertValueEqual(25, totalLogs, "preservedTotalLogsAcrossLanes");
            helper.assertTrue(ultTile.isSorting(), "Expected Auto-Sort preserved after Ultimate upgrade");
            helper.assertTrue(ultTile.getTemperature() > 550.0D, "Expected temperature preserved after Ultimate upgrade");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void ultimatePyrolyticRetortSevenLanesAndHyperOverdrive(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ULTIMATE_PYROLYTIC_RETORT.get());
        TileEntityUltimatePyrolyticRetort tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        injectEnergy(helper, level, absPos, 350_000);
        tile.getHeatCapacitor().setHeat(300_000.0D);
        for (int i = 0; i < TileEntityUltimatePyrolyticRetort.LANES; i++) {
            tile.getInputSlots().get(i).setStack(new ItemStack(Items.OAK_LOG, 4));
        }

        helper.succeedWhen(() -> {
            for (int i = 0; i < TileEntityUltimatePyrolyticRetort.LANES; i++) {
                ItemStack out = tile.getOutputSlots().get(i).getStack();
                helper.assertTrue(
                        out.is(BioItems.ACTIVATED_BIOCHAR.get()) && out.getCount() >= 2,
                        "Expected >= 2 Activated Biochar in Ultimate lane " + i + ", got " + out
                );
            }
            helper.assertTrue(
                    tile.getFluidTank().getFluidAmount() >= 3_500,
                    "Expected >= 3500 mB Wood Vinegar (+100% Ultimate overdrive across 7 lanes), got " + tile.getFluidTank().getFluidAmount()
            );
            helper.assertTrue(
                    tile.getChemicalTank().getStored() >= 7_000L,
                    "Expected >= 7000 mB Syngas (+100% Ultimate overdrive across 7 lanes), got " + tile.getChemicalTank().getStored()
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void ultimateMicrobialFermenterSevenLanesAndSymbiosis(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ULTIMATE_MICROBIAL_FERMENTER.get());
        TileEntityUltimateMicrobialFermenter tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        tile.getComponent().addUpgrades(Upgrade.SPEED, 8);
        tile.getComponent().addUpgrades(Upgrade.ENERGY, 8);
        injectEnergy(helper, level, absPos, 500_000);
        tile.getInputFluidTank().setStack(new FluidStack(Fluids.WATER, 40_000));
        tile.getPrimaryInputSlots().get(0).setStack(MekanismItems.BIO_FUEL.asStack(56));
        tile.getSecondaryInputSlots().get(0).setStack(BioItems.ACTIVATED_BIOCHAR.asStack(28));
        tile.toggleSorting();

        helper.succeedWhen(() -> {
            helper.assertTrue(
                    tile.getCultureMaturity() >= 45 && tile.isHighMaturityActive(),
                    "Expected Ultimate high maturity >= 45, got " + tile.getCultureMaturity()
            );
            int producedInoculant = tile.getOutputFluidTank().getFluidAmount();
            helper.assertTrue(
                    producedInoculant >= 22_000,
                    "Expected >= 22000 mB Microbial Inoculant across 7 Ultimate lanes, got " + producedInoculant
            );
            int consumedWater = 40_000 - tile.getInputFluidTank().getFluidAmount();
            helper.assertTrue(
                    consumedWater < producedInoculant,
                    "Expected water consumed (" + consumedWater + ") < produced inoculant (" + producedInoculant + ") via 50% maturity savings"
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 450)
    public static void ultimateHydroponicChamberHeptaRackAndRecycle(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER.get());
        TileEntityUltimateHydroponicChamber tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        helper.assertBlockPresent(MekanismBlocks.BOUNDING_BLOCK.get(), CENTER_POS.above());
        injectEnergy(helper, level, absPos, 600_000);
        tile.getFluidTank().setStack(BioFluids.LIQUID_NPK.asStack(10_000));
        tile.getBulbSlot().setStack(BioItems.SPECTRUM_GROW_BULB_BASIC.asStack());
        tile.getSeedSlots().get(0).setStack(new ItemStack(Items.WHEAT_SEEDS, 1));
        tile.getSeedSlots().get(1).setStack(new ItemStack(Items.CARROT, 1));
        tile.getSeedSlots().get(2).setStack(new ItemStack(Items.POTATO, 1));
        tile.getSeedSlots().get(3).setStack(new ItemStack(Items.BEETROOT_SEEDS, 1));
        tile.getSeedSlots().get(4).setStack(new ItemStack(Items.SUGAR_CANE, 1));
        tile.getSeedSlots().get(5).setStack(new ItemStack(Items.BAMBOO, 1));
        tile.getSeedSlots().get(6).setStack(new ItemStack(Items.MELON_SEEDS, 1));

        helper.succeedWhen(() -> {
            int wheat = countSlotItems(tile.getOutputSlots(), Items.WHEAT);
            int carrots = countSlotItems(tile.getOutputSlots(), Items.CARROT);
            int potatoes = countSlotItems(tile.getOutputSlots(), Items.POTATO);
            int beetroots = countSlotItems(tile.getOutputSlots(), Items.BEETROOT);
            int cane = countSlotItems(tile.getOutputSlots(), Items.SUGAR_CANE);
            int bamboo = countSlotItems(tile.getOutputSlots(), Items.BAMBOO);
            int melons = countSlotItems(tile.getOutputSlots(), Items.MELON);
            helper.assertTrue(
                    wheat >= 4 && carrots >= 6 && potatoes >= 6 && beetroots >= 4 && cane >= 6 && bamboo >= 8 && melons >= 2,
                    "Expected all 7 Ultimate hydroponic lanes producing"
            );
            helper.assertTrue(
                    tile.getTotalRecycledCycles() >= 6,
                    "Expected >= 6 recycled cycles (75% closed-loop recycle), got " + tile.getTotalRecycledCycles()
            );
        });
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void ultimateNitrogenFixerSevenCoresAndBiCycleCompost(GameTestHelper helper) {
        BlockPos absPos = placeMachine(helper, CENTER_POS, BioBlocks.ULTIMATE_NITROGEN_FIXER.get());
        TileEntityUltimateNitrogenFixer tile = helper.getBlockEntity(CENTER_POS);
        ServerLevel level = helper.getLevel();

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            helper.setBlock(CENTER_POS.relative(dir), Blocks.STONE.defaultBlockState());
        }
        helper.assertValueEqual(0, tile.getOpenSides(), "ultimateEnclosedOpenSides");
        helper.assertValueEqual(200, tile.getAirEfficiencyPercent(), "ultimateEnclosedMinimumEfficiency");

        injectEnergy(helper, level, absPos, 800_000);
        tile.getInputTank().setStack(MekanismChemicals.HYDROGEN.asStack(10_000L));

        helper.succeedWhen(() -> {
            ChemicalStack ammonia = tile.getOutputTank().getStack();
            helper.assertTrue(
                    ammonia.is(BioChemicals.AMMONIA.get()) && ammonia.getAmount() >= 4_000L,
                    "Expected >= 4000 mB Ammonia across 7 Ultimate cores, got " + ammonia
            );
            ItemStack compost = tile.getBonusOutputSlot().getStack();
            helper.assertTrue(
                    compost.is(BioItems.HUMIC_COMPOST.get()) && compost.getCount() >= 4,
                    "Expected >= 4 bonus Humic Compost every 2 cycles, got " + compost
            );
        });
    }

    @GameTest(template = "empty")
    public static void tieredMachinesHaveNonFullShapesAndNoOcclusion(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(CENTER_POS);
        Block[] machines = new Block[] {
                BioBlocks.PYROLYTIC_RETORT.get(),
                BioBlocks.MICROBIAL_FERMENTER.get(),
                BioBlocks.NITROGEN_FIXER.get(),
                BioBlocks.ADVANCED_PYROLYTIC_RETORT.get(),
                BioBlocks.ELITE_PYROLYTIC_RETORT.get(),
                BioBlocks.ULTIMATE_PYROLYTIC_RETORT.get(),
                BioBlocks.ADVANCED_MICROBIAL_FERMENTER.get(),
                BioBlocks.ELITE_MICROBIAL_FERMENTER.get(),
                BioBlocks.ULTIMATE_MICROBIAL_FERMENTER.get(),
                BioBlocks.ADVANCED_NITROGEN_FIXER.get(),
                BioBlocks.ELITE_NITROGEN_FIXER.get(),
                BioBlocks.ULTIMATE_NITROGEN_FIXER.get()
        };
        for (Block block : machines) {
            helper.setBlock(CENTER_POS, block);
            BlockState state = level.getBlockState(absPos);
            helper.assertFalse(state.canOcclude(), "Expected noOcclusion on " + block);
            VoxelShape shape = state.getShape(level, absPos);
            helper.assertFalse(Shapes.block().equals(shape), "Expected non-full VoxelShape on " + block);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hydroponicBoundingCapabilityTopOnlyAndRotatedShape(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(CENTER_POS);
        placeMachine(helper, CENTER_POS, BioBlocks.HYDROPONIC_CHAMBER.get());
        BlockState state = level.getBlockState(absPos);
        VoxelShape shape = state.getShape(level, absPos);
        helper.assertFalse(Shapes.block().equals(shape), "Expected non-full VoxelShape on Hydroponic Chamber");

        BlockPos abovePos = absPos.above();
        helper.assertTrue(
                level.getCapability(Capabilities.FluidHandler.BLOCK, abovePos, Direction.UP) != null,
                "Expected FluidHandler capability on top of Hydroponic Chamber bounding block"
        );
        for (Direction side : new Direction[] { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN }) {
            helper.assertTrue(
                    level.getCapability(Capabilities.FluidHandler.BLOCK, abovePos, side) == null,
                    "Expected no FluidHandler capability on bounding side " + side
            );
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void eliteHydroponicUpgradesToUltimatePreservingBounding(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(CENTER_POS);
        placeMachine(helper, CENTER_POS, BioBlocks.ELITE_HYDROPONIC_CHAMBER.get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack installer = new ItemStack(MekanismItems.ULTIMATE_TIER_INSTALLER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, installer);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.NORTH, absPos, false);
        installer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

        helper.assertTrue(
                level.getBlockState(absPos).is(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER.get()),
                "Expected Elite Hydroponic Chamber to upgrade to Ultimate"
        );
        helper.assertTrue(
                level.getCapability(Capabilities.FluidHandler.BLOCK, absPos.above(), Direction.UP) != null,
                "Expected bounding block top capability preserved after upgrade"
        );
        helper.succeed();
    }

    private static int countSlotItems(java.util.List<? extends mekanism.api.inventory.IInventorySlot> slots, Item item) {
        int total = 0;
        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i).getStack();
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
