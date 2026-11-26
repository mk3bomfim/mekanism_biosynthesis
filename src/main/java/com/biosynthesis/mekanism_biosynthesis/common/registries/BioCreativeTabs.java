// language: Java, file: BioCreativeTabs.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.registries;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import mekanism.api.text.ILangEntry;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.CreativeTabDeferredRegister;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Creative mode tab registration for Mekanism: Bio-Synthesis.
 */
public final class BioCreativeTabs {

    public static final CreativeTabDeferredRegister CREATIVE_TABS =
            new CreativeTabDeferredRegister(MekaBioSynthesis.MOD_ID);

    private static final ILangEntry MAIN_TITLE = () -> "itemGroup." + MekaBioSynthesis.MOD_ID + ".main";

    public static final MekanismDeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_TABS.register(
            "main",
            MAIN_TITLE,
            BioItems.BOTANICAL_SCANNER,
            builder -> builder.displayItems((params, output) -> {
                CreativeTabDeferredRegister.addToDisplay(BioBlocks.BLOCKS, output);
                CreativeTabDeferredRegister.addToDisplay(BioItems.ITEMS, output);
                CreativeTabDeferredRegister.addToDisplay(BioFluids.FLUIDS, output);
            })
    );

    private BioCreativeTabs() {
    }
}
