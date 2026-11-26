// language: Java, file: DataGenerators.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Registers client and server data providers for runData.
 */
public final class DataGenerators {

    private DataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        // Client providers
        generator.addProvider(event.includeClient(), new BioLanguageProvider(output));
        generator.addProvider(event.includeClient(), new BioBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new BioItemModelProvider(output, existingFileHelper));

        // Server providers
        generator.addProvider(event.includeServer(), new BioLootTableProvider(output, lookupProvider));

        BioTagProvider.Blocks blockTags = new BioTagProvider.Blocks(output, lookupProvider, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new BioTagProvider.ItemsTags(output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new BioTagProvider.Fluids(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new BioTagProvider.Chemicals(output, lookupProvider, existingFileHelper));

        generator.addProvider(event.includeServer(), new BioDataMapProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), new BioRecipeProvider(output, lookupProvider));
    }
}
