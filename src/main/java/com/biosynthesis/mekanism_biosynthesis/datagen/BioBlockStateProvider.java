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
import net.neoforged.neoforge.client.model.generators.loaders.CompositeModelBuilder;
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

        registerAdvancedPyrolyticRetort();
        registerAdvancedMicrobialFermenter();
        registerAdvancedHydroponicChamber();
        registerAdvancedNitrogenFixer();

        registerTieredPyrolyticRetort(BioBlocks.ELITE_PYROLYTIC_RETORT, "elite_pyrolytic_retort", "block/elite/elite_");
        registerTieredMicrobialFermenter(BioBlocks.ELITE_MICROBIAL_FERMENTER, "elite_microbial_fermenter", "block/elite/elite_");
        registerTieredHydroponicChamber(BioBlocks.ELITE_HYDROPONIC_CHAMBER, "elite_hydroponic_chamber", "block/elite/elite_");
        registerTieredNitrogenFixer(BioBlocks.ELITE_NITROGEN_FIXER, "elite_nitrogen_fixer", "block/elite/elite_");

        registerTieredPyrolyticRetort(BioBlocks.ULTIMATE_PYROLYTIC_RETORT, "ultimate_pyrolytic_retort", "block/ultimate/ultimate_");
        registerTieredMicrobialFermenter(BioBlocks.ULTIMATE_MICROBIAL_FERMENTER, "ultimate_microbial_fermenter", "block/ultimate/ultimate_");
        registerTieredHydroponicChamber(BioBlocks.ULTIMATE_HYDROPONIC_CHAMBER, "ultimate_hydroponic_chamber", "block/ultimate/ultimate_");
        registerTieredNitrogenFixer(BioBlocks.ULTIMATE_NITROGEN_FIXER, "ultimate_nitrogen_fixer", "block/ultimate/ultimate_");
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

    private void registerAdvancedPyrolyticRetort() {
        registerTieredPyrolyticRetort(BioBlocks.ADVANCED_PYROLYTIC_RETORT, "advanced_pyrolytic_retort", "block/advanced/advanced_");
    }

    private void registerTieredPyrolyticRetort(BlockRegistryObject<? extends Block, ?> blockObj, String modelBase, String texPrefix) {
        BlockModelBuilder idle = buildTieredPyrolyticComposite(modelBase, false, texPrefix);
        BlockModelBuilder active = buildTieredPyrolyticComposite(modelBase + "_active", true, texPrefix);
        registerFacingActiveVariants(blockObj.get(), idle, active);
        simpleBlockItem(blockObj.get(), idle);
    }

    private BlockModelBuilder buildTieredPyrolyticComposite(String modelName, boolean active, String texPrefix) {
        ResourceLocation chassis = modLoc(texPrefix + "chassis");
        ResourceLocation fins = modLoc(texPrefix + "heat_fins");
        ResourceLocation port = modLoc(texPrefix + "port_rim");
        ResourceLocation front = modLoc(active ? texPrefix + "pyrolytic_front_active" : texPrefix + "pyrolytic_front");
        ResourceLocation led = modLoc(active ? texPrefix + "led_active" : texPrefix + "led");

        BlockModelBuilder base = models().nested()
                .renderType("cutout")
                .texture("chassis", chassis)
                .texture("fins", fins)
                .texture("port", port)
                .texture("front", front);

        // Heavy armored lower plinth (0..4)
        base.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 4.0F, 16.0F)
                .face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#chassis").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(0, 0, 16, 16).texture("#chassis").end()
                .face(Direction.NORTH).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.WEST).end()
                .end();

        // Main thermal retort reactor core (1.5..14.5, 4..13.5, 1.5..15.5)
        base.element().from(1.5F, 4.0F, 1.5F).to(14.5F, 13.5F, 15.5F)
                .face(Direction.UP).uvs(1.5F, 1.5F, 14.5F, 15.5F).texture("#chassis").end()
                .face(Direction.NORTH).uvs(1.5F, 2.5F, 14.5F, 12.0F).texture("#front").end()
                .face(Direction.SOUTH).uvs(1.5F, 2.5F, 14.5F, 12.0F).texture("#port").end()
                .face(Direction.EAST).uvs(1.5F, 2.5F, 15.5F, 12.0F).texture("#chassis").end()
                .face(Direction.WEST).uvs(1.5F, 2.5F, 15.5F, 12.0F).texture("#chassis").end()
                .end();

        // Twin extruded copper-steel side heat exchanger manifolds
        for (float[] xRange : new float[][]{{0.0F, 1.5F}, {14.5F, 16.0F}}) {
            base.element().from(xRange[0], 5.0F, 3.0F).to(xRange[1], 12.5F, 13.0F)
                    .face(Direction.UP).uvs(3, 0, 13, 1.5F).texture("#fins").end()
                    .face(Direction.DOWN).uvs(3, 0, 13, 1.5F).texture("#fins").end()
                    .face(Direction.NORTH).uvs(0, 3.5F, 1.5F, 11.0F).texture("#chassis").end()
                    .face(Direction.SOUTH).uvs(0, 3.5F, 1.5F, 11.0F).texture("#chassis").end()
                    .face(Direction.EAST).uvs(3, 3.5F, 13, 11.0F).texture("#fins").end()
                    .face(Direction.WEST).uvs(3, 3.5F, 13, 11.0F).texture("#fins").end()
                    .end();
        }

        // Upper flywheel collar rails surrounding BER turbine (y: 13.5..15.8)
        for (float[] xRail : new float[][]{{1.5F, 3.5F}, {12.5F, 14.5F}}) {
            base.element().from(xRail[0], 13.5F, 2.0F).to(xRail[1], 15.8F, 14.0F)
                    .face(Direction.UP).uvs(0, 2, 2, 14).texture("#chassis").end()
                    .face(Direction.NORTH).uvs(0, 0, 2, 2.3F).texture("#chassis").end()
                    .face(Direction.SOUTH).uvs(0, 0, 2, 2.3F).texture("#chassis").end()
                    .face(Direction.EAST).uvs(2, 0, 14, 2.3F).texture("#chassis").end()
                    .face(Direction.WEST).uvs(2, 0, 14, 2.3F).texture("#chassis").end()
                    .end();
        }

        BlockModelBuilder leds = models().nested()
                .renderType("cutout")
                .texture("led", led);
        var frontLed = leds.element().from(1.5F, 4.0F, 1.48F).to(14.5F, 13.5F, 1.5F).shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#led");
        if (active) {
            frontLed.emissivity(15, 15);
        }
        frontLed.end().end();

        return composeMachineModel(modelName, chassis, base, leds);
    }

    private void registerAdvancedMicrobialFermenter() {
        registerTieredMicrobialFermenter(BioBlocks.ADVANCED_MICROBIAL_FERMENTER, "advanced_microbial_fermenter", "block/advanced/advanced_");
    }

    private void registerTieredMicrobialFermenter(BlockRegistryObject<? extends Block, ?> blockObj, String modelBase, String texPrefix) {
        BlockModelBuilder idle = buildTieredFermenterComposite(modelBase, false, texPrefix);
        BlockModelBuilder active = buildTieredFermenterComposite(modelBase + "_active", true, texPrefix);
        registerFacingActiveVariants(blockObj.get(), idle, active);
        simpleBlockItem(blockObj.get(), idle);
    }

    private BlockModelBuilder buildTieredFermenterComposite(String modelName, boolean active, String texPrefix) {
        ResourceLocation chassis = modLoc(texPrefix + "chassis");
        ResourceLocation port = modLoc(texPrefix + "port_rim");
        ResourceLocation glass = modLoc("block/bioreactor_glass");
        ResourceLocation front = modLoc(active ? texPrefix + "fermenter_front_active" : texPrefix + "fermenter_front");
        ResourceLocation led = modLoc(active ? texPrefix + "led_active" : texPrefix + "led");

        BlockModelBuilder base = models().nested()
                .renderType("cutout")
                .texture("chassis", chassis)
                .texture("port", port)
                .texture("glass", glass)
                .texture("front", front);

        // Lower steel cradle base (0..4)
        base.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 4.0F, 16.0F)
                .face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#chassis").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(0, 0, 16, 16).texture("#chassis").end()
                .face(Direction.NORTH).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.WEST).end()
                .end();

        // Rear fluid manifold backplate (y: 4..14, z: 12.5..16)
        base.element().from(0.5F, 4.0F, 12.5F).to(15.5F, 14.0F, 16.0F)
                .face(Direction.NORTH).uvs(0.5F, 2, 15.5F, 12).texture("#chassis").end()
                .face(Direction.SOUTH).uvs(0.5F, 2, 15.5F, 12).texture("#port").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(12.5F, 2, 16, 12).texture("#port").end()
                .face(Direction.WEST).uvs(0, 2, 3.5F, 12).texture("#port").end()
                .end();

        // Front cutout viewing plate framing BER culture column
        base.element().from(0.5F, 4.0F, 1.2F).to(15.5F, 14.0F, 2.0F)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#front").end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 16).texture("#front").end()
                .face(Direction.EAST).uvs(1, 2, 2, 12).texture("#chassis").end()
                .face(Direction.WEST).uvs(1, 2, 2, 12).texture("#chassis").end()
                .end();

        // Glass viewing windows around vessel (y: 4.5..13.5)
        base.element().from(3.2F, 4.5F, 2.2F).to(12.8F, 13.5F, 2.5F)
                .face(Direction.NORTH).uvs(3, 3, 13, 13).texture("#glass").end()
                .face(Direction.SOUTH).uvs(3, 3, 13, 13).texture("#glass").end()
                .end();
        base.element().from(2.2F, 4.5F, 2.5F).to(2.5F, 13.5F, 12.5F)
                .face(Direction.WEST).uvs(3, 3, 13, 13).texture("#glass").end()
                .face(Direction.EAST).uvs(3, 3, 13, 13).texture("#glass").end()
                .end();
        base.element().from(13.5F, 4.5F, 2.5F).to(13.8F, 13.5F, 12.5F)
                .face(Direction.WEST).uvs(3, 3, 13, 13).texture("#glass").end()
                .face(Direction.EAST).uvs(3, 3, 13, 13).texture("#glass").end()
                .end();

        // 4 front-to-rear corner posts & top inspection cap (14..16)
        for (float[] p : new float[][]{{0.5F, 1.2F, 2.5F, 3.2F}, {13.5F, 1.2F, 15.5F, 3.2F}}) {
            base.element().from(p[0], 4.0F, p[1]).to(p[2], 14.0F, p[3])
                    .face(Direction.NORTH).uvs(0, 2, 2, 12).texture("#chassis").end()
                    .face(Direction.SOUTH).uvs(0, 2, 2, 12).texture("#chassis").end()
                    .face(Direction.EAST).uvs(0, 2, 2, 12).texture("#chassis").end()
                    .face(Direction.WEST).uvs(0, 2, 2, 12).texture("#chassis").end()
                    .end();
        }
        base.element().from(0.5F, 14.0F, 1.0F).to(15.5F, 16.0F, 16.0F)
                .face(Direction.UP).uvs(0.5F, 1, 15.5F, 16).texture("#chassis").cullface(Direction.UP).end()
                .face(Direction.DOWN).uvs(0.5F, 1, 15.5F, 16).texture("#chassis").end()
                .face(Direction.NORTH).uvs(0.5F, 0, 15.5F, 2).texture("#chassis").end()
                .face(Direction.SOUTH).uvs(0.5F, 0, 15.5F, 2).texture("#chassis").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(1, 0, 16, 2).texture("#chassis").end()
                .face(Direction.WEST).uvs(0, 0, 15, 2).texture("#chassis").end()
                .end();

        BlockModelBuilder leds = models().nested()
                .renderType("cutout")
                .texture("led", led);
        var frontLed = leds.element().from(0.5F, 4.0F, 1.18F).to(15.5F, 14.0F, 1.2F).shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#led");
        if (active) {
            frontLed.emissivity(15, 15);
        }
        frontLed.end().end();

        return composeMachineModel(modelName, chassis, base, leds);
    }

    private void registerAdvancedHydroponicChamber() {
        registerTieredHydroponicChamber(BioBlocks.ADVANCED_HYDROPONIC_CHAMBER, "advanced_hydroponic_chamber", "block/advanced/advanced_");
    }

    private void registerTieredHydroponicChamber(BlockRegistryObject<? extends Block, ?> blockObj, String modelBase, String texPrefix) {
        BlockModelBuilder idle = buildTieredHydroponicComposite(modelBase, false, texPrefix);
        BlockModelBuilder active = buildTieredHydroponicComposite(modelBase + "_active", true, texPrefix);
        registerFacingActiveVariants(blockObj.get(), idle, active);
        simpleBlockItem(blockObj.get(), idle);
    }

    private BlockModelBuilder buildTieredHydroponicComposite(String modelName, boolean active, String texPrefix) {
        ResourceLocation chassis = modLoc(texPrefix + "chassis");
        ResourceLocation port = modLoc(texPrefix + "port_rim");
        ResourceLocation soil = modLoc("block/black_dirt_top");
        ResourceLocation glass = modLoc("block/bioreactor_glass");
        ResourceLocation front = modLoc(active ? texPrefix + "hydroponic_front_active" : texPrefix + "hydroponic_front");
        ResourceLocation lamp = modLoc(active ? texPrefix + "hydroponic_lamp_active" : texPrefix + "hydroponic_lamp");
        ResourceLocation led = modLoc(active ? texPrefix + "led_active" : texPrefix + "led");

        BlockModelBuilder base = models().nested()
                .renderType("cutout")
                .texture("chassis", chassis)
                .texture("port", port)
                .texture("soil", soil)
                .texture("glass", glass)
                .texture("front", front);

        // Lower 1x1x1 rack console
        base.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 16.0F, 16.0F)
                .face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#chassis").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(0, 0, 16, 16).texture("#chassis").end()
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#front").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 16).texture("#port").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0, 0, 16, 16).texture("#port").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0, 0, 16, 16).texture("#port").cullface(Direction.WEST).end()
                .end();

        // Biochar triple-rack cultivation bed (15.5..16.5)
        base.element().from(2.0F, 15.5F, 2.0F).to(14.0F, 16.5F, 14.0F)
                .face(Direction.UP).uvs(2, 2, 14, 14).texture("#soil").end()
                .face(Direction.NORTH).uvs(2, 0, 14, 1).texture("#soil").end()
                .face(Direction.SOUTH).uvs(2, 0, 14, 1).texture("#soil").end()
                .face(Direction.EAST).uvs(2, 0, 14, 1).texture("#soil").end()
                .face(Direction.WEST).uvs(2, 0, 14, 1).texture("#soil").end()
                .end();

        // 4 corner pillars & horizontal structural braces (16..30)
        for (float[] p : new float[][]{{0, 0, 2, 2}, {14, 0, 16, 2}, {0, 14, 2, 16}, {14, 14, 16, 16}}) {
            base.element().from(p[0], 16.0F, p[1]).to(p[2], 30.0F, p[3])
                    .face(Direction.NORTH).uvs(0, 2, 2, 16).texture("#chassis").end()
                    .face(Direction.SOUTH).uvs(0, 2, 2, 16).texture("#chassis").end()
                    .face(Direction.EAST).uvs(0, 2, 2, 16).texture("#chassis").end()
                    .face(Direction.WEST).uvs(0, 2, 2, 16).texture("#chassis").end()
                    .end();
        }

        // Top lamp housing (30..32)
        base.element().from(0.0F, 30.0F, 0.0F).to(16.0F, 32.0F, 16.0F)
                .face(Direction.UP).uvs(0, 0, 16, 16).texture("#chassis").end()
                .face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#chassis").end()
                .face(Direction.NORTH).uvs(0, 0, 16, 2).texture("#chassis").end()
                .face(Direction.SOUTH).uvs(0, 0, 16, 2).texture("#chassis").end()
                .face(Direction.EAST).uvs(0, 0, 16, 2).texture("#chassis").end()
                .face(Direction.WEST).uvs(0, 0, 16, 2).texture("#chassis").end()
                .end();

        // 4 greenhouse glass panes (y: 16..30)
        base.element().from(2.0F, 16.0F, 0.4F).to(14.0F, 30.0F, 0.9F)
                .face(Direction.NORTH).uvs(2, 2, 14, 16).texture("#glass").end()
                .face(Direction.SOUTH).uvs(2, 2, 14, 16).texture("#glass").end().end();
        base.element().from(2.0F, 16.0F, 15.1F).to(14.0F, 30.0F, 15.6F)
                .face(Direction.NORTH).uvs(2, 2, 14, 16).texture("#glass").end()
                .face(Direction.SOUTH).uvs(2, 2, 14, 16).texture("#glass").end().end();
        base.element().from(0.4F, 16.0F, 2.0F).to(0.9F, 30.0F, 14.0F)
                .face(Direction.WEST).uvs(2, 2, 14, 16).texture("#glass").end()
                .face(Direction.EAST).uvs(2, 2, 14, 16).texture("#glass").end().end();
        base.element().from(15.1F, 16.0F, 2.0F).to(15.6F, 30.0F, 14.0F)
                .face(Direction.WEST).uvs(2, 2, 14, 16).texture("#glass").end()
                .face(Direction.EAST).uvs(2, 2, 14, 16).texture("#glass").end().end();

        BlockModelBuilder leds = models().nested()
                .renderType("cutout")
                .texture("lamp", lamp)
                .texture("led", led);
        var lampFace = leds.element().from(2.5F, 29.75F, 2.5F).to(13.5F, 30.0F, 13.5F).shade(false)
                .face(Direction.DOWN).uvs(2, 2, 14, 14).texture("#lamp");
        if (active) {
            lampFace.emissivity(15, 15);
        }
        lampFace.end().end();

        var frontLed = leds.element().from(0.0F, 0.0F, -0.02F).to(16.0F, 16.0F, 0.0F).shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#led");
        if (active) {
            frontLed.emissivity(15, 15);
        }
        frontLed.end().end();

        BlockModelBuilder composite = composeMachineModel(modelName, chassis, base, leds);
        composite.transforms()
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
        return composite;
    }

    private void registerAdvancedNitrogenFixer() {
        registerTieredNitrogenFixer(BioBlocks.ADVANCED_NITROGEN_FIXER, "advanced_nitrogen_fixer", "block/advanced/advanced_");
    }

    private void registerTieredNitrogenFixer(BlockRegistryObject<? extends Block, ?> blockObj, String modelBase, String texPrefix) {
        BlockModelBuilder idle = buildTieredNitrogenComposite(modelBase, false, texPrefix);
        BlockModelBuilder active = buildTieredNitrogenComposite(modelBase + "_active", true, texPrefix);
        registerFacingActiveVariants(blockObj.get(), idle, active);
        simpleBlockItem(blockObj.get(), idle);
    }

    private BlockModelBuilder buildTieredNitrogenComposite(String modelName, boolean active, String texPrefix) {
        ResourceLocation chassis = modLoc(texPrefix + "chassis");
        ResourceLocation port = modLoc(texPrefix + "port_rim");
        ResourceLocation side = modLoc(texPrefix + "nitrogen_side");
        ResourceLocation front = modLoc(active ? texPrefix + "nitrogen_front_active" : texPrefix + "nitrogen_front");
        ResourceLocation led = modLoc(active ? texPrefix + "led_active" : texPrefix + "led");

        BlockModelBuilder base = models().nested()
                .renderType("cutout")
                .texture("chassis", chassis)
                .texture("port", port)
                .texture("side", side)
                .texture("front", front);

        // Heavy steel compressor base plinth (0..4)
        base.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 4.0F, 16.0F)
                .face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#chassis").cullface(Direction.DOWN).end()
                .face(Direction.UP).uvs(0, 0, 16, 16).texture("#chassis").end()
                .face(Direction.NORTH).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.SOUTH).end()
                .face(Direction.EAST).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0, 12, 16, 16).texture("#chassis").cullface(Direction.WEST).end()
                .end();

        // Twin pressurized air intake side pods (x 0.5..3.5 and 12.5..15.5) flanking center piston core
        for (float[] xPod : new float[][]{{0.5F, 3.5F}, {12.5F, 15.5F}}) {
            base.element().from(xPod[0], 4.0F, 1.5F).to(xPod[1], 14.5F, 14.5F)
                    .face(Direction.UP).uvs(0, 1.5F, 3, 14.5F).texture("#chassis").end()
                    .face(Direction.NORTH).uvs(0, 1.5F, 3, 12).texture("#front").end()
                    .face(Direction.SOUTH).uvs(0, 1.5F, 3, 12).texture("#port").end()
                    .face(Direction.EAST).uvs(1.5F, 1.5F, 14.5F, 12).texture("#side").end()
                    .face(Direction.WEST).uvs(1.5F, 1.5F, 14.5F, 12).texture("#side").end()
                    .end();
        }

        // Rear manifold column (4..12, 4..14, 12.5..15.5) & top pressure manifold bridge (1..15, 14..16, 1.5..14.5)
        base.element().from(4.0F, 4.0F, 12.5F).to(12.0F, 14.0F, 15.5F)
                .face(Direction.NORTH).uvs(4, 2, 12, 12).texture("#chassis").end()
                .face(Direction.SOUTH).uvs(4, 2, 12, 12).texture("#port").end()
                .end();
        base.element().from(1.0F, 14.0F, 1.5F).to(15.0F, 16.0F, 14.5F)
                .face(Direction.UP).uvs(1, 1.5F, 15, 14.5F).texture("#chassis").cullface(Direction.UP).end()
                .face(Direction.DOWN).uvs(1, 1.5F, 15, 14.5F).texture("#chassis").end()
                .face(Direction.NORTH).uvs(1, 0, 15, 2).texture("#chassis").end()
                .face(Direction.SOUTH).uvs(1, 0, 15, 2).texture("#chassis").end()
                .face(Direction.EAST).uvs(1.5F, 0, 14.5F, 2).texture("#chassis").end()
                .face(Direction.WEST).uvs(1.5F, 0, 14.5F, 2).texture("#chassis").end()
                .end();

        // Twin front turbine protective struts leaving center BER piston rings open to view
        for (float[] xBar : new float[][]{{3.8F, 5.2F}, {10.8F, 12.2F}}) {
            base.element().from(xBar[0], 4.0F, 1.5F).to(xBar[1], 14.0F, 2.5F)
                    .face(Direction.NORTH).uvs(4, 2, 6, 12).texture("#front").end()
                    .face(Direction.SOUTH).uvs(4, 2, 6, 12).texture("#chassis").end()
                    .face(Direction.EAST).uvs(1.5F, 2, 2.5F, 12).texture("#chassis").end()
                    .face(Direction.WEST).uvs(1.5F, 2, 2.5F, 12).texture("#chassis").end()
                    .end();
        }

        BlockModelBuilder leds = models().nested()
                .renderType("cutout")
                .texture("led", led);
        var frontLed = leds.element().from(0.5F, 4.0F, 1.48F).to(15.5F, 14.0F, 1.5F).shade(false)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#led");
        if (active) {
            frontLed.emissivity(15, 15);
        }
        frontLed.end().end();

        return composeMachineModel(modelName, chassis, base, leds);
    }

    private BlockModelBuilder composeMachineModel(
            String modelName,
            ResourceLocation particleTex,
            BlockModelBuilder base,
            BlockModelBuilder leds
    ) {
        return models().getBuilder(modelName)
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", particleTex)
                .customLoader(CompositeModelBuilder::begin)
                .child("base", base)
                .child("leds", leds)
                .itemRenderOrder("base", "leds")
                .end();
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
