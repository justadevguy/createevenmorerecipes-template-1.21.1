package com.more_recipes.even_more_recipes.travel.flight;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * A glider worn in the chest slot. It flies through NeoForge's elytra hooks, so no mixin is needed; the canvas one
 * adds drag and a speed cap on the flying client, which owns the player's motion.
 */
public class GliderItem extends Item implements Equipable {

    public static final class Tier {
        public static final Tier CANVAS = new Tier("canvas_glider", 240, 0.985, 0.9);
        public static final Tier STEEL = new Tier("steel_glider", 900, 1.0, 1.8);

        public final String id;
        /** Seconds of flight before it needs repair. */
        public final int durability;
        final double drag;
        final double maxSpeed;

        public Tier(String id, int durability, double drag, double maxSpeed) {
            this.id = id;
            this.durability = durability;
            this.drag = drag;
            this.maxSpeed = maxSpeed;
        }
    }

    private final Tier tier;
    private final Supplier<Ingredient> repair;
    private final ResourceLocation texture;

    public GliderItem(Properties properties, Tier tier, Supplier<Ingredient> repair) {
        super(properties.durability(tier.durability));
        this.tier = tier;
        this.repair = repair;
        this.texture = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/" + tier.id + ".png");
    }

    /** The wing texture, on the vanilla elytra layout. */
    public ResourceLocation texture() {
        return texture;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return repair.get().test(with);
    }

    @Override
    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    @Override
    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        Level level = entity.level();
        if (level.isClientSide) {
            Vec3 motion = entity.getDeltaMovement();
            double speed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            double scale = speed > tier.maxSpeed ? tier.maxSpeed / speed : tier.drag;
            if (scale < 1)
                entity.setDeltaMovement(motion.x * scale, motion.y, motion.z * scale);
        } else if ((flightTicks + 1) % 10 == 0) {
            if ((flightTicks + 1) % 20 == 0)
                stack.hurtAndBreak(1, entity, EquipmentSlot.CHEST);
            entity.gameEvent(GameEvent.ELYTRA_GLIDE);
        }
        return true;
    }
}
