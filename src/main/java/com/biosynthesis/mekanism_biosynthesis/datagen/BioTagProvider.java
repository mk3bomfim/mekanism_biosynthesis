// language: Java, file: BioTagProvider.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioChemicals;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import java.util.concurrent.CompletableFuture;
import mekanism.api.MekanismAPITags;
import mekanism.api.datagen.tag.ChemicalTagsProvider;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Block, Item, Fluid, and Chemical tag providers for Phase 2.
 */
public final class BioTagProvider {

    public static final TagKey<Item> HDPE_SHEETS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("mekanism", "hdpe_sheets"));

    public static final TagKey<Item> BIOREACTOR_SUBSTRATES =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "bioreactor_substrates"));

    public static final TagKey<Fluid> BIOREACTOR_FLUIDS =
            FluidTags.create(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "bioreactor_fluids"));

    private BioTagProvider() {
    }

    public static final class Blocks extends BlockTagsProvider {

        public Blocks(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> lookupProvider,
                @Nullable ExistingFileHelper existingFileHelper
        ) {
            super(output, lookupProvider, MekaBioSynthesis.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(BlockTags.MINEABLE_WITH_SHOVEL)
                    .add(BioBlocks.BLACK_DIRT.get());
            tag(BlockTags.DIRT)
                    .add(BioBlocks.BLACK_DIRT.get());
            tag(BlockTags.MAINTAINS_FARMLAND)
                    .add(BioBlocks.BLACK_DIRT.get());
            tag(BlockTags.MUSHROOM_GROW_BLOCK)
                    .add(BioBlocks.BLACK_DIRT.get());

            tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .add(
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

            tag(BlockTags.NEEDS_IRON_TOOL)
                    .add(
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

    public static final class ItemsTags extends ItemTagsProvider {

        public ItemsTags(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> lookupProvider,
                CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                @Nullable ExistingFileHelper existingFileHelper
        ) {
            super(output, lookupProvider, blockTags, MekaBioSynthesis.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(HDPE_SHEETS)
                    .add(MekanismItems.HDPE_SHEET.asItem(), BioItems.BIO_POLYMER_SHEET.asItem());

            tag(BIOREACTOR_SUBSTRATES)
                    .addTag(ItemTags.LOGS)
                    .addTag(ItemTags.SAPLINGS)
                    .add(MekanismItems.BIO_FUEL.asItem(), Items.WHEAT, Items.BAMBOO);
        }
    }

    public static final class Fluids extends FluidTagsProvider {

        public Fluids(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> lookupProvider,
                @Nullable ExistingFileHelper existingFileHelper
        ) {
            super(output, lookupProvider, MekaBioSynthesis.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(BIOREACTOR_FLUIDS)
                    .add(
                            BioFluids.WOOD_VINEGAR.get(),
                            BioFluids.MICROBIAL_INOCULANT.get(),
                            BioFluids.LIQUID_NPK.get(),
                            BioFluids.BIO_RESIN.get()
                    );
        }
    }

    public static final class Chemicals extends ChemicalTagsProvider {

        public Chemicals(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> lookupProvider,
                @Nullable ExistingFileHelper existingFileHelper
        ) {
            super(output, lookupProvider, MekaBioSynthesis.MOD_ID, existingFileHelper);
        }

        @Override
        protected void addTags(HolderLookup.Provider provider) {
            tag(MekanismAPITags.Chemicals.GASEOUS)
                    .add(BioChemicals.SYNGAS.get(), BioChemicals.AMMONIA.get());
        }
    }
}
