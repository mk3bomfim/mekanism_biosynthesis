// language: Java, file: BioBlockStateProvider.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.datagen;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.FluidRegistryObject;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Blockstate and block model provider for soils, fluids, multiblock casings, and Phase 3 machines.
 */
public class BioBlockStateProvider extends BlockStateProvider {

    public BioBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MekaBioSynthesis.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        ModelFile blackDirtModel = models()
                .withExistingParent("black_dirt", mcLoc("block/template_farmland"))
                .texture("dirt", modLoc("block/black_dirt"))
                .texture("top", modLoc("block/black_dirt_top"));
        getVariantBuilder(BioBlocks.BLACK_DIRT.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(blackDirtModel).build());
        simpleBlockItem(BioBlocks.BLACK_DIRT.get(), blackDirtModel);

        registerSimpleCube(BioBlocks.BIOREACTOR_CASING);
        registerSimpleCube(BioBlocks.BIOREACTOR_VALVE);
        registerSimpleCube(BioBlocks.BIOREACTOR_INTAKE_VALVE);

        ModelFile glassModel = models()
                .cubeAll("bioreactor_glass", modLoc("block/bioreactor_glass"))
                .renderType("cutout");
        simpleBlockWithItem(BioBlocks.BIOREACTOR_GLASS.get(), glassModel);

        registerFluidBlock(BioFluids.WOOD_VINEGAR, "wood_vinegar");
        registerFluidBlock(BioFluids.MICROBIAL_INOCULANT, "microbial_inoculant");
        registerFluidBlock(BioFluids.LIQUID_NPK, "liquid_npk");
        registerFluidBlock(BioFluids.BIO_RESIN, "bio_resin");

