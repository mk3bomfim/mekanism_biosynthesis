// language: Java, file: GuiTieredHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredHydroponicChamber;
import java.util.Locale;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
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
 * Shared screen for 3-rack Advanced, 5-rack Elite, and 7-rack Ultimate Hydroponic Chambers.
 */
public class GuiTieredHydroponicChamber<T extends TileEntityTieredHydroponicChamber> extends GuiConfigurableTile<T, MekanismTileContainer<T>> {

    public GuiTieredHydroponicChamber(MekanismTileContainer<T> container, Inventory inv, Component title) {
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
        imageHeight += 26;
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        FactoryTier tier = tile.getTier();
        int powerX = tier == FactoryTier.ULTIMATE ? 244 : (tier == FactoryTier.ELITE ? 212 : 164);
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), powerX, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiFluidGauge(tile::getFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, 28, 15));

        int progStartX = tier == FactoryTier.ULTIMATE ? 56 : (tier == FactoryTier.ELITE ? 59 : 60);
        int progPitch = tier == FactoryTier.ULTIMATE ? 26 : 28;
        for (int i = 0; i < tile.getLaneCount(); i++) {
            final int lane = i;
            addRenderableWidget(new GuiProgress(
                    () -> tile.getScaledProgress(lane),
                    ProgressType.DOWN,
                    this,
                    progStartX + i * progPitch,
                    33
            ));
        }
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        FactoryTier tier = tile.getTier();
        int activeColor = tier == FactoryTier.ULTIMATE ? 0xAB5AAF : (tier == FactoryTier.ELITE ? 0x0A7E8C : 0x1A9E3C);
        Component summary = BioLang.GUI_NUTRIENT_RECYCLE.translate(
                String.format(Locale.ROOT, "%.1fx", tile.getYieldMultiplier()),
                tile.getTotalRecycledCycles()
        );
        guiGraphics.drawString(font, summary, 8, 90, tile.isNpkActive() ? activeColor : titleTextColor(), false);
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
