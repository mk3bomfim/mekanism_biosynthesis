// language: Java, file: GuiHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.TileEntityHydroponicChamber;
import java.util.Locale;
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
 * Screen for the Hydroponic Growth Chamber.
 * Progress bar bounds (relative to GUI): x=58, y=37, width=32, height=8.
 */
public class GuiHydroponicChamber extends GuiConfigurableTile<TileEntityHydroponicChamber, MekanismTileContainer<TileEntityHydroponicChamber>> {

    public static final int PROGRESS_X = 58;
    public static final int PROGRESS_Y = 37;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 8;

    private static final int NPK_BONUS_COLOR = 0x1B6E2D;

    public GuiHydroponicChamber(MekanismTileContainer<TileEntityHydroponicChamber> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
        titleLabelY = 5;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.getEnergyContainer(), 164, 16));
        addRenderableWidget(new GuiEnergyTab(this, tile.getEnergyContainer(), tile::getActive));
        addRenderableWidget(new GuiFluidGauge(tile::getFluidTank, () -> tile.getFluidTanks(null), GaugeType.SMALL_MED, this, 8, 17));
        addRenderableWidget(new GuiProgress(tile::getScaledProgress, ProgressType.RIGHT, this, PROGRESS_X, PROGRESS_Y));
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);

        BulbTier bulbTier = tile.getSyncedBulbTier();
        Component bulbLine = bulbTier == null
                ? BioLang.TOOLTIP_REQUIRES_BULB.translate("Basic")
                : BioLang.GUI_BULB_TIER.translate(formatTierName(bulbTier), formatMultiplier(bulbTier.getYieldMultiplier()));
        drawScaledScrollingString(guiGraphics, bulbLine, 56, 61, TextAlignment.LEFT, screenTextColor(), 104, false, 0.75F);

        if (tile.isNpkActive()) {
            drawScaledScrollingString(
                    guiGraphics,
                    BioLang.GUI_FERTILIZER_BONUS.translate(),
                    58,
                    72,
                    TextAlignment.LEFT,
                    NPK_BONUS_COLOR,
                    110,
                    false,
                    0.75F
            );
        } else {
            Component waterInfo = Component.literal(tile.getSpeedMultiplier() + "x Speed | " + formatMultiplier(tile.getYieldMultiplier()) + "x Yield");
            drawScaledScrollingString(guiGraphics, waterInfo, 58, 72, TextAlignment.LEFT, screenTextColor(), 110, false, 0.75F);
        }

        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }

    private static String formatTierName(BulbTier tier) {
        String raw = tier.getSerializedName();
        return raw.substring(0, 1).toUpperCase(Locale.ROOT) + raw.substring(1);
    }

    private static String formatMultiplier(float multiplier) {
        if (Math.abs(multiplier - Math.round(multiplier)) < 1.0E-4F) {
            return Integer.toString(Math.round(multiplier));
        }
        return String.format(Locale.ROOT, "%.1f", multiplier);
    }
}
