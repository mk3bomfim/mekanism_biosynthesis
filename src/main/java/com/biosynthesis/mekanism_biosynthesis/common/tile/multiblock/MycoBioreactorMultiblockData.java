package com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlockTypes;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.datagen.BioTagProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.radiation.IRadiationManager;
import mekanism.api.radiation.IRadiationSource;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.lib.multiblock.IValveHandler;
import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.registries.MekanismItems;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector3f;

/**
 * Shared multiblock state, tick processor, visual client sync, and particle choreography
 * for the Myco-Bioreactor (3x3x3 to 7x7x7).
 *
 * Syncs fluids, floating Pressure-Chamber-style items, intake valve positions,
 * post-construction growth state, and batch completion bursts without requiring the GUI to be open.
 */
public class MycoBioreactorMultiblockData extends MultiblockData implements IValveHandler {

    public static final int BASE_TICKS_REQUIRED = 100;
    public static final int CAPACITY_PER_INTERIOR_BLOCK = 16_000;
    public static final int FORMATION_ANIMATION_TICKS = 45;

    // Mode A (Bio-Synthesis) constants per operation
    public static final int MODE_A_INOCULANT_MB = 500;
    public static final int MODE_A_VINEGAR_MB = 250;
    public static final int MODE_A_SUBSTRATE_COUNT = 2;
    public static final int MODE_A_FIBER_OUTPUT = 2;
    public static final int MODE_A_RESIN_OUTPUT_MB = 500;

    // Mode B (Myco-Remediation) constants per operation
    public static final long MODE_B_WASTE_MB = 100L;
    public static final double MODE_B_AMBIENT_RAD_SV = 0.5D;
    public static final int MODE_B_BIOCHAR_COUNT = 2;
    public static final int MODE_B_INOCULANT_MB = 250;
    public static final int MODE_B_ASH_OUTPUT = 1;

    // NBT sync keys
    private static final String NBT_MODE = "bioreactorMode";
    private static final String NBT_PROGRESS = "progress";
    private static final String NBT_ACTIVE = "active";
    private static final String NBT_FORMATION_ID = "formationId";
    private static final String NBT_BATCH_COUNTER = "batchCounter";
    private static final String NBT_RAD_INTENSITY = "radIntensity";
    private static final String NBT_WASTE_STORED = "wasteStored";
    private static final String NBT_INTAKE_VALVES = "intakeValves";
    private static final String NBT_VISUAL_INOCULANT = "visInoculant";
    private static final String NBT_VISUAL_VINEGAR = "visVinegar";
    private static final String NBT_VISUAL_RESIN = "visResin";
    private static final String NBT_VISUAL_INPUT = "visInput";
    private static final String NBT_VISUAL_OUTPUT = "visOutput";

    // Particle palettes matching the Concept Sheet
    private static final DustParticleOptions PARTICLE_MYCELIUM_SPORE =
            new DustParticleOptions(new Vector3f(0.18F, 0.96F, 0.62F), 0.85F);
    private static final DustParticleOptions PARTICLE_RESIN_DROPLET =
            new DustParticleOptions(new Vector3f(0.76F, 0.94F, 0.18F), 1.05F);
    private static final DustParticleOptions PARTICLE_EMERALD_SCRUB =
            new DustParticleOptions(new Vector3f(0.08F, 0.98F, 0.48F), 0.90F);
    private static final DustColorTransitionOptions PARTICLE_RADIATION_DRAW =
            new DustColorTransitionOptions(
                    new Vector3f(0.95F, 0.72F, 0.14F), // Radioactive amber outside the valve
                    new Vector3f(0.12F, 0.96F, 0.52F), // Scrubbed emerald as it enters the valve
                    0.95F
            );

    /**
     * Server-safe bridge for client-side dynamic audio.
     * Assigned during FMLClientSetupEvent by BioBioreactorClientAudio.register().
     */
    private static BiConsumer<Level, MycoBioreactorMultiblockData> clientAudioHook = (level, data) -> {};

    public static void setClientAudioHook(BiConsumer<Level, MycoBioreactorMultiblockData> hook) {
        clientAudioHook = hook != null ? hook : (level, data) -> {};
    }

    public enum BioreactorMode {
        BIO_SYNTHESIS,
        MYCO_REMEDIATION
    }

    @ContainerSync
    public final IExtendedFluidTank inputInoculantTank;
    @ContainerSync
    public final IExtendedFluidTank inputVinegarTank;
    @ContainerSync
    public final IExtendedFluidTank outputBioResinTank;
    @ContainerSync
    public final IChemicalTank wasteChemicalTank;
    public final InputInventorySlot inputSlot;
    public final OutputInventorySlot outputSlot;
    @ContainerSync
    public final VariableCapacityEnergyContainer energyContainer;

    private final List<BlockPos> intakeValvePositions = new ArrayList<>();
    private BioreactorMode mode = BioreactorMode.BIO_SYNTHESIS;
    private int operatingTicks;
    private boolean active;
    private boolean redstoneEnabled = true;
    private int lastBatchOps;
    public float prevScale;

    // Server-to-client visual synchronization state
    private boolean visualDirty = true;
    private int visualSyncCooldown = 0;
    private int formationId = 0;
    private int batchCounter = 0;
    private float ambientRadiationIntensity = 0.0F;

    // Dedicated client-side visual mirrors (never conflict with GUI @ContainerSync)
    private FluidStack clientInoculantFluid = FluidStack.EMPTY;
    private FluidStack clientVinegarFluid = FluidStack.EMPTY;
    private FluidStack clientBioResinFluid = FluidStack.EMPTY;
    private long clientWasteStored = 0L;
    private ItemStack clientInputStack = ItemStack.EMPTY;
    private ItemStack clientOutputStack = ItemStack.EMPTY;

