// language: Java, file: XRayTargetManager.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.xray;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Manages active X-Ray block targets and Digital Miner-style tag/wildcard filters,
 * persisted to config/mekanism_biosynthesis_xray.json.
 */
public final class XRayTargetManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("mekanism_biosynthesis_xray.json");

    public static final int[] PALETTE = {
            0xFF33E6FF, // Cyan (Diamond)
            0xFFFFD433, // Gold
            0xFF33FF77, // Emerald
            0xFFFF5555, // Redstone
            0xFF4D79FF, // Lapis
            0xFFE6A87C, // Iron
            0xFFFF8833, // Copper
            0xFFCC66FF, // Ancient Debris / Amethyst
            0xFF66FFE0, // Osmium
            0xFF99FF33, // Uranium
            0xFFFFFFFF  // White
    };

    private static final Map<ResourceLocation, Integer> TARGETS = new LinkedHashMap<>();
    private static final List<TagFilterEntry> TAG_FILTERS = new ArrayList<>();
    private static boolean loaded = false;

    private XRayTargetManager() {
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                XRayConfigData data = GSON.fromJson(reader, XRayConfigData.class);
                if (data != null) {
                    TARGETS.clear();
                    TAG_FILTERS.clear();
                    if (data.blocks != null) {
                        for (Map.Entry<String, String> entry : data.blocks.entrySet()) {
                            ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
                            if (id != null) {
                                TARGETS.put(id, parseColor(entry.getValue()));
                            }
                        }
                    }
                    if (data.tagFilters != null) {
                        for (TagFilterJson tf : data.tagFilters) {
                            if (tf.pattern != null && !tf.pattern.isBlank()) {
                                TAG_FILTERS.add(new TagFilterEntry(
                                        normalizePattern(tf.pattern),
                                        parseColor(tf.color),
                                        tf.enabled
                                ));
                            }
                        }
                    }
                    return;
                }
            } catch (Exception ignored) {
                // Fall through to defaults if config is malformed.
            }
        }
        loadDefaults();
        save();
    }

    private static void loadDefaults() {
        TARGETS.clear();
        TAG_FILTERS.clear();
        addDefault("minecraft:diamond_ore", 0xFF33E6FF);
        addDefault("minecraft:deepslate_diamond_ore", 0xFF33E6FF);
        addDefault("minecraft:emerald_ore", 0xFF33FF77);
        addDefault("minecraft:deepslate_emerald_ore", 0xFF33FF77);
        addDefault("minecraft:gold_ore", 0xFFFFD433);
        addDefault("minecraft:deepslate_gold_ore", 0xFFFFD433);
        addDefault("minecraft:nether_gold_ore", 0xFFFFD433);
        addDefault("minecraft:iron_ore", 0xFFE6A87C);
        addDefault("minecraft:deepslate_iron_ore", 0xFFE6A87C);
        addDefault("minecraft:ancient_debris", 0xFFCC66FF);
        addDefault("mekanism:osmium_ore", 0xFF66FFE0);
        addDefault("mekanism:deepslate_osmium_ore", 0xFF66FFE0);
        addDefault("mekanism:uranium_ore", 0xFF99FF33);
        addDefault("mekanism:deepslate_uranium_ore", 0xFF99FF33);
    }

    private static void addDefault(String id, int color) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl != null && BuiltInRegistries.BLOCK.containsKey(rl)) {
            TARGETS.put(rl, color);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            XRayConfigData data = new XRayConfigData();
            data.blocks = new LinkedHashMap<>();
            for (Map.Entry<ResourceLocation, Integer> entry : TARGETS.entrySet()) {
                data.blocks.put(entry.getKey().toString(), String.format("#%08X", entry.getValue()));
            }
            data.tagFilters = new ArrayList<>();
            for (TagFilterEntry tf : TAG_FILTERS) {
                TagFilterJson json = new TagFilterJson();
                json.pattern = tf.pattern;
                json.color = String.format("#%08X", tf.argbColor);
                json.enabled = tf.enabled;
                data.tagFilters.add(json);
            }
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * Returns the ARGB highlight color if the block state matches an explicit block target or active tag/wildcard filter,
     * or 0 if not targeted.
     */
    public static int getMatchColor(BlockState state) {
        ensureLoaded();
        Block block = state.getBlock();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        Integer direct = TARGETS.get(id);
        if (direct != null) {
            return direct;
        }
        if (TAG_FILTERS.isEmpty()) {
            return 0;
        }
        String idString = id.toString();
        for (TagFilterEntry filter : TAG_FILTERS) {
            if (!filter.enabled) {
                continue;
            }
            if (filter.matchesBlockId(idString) || state.getTags().anyMatch(tag -> filter.matchesTag(tag))) {
                return filter.argbColor;
            }
        }
        return 0;
    }

    public static boolean isTargeted(Block block) {
        ensureLoaded();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return TARGETS.containsKey(id);
    }

    public static int getColor(Block block) {
        ensureLoaded();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return TARGETS.getOrDefault(id, 0xFFFFFFFF);
    }

    public static void toggleTarget(ResourceLocation blockId) {
        ensureLoaded();
        if (TARGETS.containsKey(blockId)) {
            TARGETS.remove(blockId);
        } else {
            int autoColor = PALETTE[Math.abs(blockId.hashCode()) % PALETTE.length];
            TARGETS.put(blockId, autoColor);
        }
        save();
    }

    public static void cycleColor(ResourceLocation blockId) {
        ensureLoaded();
        if (!TARGETS.containsKey(blockId)) {
            return;
        }
        TARGETS.put(blockId, nextPaletteColor(TARGETS.get(blockId)));
        save();
    }

    public static void addTagFilter(String rawPattern) {
        ensureLoaded();
        String normalized = normalizePattern(rawPattern);
        if (normalized.isEmpty()) {
            return;
        }
        for (TagFilterEntry existing : TAG_FILTERS) {
            if (existing.pattern.equals(normalized)) {
                existing.enabled = true;
                save();
                return;
            }
        }
        int autoColor = PALETTE[Math.abs(normalized.hashCode()) % PALETTE.length];
        TAG_FILTERS.add(new TagFilterEntry(normalized, autoColor, true));
        save();
    }

    public static void toggleTagFilter(int index) {
        ensureLoaded();
        if (index >= 0 && index < TAG_FILTERS.size()) {
            TAG_FILTERS.get(index).enabled = !TAG_FILTERS.get(index).enabled;
            save();
        }
    }

    public static void cycleTagFilterColor(int index) {
        ensureLoaded();
        if (index >= 0 && index < TAG_FILTERS.size()) {
            TagFilterEntry entry = TAG_FILTERS.get(index);
            entry.argbColor = nextPaletteColor(entry.argbColor);
            save();
        }
    }

    public static void removeTagFilter(int index) {
        ensureLoaded();
        if (index >= 0 && index < TAG_FILTERS.size()) {
            TAG_FILTERS.remove(index);
            save();
        }
    }

    public static List<TagFilterEntry> getTagFiltersView() {
        ensureLoaded();
        return Collections.unmodifiableList(TAG_FILTERS);
    }

    private static int nextPaletteColor(int current) {
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] == current) {
                return PALETTE[(i + 1) % PALETTE.length];
            }
        }
        return PALETTE[0];
    }

    private static String normalizePattern(String raw) {
        String trimmed = raw.trim().toLowerCase(Locale.ROOT);
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        }
        return trimmed;
    }

    private static int parseColor(String hex) {
        if (hex == null || hex.isEmpty()) {
            return 0xFFFFFFFF;
        }
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            long val = Long.parseLong(clean, 16);
            if (clean.length() <= 6) {
                val |= 0xFF000000L;
            }
            return (int) val;
        } catch (NumberFormatException e) {
            return 0xFFFFFFFF;
        }
    }

    public static final class TagFilterEntry {
        private final String pattern;
        private final Pattern regex;
        private int argbColor;
        private boolean enabled;

        private TagFilterEntry(String pattern, int argbColor, boolean enabled) {
            this.pattern = pattern;
            this.argbColor = argbColor;
            this.enabled = enabled;
            if (pattern.contains("*")) {
                String escaped = Pattern.quote(pattern).replace("*", "\\E.*\\Q");
                this.regex = Pattern.compile("^" + escaped + "$");
            } else {
                this.regex = null;
            }
        }

        public String pattern() {
            return pattern;
        }

        public int argbColor() {
            return argbColor;
        }

        public boolean enabled() {
            return enabled;
        }

        public boolean matchesTag(TagKey<Block> tag) {
            String loc = tag.location().toString();
            if (regex != null) {
                return regex.matcher(loc).matches();
            }
            return loc.equals(pattern);
        }

        public boolean matchesBlockId(String blockId) {
            if (regex != null) {
                return regex.matcher(blockId).matches();
            }
            return false;
        }
    }

    private static final class XRayConfigData {
        Map<String, String> blocks;
        List<TagFilterJson> tagFilters;
    }

    private static final class TagFilterJson {
        String pattern;
        String color;
        boolean enabled = true;
    }
}
