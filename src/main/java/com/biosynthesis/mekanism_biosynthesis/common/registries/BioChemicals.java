// language: Java, file: BioChemicals.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import mekanism.api.chemical.Chemical;
import mekanism.common.registration.impl.ChemicalDeferredRegister;
import mekanism.common.registration.impl.DeferredChemical;

/**
 * Mekanism 10.7 unified Chemical registry (gases and infuse types).
 * Gaseous tags and fuel attributes are attached via ChemicalTagsProvider and DataMapProvider.
 */
public final class BioChemicals {

    public static final ChemicalDeferredRegister CHEMICALS =
            new ChemicalDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final DeferredChemical<Chemical> SYNGAS = CHEMICALS.register("syngas", 0xA3E635);

    public static final DeferredChemical<Chemical> AMMONIA = CHEMICALS.register("ammonia", 0xBAE6FD);

    public static final DeferredChemical<Chemical> BIOCHAR = CHEMICALS.registerInfuse("biochar", 0x27272A);

    private BioChemicals() {
    }
}