        registerSingleBlockMachine(
                BioBlocks.PYROLYTIC_RETORT,
                "pyrolytic_retort",
                modLoc("block/pyrolytic_retort_top"),
                modLoc("block/machine_side")
        );
        registerSingleBlockMachine(
                BioBlocks.MICROBIAL_FERMENTER,
                "microbial_fermenter",
                modLoc("block/machine_top"),
                modLoc("block/machine_side")
        );
        registerSingleBlockMachine(
                BioBlocks.NITROGEN_FIXER,
                "nitrogen_fixer",
                modLoc("block/machine_top"),
                modLoc("block/nitrogen_fixer_side")
        );
        registerHydroponicChamber();
    }

    private void registerSimpleCube(BlockRegistryObject<? extends Block, ?> blockObj) {
        simpleBlockWithItem(blockObj.get(), cubeAll(blockObj.get()));
    }

    private void registerFluidBlock(FluidRegistryObject<?, ?, ?, ?, ?> fluidObj, String name) {
        simpleBlock(
                fluidObj.getBlock(),
                models().getBuilder(name).texture("particle", modLoc("block/" + name + "_still"))
        );
    }

    private void registerSingleBlockMachine(
            BlockRegistryObject<? extends Block, ?> blockObj,
            String name,
            ResourceLocation topTex,
            ResourceLocation sideTex
    ) {
        ResourceLocation bottomTex = modLoc("block/machine_bottom");
        ResourceLocation backTex = modLoc("block/machine_back");
        ResourceLocation frontIdle = modLoc("block/" + name + "_front");
        ResourceLocation frontActive = modLoc("block/" + name + "_front_active");
        ResourceLocation frontEmissive = modLoc("block/" + name + "_front_emissive");

        BlockModelBuilder idleModel = buildSingleBlock3DModel(name, bottomTex, topTex, frontIdle, backTex, sideTex, null);
        BlockModelBuilder activeModel = buildSingleBlock3DModel(name + "_active", bottomTex, topTex, frontActive, backTex, sideTex, frontEmissive);

        registerFacingActiveVariants(blockObj.get(), idleModel, activeModel);
        simpleBlockItem(blockObj.get(), idleModel);
    }

    private BlockModelBuilder buildSingleBlock3DModel(
            String modelName,
            ResourceLocation bottomTex,
            ResourceLocation topTex,
            ResourceLocation frontTex,
            ResourceLocation backTex,
            ResourceLocation sideTex,
            ResourceLocation emissiveTex
    ) {
        BlockModelBuilder builder = models().getBuilder(modelName)
                .parent(models().getExistingFile(mcLoc("block/block")))
                .renderType("cutout")
                .texture("particle", sideTex)
                .texture("down", bottomTex)
                .texture("up", topTex)
                .texture("north", frontTex)
                .texture("south", backTex)
                .texture("east", sideTex)
                .texture("west", sideTex);

        if (emissiveTex != null) {
            builder.texture("emissive", emissiveTex);
        }

        // Base plinth (y: 0..4)
        builder.element()
                .from(0.0F, 0.0F, 0.0F)
                .to(16.0F, 4.0F, 16.0F)
                .face(Direction.DOWN).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#down").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#up").end()
                .face(Direction.NORTH).uvs(0.0F, 12.0F, 16.0F, 16.0F).texture("#north").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).uvs(0.0F, 12.0F, 16.0F, 16.0F).texture("#south").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0.0F, 12.0F, 16.0F, 16.0F).texture("#east").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0.0F, 12.0F, 16.0F, 16.0F).texture("#west").cullface(Direction.WEST).end()
                .end();

        // Recessed upper housing (y: 4..16, z: 0.75..16)
        builder.element()
                .from(0.0F, 4.0F, 0.75F)
                .to(16.0F, 16.0F, 16.0F)
                .face(Direction.UP).uvs(0.0F, 0.75F, 16.0F, 16.0F).texture("#up").cullface(Direction.UP).end()
                .face(Direction.NORTH).uvs(0.0F, 0.0F, 16.0F, 12.0F).texture("#north").end()
                .face(Direction.SOUTH).uvs(0.0F, 0.0F, 16.0F, 12.0F).texture("#south").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0.75F, 0.0F, 16.0F, 12.0F).texture("#east").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0.0F, 0.0F, 15.25F, 12.0F).texture("#west").cullface(Direction.WEST).end()
                .end();

        if (emissiveTex != null) {
            builder.element()
                    .from(0.0F, 4.0F, 0.74F)
                    .to(16.0F, 16.0F, 0.75F)
                    .shade(false)
                    .face(Direction.NORTH).uvs(0.0F, 0.0F, 16.0F, 12.0F).texture("#emissive").emissivity(15, 15).end()
                    .end();
        }

        return builder;
    }

    private void registerHydroponicChamber() {
        BlockModelBuilder idleModel = buildHydroponicModel("hydroponic_chamber", false);
        BlockModelBuilder activeModel = buildHydroponicModel("hydroponic_chamber_active", true);
        registerFacingActiveVariants(BioBlocks.HYDROPONIC_CHAMBER.get(), idleModel, activeModel);
        simpleBlockItem(BioBlocks.HYDROPONIC_CHAMBER.get(), idleModel);
    }

    private BlockModelBuilder buildHydroponicModel(String modelName, boolean active) {
        ResourceLocation bottomFront = modLoc(active
                ? "block/hydroponic_chamber_bottom_front_active"
                : "block/hydroponic_chamber_bottom_front");
        ResourceLocation sideTex = modLoc("block/machine_side");
        ResourceLocation backTex = modLoc("block/machine_back");
        ResourceLocation topTex = modLoc("block/machine_top");
        ResourceLocation bottomTex = modLoc("block/machine_bottom");
        ResourceLocation soilTex = modLoc("block/black_dirt_top");
        ResourceLocation glassTex = modLoc("block/bioreactor_glass");

        BlockModelBuilder builder = models().getBuilder(modelName)
                .parent(models().getExistingFile(mcLoc("block/block")))
                .renderType("cutout")
                .texture("particle", sideTex)
                .texture("bottom", bottomTex)
                .texture("top", topTex)
                .texture("side", sideTex)
                .texture("back", backTex)
                .texture("bottom_front", bottomFront)
                .texture("soil", soilTex)
                .texture("glass", glassTex);

        if (active) {
            builder.texture("emissive_top", modLoc("block/hydroponic_chamber_top_front_emissive"));
        }

        // Bottom 1x1x1 housing (y: 0..16)
        builder.element()
                .from(0.0F, 0.0F, 0.0F)
                .to(16.0F, 16.0F, 16.0F)
                .face(Direction.DOWN).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#bottom").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#top").end()
                .face(Direction.NORTH).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#bottom_front").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#back").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#side").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#side").cullface(Direction.WEST).end()
                .end();

        // Biochar soil tray bed inside upper chamber (y: 15.5..16.5)
        builder.element()
                .from(2.0F, 15.5F, 2.0F)
                .to(14.0F, 16.5F, 14.0F)
                .face(Direction.UP).uvs(2.0F, 2.0F, 14.0F, 14.0F).texture("#soil").end()
                .face(Direction.NORTH).uvs(2.0F, 0.0F, 14.0F, 1.0F).texture("#soil").end()
                .face(Direction.SOUTH).uvs(2.0F, 0.0F, 14.0F, 1.0F).texture("#soil").end()
                .face(Direction.EAST).uvs(2.0F, 0.0F, 14.0F, 1.0F).texture("#soil").end()
                .face(Direction.WEST).uvs(2.0F, 0.0F, 14.0F, 1.0F).texture("#soil").end()
                .end();

        // 4 corner pillars (y: 16..30)
        float[][] pillars = {
                {0.0F, 0.0F, 2.0F, 2.0F},
                {14.0F, 0.0F, 16.0F, 2.0F},
                {0.0F, 14.0F, 2.0F, 16.0F},
                {14.0F, 14.0F, 16.0F, 16.0F}
        };
        for (float[] p : pillars) {
            builder.element()
                    .from(p[0], 16.0F, p[1])
                    .to(p[2], 30.0F, p[3])
                    .face(Direction.NORTH).uvs(0.0F, 2.0F, 2.0F, 16.0F).texture("#side").end()
                    .face(Direction.SOUTH).uvs(0.0F, 2.0F, 2.0F, 16.0F).texture("#side").end()
                    .face(Direction.EAST).uvs(0.0F, 2.0F, 2.0F, 16.0F).texture("#side").end()
                    .face(Direction.WEST).uvs(0.0F, 2.0F, 2.0F, 16.0F).texture("#side").end()
                    .end();
        }

        // Top lamp housing cap (y: 30..32)
        builder.element()
                .from(0.0F, 30.0F, 0.0F)
                .to(16.0F, 32.0F, 16.0F)
                .face(Direction.UP).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#top").end()
                .face(Direction.DOWN).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#top").end()
                .face(Direction.NORTH).uvs(0.0F, 0.0F, 16.0F, 2.0F).texture("#side").end()
                .face(Direction.SOUTH).uvs(0.0F, 0.0F, 16.0F, 2.0F).texture("#side").end()
                .face(Direction.EAST).uvs(0.0F, 0.0F, 16.0F, 2.0F).texture("#side").end()
                .face(Direction.WEST).uvs(0.0F, 0.0F, 16.0F, 2.0F).texture("#side").end()
                .end();

        // 4 translucent glass panes (y: 16..30, UV 2..14 x 2..16)
        builder.element()
                .from(2.0F, 16.0F, 0.4F)
                .to(14.0F, 30.0F, 0.9F)
                .face(Direction.NORTH).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .face(Direction.SOUTH).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .end();
        builder.element()
                .from(2.0F, 16.0F, 15.1F)
                .to(14.0F, 30.0F, 15.6F)
                .face(Direction.NORTH).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .face(Direction.SOUTH).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .end();
        builder.element()
                .from(0.4F, 16.0F, 2.0F)
                .to(0.9F, 30.0F, 14.0F)
                .face(Direction.WEST).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .face(Direction.EAST).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .end();
        builder.element()
                .from(15.1F, 16.0F, 2.0F)
                .to(15.6F, 30.0F, 14.0F)
                .face(Direction.WEST).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .face(Direction.EAST).uvs(2.0F, 2.0F, 14.0F, 16.0F).texture("#glass").end()
                .end();

        if (active) {
            builder.element()
                    .from(3.0F, 29.8F, 3.0F)
                    .to(13.0F, 30.0F, 13.0F)
                    .shade(false)
                    .face(Direction.DOWN).uvs(3.0F, 3.0F, 13.0F, 13.0F).texture("#emissive_top").emissivity(15, 15).end()
                    .end();
        }

        builder.transforms()
                .transform(ItemDisplayContext.GUI)
                .rotation(30.0F, 225.0F, 0.0F)
                .translation(0.0F, -3.5F, 0.0F)
                .scale(0.42F)
                .end()
                .transform(ItemDisplayContext.FIXED)
                .rotation(0.0F, 180.0F, 0.0F)
                .translation(0.0F, -3.5F, 0.0F)
                .scale(0.45F)
                .end()
                .end();

        return builder;
    }

    private void registerFacingActiveVariants(Block block, ModelFile idleModel, ModelFile activeModel) {
        getVariantBuilder(block).forAllStates(state -> {
            Direction facing = Attribute.getFacing(state);
            boolean active = Attribute.isActive(state);
            return ConfiguredModel.builder()
                    .modelFile(active ? activeModel : idleModel)
                    .rotationY(yRotForFacing(facing))
                    .build();
        });
    }

    private static int yRotForFacing(Direction dir) {
        if (dir == null) {
            return 0;
        }
        return switch (dir) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }
}
