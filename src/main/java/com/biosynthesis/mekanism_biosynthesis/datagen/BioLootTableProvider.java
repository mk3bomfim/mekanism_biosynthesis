// language: Java, file: BioLootTableProvider.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

/**
 * Block loot table provider for Phase 1 & 2 blocks.
 */
public class BioLootTableProvider extends LootTableProvider {

    public BioLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(
                output,
                Set.of(),
                List.of(new SubProviderEntry(BioBlockLootSubProvider::new, LootContextParamSets.BLOCK)),
                lookupProvider
        );
    }

    private static final class BioBlockLootSubProvider extends BlockLootSubProvider {

        BioBlockLootSubProvider(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected void generate() {
            dropSelf(BioBlocks.BLACK_DIRT.get());
            dropSelf(BioBlocks.BIOREACTOR_CASING.get());
            dropSelf(BioBlocks.BIOREACTOR_GLASS.get());
            dropSelf(BioBlocks.BIOREACTOR_VALVE.get());
            dropSelf(BioBlocks.BIOREACTOR_INTAKE_VALVE.get());
            dropSelf(BioBlocks.PYROLYTIC_RETORT.get());
            dropSelf(BioBlocks.MICROBIAL_FERMENTER.get());
            dropSelf(BioBlocks.HYDROPONIC_CHAMBER.get());
            dropSelf(BioBlocks.NITROGEN_FIXER.get());
            dropSelf(BioBlocks.ADVANCED_PYROLYTIC_RETORT.get());
            dropSelf(BioBlocks.ADVANCED_MICROBIAL_FERMENTER.get());
            dropSelf(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER.get());
            dropSelf(BioBlocks.ADVANCED_NITROGEN_FIXER.get());
            dropSelf(BioBlocks.ELITE_PYROLYTIC_RETORT.get());
            dropSelf(BioBlocks.ELITE_MICROBIAL_FERMENTER.get());
            dropSelf(BioBlocks.ELITE_HYDROPONIC_CHAMBER.get());
            dropSelf(BioBlocks.ELITE_NITROGEN_FIXER.get());
            dropSelf(BioBlocks.ULTIMATE_PYROLYTIC_RETORT.get());
            dropSelf(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER.get());
            dropSelf(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER.get());
            dropSelf(BioBlocks.ULTIMATE_NITROGEN_FIXER.get());
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return List.of(
                    BioBlocks.BLACK_DIRT.get(),
                    BioBlocks.BIOREACTOR_CASING.get(),
                    BioBlocks.BIOREACTOR_GLASS.get(),
                    BioBlocks.BIOREACTOR_VALVE.get(),
                    BioBlocks.BIOREACTOR_INTAKE_VALVE.get(),
                    BioBlocks.PYROLYTIC_RETORT.get(),
                    BioBlocks.MICROBIAL_FERMENTER.get(),
                    BioBlocks.HYDROPONIC_CHAMBER.get(),
                    BioBlocks.NITROGEN_FIXER.get(),
                    BioBlocks.ADVANCED_PYROLYTIC_RETORT.get(),
                    BioBlocks.ADVANCED_MICROBIAL_FERMENTER.get(),
                    BioBlocks.ADVANCED_HYDROPONIC_CHAMBER.get(),
                    BioBlocks.ADVANCED_NITROGEN_FIXER.get(),
                    BioBlocks.ELITE_PYROLYTIC_RETORT.get(),
                    BioBlocks.ELITE_MICROBIAL_FERMENTER.get(),
                    BioBlocks.ELITE_HYDROPONIC_CHAMBER.get(),
                    BioBlocks.ELITE_NITROGEN_FIXER.get(),
                    BioBlocks.ULTIMATE_PYROLYTIC_RETORT.get(),
                    BioBlocks.ULTIMATE_MICROBIAL_FERMENTER.get(),
                    BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER.get(),
                    BioBlocks.ULTIMATE_NITROGEN_FIXER.get()
            );
        }
    }
}
