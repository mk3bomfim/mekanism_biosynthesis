// language: Java, file: GuiEliteMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteMicrobialFermenter;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 5-lane Elite Microbial Fermenter.
 */
public class GuiEliteMicrobialFermenter extends GuiTieredMicrobialFermenter<TileEntityEliteMicrobialFermenter> {

    public static final int PROGRESS_X = 53;
    public static final int PROGRESS_Y = 53;
    public static final int PROGRESS_WIDTH = 122;
    public static final int PROGRESS_HEIGHT = 20;

    public GuiEliteMicrobialFermenter(
            MekanismTileContainer<TileEntityEliteMicrobialFermenter> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
