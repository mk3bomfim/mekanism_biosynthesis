// language: Java, file: GuiAdvancedHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedHydroponicChamber;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 3-rack Advanced Hydroponic Chamber.
 */
public class GuiAdvancedHydroponicChamber extends GuiTieredHydroponicChamber<TileEntityAdvancedHydroponicChamber> {

    public static final int PROGRESS_X = 55;
    public static final int PROGRESS_Y = 33;
    public static final int PROGRESS_WIDTH = 74;
    public static final int PROGRESS_HEIGHT = 20;

    public GuiAdvancedHydroponicChamber(
            MekanismTileContainer<TileEntityAdvancedHydroponicChamber> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
