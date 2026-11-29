// language: Java, file: NutrientCapsuleItem.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.common.content.item;

import com.biosynthesis.mekanism_biosynthesis.common.config.BioConfig;
import com.biosynthesis.mekanism_biosynthesis.common.registries.BioDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * Pressurized 512,000 mB nutrient reservoir that replenishes hunger/saturation and grants Regeneration I.
 */
public class NutrientCapsuleItem extends Item {

    public static final int DOSE_MB = 250;
    public static final int DOSE_NUTRITION = 6;
    public static final float DOSE_SATURATION_MODIFIER = 1.2F;
    public static final int REGEN_DURATION_TICKS = 80;

    public NutrientCapsuleItem(Properties properties) {
        super(properties
                .component(BioDataComponents.CAPSULE_FLUID, SimpleFluidContent.EMPTY)
                .component(BioDataComponents.CAPSULE_NUTRITION, 0));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.canEat(false)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!tryConsumeDose(stack, !level.isClientSide)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.mekanism_biosynthesis.nutrient_capsule.empty")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            player.getFoodData().eat(DOSE_NUTRITION, DOSE_SATURATION_MODIFIER);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_DURATION_TICKS, 0));
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.7F, 1.1F);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean tryConsumeDose(ItemStack stack, boolean execute) {
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler != null) {
            FluidStack drained = handler.drain(DOSE_MB, execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE);
            if (!drained.isEmpty() && drained.getAmount() >= DOSE_MB) {
                return true;
            }
        }
        int storedNutrition = stack.getOrDefault(BioDataComponents.CAPSULE_NUTRITION, 0);
        if (storedNutrition > 0) {
            if (execute) {
                stack.set(BioDataComponents.CAPSULE_NUTRITION, storedNutrition - 1);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(BioDataComponents.CAPSULE_FLUID, SimpleFluidContent.EMPTY);
        int amount = content.getAmount();
        int capacity = Math.max(1, getMaxCapacity());
        return Math.round(13.0F * Math.min(amount, capacity) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(BioDataComponents.CAPSULE_FLUID, SimpleFluidContent.EMPTY);
        float ratio = Mth.clamp((float) content.getAmount() / Math.max(1, getMaxCapacity()), 0.0F, 1.0F);
        return Mth.hsvToRgb(0.28F * ratio + 0.05F, 0.9F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        SimpleFluidContent content = stack.getOrDefault(BioDataComponents.CAPSULE_FLUID, SimpleFluidContent.EMPTY);
        if (content.isEmpty()) {
            tooltipComponents.add(Component.translatable(
                    "tooltip.mekanism_biosynthesis.nutrient_capsule.empty",
                    getMaxCapacity()
            ).withStyle(ChatFormatting.GRAY));
        } else {
            tooltipComponents.add(Component.translatable(
                    "tooltip.mekanism_biosynthesis.nutrient_capsule.filled",
                    content.copy().getHoverName(),
                    content.getAmount(),
                    getMaxCapacity()
            ).withStyle(ChatFormatting.GOLD));
        }
    }

    public static int getMaxCapacity() {
        return BioConfig.SERVER_SPEC.isLoaded() ? BioConfig.NUTRIENT_CAPSULE_CAPACITY.get() : 512_000;
    }
}
