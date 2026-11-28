// language: Java, file: GuiUltimateNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.ultimate.TileEntityUltimateNitrogenFixer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 7-core Ultimate Atmospheric Nitrogen Fixer.
 */
public class GuiUltimateNitrogenFixer extends GuiTieredNitrogenFixer<TileEntityUltimateNitrogenFixer> {

    public static final int PROGRESS_X = 88;
    public static final int PROGRESS_Y = 13;
    public static final int PROGRESS_WIDTH = 36;
    public static final int PROGRESS_HEIGHT = 58;

    public GuiUltimateNitrogenFixer(
            MekanismTileContainer<TileEntityUltimateNitrogenFixer> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