    // Client-side animation & feedback trackers
    private int lastHandledFormationId = -1;
    private int lastHandledBatchCounter = -1;
    private BioreactorMode lastHandledMode = BioreactorMode.BIO_SYNTHESIS;
    private int formationAnimTick = FORMATION_ANIMATION_TICKS;
    private float formationProgress = 1.0F;
    private float prevFormationProgress = 1.0F;
    private float modeBlend = 0.0F; // 0.0 = Mode A (Synthesis), 1.0 = Mode B (Remediation)
    private float prevModeBlend = 0.0F;
    private float smoothFluidScale = 0.0F;
    private float prevSmoothFluidScale = 0.0F;
    private float batchPulse = 0.0F;
    private float prevBatchPulse = 0.0F;
    private boolean pendingFormationSound = false;
    private boolean pendingModeSwitchSound = false;
    private boolean pendingBatchSound = false;
    private int clientTickCounter = 0;

    public MycoBioreactorMultiblockData(TileEntityBioreactorCasing tile) {
        super(tile);
        IContentsListener baseListener = createSaveAndComparator();
        IContentsListener listener = () -> {
            baseListener.onContentsChanged();
            this.visualDirty = true;
        };

        inputInoculantTank = VariableCapacityFluidTank.input(
                this,
                this::getFluidTankCapacity,
                fluid -> fluid.getFluid().isSame(BioFluids.MICROBIAL_INOCULANT.get()),
                listener
        );
        inputVinegarTank = VariableCapacityFluidTank.input(
                this,
                this::getFluidTankCapacity,
                fluid -> fluid.getFluid().isSame(BioFluids.WOOD_VINEGAR.get()),
                listener
        );
        outputBioResinTank = VariableCapacityFluidTank.output(
                this,
                this::getFluidTankCapacity,
                fluid -> fluid.getFluid().isSame(BioFluids.BIO_RESIN.get()),
                listener
        );
        fluidTanks.add(inputInoculantTank);
        fluidTanks.add(inputVinegarTank);
        fluidTanks.add(outputBioResinTank);

        wasteChemicalTank = VariableCapacityChemicalTank.input(
                this,
                this::getChemicalTankCapacity,
                chem -> chem.is(MekanismChemicals.SPENT_NUCLEAR_WASTE.get()),
                ChemicalAttributeValidator.ALWAYS_ALLOW,
                listener
        );
        chemicalTanks.add(wasteChemicalTank);

        inputSlot = InputInventorySlot.at(
                stack -> stack.is(BioTagProvider.BIOREACTOR_SUBSTRATES) || stack.is(BioItems.ACTIVATED_BIOCHAR.get()),
                listener,
                28,
                49
        );
        outputSlot = OutputInventorySlot.at(listener, 111, 27);
        inventorySlots.add(inputSlot);
        inventorySlots.add(outputSlot);

        energyContainer = VariableCapacityEnergyContainer.input(this::getEnergyCapacity, listener);
        energyContainers.add(energyContainer);
    }

    @Override
    public void onCreated(Level world) {
        super.onCreated(world);
        intakeValvePositions.clear();
        for (ValveData valve : valves) {
            if (world.getBlockEntity(valve.location) instanceof TileEntityBioreactorIntakeValve) {
                intakeValvePositions.add(valve.location);
            }
        }
        if (!isRemote()) {
            formationId++;
            visualDirty = true;
            visualSyncCooldown = 0;
        }
    }

    public int getInteriorVolume() {
        int innerX = Math.max(1, length() - 2);
        int innerY = Math.max(1, height() - 2);
        int innerZ = Math.max(1, width() - 2);
        return innerX * innerY * innerZ;
    }

    public int getFluidTankCapacity() {
        return getInteriorVolume() * CAPACITY_PER_INTERIOR_BLOCK;
    }

    public long getChemicalTankCapacity() {
        return (long) getInteriorVolume() * CAPACITY_PER_INTERIOR_BLOCK;
    }

    public long getEnergyCapacity() {
        return Math.max(128_000L, BioBlockTypes.feToJoules((long) getInteriorVolume() * 32_000L));
    }

    public int getParallelOperations() {
        return getInteriorVolume() / 2 + 1;
    }

    public boolean hasIntakeValve() {
        return !intakeValvePositions.isEmpty();
    }

    public List<BlockPos> getIntakeValvePositions() {
        return Collections.unmodifiableList(intakeValvePositions);
    }

    public BioreactorMode getMode() {
        return mode;
    }

    public void setMode(BioreactorMode mode) {
        if (mode != null && this.mode != mode) {
            this.mode = mode;
            this.operatingTicks = 0;
            this.visualDirty = true;
            markDirty();
        }
    }

    public void toggleMode() {
        setMode(mode == BioreactorMode.BIO_SYNTHESIS ? BioreactorMode.MYCO_REMEDIATION : BioreactorMode.BIO_SYNTHESIS);
    }

    public int getOperatingTicks() {
        return operatingTicks;
    }

    public void setOperatingTicks(int operatingTicks) {
        this.operatingTicks = Math.max(0, operatingTicks);
    }

