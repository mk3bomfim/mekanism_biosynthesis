// language: Java, file: GuiUltimateMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateMicrobialFermenter;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 7-lane Ultimate Microbial Fermenter.
 */
public class GuiUltimateMicrobialFermenter extends GuiTieredMicrobialFermenter<TileEntityUltimateMicrobialFermenter> {

    public static final int PROGRESS_X = 50;
    public static final int PROGRESS_Y = 53;
    public static final int PROGRESS_WIDTH = 162;
    public static final int PROGRESS_HEIGHT = 20;

    public GuiUltimateMicrobialFermenter(
            MekanismTileContainer<TileEntityUltimateMicrobialFermenter> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
