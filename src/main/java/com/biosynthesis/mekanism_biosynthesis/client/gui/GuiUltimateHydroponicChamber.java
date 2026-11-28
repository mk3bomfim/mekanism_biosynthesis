// language: Java, file: GuiUltimateHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateHydroponicChamber;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 7-rack Ultimate Hydroponic Chamber.
 */
public class GuiUltimateHydroponicChamber extends GuiTieredHydroponicChamber<TileEntityUltimateHydroponicChamber> {

    public static final int PROGRESS_X = 52;
    public static final int PROGRESS_Y = 33;
    public static final int PROGRESS_WIDTH = 174;
    public static final int PROGRESS_HEIGHT = 20;

    public GuiUltimateHydroponicChamber(
            MekanismTileContainer<TileEntityUltimateHydroponicChamber> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