    public double getScaledProgress() {
        return BASE_TICKS_REQUIRED <= 0 ? 0.0D : Math.min(1.0D, (double) operatingTicks / BASE_TICKS_REQUIRED);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setRedstoneEnabled(boolean redstoneEnabled) {
        this.redstoneEnabled = redstoneEnabled;
    }

    public int getLastBatchOps() {
        return lastBatchOps;
    }

    public float getAmbientRadiationIntensity() {
        return ambientRadiationIntensity;
    }

    // --- Visual Accessors for RenderMycoBioreactor & Client Audio ---

    public FluidStack getVisualInoculantFluid() {
        return isRemote() ? clientInoculantFluid : inputInoculantTank.getFluid();
    }

    public FluidStack getVisualVinegarFluid() {
        return isRemote() ? clientVinegarFluid : inputVinegarTank.getFluid();
    }

    public FluidStack getVisualBioResinFluid() {
        return isRemote() ? clientBioResinFluid : outputBioResinTank.getFluid();
    }

    public long getVisualWasteStored() {
        return isRemote() ? clientWasteStored : wasteChemicalTank.getStored();
    }

    public ItemStack getVisualInputStack() {
        return isRemote() ? clientInputStack : inputSlot.getStack();
    }

    public ItemStack getVisualOutputStack() {
        return isRemote() ? clientOutputStack : outputSlot.getStack();
    }

    /**
     * Smooth ease-out formation growth factor in [0.0, 1.0].
     */
    public float getFormationProgress(float partialTick) {
        float linear = Mth.lerp(partialTick, prevFormationProgress, formationProgress);
        float inv = 1.0F - Mth.clamp(linear, 0.0F, 1.0F);
        return 1.0F - inv * inv * inv;
    }

    /**
     * Smooth transition between Mode A (0.0) and Mode B (1.0).
     */
    public float getModeBlend(float partialTick) {
        return Mth.lerp(partialTick, prevModeBlend, modeBlend);
    }

    /**
     * Smoothly interpolated total fluid fill ratio in [0.0, 1.0].
     */
    public float getSmoothFluidScale(float partialTick) {
        return Mth.lerp(partialTick, prevSmoothFluidScale, smoothFluidScale);
    }

    /**
     * Decaying glow pulse [0.0, 1.0] triggered whenever a recipe batch finishes.
     */
    public float getBatchPulse(float partialTick) {
        return Mth.lerp(partialTick, prevBatchPulse, batchPulse);
    }

    public boolean consumePendingFormationSound() {
        boolean v = pendingFormationSound;
        pendingFormationSound = false;
        return v;
    }

    public boolean consumePendingModeSwitchSound() {
        boolean v = pendingModeSwitchSound;
        pendingModeSwitchSound = false;
        return v;
    }

    public boolean consumePendingBatchSound() {
        boolean v = pendingBatchSound;
        pendingBatchSound = false;
        return v;
    }

    /**
     * Selects the primary fluid stack to sample sprite and base tint from.
     */
    public FluidStack getPrimaryVisualFluid() {
        FluidStack resin = getVisualBioResinFluid();
        FluidStack inoculant = getVisualInoculantFluid();
        FluidStack vinegar = getVisualVinegarFluid();

        if (mode == BioreactorMode.BIO_SYNTHESIS && !resin.isEmpty() && resin.getAmount() >= inoculant.getAmount() / 2) {
            return resin;
        }
        if (!inoculant.isEmpty()) {
            return inoculant;
        }
        if (!resin.isEmpty()) {
            return resin;
        }
        if (!vinegar.isEmpty()) {
            return vinegar;
        }
        if (getVisualWasteStored() > 0L) {
            return BioFluids.MICROBIAL_INOCULANT.asStack(1);
        }
        return FluidStack.EMPTY;
    }

    /**
     * Computes target fluid fill level across all internal tanks (0.0 to 1.0).
     */
    public float computeTargetFluidScale() {
        int cap = Math.max(1, getFluidTankCapacity());
        long totalFluid = (long) getVisualInoculantFluid().getAmount()
                + (long) getVisualVinegarFluid().getAmount()
                + (long) getVisualBioResinFluid().getAmount();
        long waste = getVisualWasteStored();
        double ratio = (double) (totalFluid + waste) / (double) (cap * 2L);
        if (totalFluid > 0L || waste > 0L) {
            return Mth.clamp((float) Math.max(0.08D, ratio), 0.0F, 1.0F);
        }
        return 0.0F;
    }

    @Override
    public boolean tick(Level world) {
        boolean needsUpdate = super.tick(world);
        if (isRemote()) {
            return needsUpdate;
        }

        if (visualSyncCooldown > 0) {
            visualSyncCooldown--;
        }

        if (!redstoneEnabled) {
            if (active) {
                active = false;
                needsUpdate = true;
            }
            ambientRadiationIntensity = 0.0F;
            return flushVisualSync(needsUpdate);
        }

        int batchOps = computeExecutableBatch(world);
        lastBatchOps = batchOps;

        // Track ambient radiation scrubbing intensity for Mode B intake valve glow & suction
        float targetRadIntensity = 0.0F;
        if (mode == BioreactorMode.MYCO_REMEDIATION && hasIntakeValve() && batchOps > 0) {
            boolean usingWaste = wasteChemicalTank.getStored() >= MODE_B_WASTE_MB;
            targetRadIntensity = usingWaste ? 0.55F : 1.0F;
        } else if (mode == BioreactorMode.MYCO_REMEDIATION && hasIntakeValve() && computeAmbientRadiationOps(world) > 0) {
            targetRadIntensity = 0.35F;
        }
        if (Math.abs(targetRadIntensity - ambientRadiationIntensity) > 0.08F) {
            ambientRadiationIntensity = targetRadIntensity;
            visualDirty = true;
        }

        if (batchOps <= 0) {
            if (operatingTicks > 0) {
                operatingTicks = 0;
            }
            if (active) {
                active = false;
                needsUpdate = true;
            }
            return flushVisualSync(needsUpdate);
        }

        long baseFePerOp = mode == BioreactorMode.BIO_SYNTHESIS
                ? BioConfig.getInt(BioConfig.BIOREACTOR_MODE_A_FE_PER_TICK)
                : BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK);
        long joulesPerTick = BioBlockTypes.feToJoules(baseFePerOp * batchOps);
        if (energyContainer.extract(joulesPerTick, Action.SIMULATE, AutomationType.INTERNAL) < joulesPerTick) {
            if (active) {
                active = false;
                needsUpdate = true;
            }
            return flushVisualSync(needsUpdate);
        }

        energyContainer.extract(joulesPerTick, Action.EXECUTE, AutomationType.INTERNAL);
        if (!active) {
            active = true;
            needsUpdate = true;
        }

        operatingTicks++;
        if (operatingTicks >= BASE_TICKS_REQUIRED) {
            executeBatch(world, batchOps);
            operatingTicks = 0;
            batchCounter++;
            visualDirty = true;
            needsUpdate = true;
        }

        return flushVisualSync(needsUpdate);
    }

