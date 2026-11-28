// language: Java, file: GuiEliteNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.elite.TileEntityEliteNitrogenFixer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 5-core Elite Atmospheric Nitrogen Fixer.
 */
public class GuiEliteNitrogenFixer extends GuiTieredNitrogenFixer<TileEntityEliteNitrogenFixer> {

    public static final int PROGRESS_X = 82;
    public static final int PROGRESS_Y = 14;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 48;

    public GuiEliteNitrogenFixer(
            MekanismTileContainer<TileEntityEliteNitrogenFixer> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
