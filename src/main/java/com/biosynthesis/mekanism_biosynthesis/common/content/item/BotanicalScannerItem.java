// language: Java, file: BotanicalScannerItem.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.content.item;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioDataComponents;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioSounds;
import java.util.List;
import java.util.Locale;
import mekanism.api.radiation.IRadiationManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Handheld diagnostic scanner that measures crop maturity, soil fertility, chunk radiation (Sv/h), and biome humidity.
 */
public class BotanicalScannerItem extends Item {

    public BotanicalScannerItem(Properties properties) {
        super(properties.component(BioDataComponents.SCANNER_ENERGY, 0));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        if (!consumeScanEnergy(stack, player)) {
            return InteractionResult.FAIL;
        }

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        String cropSummary = formatCropSummary(state);
        String soilSummary = formatSoilSummary(level, pos, state);
        double radiation = IRadiationManager.INSTANCE.isRadiationEnabled()
                ? IRadiationManager.INSTANCE.getRadiationLevel(level, pos)
                : 0.0D;
        int humidityPercent = Math.round(level.getBiome(pos).value().getModifiedClimateSettings().downfall() * 100.0F);

        player.displayClientMessage(
                Component.translatable(
                        "message.mekanism_biosynthesis.scanner.scan",
                        cropSummary,
                        soilSummary,
                        String.format(Locale.ROOT, "%.3f", radiation),
                        humidityPercent
                ),
                true
        );
        level.playSound(null, pos, BioSounds.BOTANICAL_SCANNER.get(), SoundSource.PLAYERS, 0.65F, 1.1F);

        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!consumeScanEnergy(stack, player)) {
            return InteractionResultHolder.fail(stack);
        }

        BlockPos pos = player.blockPosition();
        double radiation = IRadiationManager.INSTANCE.isRadiationEnabled()
                ? IRadiationManager.INSTANCE.getRadiationLevel(level, pos)
                : 0.0D;
        int humidityPercent = Math.round(level.getBiome(pos).value().getModifiedClimateSettings().downfall() * 100.0F);

        player.displayClientMessage(
                Component.translatable(
                        "message.mekanism_biosynthesis.scanner.ambient",
                        String.format(Locale.ROOT, "%.3f", radiation),
                        humidityPercent
                ),
                true
        );
        level.playSound(null, pos, BioSounds.BOTANICAL_SCANNER.get(), SoundSource.PLAYERS, 0.65F, 1.1F);

        return InteractionResultHolder.consume(stack);
    }

    private static boolean consumeScanEnergy(ItemStack stack, Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        int cost = BioConfig.SERVER_SPEC.isLoaded() ? BioConfig.BOTANICAL_SCANNER_COST_PER_USE.get() : 100;
        if (cost <= 0) {
            return true;
        }
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null || energy.extractEnergy(cost, true) < cost) {
            player.displayClientMessage(
                    Component.translatable("message.mekanism_biosynthesis.scanner.no_energy")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }
        energy.extractEnergy(cost, false);
        return true;
    }

    private static String formatCropSummary(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            int maxAge = Math.max(1, crop.getMaxAge());
            int percent = Math.round((crop.getAge(state) * 100.0F) / maxAge);
            return percent + "%";
        }
        return "N/A";
    }

    private static String formatSoilSummary(Level level, BlockPos pos, BlockState state) {
        BlockPos soilPos = state.getBlock() instanceof CropBlock ? pos.below() : pos;
        BlockState soilState = level.getBlockState(soilPos);
        if (soilState.getBlock() instanceof com.biosynthesis.mekanism_biosynthesis.common.content.block.BlackDirtBlock) {
            int mult = BioConfig.SERVER_SPEC.isLoaded() ? BioConfig.BLACK_DIRT_TICK_MULTIPLIER.get() : 3;
            return mult + "x (Black Dirt)";
        }
        if (soilState.getBlock() instanceof FarmBlock) {
            return soilState.isFertile(level, soilPos) ? "1x (Hydrated)" : "0.5x (Dry)";
        }
        return soilState.isFertile(level, soilPos) ? "1x" : "0x";
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int stored = stack.getOrDefault(BioDataComponents.SCANNER_ENERGY, 0);
        int capacity = Math.max(1, getMaxCapacity());
        return Math.round(13.0F * Math.min(stored, capacity) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int stored = stack.getOrDefault(BioDataComponents.SCANNER_ENERGY, 0);
        float ratio = Mth.clamp((float) stored / Math.max(1, getMaxCapacity()), 0.0F, 1.0F);
        return Mth.hsvToRgb(ratio / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        int stored = stack.getOrDefault(BioDataComponents.SCANNER_ENERGY, 0);
        tooltipComponents.add(Component.translatable(
                "tooltip.mekanism_biosynthesis.scanner.energy",
                stored,
                getMaxCapacity()
        ).withStyle(ChatFormatting.AQUA));
    }

    public static int getMaxCapacity() {
        return BioConfig.SERVER_SPEC.isLoaded() ? BioConfig.BOTANICAL_SCANNER_CAPACITY.get() : 50_000;
    }
}
