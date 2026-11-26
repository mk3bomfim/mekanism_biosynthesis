// language: Java, file: GuiPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityPyrolyticRetort;
import java.util.List;
import java.util.Locale;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.client.gui.element.tab.GuiHeatTab;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Screen for the Pyrolytic Retort showing biomass input, solid/fluid/gas outputs, and heat bonus telemetry.
 */
public class GuiPyrolyticRetort extends GuiConfigurableTile<TileEntityPyrolyticRetort, MekanismTileContainer<TileEntityPyrolyticRetort>> {

    public static final int PROGRESS_X = 62;
    public static final int PROGRESS_Y = 40;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 8;

    public GuiPyrolyticRetort(MekanismTileContainer<TileEntityPyrolyticRetort> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiHeatTab(this, () -> List.of(
                MekanismLang.TEMPERATURE.translate(MekanismUtils.getTemperatureDisplay(tile.getTemperature(), TemperatureUnit.KELVIN, true)),
                BioLang.GUI_HEAT_BONUS.translate(
                        String.format(Locale.ROOT, "%.2f", tile.getHeatSpeedMultiplier()),
                        tile.getEnergyCostPercent()
                ),
                MekanismLang.TRANSFERRED_RATE.translate(MekanismUtils.getTemperatureDisplay(tile.getLastTransferLoss(), TemperatureUnit.KELVIN, false)),
                MekanismLang.DISSIPATED_RATE.translate(MekanismUtils.getTemperatureDisplay(tile.getLastEnvironmentLoss(), TemperatureUnit.KELVIN, false))
        )));
        addRenderableWidget(new GuiFluidGauge(
                tile::getFluidTank,
                () -> tile.getFluidTanks(null),
                GaugeType.STANDARD,
                this,
                120,
                14
        ));
        addRenderableWidget(new GuiChemicalGauge(
                tile::getChemicalTank,
                () -> tile.getChemicalTanks(null),
                GaugeType.STANDARD,
                this,
                142,
                14
        ));
        addRenderableWidget(new GuiProgress(tile::getScaledProgress, ProgressType.RIGHT, this, PROGRESS_X, PROGRESS_Y));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        Component tempText = BioLang.GUI_TEMPERATURE.translate(
                MekanismUtils.getTemperatureDisplay(tile.getTemperature(), TemperatureUnit.KELVIN, true)
        );
        drawScrollingString(guiGraphics, tempText, 12, 58, TextAlignment.LEFT, subheadingTextColor(), 104, false);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
