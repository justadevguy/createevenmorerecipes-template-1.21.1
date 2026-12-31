package com.more_recipes.even_more_recipes.travel.flight;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;

/** A jetpack worn as a chestplate. Numbers in {@link Tier} are copied into the lang text and JEI. */
public class JetpackItem extends ArmorItem implements FlightTank.Holder {

    public static final class Tier {
        public static final Tier STANDARD = new Tier("jetpack", 2000, 0.13, 0.4, 0.02, 0.6, false);
        public static final Tier TITANIUM = new Tier("titanium_jetpack", 6000, 0.16, 0.6, 0.035, 1.0, true);

        public final String id;
        public final int capacity;
        /** Upward speed added each tick of thrust (gravity takes 0.08), and the cap. */
        public final double lift, maxClimb;
        /** Sideways push towards the movement keys each tick, and the speed cap. */
        public final float push;
        public final double maxSpeed;
        public final boolean hovers;

        public Tier(String id, int capacity, double lift, double maxClimb, double push, double maxSpeed, boolean hovers) {
            this.id = id;
            this.capacity = capacity;
            this.lift = lift;
            this.maxClimb = maxClimb;
            this.push = (float) push;
            this.maxSpeed = maxSpeed;
            this.hovers = hovers;
        }
    }

    /** mB burnt each tick of thrust (half with a jet grade fuel). */
    public static final int BURN = 2;

    private final Tier tier;

    public JetpackItem(Holder<ArmorMaterial> material, Tier tier, Properties properties) {
        super(material, Type.CHESTPLATE, properties);
        this.tier = tier;
    }

    public Tier tier() {
        return tier;
    }

    @Override
    public int capacity() {
        return tier.capacity;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return FlightTank.barWidth(stack, tier.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return FlightTank.BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        appendFuel(stack, tier.capacity, tooltip);
    }

    static void appendFuel(ItemStack stack, int capacity, List<Component> tooltip) {
        FluidStack held = FlightTank.contents(stack);
        String cap = String.format("%,d", capacity);
        tooltip.add((held.isEmpty()
            ? Component.translatable("createevenmorerecipes.jerrycan.empty", cap)
            : Component.translatable("createevenmorerecipes.jerrycan.contents", held.getHoverName(),
                String.format("%,d", held.getAmount()), cap)).withStyle(ChatFormatting.GRAY));
    }
}
