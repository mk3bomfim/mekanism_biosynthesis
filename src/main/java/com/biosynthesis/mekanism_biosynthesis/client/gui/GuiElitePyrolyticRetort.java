// language: Java, file: GuiElitePyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityElitePyrolyticRetort;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 5-lane Elite Pyrolytic Retort.
 */
public class GuiElitePyrolyticRetort extends GuiTieredPyrolyticRetort<TileEntityElitePyrolyticRetort> {

    public static final int PROGRESS_X = 35;
    public static final int PROGRESS_Y = 34;
    public static final int PROGRESS_WIDTH = 122;
    public static final int PROGRESS_HEIGHT = 22;

    public GuiElitePyrolyticRetort(
            MekanismTileContainer<TileEntityElitePyrolyticRetort> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
