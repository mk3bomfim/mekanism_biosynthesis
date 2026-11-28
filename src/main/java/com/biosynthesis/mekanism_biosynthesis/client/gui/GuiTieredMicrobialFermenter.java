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
import mekanism.common.tier.FactoryTier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

/**
 * Shared screen for 3-lane Advanced, 5-lane Elite, and 7-lane Ultimate Microbial Fermenters.
 */
public class GuiTieredMicrobialFermenter<T extends TileEntityTieredMicrobialFermenter> extends GuiConfigurableTile<T, MekanismTileContainer<T>> {

    public GuiTieredMicrobialFermenter(MekanismTileContainer<T> container, Inventory inv, Component title) {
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
        imageHeight += 34;
        inventoryLabelY = imageHeight - 94;
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        FactoryTier tier = tile.getTier();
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

        int outTankX = tier == FactoryTier.ULTIMATE ? 218 : (tier == FactoryTier.ELITE ? 186 : 141);
        int powerX = tier == FactoryTier.ULTIMATE ? 244 : (tier == FactoryTier.ELITE ? 212 : 164);
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), powerX, 15));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiFluidGauge(tile::getInputFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, 26, 15));
        addRenderableWidget(new GuiFluidGauge(tile::getOutputFluidTank, () -> tile.getFluidTanks(null), GaugeType.STANDARD, this, outTankX, 15));

        int progStartX = tier == FactoryTier.ULTIMATE ? 54 : (tier == FactoryTier.ELITE ? 57 : 58);
        int progPitch = tier == FactoryTier.ULTIMATE ? 24 : (tier == FactoryTier.ELITE ? 26 : 28);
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

        int rateBarX = tier == FactoryTier.ULTIMATE ? 112 : (tier == FactoryTier.ELITE ? 88 : 62);
        int savedPct = tile.getFluidSavedPercent();
        int mult = tile.getByproductMultiplierInt();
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
        FactoryTier tier = tile.getTier();
        int activeColor = tier == FactoryTier.ULTIMATE ? 0xAB5AAF : (tier == FactoryTier.ELITE ? 0x0A7E8C : 0x1A9E3C);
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