    private boolean flushVisualSync(boolean needsUpdate) {
        if (needsUpdate) {
            visualDirty = false;
            visualSyncCooldown = 4;
            return true;
        }
        if (visualDirty && visualSyncCooldown <= 0) {
            visualDirty = false;
            visualSyncCooldown = 5;
            return true;
        }
        return false;
    }

    /**
     * Runs on the client every tick via TileEntityBioreactorCasing.onUpdateClient().
     * Handles post-construction growth, smooth fluid/mode interpolation, particle choreography,
     * and invokes the client audio hook.
     */
    public void tickClient(Level level) {
        if (!isFormed() || getMinPos() == null || getMaxPos() == null) {
            return;
        }
        clientTickCounter++;

        // 1. Formation growth progression
        prevFormationProgress = formationProgress;
        if (formationAnimTick < FORMATION_ANIMATION_TICKS) {
            formationAnimTick++;
            formationProgress = (float) formationAnimTick / (float) FORMATION_ANIMATION_TICKS;
            spawnFormationParticles(level);
        } else {
            formationProgress = 1.0F;
        }

        // 2. Smooth Mode A <-> Mode B blend
        prevModeBlend = modeBlend;
        float targetModeBlend = mode == BioreactorMode.MYCO_REMEDIATION ? 1.0F : 0.0F;
        modeBlend += (targetModeBlend - modeBlend) * 0.09F;
        if (Math.abs(targetModeBlend - modeBlend) < 0.002F) {
            modeBlend = targetModeBlend;
        }

        // 3. Smooth fluid level interpolation
        prevSmoothFluidScale = smoothFluidScale;
        float targetFluid = computeTargetFluidScale();
        smoothFluidScale += (targetFluid - smoothFluidScale) * 0.12F;
        if (Math.abs(targetFluid - smoothFluidScale) < 0.001F) {
            smoothFluidScale = targetFluid;
        }

        // 4. Decaying batch completion glow pulse
        prevBatchPulse = batchPulse;
        if (batchPulse > 0.0F) {
            batchPulse = Math.max(0.0F, batchPulse - 0.055F);
        }

        // 5. Continuous atmospheric particles per mode
        spawnInteriorActivityParticles(level);
        if (mode == BioreactorMode.MYCO_REMEDIATION) {
            spawnIntakeRadiationParticles(level);
        }

        // 6. Spatial dynamic sound controller (client-only bridge)
        clientAudioHook.accept(level, this);
    }

    private void spawnFormationParticles(Level level) {
        BlockPos min = getMinPos();
        BlockPos max = getMaxPos();
        if (min == null || max == null) {
            return;
        }
        RandomSource rand = level.random;

        // First 16 ticks: glowing bio-seal trace along the 12 outer edges of the casing
        if (formationAnimTick <= 16) {
            double minX = min.getX();
            double minY = min.getY();
            double minZ = min.getZ();
            double maxX = max.getX() + 1.0D;
            double maxY = max.getY() + 1.0D;
            double maxZ = max.getZ() + 1.0D;

            int samples = 6 + (length() + height() + width()) / 3;
            for (int i = 0; i < samples; i++) {
                double t = rand.nextDouble();
                int edge = rand.nextInt(12);
                double px;
                double py;
                double pz;
                if (edge < 4) {
                    px = Mth.lerp(t, minX, maxX);
                    py = (edge % 2 == 0) ? minY : maxY;
                    pz = (edge < 2) ? minZ : maxZ;
                } else if (edge < 8) {
                    int e = edge - 4;
                    px = (e % 2 == 0) ? minX : maxX;
                    py = Mth.lerp(t, minY, maxY);
                    pz = (e < 2) ? minZ : maxZ;
                } else {
                    int e = edge - 8;
                    px = (e % 2 == 0) ? minX : maxX;
                    py = (e < 2) ? minY : maxY;
                    pz = Mth.lerp(t, minZ, maxZ);
                }
                level.addParticle(PARTICLE_MYCELIUM_SPORE, px, py, pz, 0.0D, 0.015D, 0.0D);
            }
        }

        // Interior upward spore bloom as mycelium grows from the floor
        if (formationAnimTick % 2 == 0) {
            double innerMinX = min.getX() + 1.15D;
            double innerMaxX = max.getX() - 0.15D;
            double innerMinY = min.getY() + 1.1D;
            double innerMinZ = min.getZ() + 1.15D;
            double innerMaxZ = max.getZ() - 0.15D;

            int spores = Math.max(2, getInteriorVolume() / 6);
            for (int i = 0; i < spores; i++) {
                double sx = Mth.lerp(rand.nextDouble(), innerMinX, innerMaxX);
                double sz = Mth.lerp(rand.nextDouble(), innerMinZ, innerMaxZ);
                level.addParticle(
                        rand.nextBoolean() ? PARTICLE_MYCELIUM_SPORE : ParticleTypes.GLOW,
                        sx,
                        innerMinY + rand.nextDouble() * 0.4D,
                        sz,
                        (rand.nextDouble() - 0.5D) * 0.02D,
                        0.04D + rand.nextDouble() * 0.04D,
                        (rand.nextDouble() - 0.5D) * 0.02D
                );
            }
        }
    }

