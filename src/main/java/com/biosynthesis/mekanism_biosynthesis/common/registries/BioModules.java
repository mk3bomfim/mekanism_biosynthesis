// language: Java, file: BioModules.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.content.gear.MycoDetoxModule;
import com.biosynthesis.mekanism_biosynthesis.common.content.gear.PhotosyntheticModule;
import mekanism.common.registration.impl.ModuleDeferredRegister;
import mekanism.common.registration.impl.ModuleRegistryObject;

/**
 * MekaSuit module registrations for Phase 4 gear units.
 */
public final class BioModules {

    public static final ModuleDeferredRegister MODULES =
            new ModuleDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final ModuleRegistryObject<PhotosyntheticModule> MODULE_PHOTOSYNTHETIC_UNIT =
            MODULES.registerInstanced(
                    "photosynthetic_unit",
                    PhotosyntheticModule::new,
                    () -> BioItems.MODULE_PHOTOSYNTHETIC_UNIT,
                    builder -> builder.maxStackSize(4)
            );

    public static final ModuleRegistryObject<MycoDetoxModule> MODULE_MYCO_DETOX_UNIT =
            MODULES.registerInstanced(
                    "myco_detox_unit",
                    MycoDetoxModule::new,
                    () -> BioItems.MODULE_MYCO_DETOX_UNIT,
                    builder -> builder.maxStackSize(1)
            );

    private BioModules() {
    }
}
