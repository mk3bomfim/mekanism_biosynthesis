// language: Java, file: GuiMycoBioreactor.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlockTypes;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioLang;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.MycoBioreactorMultiblockData.BioreactorMode;
import com.biosynthesis.mekanism_biosynthesis.common.tile.multiblock.TileEntityBioreactorCasing;
import java.util.List;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.util.text.EnergyDisplay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Screen for the formed Myco-Bioreactor multiblock.
 * Progress bar bounds (relative to GUI): x=72, y=32, width=32, height=8.
 */
public class GuiMycoBioreactor extends GuiMekanismTile<TileEntityBioreactorCasing, MekanismTileContainer<TileEntityBioreactorCasing>> {

    public static final int PROGRESS_X = 72;
    public static final int PROGRESS_Y = 32;
    public static final int PROGRESS_WIDTH = 32;
    public static final int PROGRESS_HEIGHT = 8;

    public GuiMycoBioreactor(MekanismTileContainer<TileEntityBioreactorCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
        titleLabelY = 5;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        MycoBioreactorMultiblockData multiblock = tile.getMultiblock();

        addRenderableWidget(new GuiVerticalPowerBar(this, new IBarInfoHandler() {
            @Override
            public Component getTooltip() {
                MycoBioreactorMultiblockData data = tile.getMultiblock();
                return EnergyDisplay.of(data.energyContainer).getTextComponent();
            }

            @Override
            public double getLevel() {
                MycoBioreactorMultiblockData data = tile.getMultiblock();
                long max = data.energyContainer.getMaxEnergy();
                return max <= 0 ? 0.0D : Math.min(1.0D, (double) data.energyContainer.getEnergy() / max);
            }
        }, 162, 15));

        addRenderableWidget(new GuiEnergyTab(this, () -> {
            MycoBioreactorMultiblockData data = tile.getMultiblock();
            long fePerOp = data.getMode() == BioreactorMode.BIO_SYNTHESIS
                    ? BioConfig.getInt(BioConfig.BIOREACTOR_MODE_A_FE_PER_TICK)
                    : BioConfig.getInt(BioConfig.BIOREACTOR_MODE_B_FE_PER_TICK);
            long activeFe = data.isActive() ? fePerOp * Math.max(1, data.getLastBatchOps()) : 0L;
            return List.of(
                    EnergyDisplay.of(data.energyContainer).getTextComponent(),
                    EnergyDisplay.of(BioBlockTypes.feToJoules(activeFe)).getTextComponent()
            );
        }));

        addRenderableWidget(new GuiFluidGauge(
                () -> tile.getMultiblock().inputInoculantTank,
                () -> tile.getMultiblock().getFluidTanks(null),
                GaugeType.SMALL,
                this,
                7,
                15
        ));

        addRenderableWidget(new GuiFluidGauge(
                () -> tile.getMultiblock().inputVinegarTank,
                () -> tile.getMultiblock().getFluidTanks(null),
                GaugeType.SMALL,
                this,
                27,
                15
        ));

        addRenderableWidget(new GuiChemicalGauge(
                () -> tile.getMultiblock().wasteChemicalTank,
                () -> tile.getMultiblock().getChemicalTanks(null),
                GaugeType.SMALL,
                this,
                47,
                15
        ));

        addRenderableWidget(new GuiFluidGauge(
                () -> tile.getMultiblock().outputBioResinTank,
                () -> tile.getMultiblock().getFluidTanks(null),
                GaugeType.SMALL_MED,
                this,
                134,
                15
        ));

        addRenderableWidget(new GuiProgress(
                () -> tile.getMultiblock().getScaledProgress(),
                ProgressType.RIGHT,
                this,
                PROGRESS_X,
                PROGRESS_Y
        ));

        addRenderableWidget(new MekanismButton(
                this,
                46,
                48,
                88,
                16,
                BioLang.GUI_BIOREACTOR_MODE_SYNTHESIS.translate(),
                (element, mouseX, mouseY) -> {
                    PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.NEXT_MODE, tile));
                    return true;
                }
        ) {
            @Override
            public Component getMessage() {
                return tile.getMultiblock().getMode() == BioreactorMode.BIO_SYNTHESIS
                        ? BioLang.GUI_BIOREACTOR_MODE_SYNTHESIS.translate()
                        : BioLang.GUI_BIOREACTOR_MODE_REMEDIATION.translate();
            }

            @Override
            public void updateTooltip(int mouseX, int mouseY) {
                setTooltipDependingOnMode(this);
                super.updateTooltip(mouseX, mouseY);
            }
        });
    }

    private void setTooltipDependingOnMode(MekanismButton button) {
        if (tile.getMultiblock().getMode() == BioreactorMode.BIO_SYNTHESIS) {
            button.setTooltip(BioLang.GUI_BIOREACTOR_MODE_SYNTHESIS);
        } else {
            button.setTooltip(BioLang.GUI_BIOREACTOR_MODE_REMEDIATION);
        }
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics);

        MycoBioreactorMultiblockData data = tile.getMultiblock();
        Component statsLine = BioLang.GUI_BIOREACTOR_STATS.translate(
                data.getInteriorVolume(),
                data.getParallelOperations(),
                data.getFluidTankCapacity()
        );
        drawScaledScrollingString(guiGraphics, statsLine, 58, 67, TextAlignment.LEFT, screenTextColor(), 110, false, 0.70F);

        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
