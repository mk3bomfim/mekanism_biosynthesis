// language: Java, file: XRayScannerScreen.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.gui;

import com.biosynthesis.mekanism_biosynthesis.client.xray.XRayTargetManager;
import com.biosynthesis.mekanism_biosynthesis.client.xray.XRayTargetManager.TagFilterEntry;
import com.biosynthesis.mekanism_biosynthesis.client.xray.XRayWorldRenderer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Client-side search & Digital Miner-style tag/wildcard filter screen for MekaSuit X-Ray highlighting.
 */
public class XRayScannerScreen extends Screen {

    private static final TagKey<Block> C_ORES = TagKey.create(
            net.minecraft.core.registries.Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "ores")
    );
    private static final int ROW_HEIGHT = 22;

    private final List<BlockEntry> allBlocks = new ArrayList<>();
    private final List<BlockEntry> filteredBlocks = new ArrayList<>();

    private EditBox searchBox;
    private FilterMode filterMode = FilterMode.ORES;
    private int scrollOffset = 0;

    public XRayScannerScreen() {
        super(Component.translatable("screen.mekanism_biosynthesis.xray_scanner"));
    }

    @Override
    protected void init() {
        super.init();
        XRayTargetManager.ensureLoaded();
        if (allBlocks.isEmpty()) {
            for (Block block : BuiltInRegistries.BLOCK) {
                if (block == Blocks.AIR || block == Blocks.CAVE_AIR || block == Blocks.VOID_AIR) {
                    continue;
                }
                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
                String name = block.getName().getString();
                boolean isOre = block.defaultBlockState().is(C_ORES) || id.getPath().contains("ore");
                allBlocks.add(new BlockEntry(block, id, name, isOre));
            }
        }

        int centerX = this.width / 2;
        int panelLeft = centerX - 150;

        this.searchBox = new EditBox(this.font, panelLeft, 28, 224, 18, Component.literal("Search or Tag"));
        this.searchBox.setHint(Component.translatable("screen.mekanism_biosynthesis.xray_scanner.search_hint"));
        this.searchBox.setResponder(s -> {
            this.scrollOffset = 0;
            rebuildFilter();
        });
        this.addRenderableWidget(this.searchBox);
        this.setInitialFocus(this.searchBox);

        this.addRenderableWidget(Button.builder(Component.literal("+ Add Tag"), b -> {
            String raw = this.searchBox.getValue().trim();
            if (!raw.isEmpty()) {
                XRayTargetManager.addTagFilter(raw);
                XRayWorldRenderer.invalidateCache();
                this.filterMode = FilterMode.TAGS;
                this.scrollOffset = 0;
            }
        }).bounds(panelLeft + 228, 28, 72, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Ores"), b -> {
            this.filterMode = FilterMode.ORES;
            this.scrollOffset = 0;
            rebuildFilter();
        }).bounds(panelLeft, 50, 72, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("All"), b -> {
            this.filterMode = FilterMode.ALL;
            this.scrollOffset = 0;
            rebuildFilter();
        }).bounds(panelLeft + 76, 50, 72, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Active"), b -> {
            this.filterMode = FilterMode.ACTIVE;
            this.scrollOffset = 0;
            rebuildFilter();
        }).bounds(panelLeft + 152, 50, 72, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Tags"), b -> {
            this.filterMode = FilterMode.TAGS;
            this.scrollOffset = 0;
        }).bounds(panelLeft + 228, 50, 72, 18).build());

        rebuildFilter();
    }

    private void rebuildFilter() {
        filteredBlocks.clear();
        String query = searchBox != null ? searchBox.getValue().trim().toLowerCase(Locale.ROOT) : "";
        for (BlockEntry entry : allBlocks) {
            if (filterMode == FilterMode.ORES && !entry.isOre) {
                continue;
            }
            if (filterMode == FilterMode.ACTIVE && !XRayTargetManager.isTargeted(entry.block)) {
                continue;
            }
            if (!query.isEmpty()) {
                boolean matchesName = entry.displayName.toLowerCase(Locale.ROOT).contains(query);
                boolean matchesId = entry.id.toString().toLowerCase(Locale.ROOT).contains(query);
                if (!matchesName && !matchesId) {
                    continue;
                }
            }
            filteredBlocks.add(entry);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int panelLeft = centerX - 150;
        graphics.drawCenteredString(this.font, this.title, centerX, 12, 0xFFFFFF);

        int listTop = 74;
        int listBottom = this.height - 16;
        int visibleRows = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);

        if (filterMode == FilterMode.TAGS) {
            renderTagRows(graphics, panelLeft, listTop, visibleRows, mouseX, mouseY);
            return;
        }

        for (int i = 0; i < visibleRows; i++) {
            int idx = scrollOffset + i;
            if (idx >= filteredBlocks.size()) {
                break;
            }
            BlockEntry entry = filteredBlocks.get(idx);
            int rowY = listTop + i * ROW_HEIGHT;
            boolean hovered = mouseX >= panelLeft && mouseX <= panelLeft + 300 && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT - 2;
            boolean active = XRayTargetManager.isTargeted(entry.block);

            int bg = active ? 0x55226644 : (hovered ? 0x44FFFFFF : 0x33000000);
            graphics.fill(panelLeft, rowY, panelLeft + 300, rowY + ROW_HEIGHT - 2, bg);

            ItemStack icon = new ItemStack(entry.block);
            if (!icon.isEmpty()) {
                graphics.renderItem(icon, panelLeft + 2, rowY + 2);
            }

            graphics.drawString(this.font, entry.displayName, panelLeft + 22, rowY + 3, 0xFFFFFF, false);
            graphics.drawString(this.font, entry.id.toString(), panelLeft + 22, rowY + 11, 0xAAAAAA, false);

            if (active) {
                int color = XRayTargetManager.getColor(entry.block);
                graphics.fill(panelLeft + 278, rowY + 3, panelLeft + 296, rowY + 17, color);
                graphics.renderOutline(panelLeft + 278, rowY + 3, 18, 14, 0xFFFFFFFF);
            }
        }
    }

    private void renderTagRows(GuiGraphics graphics, int panelLeft, int listTop, int visibleRows, int mouseX, int mouseY) {
        List<TagFilterEntry> tags = XRayTargetManager.getTagFiltersView();
        if (tags.isEmpty()) {
            graphics.drawCenteredString(this.font, "Type a tag (e.g. c:ores or *ore*) above and click + Add Tag",
                    panelLeft + 150, listTop + 12, 0xAAAAAA);
            return;
        }
        for (int i = 0; i < visibleRows; i++) {
            int idx = scrollOffset + i;
            if (idx >= tags.size()) {
                break;
            }
            TagFilterEntry entry = tags.get(idx);
            int rowY = listTop + i * ROW_HEIGHT;
            boolean hovered = mouseX >= panelLeft && mouseX <= panelLeft + 300 && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT - 2;
            int bg = entry.enabled() ? 0x55226644 : (hovered ? 0x44FFFFFF : 0x33000000);
            graphics.fill(panelLeft, rowY, panelLeft + 300, rowY + ROW_HEIGHT - 2, bg);

            String status = entry.enabled() ? "[ON]" : "[OFF]";
            graphics.drawString(this.font, status + " #" + entry.pattern(), panelLeft + 6, rowY + 6,
                    entry.enabled() ? 0xFFFFFF : 0x888888, false);

            // Color swatch
            graphics.fill(panelLeft + 254, rowY + 3, panelLeft + 272, rowY + 17, entry.argbColor());
            graphics.renderOutline(panelLeft + 254, rowY + 3, 18, 14, 0xFFFFFFFF);

            // Delete button [X]
            graphics.fill(panelLeft + 278, rowY + 3, panelLeft + 296, rowY + 17, 0xAA882222);
            graphics.drawString(this.font, "X", panelLeft + 284, rowY + 6, 0xFFFFFF, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int centerX = this.width / 2;
        int panelLeft = centerX - 150;
        int listTop = 74;
        int listBottom = this.height - 16;
        if (mouseX < panelLeft || mouseX > panelLeft + 300 || mouseY < listTop || mouseY >= listBottom) {
            return false;
        }

        int row = (int) ((mouseY - listTop) / ROW_HEIGHT);
        int idx = scrollOffset + row;

        if (filterMode == FilterMode.TAGS) {
            List<TagFilterEntry> tags = XRayTargetManager.getTagFiltersView();
            if (idx >= 0 && idx < tags.size()) {
                if (mouseX >= panelLeft + 276) {
                    XRayTargetManager.removeTagFilter(idx);
                } else if (mouseX >= panelLeft + 252) {
                    XRayTargetManager.cycleTagFilterColor(idx);
                } else {
                    XRayTargetManager.toggleTagFilter(idx);
                }
                XRayWorldRenderer.invalidateCache();
                return true;
            }
            return false;
        }

        if (idx >= 0 && idx < filteredBlocks.size()) {
            BlockEntry entry = filteredBlocks.get(idx);
            if (mouseX >= panelLeft + 276 && XRayTargetManager.isTargeted(entry.block)) {
                XRayTargetManager.cycleColor(entry.id);
            } else {
                XRayTargetManager.toggleTarget(entry.id);
                if (filterMode == FilterMode.ACTIVE) {
                    rebuildFilter();
                }
            }
            XRayWorldRenderer.invalidateCache();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int listTop = 74;
        int listBottom = this.height - 16;
        int visibleRows = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
        int size = filterMode == FilterMode.TAGS ? XRayTargetManager.getTagFiltersView().size() : filteredBlocks.size();
        int maxScroll = Math.max(0, size - visibleRows);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(scrollY) * 2));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private enum FilterMode {
        ORES,
        ALL,
        ACTIVE,
        TAGS
    }

    private record BlockEntry(Block block, ResourceLocation id, String displayName, boolean isOre) {
    }
}