    private void spawnInteriorActivityParticles(Level level) {
        BlockPos min = getMinPos();
        BlockPos max = getMaxPos();
        if (min == null || max == null) {
            return;
        }
        RandomSource rand = level.random;
        double innerMinX = min.getX() + 1.15D;
        double innerMaxX = max.getX() - 0.15D;
        double innerMinY = min.getY() + 1.15D;
        double innerHeight = Math.max(0.5D, (height() - 2) - 0.3D);
        double innerMinZ = min.getZ() + 1.15D;
        double innerMaxZ = max.getZ() - 0.15D;

        if (mode == BioreactorMode.BIO_SYNTHESIS) {
            // Mode A: Glowing Bio-Resin droplets & bubbles rising through the fluid
            if (active && clientTickCounter % 3 == 0) {
                int count = Math.min(4, 1 + getInteriorVolume() / 16);
                for (int i = 0; i < count; i++) {
                    double px = Mth.lerp(rand.nextDouble(), innerMinX, innerMaxX);
                    double py = innerMinY + rand.nextDouble() * innerHeight * Math.max(0.25D, smoothFluidScale);
                    double pz = Mth.lerp(rand.nextDouble(), innerMinZ, innerMaxZ);
                    level.addParticle(PARTICLE_RESIN_DROPLET, px, py, pz, 0.0D, 0.025D, 0.0D);
                }
            }
            if (smoothFluidScale > 0.12F && clientTickCounter % 7 == 0) {
                double px = Mth.lerp(rand.nextDouble(), innerMinX, innerMaxX);
                double pz = Mth.lerp(rand.nextDouble(), innerMinZ, innerMaxZ);
                level.addParticle(PARTICLE_MYCELIUM_SPORE, px, innerMinY + 0.15D, pz, 0.0D, 0.03D, 0.0D);
            }
        } else {
            // Mode B: Neutralized Ash flakes gently settling onto the recovery trays
            if (active && clientTickCounter % 4 == 0) {
                double px = Mth.lerp(rand.nextDouble(), innerMinX, innerMaxX);
                double py = innerMinY + innerHeight * 0.75D;
                double pz = Mth.lerp(rand.nextDouble(), innerMinZ, innerMaxZ);
                level.addParticle(ParticleTypes.ASH, px, py, pz, 0.0D, -0.025D, 0.0D);
            }
        }

        // Batch completion burst
        if (batchPulse > 0.85F) {
            double cx = (innerMinX + innerMaxX) * 0.5D;
            double cy = innerMinY + innerHeight * 0.45D;
            double cz = (innerMinZ + innerMaxZ) * 0.5D;
            for (int i = 0; i < 6; i++) {
                double vx = (rand.nextDouble() - 0.5D) * 0.06D;
                double vy = 0.02D + rand.nextDouble() * 0.04D;
                double vz = (rand.nextDouble() - 0.5D) * 0.06D;
                level.addParticle(
                        mode == BioreactorMode.BIO_SYNTHESIS ? PARTICLE_RESIN_DROPLET : PARTICLE_EMERALD_SCRUB,
                        cx, cy, cz, vx, vy, vz
                );
            }
        }
    }

    /**
     * Spawns Concept Sheet Diagram B effect:
     * "Intake Valve ambient radiation draw" + "emerald radiation scrubbing glow".
     */
    private void spawnIntakeRadiationParticles(Level level) {
        if (intakeValvePositions.isEmpty()) {
            return;
        }
        float intensity = active ? Math.max(0.5F, ambientRadiationIntensity) : ambientRadiationIntensity;
        if (intensity <= 0.05F) {
            return;
        }
        BlockPos min = getMinPos();
        BlockPos max = getMaxPos();
        if (min == null || max == null) {
            return;
        }
        RandomSource rand = level.random;
        int interval = intensity > 0.7F ? 2 : 5;
        if (clientTickCounter % interval != 0) {
            return;
        }

        for (BlockPos valvePos : intakeValvePositions) {
            Direction outward = findOutwardFace(valvePos, min, max);
            if (outward == null) {
                continue;
            }
            double faceX = valvePos.getX() + 0.5D + outward.getStepX() * 0.55D;
            double faceY = valvePos.getY() + 0.5D + outward.getStepY() * 0.55D;
            double faceZ = valvePos.getZ() + 0.5D + outward.getStepZ() * 0.55D;

            // 1. Emerald scrubbing glint on the valve face
            level.addParticle(
                    PARTICLE_EMERALD_SCRUB,
                    faceX + (rand.nextDouble() - 0.5D) * 0.35D,
                    faceY + (rand.nextDouble() - 0.5D) * 0.35D,
                    faceZ + (rand.nextDouble() - 0.5D) * 0.35D,
                    -outward.getStepX() * 0.015D,
                    -outward.getStepY() * 0.015D,
                    -outward.getStepZ() * 0.015D
            );

            // 2. Ambient radiation streams drawn inward from 1.6 to 3.4 blocks away
            int streams = intensity > 0.7F ? 2 : 1;
            for (int s = 0; s < streams; s++) {
                double dist = 1.6D + rand.nextDouble() * 1.8D;
                double spreadA = (rand.nextDouble() - 0.5D) * 1.4D;
                double spreadB = (rand.nextDouble() - 0.5D) * 1.4D;

                double startX = faceX + outward.getStepX() * dist + (outward.getAxis() == Direction.Axis.X ? 0.0D : spreadA);
                double startY = faceY + outward.getStepY() * dist + (outward.getAxis() == Direction.Axis.Y ? 0.0D : spreadB);
                double startZ = faceZ + outward.getStepZ() * dist + (outward.getAxis() == Direction.Axis.Z ? 0.0D : spreadA);

                // Velocity pulls straight toward the intake valve aperture
                double speed = 0.09D + 0.05D * intensity;
                double vx = (faceX - startX) * speed;
                double vy = (faceY - startY) * speed;
                double vz = (faceZ - startZ) * speed;

                level.addParticle(PARTICLE_RADIATION_DRAW, startX, startY, startZ, vx, vy, vz);
            }
        }
    }

