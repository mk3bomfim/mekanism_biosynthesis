// language: Java, file: GuiUltimatePyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimatePyrolyticRetort;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 7-lane Ultimate Pyrolytic Retort.
 */
public class GuiUltimatePyrolyticRetort extends GuiTieredPyrolyticRetort<TileEntityUltimatePyrolyticRetort> {

    public static final int PROGRESS_X = 33;
    public static final int PROGRESS_Y = 34;
    public static final int PROGRESS_WIDTH = 160;
    public static final int PROGRESS_HEIGHT = 22;

    public GuiUltimatePyrolyticRetort(
            MekanismTileContainer<TileEntityUltimatePyrolyticRetort> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
