// language: Java, file: GuiTieredMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.network.BioToggleSortPacket;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityTieredMicrobialFermenter;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.bar.GuiHorizontalRateBar;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.TranslationButton;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

/**
 * Shared screen for 3-lane Advanced and 5-lane Elite Microbial Fermenters.
 */
public class GuiTieredMicrobialFermenter<T extends TileEntityTieredMicrobialFermenter> extends GuiConfigurableTile<T, MekanismTileContainer<T>> {

    public GuiTieredMicrobialFermenter(MekanismTileContainer<T> container, Inventory inv, Component title) {
        super(container, inv, title);
        if (tile.isEliteTier()) {
            imageWidth += 52;
        }
        imageHeight += 34;
        inventoryLabelX = tile.isEliteTier() ? 34 : 8;
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        boolean elite = tile.isEliteTier();
        addRenderableWidget(new TranslationButton(
                this,
                4,
                15,
                20,
                16,
                BioLang.GUI_AUTO_SORT,
                (element, mouseX, mouseY) -> {
                    PacketDistributor.sendToServer(new BioToggleSortPacket(tile.getBlockPos()));
                    return true;
                },
                () -> tile.isSorting() ? EnumColor.BRIGHT_GREEN : EnumColor.GRAY
        ));

        int outTankX = elite ? 186 : 141;
        int powerX = elite ? 212 : 164;
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), powerX, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiFluidGauge(tile::getInputFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, 26, 15));
        addRenderableWidget(new GuiFluidGauge(tile::getOutputFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, outTankX, 15));

        int progStartX = elite ? 57 : 58;
        int progPitch = elite ? 26 : 28;
        for (int i = 0; i < tile.getLaneCount(); i++) {
            final int lane = i;
            addRenderableWidget(new GuiProgress(
                    () -> tile.getScaledProgress(lane),
                    ProgressType.DOWN,
                    this,
                    progStartX + i * progPitch,
                    53
            ));
        }

        int rateBarX = elite ? 88 : 62;
        int savedPct = tile.getFluidSavedPercent();
        int mult = elite ? 3 : 2;
        int threshold = tile.getHighMaturityThreshold();
        addRenderableWidget(new GuiHorizontalRateBar(this, new IBarInfoHandler() {
            @Override
            public Component getTooltip() {
                return BioLang.GUI_CULTURE_MATURITY.translate(
                        tile.getCultureMaturity(),
                        tile.isHighMaturityActive()
                                ? (savedPct + "% Fluid Saved, " + mult + "x Drop Odds")
                                : ("Need >= " + threshold + "%")
                );
            }

            @Override
            public double getLevel() {
                return tile.getCultureMaturity() / (double) TileEntityTieredMicrobialFermenter.MATURITY_MAX;
            }
        }, rateBarX, 95));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);
        int maturity = tile.getCultureMaturity();
        int activeColor = tile.isEliteTier() ? 0x0A7E8C : 0x1A9E3C;
        guiGraphics.drawString(
                font,
                Component.literal("Maturity: " + maturity + "%"),
                8,
                95,
                tile.isHighMaturityActive() ? activeColor : titleTextColor(),
                false
        );
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
