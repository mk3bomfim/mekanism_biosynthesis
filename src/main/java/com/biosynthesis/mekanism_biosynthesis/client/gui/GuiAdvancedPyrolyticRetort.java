// language: Java, file: GuiAdvancedPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedPyrolyticRetort;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 3-lane Advanced Pyrolytic Retort.
 */
public class GuiAdvancedPyrolyticRetort extends GuiTieredPyrolyticRetort<TileEntityAdvancedPyrolyticRetort> {

    public static final int PROGRESS_X = 36;
    public static final int PROGRESS_Y = 34;
    public static final int PROGRESS_WIDTH = 74;
    public static final int PROGRESS_HEIGHT = 22;

    public GuiAdvancedPyrolyticRetort(
            MekanismTileContainer<TileEntityAdvancedPyrolyticRetort> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
