package com.more_recipes.even_more_recipes.frontier2.mining;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The Miner's Headlamp: a Hardened Leather helmet with a lamp on the brow. Worn in the dark (block and sky light under
 * {@link #DARK_BELOW} at the head) it burns {@link #DRAIN} mB of Lamp Oil a second out of its {@link #CAPACITY} mB tank and keeps
 * Night Vision on the wearer; in the light it burns nothing. No dynamic light and no per-tick work: it acts once a second. The oil
 * is the Canisters' {@code fluid_content} component, so the Spout, Item Drain and pipes fill it, and a Lamp Oil bucket right-clicked
 * while the lamp is worn or in the other hand tops it up ({@link MiningEvents}).
 */
public class MinersHeadlampItem extends ArmorItem {

    public static final int CAPACITY = 2000;
    public static final int DRAIN = 2;
    public static final int DARK_BELOW = 8;
    public static final int CHECK_INTERVAL = 20;
    /** Night Vision flickers under 200 ticks left, so a second's burn grants 260. */
    public static final int EFFECT_TICKS = 260;
    private static final int BAR_COLOR = 0xF0C040;

    public MinersHeadlampItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    public static void setContents(ItemStack stack, FluidStack fluid) {
        if (fluid.isEmpty())
            stack.remove(Canisters.FLUID_CONTENT.get());
        else
            stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid));
    }

    /** The item fluid handler: Lamp Oil only. */
    public static class LampHandler extends FluidHandlerItemStack {
        public LampHandler(ItemStack container) {
            super(Canisters.FLUID_CONTENT, container, CAPACITY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return SafetyLampBlockEntity.accepts(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return SafetyLampBlockEntity.accepts(fluid);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        if (!(entity instanceof Player player) || player.getItemBySlot(EquipmentSlot.HEAD) != stack)
            return;
        FluidStack oil = contents(stack);
        if (oil.isEmpty() || level.getMaxLocalRawBrightness(player.blockPosition().above()) >= DARK_BELOW)
            return;
        if (!player.getAbilities().instabuild) {
            oil.shrink(DRAIN);
            setContents(stack, oil);
        }
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EFFECT_TICKS, 0, true, false, true));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !contents(stack).isEmpty() || stack.isDamaged();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        FluidStack oil = contents(stack);
        return oil.isEmpty() ? super.getBarWidth(stack) : Math.min(13, Math.round(13f * oil.getAmount() / CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return contents(stack).isEmpty() ? super.getBarColor(stack) : BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        FluidStack oil = contents(stack);
        String key = "tooltip.createevenmorerecipes.miners_headlamp.";
        tooltip.add((oil.isEmpty()
            ? Component.translatable(key + "empty", String.format("%,d", CAPACITY))
            : Component.translatable(key + "contents", String.format("%,d", oil.getAmount()), String.format("%,d", CAPACITY)))
            .withStyle(ChatFormatting.GRAY));
    }
}
