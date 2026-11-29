// language: Java, file: BioItems.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.ActivatedBiocharItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.BotanicalScannerItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.HumicCompostItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.NutrientCapsuleItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import mekanism.common.item.ItemModule;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * Item registrations for Phase 1.
 */
public final class BioItems {

    public static final ItemDeferredRegister ITEMS =
            new ItemDeferredRegister(MekaBioSynthesis.MOD_ID);

    public static final ItemRegistryObject<ActivatedBiocharItem> ACTIVATED_BIOCHAR =
            ITEMS.registerItem("activated_biochar", ActivatedBiocharItem::new);

    public static final ItemRegistryObject<HumicCompostItem> HUMIC_COMPOST =
            ITEMS.registerItem("humic_compost", HumicCompostItem::new);

    public static final ItemRegistryObject<Item> ALLOY_BIOCARBON =
            ITEMS.register("alloy_biocarbon");

    public static final ItemRegistryObject<Item> MYCELIAL_FIBER =
            ITEMS.register("mycelial_fiber");

    public static final ItemRegistryObject<Item> BIO_POLYMER_SHEET =
            ITEMS.register("bio_polymer_sheet");

    public static final ItemRegistryObject<Item> NEUTRALIZED_ASH =
            ITEMS.register("neutralized_ash");

    public static final ItemRegistryObject<NutrientCapsuleItem> NUTRIENT_CAPSULE =
            ITEMS.register("nutrient_capsule", () -> new NutrientCapsuleItem(new Item.Properties().stacksTo(1)));

    public static final ItemRegistryObject<BotanicalScannerItem> BOTANICAL_SCANNER =
            ITEMS.register("botanical_scanner", () -> new BotanicalScannerItem(new Item.Properties().stacksTo(1)));

    public static final ItemRegistryObject<SpectrumGrowBulbItem> SPECTRUM_GROW_BULB_BASIC =
            ITEMS.register("spectrum_grow_bulb_basic", () -> new SpectrumGrowBulbItem(BulbTier.BASIC, new Item.Properties().stacksTo(16)));

    public static final ItemRegistryObject<SpectrumGrowBulbItem> SPECTRUM_GROW_BULB_ADVANCED =
            ITEMS.register("spectrum_grow_bulb_advanced", () -> new SpectrumGrowBulbItem(BulbTier.ADVANCED, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final ItemRegistryObject<SpectrumGrowBulbItem> SPECTRUM_GROW_BULB_ELITE =
            ITEMS.register("spectrum_grow_bulb_elite", () -> new SpectrumGrowBulbItem(BulbTier.ELITE, new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    public static final ItemRegistryObject<SpectrumGrowBulbItem> SPECTRUM_GROW_BULB_ULTIMATE =
            ITEMS.register("spectrum_grow_bulb_ultimate", () -> new SpectrumGrowBulbItem(BulbTier.ULTIMATE, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    public static final ItemRegistryObject<ItemModule> MODULE_PHOTOSYNTHETIC_UNIT =
            ITEMS.registerModule(BioModules.MODULE_PHOTOSYNTHETIC_UNIT);

    public static final ItemRegistryObject<ItemModule> MODULE_MYCO_DETOX_UNIT =
            ITEMS.registerModule(BioModules.MODULE_MYCO_DETOX_UNIT, Rarity.UNCOMMON);

    public static final ItemRegistryObject<ItemModule> MODULE_XRAY_SCANNER_UNIT =
            ITEMS.registerModule(BioModules.MODULE_XRAY_SCANNER_UNIT, Rarity.RARE);

    private BioItems() {
    }
}
