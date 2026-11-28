// language: Java, file: GuiAdvancedMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedMicrobialFermenter;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 3-lane Advanced Microbial Fermenter.
 */
public class GuiAdvancedMicrobialFermenter extends GuiTieredMicrobialFermenter<TileEntityAdvancedMicrobialFermenter> {

    public static final int PROGRESS_X = 53;
    public static final int PROGRESS_Y = 53;
    public static final int PROGRESS_WIDTH = 74;
    public static final int PROGRESS_HEIGHT = 20;

    public GuiAdvancedMicrobialFermenter(
            MekanismTileContainer<TileEntityAdvancedMicrobialFermenter> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
