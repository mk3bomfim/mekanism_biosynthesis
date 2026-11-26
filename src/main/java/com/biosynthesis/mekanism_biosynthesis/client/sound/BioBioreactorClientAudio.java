package com.biosynthesis.mekanism_biosynthesis.client.sound;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioSounds;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * Client-only spatial audio manager for the Myco-Bioreactor.
 */
public final class BioBioreactorClientAudio {

    private static final Map<BlockPos, BioreactorLoopSound> ACTIVE_LOOPS = new HashMap<>();

    private BioBioreactorClientAudio() {
    }

    public static void register() {
        MycoBioreactorMultiblockData.setClientAudioHook(BioBioreactorClientAudio::onClientTick);
    }

    private static void onClientTick(Level level, MycoBioreactorMultiblockData multiblock) {
        BlockPos min = multiblock.getMinPos();
        BlockPos max = multiblock.getMaxPos();
        if (min == null || max == null) {
            return;
        }

        double cx = (min.getX() + max.getX() + 1.0D) * 0.5D;
        double cy = (min.getY() + max.getY() + 1.0D) * 0.5D;
        double cz = (min.getZ() + max.getZ() + 1.0D) * 0.5D;
        float sizePitch = computePitchForVolume(multiblock.getInteriorVolume());

        if (multiblock.consumePendingFormationSound()) {
            level.playLocalSound(cx, cy, cz, BioSounds.BIOREACTOR_FORM.get(), SoundSource.BLOCKS, 0.85F, sizePitch, false);
        }

        if (multiblock.consumePendingModeSwitchSound()) {
            level.playLocalSound(
                    cx, cy, cz,
                    BioSounds.BIOREACTOR_MODE_SWITCH.get(),
                    SoundSource.BLOCKS,
                    0.65F,
                    multiblock.getMode() == BioreactorMode.BIO_SYNTHESIS ? 1.08F : 0.88F,
                    false
            );
        }

        if (multiblock.consumePendingBatchSound()) {
            level.playLocalSound(
                    cx, cy, cz,
                    BioSounds.BIOREACTOR_BATCH_COMPLETE.get(),
                    SoundSource.BLOCKS,
                    0.45F,
                    multiblock.getMode() == BioreactorMode.BIO_SYNTHESIS ? 1.15F : 0.92F,
                    false
            );
        }

        cleanupStoppedLoops();
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        BioreactorLoopSound existing = ACTIVE_LOOPS.get(min);

        boolean shouldLoop = multiblock.isFormed() && multiblock.isActive();
        if (!shouldLoop) {
            if (existing != null) {
                existing.requestStop();
                ACTIVE_LOOPS.remove(min);
            }
            return;
        }

        if (existing != null && (!existing.isStopped()) && existing.matchesMode(multiblock.getMode())) {
            existing.refresh(cx, cy, cz, sizePitch);
            return;
        }

        if (existing != null) {
            existing.requestStop();
            ACTIVE_LOOPS.remove(min);
        }

        SoundEvent loopEvent = multiblock.getMode() == BioreactorMode.BIO_SYNTHESIS
                ? BioSounds.BIOREACTOR_LOOP_SYNTHESIS.get()
                : BioSounds.BIOREACTOR_LOOP_REMEDIATION.get();

        BioreactorLoopSound newLoop = new BioreactorLoopSound(loopEvent, multiblock, multiblock.getMode(), cx, cy, cz, sizePitch);
        ACTIVE_LOOPS.put(min.immutable(), newLoop);
        soundManager.play(newLoop);
    }

    private static float computePitchForVolume(int interiorVolume) {
        float norm = Mth.clamp((interiorVolume - 1.0F) / 124.0F, 0.0F, 1.0F);
        return Mth.lerp(norm, 1.06F, 0.82F);
    }

    private static void cleanupStoppedLoops() {
        Iterator<Map.Entry<BlockPos, BioreactorLoopSound>> it = ACTIVE_LOOPS.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue().isStopped()) {
                it.remove();
            }
        }
    }

    private static final class BioreactorLoopSound extends AbstractTickableSoundInstance {

        private final MycoBioreactorMultiblockData multiblock;
        private final BioreactorMode boundMode;
        private boolean stopping = false;
        private int idleWatchdog = 0;

        BioreactorLoopSound(
                SoundEvent event,
                MycoBioreactorMultiblockData multiblock,
                BioreactorMode boundMode,
                double x,
                double y,
                double z,
                float pitch
        ) {
            super(event, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            this.multiblock = multiblock;
            this.boundMode = boundMode;
            this.x = x;
            this.y = y;
            this.z = z;
            this.pitch = pitch;
            this.volume = 0.05F;
            this.looping = true;
            this.delay = 0;
            this.attenuation = Attenuation.LINEAR;
        }

        boolean matchesMode(BioreactorMode mode) {
            return this.boundMode == mode;
        }

        void refresh(double x, double y, double z, float pitch) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.pitch = pitch;
            this.idleWatchdog = 0;
        }

        void requestStop() {
            this.stopping = true;
        }

        @Override
        public void tick() {
            idleWatchdog++;
            if (stopping || !multiblock.isFormed() || !multiblock.isActive() || multiblock.getMode() != boundMode || idleWatchdog > 20) {
                this.volume -= 0.05F;
                if (this.volume <= 0.01F) {
                    this.stop();
                }
                return;
            }
            float targetVol = 0.36F;
            if (this.volume < targetVol) {
                this.volume = Math.min(targetVol, this.volume + 0.025F);
            }
        }
    }
}
