// language: Java, file: GuiTieredPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.network.BioToggleSortPacket;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredPyrolyticRetort;
import java.util.List;
import java.util.Locale;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.TranslationButton;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.client.gui.element.tab.GuiHeatTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

/**
 * Shared screen for 3-lane Advanced and 5-lane Elite Pyrolytic Retorts.
 */
public class GuiTieredPyrolyticRetort<T extends TileEntityTieredPyrolyticRetort> extends GuiConfigurableTile<T, MekanismTileContainer<T>> {

    public GuiTieredPyrolyticRetort(MekanismTileContainer<T> container, Inventory inv, Component title) {
        super(container, inv, title);
        if (tile.isEliteTier()) {
            imageWidth += 52;
        }
        imageHeight += 14;
        inventoryLabelX = tile.isEliteTier() ? 34 : 8;
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        boolean elite = tile.isEliteTier();
        int bonusPct = tile.getRecoveryBonusPercent();
        addRenderableWidget(new TranslationButton(
                this,
                6,
                14,
                24,
                16,
                BioLang.GUI_AUTO_SORT,
                (element, mouseX, mouseY) -> {
                    PacketDistributor.sendToServer(new BioToggleSortPacket(tile.getBlockPos()));
                    return true;
                },
                () -> tile.isSorting() ? EnumColor.BRIGHT_GREEN : EnumColor.GRAY
        ));

        int powerX = elite ? 212 : 164;
        int fluidX = elite ? 166 : 120;
        int chemX = elite ? 187 : 141;
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), powerX, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiHeatTab(this, () -> List.of(
                BioLang.GUI_TEMPERATURE.translate(MekanismUtils.getTemperatureDisplay(tile.getTemperature(), TemperatureUnit.KELVIN, true)),
                BioLang.GUI_HEAT_BONUS.translate(String.format(Locale.ROOT, "%.2fx", tile.getHeatSpeedMultiplier()), tile.getEnergyCostPercent()),
                BioLang.GUI_THERMAL_OVERDRIVE.translate(tile.isOverdriveActive() ? ("+" + bonusPct + "% Gas/Fluid") : "Idle (<500 K)")
        )));
        addRenderableWidget(new GuiFluidGauge(tile::getFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, fluidX, 14));
        addRenderableWidget(new GuiChemicalGauge(tile::getChemicalTank, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, chemX, 14));

        int progStartX = elite ? 39 : 40;
        int progPitch = elite ? 26 : 28;
        for (int i = 0; i < tile.getLaneCount(); i++) {
            final int lane = i;
            addRenderableWidget(new GuiProgress(
                    () -> tile.getScaledProgress(lane),
                    ProgressType.DOWN,
                    this,
                    progStartX + i * progPitch,
                    35
            ));
        }
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        int activeColor = tile.isEliteTier() ? 0x0A7E8C : 0xC9071F;
        Component status = tile.isOverdriveActive()
                ? BioLang.GUI_THERMAL_OVERDRIVE.translate("ACTIVE (+" + tile.getRecoveryBonusPercent() + "%)")
                : BioLang.GUI_THERMAL_OVERDRIVE.translate(String.format(Locale.ROOT, "%.0f K", tile.getTemperature()));
        guiGraphics.drawString(font, status, 8, 77, tile.isOverdriveActive() ? activeColor : titleTextColor(), false);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
