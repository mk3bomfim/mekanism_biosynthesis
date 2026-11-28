// language: Java, file: HydroponicCropResolver.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.content.item.SpectrumGrowBulbItem.BulbTier;
import com.biosynthesis.mekanism_biosynthesis.common.recipe.HydroponicRecipe;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioRecipeTypes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/**
 * Shared hydroponic recipe and dynamic modded/vanilla plant resolution helpers.
 */
public final class HydroponicCropResolver {

    private HydroponicCropResolver() {
    }

    public static boolean isValidSeedInput(@Nullable Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (level == null) {
            return true;
        }
        if (!isSeedAllowedByConfig(stack, null)) {
            return false;
        }
        List<RecipeHolder<HydroponicRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.HYDROPONIC_CHAMBER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            if (recipes.get(i).value().getSeed().test(stack)) {
                return true;
            }
        }
        return isDynamicPlantCandidate(stack);
    }

    @Nullable
    public static HydroponicRecipe resolveRecipe(
            @Nullable Level level,
            BlockPos pos,
            ItemStack seedStack,
            @Nullable BulbTier installedTier,
            int baseTicksRequired,
            int maxOutputSlots
    ) {
        if (level == null || installedTier == null || seedStack.isEmpty() || !isSeedAllowedByConfig(seedStack, installedTier)) {
            return null;
        }

        List<RecipeHolder<HydroponicRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(BioRecipeTypes.HYDROPONIC_CHAMBER.get());
        for (int i = 0, size = recipes.size(); i < size; i++) {
            HydroponicRecipe candidate = recipes.get(i).value();
            if (candidate.matches(seedStack, installedTier)) {
                return candidate;
            }
        }

        if (installedTier == BulbTier.ULTIMATE
                && level instanceof ServerLevel serverLevel
                && isDynamicPlantCandidate(seedStack)) {
            return buildDynamicPlantRecipe(serverLevel, pos, seedStack, baseTicksRequired, maxOutputSlots);
        }
        return null;
    }

    private static boolean isSeedAllowedByConfig(ItemStack stack, @Nullable BulbTier installedTier) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String idString = itemId.toString();
        List<? extends String> blacklist = BioConfig.HYDROPONIC_CROP_BLACKLIST.get();
        for (int i = 0, size = blacklist.size(); i < size; i++) {
            if (idString.equals(blacklist.get(i))) {
                return false;
            }
        }
        if (installedTier != null && !BioConfig.getBoolean(BioConfig.HYDROPONIC_ALLOW_MODDED_CROPS)) {
            if (!"minecraft".equals(itemId.getNamespace())) {
                List<? extends String> whitelist = BioConfig.HYDROPONIC_CROP_WHITELIST.get();
                boolean whitelisted = false;
                for (int i = 0, size = whitelist.size(); i < size; i++) {
                    if (idString.equals(whitelist.get(i))) {
                        whitelisted = true;
                        break;
                    }
                }
                if (!whitelisted) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isDynamicPlantCandidate(ItemStack stack) {
        if (stack.is(Tags.Items.SEEDS)
                || stack.is(Tags.Items.CROPS)
                || stack.is(Tags.Items.MUSHROOMS)
                || stack.is(ItemTags.SAPLINGS)
                || stack.is(ItemTags.FLOWERS)
                || stack.is(ItemTags.SMALL_FLOWERS)
                || stack.is(ItemTags.TALL_FLOWERS)
                || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            BlockState defaultState = block.defaultBlockState();
            if (defaultState.is(BlockTags.CROPS)
                    || defaultState.is(BlockTags.SAPLINGS)
                    || defaultState.is(BlockTags.FLOWERS)
                    || defaultState.is(BlockTags.BEE_GROWABLES)) {
                return true;
            }
            return block instanceof CropBlock
                    || block instanceof BushBlock
                    || block instanceof SaplingBlock
                    || block instanceof StemBlock
                    || block instanceof FungusBlock
                    || block instanceof MushroomBlock
                    || block instanceof CactusBlock
                    || block instanceof SugarCaneBlock
                    || block instanceof BambooStalkBlock
                    || block instanceof BambooSaplingBlock
                    || block instanceof NetherWartBlock
                    || block instanceof VineBlock
                    || block instanceof CocoaBlock
                    || block instanceof GrowingPlantBlock;
        }
        return false;
    }

    private static HydroponicRecipe buildDynamicPlantRecipe(
            ServerLevel serverLevel,
            BlockPos pos,
            ItemStack seedStack,
            int baseTicksRequired,
            int maxOutputSlots
    ) {
        List<ItemStack> outputs = new ArrayList<>();
        if (seedStack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            if (block instanceof SaplingBlock) {
                ResourceLocation saplingId = BuiltInRegistries.BLOCK.getKey(block);
                if (saplingId.getPath().endsWith("_sapling")) {
                    String logPath = saplingId.getPath().substring(0, saplingId.getPath().length() - "_sapling".length()) + "_log";
                    Block logBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(saplingId.getNamespace(), logPath));
                    if (logBlock != Blocks.AIR) {
                        outputs.add(new ItemStack(logBlock, 4));
                    }
                }
                outputs.add(seedStack.copyWithCount(2));
            } else {
                BlockState matureState = resolveMatureBlockState(block);
                List<ItemStack> drops = Block.getDrops(matureState, serverLevel, pos, null, null, ItemStack.EMPTY);
                Map<Item, ItemStack> merged = new LinkedHashMap<>();
                for (ItemStack drop : drops) {
                    if (!drop.isEmpty()) {
                        merged.merge(drop.getItem(), drop.copy(), (existing, added) -> {
                            existing.grow(added.getCount());
                            return existing;
                        });
                    }
                }
                if (!merged.isEmpty()) {
                    for (ItemStack drop : merged.values()) {
                        if (outputs.size() >= maxOutputSlots) {
                            break;
                        }
                        outputs.add(drop);
                    }
                    if (outputs.size() == 1 && outputs.getFirst().is(seedStack.getItem()) && outputs.getFirst().getCount() <= 1) {
                        outputs.getFirst().setCount(2);
                    }
                }
            }
        }
        if (outputs.isEmpty()) {
            outputs.add(seedStack.copyWithCount(2));
        }
        return new HydroponicRecipe(Ingredient.of(seedStack.getItem()), BulbTier.BASIC, outputs, baseTicksRequired);
    }

    private static BlockState resolveMatureBlockState(Block block) {
        BlockState state = block.defaultBlockState();
        if (block instanceof CropBlock crop) {
            return crop.getStateForAge(crop.getMaxAge());
        }
        if (state.hasProperty(BlockStateProperties.AGE_15)) {
            return state.setValue(BlockStateProperties.AGE_15, 15);
        }
        if (state.hasProperty(BlockStateProperties.AGE_7)) {
            return state.setValue(BlockStateProperties.AGE_7, 7);
        }
        if (state.hasProperty(BlockStateProperties.AGE_5)) {
            return state.setValue(BlockStateProperties.AGE_5, 5);
        }
        if (state.hasProperty(BlockStateProperties.AGE_4)) {
            return state.setValue(BlockStateProperties.AGE_4, 4);
        }
        if (state.hasProperty(BlockStateProperties.AGE_3)) {
            return state.setValue(BlockStateProperties.AGE_3, 3);
        }
        if (state.hasProperty(BlockStateProperties.AGE_2)) {
            return state.setValue(BlockStateProperties.AGE_2, 2);
        }
        if (state.hasProperty(BlockStateProperties.AGE_1)) {
            return state.setValue(BlockStateProperties.AGE_1, 1);
        }
        return state;
    }
}