    /**
     * Determines which exterior face of the cuboid an intake valve lies on.
     */
    public static Direction findOutwardFace(BlockPos valvePos, BlockPos min, BlockPos max) {
        if (valvePos.getX() == min.getX()) return Direction.WEST;
        if (valvePos.getX() == max.getX()) return Direction.EAST;
        if (valvePos.getZ() == min.getZ()) return Direction.NORTH;
        if (valvePos.getZ() == max.getZ()) return Direction.SOUTH;
        if (valvePos.getY() == max.getY()) return Direction.UP;
        if (valvePos.getY() == min.getY()) return Direction.DOWN;
        return null;
    }

    private int computeExecutableBatch(Level world) {
        int maxParallel = getParallelOperations();
        if (maxParallel <= 0) {
            return 0;
        }

        if (mode == BioreactorMode.BIO_SYNTHESIS) {
            ItemStack inStack = inputSlot.getStack();
            if (inStack.isEmpty() || !inStack.is(BioTagProvider.BIOREACTOR_SUBSTRATES)) {
                return 0;
            }
            int byItems = inStack.getCount() / MODE_A_SUBSTRATE_COUNT;
            int byInoculant = inputInoculantTank.getFluidAmount() / MODE_A_INOCULANT_MB;
            int byVinegar = inputVinegarTank.getFluidAmount() / MODE_A_VINEGAR_MB;
            int byFluidOut = outputBioResinTank.getNeeded() / MODE_A_RESIN_OUTPUT_MB;
            int byItemOut = availableItemOutputSpace(BioItems.MYCELIAL_FIBER.asStack()) / MODE_A_FIBER_OUTPUT;
            int byEnergy = computeEnergySupportedOps(BioConfig.getInt(BioConfig.BIOREACTOR_MODE_A_FE_PER_TICK));
            return Math.min(maxParallel, Math.min(Math.min(byItems, byEnergy), Math.min(Math.min(byInoculant, byVinegar), Math.min(byFluidOut, byItemOut))));
        }

        // Mode B: Myco-Remediation
        ItemStack inStack = inputSlot.getStack();
        ItemStack outTemplate = resolveModeBOutput(inStack);
        if (inStack.isEmpty() || outTemplate.isEmpty()) {
            return 0;
        }
        int byBiochar = inStack.getCount() / MODE_B_BIOCHAR_COUNT;
        int byInoculant = inputInoculantTank.getFluidAmount() / MODE_B_INOCULANT_MB;
        int byItemOut = availableItemOutputSpace(outTemplate) / outTemplate.getCount();
        int byWasteTank = (int) Math.min(Integer.MAX_VALUE, wasteChemicalTank.getStored() / MODE_B_WASTE_MB);
        int byAmbientRad = byWasteTank > 0 ? 0 : computeAmbientRadiationOps(world);
        int byRadSource = Math.max(byWasteTank, byAmbientRad);
        int byEnergy = computeEnergySupportedOps(BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK));
        return Math.min(maxParallel, Math.min(Math.min(byBiochar, byEnergy), Math.min(Math.min(byInoculant, byRadSource), byItemOut)));
    }

    private int computeEnergySupportedOps(long fePerOp) {
        long joulesPerOp = BioBlockTypes.feToJoules(Math.max(1L, fePerOp));
        long stored = energyContainer.getEnergy();
        if (stored < joulesPerOp) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, stored / joulesPerOp);
    }

    private int availableItemOutputSpace(ItemStack template) {
        ItemStack current = outputSlot.getStack();
        int limit = Math.min(template.getMaxStackSize(), outputSlot.getLimit(template));
        if (current.isEmpty()) {
            return limit;
        }
        if (!ItemStack.isSameItemSameComponents(current, template)) {
            return 0;
        }
        return Math.max(0, limit - current.getCount());
    }

    private int computeAmbientRadiationOps(Level world) {
        if (!hasIntakeValve() || !IRadiationManager.INSTANCE.isRadiationEnabled()) {
            return 0;
        }
        double totalAmbient = 0.0D;
        BlockPos samplePos = intakeValvePositions.getFirst();
        ChunkPos center = new ChunkPos(samplePos);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                List<IRadiationSource> sources = IRadiationManager.INSTANCE.getRadiationSources(world, center.x + dx, center.z + dz);
                for (int i = 0, size = sources.size(); i < size; i++) {
                    totalAmbient += sources.get(i).getMagnitude();
                }
            }
        }
        if (totalAmbient < MODE_B_AMBIENT_RAD_SV) {
            double pointLevel = IRadiationManager.INSTANCE.getRadiationLevel(world, samplePos);
            totalAmbient = Math.max(totalAmbient, pointLevel);
        }
        return (int) Math.floor((totalAmbient + 1.0E-6D) / MODE_B_AMBIENT_RAD_SV);
    }

    private void executeBatch(Level world, int batchOps) {
        if (mode == BioreactorMode.BIO_SYNTHESIS) {
            inputSlot.extractItem(MODE_A_SUBSTRATE_COUNT * batchOps, Action.EXECUTE, AutomationType.INTERNAL);
            inputInoculantTank.extract(MODE_A_INOCULANT_MB * batchOps, Action.EXECUTE, AutomationType.INTERNAL);
            inputVinegarTank.extract(MODE_A_VINEGAR_MB * batchOps, Action.EXECUTE, AutomationType.INTERNAL);
            outputSlot.insertItem(BioItems.MYCELIAL_FIBER.asStack(MODE_A_FIBER_OUTPUT * batchOps), Action.EXECUTE, AutomationType.INTERNAL);
            outputBioResinTank.insert(BioFluids.BIO_RESIN.asStack(MODE_A_RESIN_OUTPUT_MB * batchOps), Action.EXECUTE, AutomationType.INTERNAL);
            return;
        }

        // Mode B: consume nuclear waste OR ambient chunk radiation via intake valve
        long wasteNeeded = MODE_B_WASTE_MB * batchOps;
        if (wasteChemicalTank.getStored() >= wasteNeeded) {
            wasteChemicalTank.extract(wasteNeeded, Action.EXECUTE, AutomationType.INTERNAL);
        } else {
            scrubAmbientRadiation(world, MODE_B_AMBIENT_RAD_SV * batchOps);
        }
        ItemStack outTemplate = resolveModeBOutput(inputSlot.getStack());
        inputSlot.extractItem(MODE_B_BIOCHAR_COUNT * batchOps, Action.EXECUTE, AutomationType.INTERNAL);
        inputInoculantTank.extract(MODE_B_INOCULANT_MB * batchOps, Action.EXECUTE, AutomationType.INTERNAL);
        if (!outTemplate.isEmpty()) {
            ItemStack out = outTemplate.copy();
            out.setCount(outTemplate.getCount() * batchOps);
            outputSlot.insertItem(out, Action.EXECUTE, AutomationType.INTERNAL);
        }
    }

    private static ItemStack resolveModeBOutput(ItemStack inStack) {
        if (inStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (inStack.is(BioItems.ACTIVATED_BIOCHAR.get())) {
            return BioItems.NEUTRALIZED_ASH.asStack(MODE_B_ASH_OUTPUT);
        }
        if (inStack.is(MekanismItems.FLUORITE_GEM.get())) {
            return MekanismItems.POLONIUM_PELLET.asStack(1);
        }
        if (inStack.is(MekanismItems.YELLOW_CAKE_URANIUM.get())) {
            return MekanismItems.PLUTONIUM_PELLET.asStack(1);
        }
        if (inStack.is(BioItems.MYCELIAL_FIBER.get())) {
            return MekanismItems.POLONIUM_PELLET.asStack(2);
        }
        if (inStack.is(Items.COAL) || inStack.is(Items.CHARCOAL)) {
            return MekanismItems.PLUTONIUM_PELLET.asStack(1);
        }
        return ItemStack.EMPTY;
    }

    private void scrubAmbientRadiation(Level world, double amountToScrub) {
        if (!hasIntakeValve() || !IRadiationManager.INSTANCE.isRadiationEnabled() || amountToScrub <= 0.0D) {
            return;
        }
        double remaining = amountToScrub;
        double minMag = IRadiationManager.INSTANCE.minRadiationMagnitude();
        for (int v = 0, vSize = intakeValvePositions.size(); v < vSize && remaining > 0.0D; v++) {
            ChunkPos center = new ChunkPos(intakeValvePositions.get(v));
            for (int dx = -1; dx <= 1 && remaining > 0.0D; dx++) {
                for (int dz = -1; dz <= 1 && remaining > 0.0D; dz++) {
                    List<IRadiationSource> sources = List.copyOf(IRadiationManager.INSTANCE.getRadiationSources(world, center.x + dx, center.z + dz));
                    for (int i = 0, sSize = sources.size(); i < sSize && remaining > 0.0D; i++) {
                        IRadiationSource source = sources.get(i);
                        double mag = source.getMagnitude();
                        if (mag <= 0.0D) {
                            continue;
                        }
                        double taken = Math.min(mag, remaining);
                        source.radiate(-taken);
                        remaining -= taken;
                        if (source.getMagnitude() < minMag) {
                            IRadiationManager.INSTANCE.removeRadiationSource(world, source.getPosition());
                        }
                    }
                }
            }
        }
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        return MekanismUtilsClamp.redstoneLevel(outputBioResinTank.getFluidAmount(), outputBioResinTank.getCapacity());
    }

    @Override
    public void writeUpdateTag(CompoundTag updateTag, HolderLookup.Provider provider) {
        super.writeUpdateTag(updateTag, provider);
        updateTag.putInt(NBT_MODE, mode.ordinal());
        updateTag.putInt(NBT_PROGRESS, operatingTicks);
        updateTag.putBoolean(NBT_ACTIVE, active);
        updateTag.putInt(NBT_FORMATION_ID, formationId);
        updateTag.putInt(NBT_BATCH_COUNTER, batchCounter);
        updateTag.putFloat(NBT_RAD_INTENSITY, ambientRadiationIntensity);
        updateTag.putLong(NBT_WASTE_STORED, wasteChemicalTank.getStored());

        // Sync intake valve positions for client glow and radiation suction particles
        long[] packedValves = new long[intakeValvePositions.size()];
        for (int i = 0; i < intakeValvePositions.size(); i++) {
            packedValves[i] = intakeValvePositions.get(i).asLong();
        }
        updateTag.putLongArray(NBT_INTAKE_VALVES, packedValves);

        // Sync fluid tanks for 3D rendering without GUI open
        writeOptionalFluid(updateTag, NBT_VISUAL_INOCULANT, inputInoculantTank.getFluid(), provider);
        writeOptionalFluid(updateTag, NBT_VISUAL_VINEGAR, inputVinegarTank.getFluid(), provider);
        writeOptionalFluid(updateTag, NBT_VISUAL_RESIN, outputBioResinTank.getFluid(), provider);

        // Sync input & output item stacks for Pressure-Chamber-style floating item rendering
        writeOptionalItem(updateTag, NBT_VISUAL_INPUT, inputSlot.getStack(), provider);
        writeOptionalItem(updateTag, NBT_VISUAL_OUTPUT, outputSlot.getStack(), provider);
    }

    @Override
    public void readUpdateTag(CompoundTag updateTag, HolderLookup.Provider provider) {
        super.readUpdateTag(updateTag, provider);
        int modeIdx = updateTag.getInt(NBT_MODE);
        BioreactorMode[] values = BioreactorMode.values();
        BioreactorMode syncedMode = modeIdx >= 0 && modeIdx < values.length ? values[modeIdx] : BioreactorMode.BIO_SYNTHESIS;
        if (lastHandledFormationId != -1 && syncedMode != lastHandledMode) {
            pendingModeSwitchSound = true;
        }
        mode = syncedMode;
        lastHandledMode = syncedMode;

        operatingTicks = updateTag.getInt(NBT_PROGRESS);
        active = updateTag.getBoolean(NBT_ACTIVE);
        ambientRadiationIntensity = updateTag.getFloat(NBT_RAD_INTENSITY);
        clientWasteStored = updateTag.getLong(NBT_WASTE_STORED);

        // Detect freshly constructed / reformed multiblock -> trigger post-construction animation
        int syncedFormationId = updateTag.getInt(NBT_FORMATION_ID);
        if (syncedFormationId > 0 && syncedFormationId != lastHandledFormationId) {
            if (lastHandledFormationId != -1 || syncedFormationId == 1) {
                formationAnimTick = 0;
                formationProgress = 0.0F;
                prevFormationProgress = 0.0F;
                pendingFormationSound = true;
            }
            lastHandledFormationId = syncedFormationId;
        }

        // Detect completed batch -> trigger visual pulse & subtle sound
        int syncedBatch = updateTag.getInt(NBT_BATCH_COUNTER);
        if (lastHandledBatchCounter != -1 && syncedBatch != lastHandledBatchCounter) {
            batchPulse = 1.0F;
            prevBatchPulse = 1.0F;
            pendingBatchSound = true;
        }
        lastHandledBatchCounter = syncedBatch;

        // Restore intake valve positions
        intakeValvePositions.clear();
        if (updateTag.contains(NBT_INTAKE_VALVES, Tag.TAG_LONG_ARRAY)) {
            for (long packed : updateTag.getLongArray(NBT_INTAKE_VALVES)) {
                intakeValvePositions.add(BlockPos.of(packed));
            }
        }

        // Restore visual fluids & floating items
        clientInoculantFluid = readOptionalFluid(updateTag, NBT_VISUAL_INOCULANT, provider);
        clientVinegarFluid = readOptionalFluid(updateTag, NBT_VISUAL_VINEGAR, provider);
        clientBioResinFluid = readOptionalFluid(updateTag, NBT_VISUAL_RESIN, provider);
        clientInputStack = readOptionalItem(updateTag, NBT_VISUAL_INPUT, provider);
        clientOutputStack = readOptionalItem(updateTag, NBT_VISUAL_OUTPUT, provider);
    }

    private static void writeOptionalFluid(CompoundTag tag, String key, FluidStack stack, HolderLookup.Provider provider) {
        if (!stack.isEmpty()) {
            tag.put(key, stack.save(provider));
        }
    }

    private static FluidStack readOptionalFluid(CompoundTag tag, String key, HolderLookup.Provider provider) {
        if (tag.contains(key, Tag.TAG_COMPOUND)) {
            return FluidStack.parseOptional(provider, tag.getCompound(key));
        }
        return FluidStack.EMPTY;
    }

    private static void writeOptionalItem(CompoundTag tag, String key, ItemStack stack, HolderLookup.Provider provider) {
        if (!stack.isEmpty()) {
            tag.put(key, stack.save(provider));
        }
    }

    private static ItemStack readOptionalItem(CompoundTag tag, String key, HolderLookup.Provider provider) {
        if (tag.contains(key, Tag.TAG_COMPOUND)) {
            return ItemStack.parseOptional(provider, tag.getCompound(key));
        }
        return ItemStack.EMPTY;
    }

    /**
     * Persistent cache preserving Myco-Bioreactor mode and cycle progress across chunk reloads and reformation.
     */
    public static class Cache extends MultiblockCache<MycoBioreactorMultiblockData> {

        private BioreactorMode savedMode = BioreactorMode.BIO_SYNTHESIS;
        private int savedProgress;

        @Override
        public void apply(HolderLookup.Provider provider, MycoBioreactorMultiblockData data) {
            super.apply(provider, data);
            data.mode = savedMode;
            data.operatingTicks = savedProgress;
        }

        @Override
        public void sync(MycoBioreactorMultiblockData data) {
            super.sync(data);
            savedMode = data.mode;
            savedProgress = data.operatingTicks;
        }

        @Override
        public void load(HolderLookup.Provider provider, CompoundTag nbtTags) {
            super.load(provider, nbtTags);
            int modeIdx = nbtTags.getInt(NBT_MODE);
            BioreactorMode[] values = BioreactorMode.values();
            savedMode = modeIdx >= 0 && modeIdx < values.length ? values[modeIdx] : BioreactorMode.BIO_SYNTHESIS;
            savedProgress = nbtTags.getInt(NBT_PROGRESS);
        }

        @Override
        public void save(HolderLookup.Provider provider, CompoundTag nbtTags) {
            super.save(provider, nbtTags);
            nbtTags.putInt(NBT_MODE, savedMode.ordinal());
            nbtTags.putInt(NBT_PROGRESS, savedProgress);
        }
    }

    private static final class MekanismUtilsClamp {
        private static int redstoneLevel(int amount, int capacity) {
            if (amount <= 0 || capacity <= 0) {
                return 0;
            }
            return Math.min(15, Math.max(1, (int) Math.floor(14.0D * amount / capacity) + 1));
        }
    }
}