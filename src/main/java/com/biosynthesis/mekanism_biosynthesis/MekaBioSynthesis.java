// language: Java, file: MekaBioSynthesis.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.BotanicalScannerItem;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.NutrientCapsuleItem;
import com.biosynthesis.mekanism_biosynthesis.common.network.BioToggleSortPacket;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioChemicals;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioContainerTypes;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioCreativeTabs;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioDataComponents;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioFluids;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioItems;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioModules;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioSounds;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioTileEntityTypes;
import com.biosynthesis.mekanism_biosynthesis.datagen.DataGenerators;
import com.mojang.logging.LogUtils;
import mekanism.api.MekanismIMC;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

/**
 * Main entrypoint for Mekanism: Bio-Synthesis.
 */
@Mod(MekaBioSynthesis.MOD_ID)
public final class MekaBioSynthesis {

    public static final String MOD_ID = "mekanism_biosynthesis";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MekaBioSynthesis(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, BioConfig.SERVER_SPEC, MOD_ID + "-server.toml");

        BioDataComponents.DATA_COMPONENTS.register(modEventBus);
        BioBlocks.BLOCKS.register(modEventBus);
        BioItems.ITEMS.register(modEventBus);
        BioFluids.FLUIDS.register(modEventBus);
        BioChemicals.CHEMICALS.register(modEventBus);
        BioTileEntityTypes.TILE_ENTITY_TYPES.register(modEventBus);
        BioContainerTypes.CONTAINER_TYPES.register(modEventBus);
        BioRecipeTypes.register(modEventBus);
        BioSounds.SOUND_EVENTS.register(modEventBus);
        BioModules.MODULES.register(modEventBus);
        BioCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::sendImc);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::registerPayloads);
        modEventBus.addListener(DataGenerators::gatherData);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                BioToggleSortPacket.TYPE,
                BioToggleSortPacket.STREAM_CODEC,
                BioToggleSortPacket::handle
        );
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(BioFluids.FLUIDS::registerBucketDispenserBehavior);
        LOGGER.info("Mekanism: Bio-Synthesis registries initialized.");
    }

    private void sendImc(InterModEnqueueEvent event) {
        MekanismIMC.addMekaSuitHelmetModules(BioModules.MODULE_PHOTOSYNTHETIC_UNIT, BioModules.MODULE_XRAY_SCANNER_UNIT);
        MekanismIMC.addMekaSuitBodyarmorModules(BioModules.MODULE_PHOTOSYNTHETIC_UNIT, BioModules.MODULE_MYCO_DETOX_UNIT);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, context) -> new ComponentEnergyStorage(
                        stack,
                        BioDataComponents.SCANNER_ENERGY.get(),
                        BotanicalScannerItem.getMaxCapacity(),
                        1000,
                        1000
                ),
                BioItems.BOTANICAL_SCANNER.get()
        );

        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, context) -> new FluidHandlerItemStack(
                        BioDataComponents.CAPSULE_FLUID,
                        stack,
                        NutrientCapsuleItem.getMaxCapacity()
                ),
                BioItems.NUTRIENT_CAPSULE.get()
        );
    }
}
