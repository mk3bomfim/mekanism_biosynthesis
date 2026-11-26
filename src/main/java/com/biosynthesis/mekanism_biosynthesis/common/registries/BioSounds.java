package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import mekanism.common.registration.impl.SoundEventDeferredRegister;
import mekanism.common.registration.impl.SoundEventRegistryObject;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;

/**
 * Sound event registry for the Myco-Bioreactor and biosynthesis machinery.
 */
public final class BioSounds {

    public static final SoundEventDeferredRegister SOUND_EVENTS =
            new SoundEventDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final SoundEventRegistryObject<SoundEvent> BIOREACTOR_FORM =
            SOUND_EVENTS.register("bioreactor.form");
    public static final SoundEventRegistryObject<SoundEvent> BIOREACTOR_LOOP_SYNTHESIS =
            SOUND_EVENTS.register("bioreactor.loop.synthesis");
    public static final SoundEventRegistryObject<SoundEvent> BIOREACTOR_LOOP_REMEDIATION =
            SOUND_EVENTS.register("bioreactor.loop.remediation");
    public static final SoundEventRegistryObject<SoundEvent> BIOREACTOR_MODE_SWITCH =
            SOUND_EVENTS.register("bioreactor.mode_switch");
    public static final SoundEventRegistryObject<SoundEvent> BIOREACTOR_BATCH_COMPLETE =
            SOUND_EVENTS.register("bioreactor.batch_complete");

    public static final SoundEventRegistryObject<SoundEvent> BOTANICAL_SCANNER =
            SOUND_EVENTS.register("botanical_scanner");
    public static final SoundEventRegistryObject<SoundEvent> PYROLYTIC_RETORT =
            SOUND_EVENTS.register("pyrolytic_retort");
    public static final SoundEventRegistryObject<SoundEvent> MICROBIAL_FERMENTER =
            SOUND_EVENTS.register("microbial_fermenter");
    public static final SoundEventRegistryObject<SoundEvent> HYDROPONIC_CHAMBER =
            SOUND_EVENTS.register("hydroponic_chamber");
    public static final SoundEventRegistryObject<SoundEvent> NITROGEN_FIXER =
            SOUND_EVENTS.register("nitrogen_fixer");
    public static final SoundEventRegistryObject<SoundEvent> BIOREACTOR =
            SOUND_EVENTS.register("bioreactor");

    private BioSounds() {
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
