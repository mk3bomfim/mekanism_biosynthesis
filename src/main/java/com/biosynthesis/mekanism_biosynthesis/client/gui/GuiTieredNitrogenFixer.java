// language: Java, file: GuiTieredNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredNitrogenFixer;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.tier.FactoryTier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Shared screen for 3-core Advanced, 5-core Elite, and 7-core Ultimate Atmospheric Nitrogen Fixers.
 */
public class GuiTieredNitrogenFixer<T extends TileEntityTieredNitrogenFixer> extends GuiConfigurableTile<T, MekanismTileContainer<T>> {

    public GuiTieredNitrogenFixer(MekanismTileContainer<T> container, Inventory inv, Component title) {
        super(container, inv, title);
        FactoryTier tier = tile.getTier();
        if (tier == FactoryTier.ULTIMATE) {
            imageWidth += 32;
            imageHeight += 34;
            inventoryLabelX = 24;
        } else if (tier == FactoryTier.ELITE) {
            imageWidth += 20;
            imageHeight += 24;
            inventoryLabelX = 18;
        } else {
            imageHeight += 12;
        }
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        FactoryTier tier = tile.getTier();
        int outTankX = tier == FactoryTier.ULTIMATE ? 162 : (tier == FactoryTier.ELITE ? 150 : 138);
        int powerX = tier == FactoryTier.ULTIMATE ? 192 : (tier == FactoryTier.ELITE ? 180 : 164);
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), powerX, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiChemicalGauge(tile::getInputTank, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, 28, 14));
        addRenderableWidget(new GuiChemicalGauge(tile::getOutputTank, () -> tile.getChemicalTanks(null), GaugeType.STANDARD, this, outTankX, 14));

        int progX = tier == FactoryTier.ULTIMATE ? 88 : (tier == FactoryTier.ELITE ? 82 : 76);
        int progY = tier == FactoryTier.ULTIMATE ? 13 : (tier == FactoryTier.ELITE ? 14 : 17);
        int progPitch = tier == FactoryTier.ULTIMATE ? 8 : (tier == FactoryTier.ELITE ? 10 : 11);
        for (int i = 0; i < tile.getLaneCount(); i++) {
            final int lane = i;
            addRenderableWidget(new GuiProgress(
                    () -> tile.getScaledProgress(lane),
                    ProgressType.RIGHT,
                    this,
                    progX,
                    progY + i * progPitch
            ));
        }
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        FactoryTier tier = tile.getTier();
        int activeColor = tier == FactoryTier.ULTIMATE ? 0xAB5AAF : (tier == FactoryTier.ELITE ? 0x0A7E8C : 0xC9071F);
        Component turbo = BioLang.GUI_TURBO_COMPRESSOR.translate(
                tile.getAirEfficiencyPercent(),
                tile.getOpenSides(),
                tile.getCyclesUntilBonus()
        );
        int textY = tier == FactoryTier.ULTIMATE ? 95 : (tier == FactoryTier.ELITE ? 86 : 75);
        guiGraphics.drawString(font, turbo, 8, textY, tile.getOpenSides() > 0 ? activeColor : titleTextColor(), false);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
