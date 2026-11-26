// language: Java, file: BioClient.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiHydroponicChamber;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiMicrobialFermenter;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiMycoBioreactor;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiNitrogenFixer;
import com.biosynthesis.mekanism_biosynthesis.client.gui.GuiPyrolyticRetort;
import com.biosynthesis.mekanism_biosynthesis.client.render.RenderMycoBioreactor;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioContainerTypes;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioTileEntityTypes;
import mekanism.client.ClientRegistrationUtil;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client-side mod bus registrations for fluid render extensions, machine GUI screens, and multiblock BERs.
 */
@EventBusSubscriber(modid = MekaBioSynthesis.MOD_ID, value = Dist.CLIENT)
public final class BioClient {

    private BioClient() {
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
    }
}
