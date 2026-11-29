// language: Java, file: BioClient.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiAdvancedPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiEliteHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiEliteMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiEliteNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiElitePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiMycoBioreactor;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimateHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimateMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimateNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiUltimatePyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderAdvancedHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderAdvancedMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderAdvancedNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderAdvancedPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderMycoBioreactor;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderTieredHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderTieredMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderTieredNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderTieredPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.render.model.ConnectedStructureBakedModel;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioContainerTypes;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioTileEntityTypes;
import java.util.Map;
import mekanism.client.ClientRegistrationUtil;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client-side mod bus registrations for fluid render extensions, machine GUI screens, and multiblock BERs.
 */
@EventBusSubscriber(modid = MekaBioSynthesis.MOD_ID, value = Dist.CLIENT)
public final class BioClient {

    public static final KeyMapping KEY_XRAY_SCANNER = new KeyMapping(
            "key.mekanism_biosynthesis.xray_scanner",
            GLFW.GLFW_KEY_G,
            "key.categories.mekanism_biosynthesis"
    );

    private BioClient() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KEY_XRAY_SCANNER);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        ClientRegistrationUtil.registerFluidExtensions(event, BioFluids.FLUIDS);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.PYROLYTIC_RETORT, GuiPyrolyticRetort::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.MICROBIAL_FERMENTER, GuiMicrobialFermenter::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.HYDROPONIC_CHAMBER, GuiHydroponicChamber::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.NITROGEN_FIXER, GuiNitrogenFixer::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ADVANCED_PYROLYTIC_RETORT, GuiAdvancedPyrolyticRetort::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ADVANCED_MICROBIAL_FERMENTER, GuiAdvancedMicrobialFermenter::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ADVANCED_HYDROPONIC_CHAMBER, GuiAdvancedHydroponicChamber::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ADVANCED_NITROGEN_FIXER, GuiAdvancedNitrogenFixer::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ELITE_PYROLYTIC_RETORT, GuiElitePyrolyticRetort::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ELITE_MICROBIAL_FERMENTER, GuiEliteMicrobialFermenter::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ELITE_HYDROPONIC_CHAMBER, GuiEliteHydroponicChamber::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ELITE_NITROGEN_FIXER, GuiEliteNitrogenFixer::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ULTIMATE_PYROLYTIC_RETORT, GuiUltimatePyrolyticRetort::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ULTIMATE_MICROBIAL_FERMENTER, GuiUltimateMicrobialFermenter::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ULTIMATE_HYDROPONIC_CHAMBER, GuiUltimateHydroponicChamber::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.ULTIMATE_NITROGEN_FIXER, GuiUltimateNitrogenFixer::new);
        ClientRegistrationUtil.registerScreen(event, BioContainerTypes.MYCO_BIOREACTOR, GuiMycoBioreactor::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderMycoBioreactor::new,
                BioTileEntityTypes.BIOREACTOR_CASING,
                BioTileEntityTypes.BIOREACTOR_GLASS,
                BioTileEntityTypes.BIOREACTOR_VALVE,
                BioTileEntityTypes.BIOREACTOR_INTAKE_VALVE
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderHydroponicChamber::new,
                BioTileEntityTypes.HYDROPONIC_CHAMBER
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderAdvancedPyrolyticRetort::new,
                BioTileEntityTypes.ADVANCED_PYROLYTIC_RETORT
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderAdvancedMicrobialFermenter::new,
                BioTileEntityTypes.ADVANCED_MICROBIAL_FERMENTER
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderAdvancedHydroponicChamber::new,
                BioTileEntityTypes.ADVANCED_HYDROPONIC_CHAMBER
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderAdvancedNitrogenFixer::new,
                BioTileEntityTypes.ADVANCED_NITROGEN_FIXER
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderTieredPyrolyticRetort::new,
                BioTileEntityTypes.ELITE_PYROLYTIC_RETORT,
                BioTileEntityTypes.ULTIMATE_PYROLYTIC_RETORT
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderTieredMicrobialFermenter::new,
                BioTileEntityTypes.ELITE_MICROBIAL_FERMENTER,
                BioTileEntityTypes.ULTIMATE_MICROBIAL_FERMENTER
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderTieredHydroponicChamber::new,
                BioTileEntityTypes.ELITE_HYDROPONIC_CHAMBER,
                BioTileEntityTypes.ULTIMATE_HYDROPONIC_CHAMBER
        );
        ClientRegistrationUtil.bindTileEntityRenderer(
                event,
                RenderTieredNitrogenFixer::new,
                BioTileEntityTypes.ELITE_NITROGEN_FIXER,
                BioTileEntityTypes.ULTIMATE_NITROGEN_FIXER
        );
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        var textureGetter = event.getTextureGetter();

        TextureAtlasSprite glassBase = textureGetter.apply(blockMaterial("block/bioreactor_glass"));
        TextureAtlasSprite glassCtm = textureGetter.apply(blockMaterial("block/bioreactor_glass_ctm"));
        TextureAtlasSprite casingBase = textureGetter.apply(blockMaterial("block/bioreactor_casing"));
        TextureAtlasSprite casingCtm = textureGetter.apply(blockMaterial("block/bioreactor_casing_ctm"));
        TextureAtlasSprite valveBase = textureGetter.apply(blockMaterial("block/bioreactor_valve"));
        TextureAtlasSprite valveCtm = textureGetter.apply(blockMaterial("block/bioreactor_valve_ctm"));
        TextureAtlasSprite intakeBase = textureGetter.apply(blockMaterial("block/bioreactor_intake_valve"));
        TextureAtlasSprite intakeCtm = textureGetter.apply(blockMaterial("block/bioreactor_intake_valve_ctm"));

        ResourceLocation glassId = BioBlocks.BIOREACTOR_GLASS.getId();
        ResourceLocation casingId = BioBlocks.BIOREACTOR_CASING.getId();
        ResourceLocation valveId = BioBlocks.BIOREACTOR_VALVE.getId();
        ResourceLocation intakeId = BioBlocks.BIOREACTOR_INTAKE_VALVE.getId();

        for (Map.Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
            ModelResourceLocation key = entry.getKey();
            if (ModelResourceLocation.INVENTORY_VARIANT.equals(key.variant())) {
                continue;
            }
            ResourceLocation id = key.id();
            if (id.equals(glassId)) {
                entry.setValue(new ConnectedStructureBakedModel(entry.getValue(), glassBase, glassCtm, true));
            } else if (id.equals(casingId)) {
                entry.setValue(new ConnectedStructureBakedModel(entry.getValue(), casingBase, casingCtm, false));
            } else if (id.equals(valveId)) {
                entry.setValue(new ConnectedStructureBakedModel(entry.getValue(), valveBase, valveCtm, false));
            } else if (id.equals(intakeId)) {
                entry.setValue(new ConnectedStructureBakedModel(entry.getValue(), intakeBase, intakeCtm, false));
            }
        }
    }

    private static Material blockMaterial(String path) {
        return new Material(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, path));
    }
}
