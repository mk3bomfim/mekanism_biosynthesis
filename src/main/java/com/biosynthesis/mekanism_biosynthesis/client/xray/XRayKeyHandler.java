// language: Java, file: XRayKeyHandler.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.xray;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.client.BioClient;
import com.biosynthesis.mekanism_biosynthesis.client.gui.XRayScannerScreen;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioModules;
import mekanism.api.gear.IModuleHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Opens the MekaSuit X-Ray Block & Ore Search screen when the player wears a helmet with the module installed.
 */
@EventBusSubscriber(modid = MekaBioSynthesis.MOD_ID, value = Dist.CLIENT)
public final class XRayKeyHandler {

    private XRayKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }
        while (BioClient.KEY_XRAY_SCANNER.consumeClick()) {
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            if (IModuleHelper.INSTANCE.getModule(helmet, BioModules.MODULE_XRAY_SCANNER_UNIT) != null) {
                mc.setScreen(new XRayScannerScreen());
            }
        }
    }
}
