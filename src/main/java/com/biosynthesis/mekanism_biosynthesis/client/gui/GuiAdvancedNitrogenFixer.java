// language: Java, file: GuiAdvancedNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedNitrogenFixer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Screen wrapper for the 3-core Advanced Atmospheric Nitrogen Fixer.
 */
public class GuiAdvancedNitrogenFixer extends GuiTieredNitrogenFixer<TileEntityAdvancedNitrogenFixer> {

    public static final int PROGRESS_X = 76;
    public static final int PROGRESS_Y = 17;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 32;

    public GuiAdvancedNitrogenFixer(
            MekanismTileContainer<TileEntityAdvancedNitrogenFixer> container,
            Inventory inv,
            Component title
    ) {
        super(container, inv, title);
    }
}
