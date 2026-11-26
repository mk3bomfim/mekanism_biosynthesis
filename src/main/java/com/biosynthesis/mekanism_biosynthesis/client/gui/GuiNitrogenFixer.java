// language: Java, file: GuiNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityNitrogenFixer;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Screen for the Atmospheric Nitrogen Fixer displaying chemical tanks, progress, and open-air intake efficiency.
 */
public class GuiNitrogenFixer extends GuiConfigurableTile<TileEntityNitrogenFixer, MekanismTileContainer<TileEntityNitrogenFixer>> {

    public static final int PROGRESS_X = 77;
    public static final int PROGRESS_Y = 40;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 8;

    public GuiNitrogenFixer(MekanismTileContainer<TileEntityNitrogenFixer> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiChemicalGauge(
                tile::getInputTank,
                () -> tile.getChemicalTanks(null),
                GaugeType.STANDARD,
                this,
                34,
                14
        ));
        addRenderableWidget(new GuiChemicalGauge(
                tile::getOutputTank,
                () -> tile.getChemicalTanks(null),
                GaugeType.STANDARD,
                this,
                135,
                14
        ));
        addRenderableWidget(new GuiProgress(tile::getScaledProgress, ProgressType.RIGHT, this, PROGRESS_X, PROGRESS_Y));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
