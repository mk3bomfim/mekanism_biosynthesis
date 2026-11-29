// language: Java, file: BioItemModelProvider.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import mekanism.common.registration.impl.ItemRegistryObject;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Item model provider for Phase 1 items and fluid buckets.
 */
public class BioItemModelProvider extends ItemModelProvider {

    public BioItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MekaBioSynthesis.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(BioItems.ACTIVATED_BIOCHAR.get());
        basicItem(BioItems.HUMIC_COMPOST.get());
        basicItem(BioItems.ALLOY_BIOCARBON.get());
        basicItem(BioItems.MYCELIAL_FIBER.get());
        basicItem(BioItems.BIO_POLYMER_SHEET.get());
        basicItem(BioItems.NEUTRALIZED_ASH.get());
        basicItem(BioItems.NUTRIENT_CAPSULE.get());
        basicItem(BioItems.BOTANICAL_SCANNER.get());

        basicItem(BioItems.SPECTRUM_GROW_BULB_BASIC.get());
        basicItem(BioItems.SPECTRUM_GROW_BULB_ADVANCED.get());
        basicItem(BioItems.SPECTRUM_GROW_BULB_ELITE.get());
        basicItem(BioItems.SPECTRUM_GROW_BULB_ULTIMATE.get());

        basicItem(BioItems.MODULE_PHOTOSYNTHETIC_UNIT.get());
        basicItem(BioItems.MODULE_MYCO_DETOX_UNIT.get());
        basicItem(BioItems.MODULE_XRAY_SCANNER_UNIT.get());

        registerBucket(BioFluids.WOOD_VINEGAR.getBucket());
        registerBucket(BioFluids.MICROBIAL_INOCULANT.getBucket());
        registerBucket(BioFluids.LIQUID_NPK.getBucket());
        registerBucket(BioFluids.BIO_RESIN.getBucket());
    }

    private void registerBucket(ItemRegistryObject<?> bucket) {
        basicItem(bucket.get());
    }
}
