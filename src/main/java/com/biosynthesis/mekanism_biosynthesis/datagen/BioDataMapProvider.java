// language: Java, file: BioDataMapProvider.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioChemicals;
import java.util.concurrent.CompletableFuture;
import mekanism.api.datamaps.IMekanismDataMapTypes;
import mekanism.api.datamaps.chemical.attribute.ChemicalFuel;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;

/**
 * DataMap provider migrating Syngas fuel attributes to Mekanism 10.7's official ChemicalFuel DataMap.
 */
public class BioDataMapProvider extends DataMapProvider {

    public BioDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        // 120 FE/mB = 300 J/mB (1 FE = 2.5 Mekanism Joules); 1 tick burn time at 300 J/t.
        builder(IMekanismDataMapTypes.INSTANCE.chemicalFuel())
                .add(BioChemicals.SYNGAS.getKey(), new ChemicalFuel(1, 300L), false);
    }
}
