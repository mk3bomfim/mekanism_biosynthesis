// language: Java, file: GuiMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityMicrobialFermenter;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Screen for the Microbial Fermenter.
 * Progress bar bounds (relative to GUI): x=58, y=37, width=32, height=8.
 */
public class GuiMicrobialFermenter extends GuiConfigurableTile<TileEntityMicrobialFermenter, MekanismTileContainer<TileEntityMicrobialFermenter>> {

    public static final int PROGRESS_X = 58;
    public static final int PROGRESS_Y = 37;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 8;

    public GuiMicrobialFermenter(MekanismTileContainer<TileEntityMicrobialFermenter> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
        titleLabelY = 5;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 16));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiFluidGauge(tile::getInputFluidTank, () -> tile.getFluidTanks(null), GaugeType.SMALL_MED, this, 8, 17));
        addRenderableWidget(new GuiFluidGauge(tile::getOutputFluidTank, () -> tile.getFluidTanks(null), GaugeType.SMALL_MED, this, 120, 17));
        addRenderableWidget(new GuiProgress(tile::getScaledProgress, ProgressType.RIGHT, this, PROGRESS_X, PROGRESS_Y));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
