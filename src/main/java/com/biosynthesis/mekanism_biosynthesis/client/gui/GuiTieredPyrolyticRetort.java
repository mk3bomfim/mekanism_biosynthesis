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
import mekanism.common.tier.FactoryTier;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

/**
 * Shared screen for 3-lane Advanced, 5-lane Elite, and 7-lane Ultimate Pyrolytic Retorts.
 */
public class GuiTieredPyrolyticRetort<T extends TileEntityTieredPyrolyticRetort> extends GuiConfigurableTile<T, MekanismTileContainer<T>> {

    public GuiTieredPyrolyticRetort(MekanismTileContainer<T> container, Inventory inv, Component title) {
        super(container, inv, title);
        FactoryTier tier = tile.getTier();
        if (tier == FactoryTier.ULTIMATE) {
            imageWidth += 90;
            inventoryLabelX = 53;
        } else if (tier == FactoryTier.ELITE) {
            imageWidth += 52;
            inventoryLabelX = 34;
        } else {
            inventoryLabelX = 8;
        }
        imageHeight += 14;
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        FactoryTier tier = tile.getTier();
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

        int powerX = tier == FactoryTier.ULTIMATE ? 246 : (tier == FactoryTier.ELITE ? 212 : 164);
        int fluidX = tier == FactoryTier.ULTIMATE ? 200 : (tier == FactoryTier.ELITE ? 166 : 120);
        int chemX = tier == FactoryTier.ULTIMATE ? 221 : (tier == FactoryTier.ELITE ? 187 : 141);
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), powerX, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiHeatTab(this, () -> List.of(
                BioLang.GUI_TEMPERATURE.translate(MekanismUtils.getTemperatureDisplay(tile.getTemperature(), TemperatureUnit.KELVIN, true)),
                BioLang.GUI_HEAT_BONUS.translate(String.format(Locale.ROOT, "%.2fx", tile.getHeatSpeedMultiplier()), tile.getEnergyCostPercent()),
                BioLang.GUI_THERMAL_OVERDRIVE.translate(tile.isOverdriveActive() ? ("+" + bonusPct + "% Gas/Fluid") : "Idle (<500 K)")
        )));
        addRenderableWidget(new GuiFluidGauge(tile::getFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, fluidX, 14));
        addRenderableWidget(new GuiChemicalGauge(tile::getChemicalTank, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, chemX, 14));

        int progStartX = tier == FactoryTier.ULTIMATE ? 37 : (tier == FactoryTier.ELITE ? 39 : 40);
        int progPitch = tier == FactoryTier.ULTIMATE ? 24 : (tier == FactoryTier.ELITE ? 26 : 28);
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
        FactoryTier tier = tile.getTier();
        int activeColor = tier == FactoryTier.ULTIMATE ? 0xAB5AAF : (tier == FactoryTier.ELITE ? 0x0A7E8C : 0xC9071F);
        Component status = tile.isOverdriveActive()
                ? BioLang.GUI_THERMAL_OVERDRIVE.translate("ACTIVE (+" + tile.getRecoveryBonusPercent() + "%)")
                : BioLang.GUI_THERMAL_OVERDRIVE.translate(String.format(Locale.ROOT, "%.0f K", tile.getTemperature()));
        guiGraphics.drawString(font, status, 8, 77, tile.isOverdriveActive() ? activeColor : titleTextColor(), false);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
