package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Gear of the Drowned Vaults: Ballast Boots (walk the floor, currents and jets cannot shift you) and the Tidewrought set's mining. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class DiveGear {

    private static final TagKey<Item> BALLAST = TagKey.create(Registries.ITEM, id("ballast_boots"));
    private static final ResourceLocation WALK = id("ballast_walk");
    private static final ResourceLocation BRACE = id("ballast_brace");
    private static final ResourceLocation MINE = id("tidewrought_mining");
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};
    /** Extra pull downwards each tick; a jump (0.04 a tick) still climbs, slowly. */
    private static final double SINK = 0.025;

    private DiveGear() {}

    public static boolean weighted(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).is(BALLAST);
    }

    /** Both sides: a player's own movement is worked out on the client. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        boolean ballast = weighted(player) && player.isInWater() && !player.getAbilities().flying;
        if (ballast && !player.onGround() && !player.isPassenger())
            player.setDeltaMovement(player.getDeltaMovement().add(0, -SINK, 0));
        set(player, Attributes.WATER_MOVEMENT_EFFICIENCY, WALK, ballast ? 1 : 0);
        // The jets push with knockback
        set(player, Attributes.KNOCKBACK_RESISTANCE, BRACE, ballast ? 1 : 0);
        set(player, Attributes.SUBMERGED_MINING_SPEED, MINE, tidewrought(player) ? 0.8 : 0);
    }

    private static boolean tidewrought(Player player) {
        for (int i = 0; i < ARMOR.length; i++)
            if (!BuiltInRegistries.ITEM.getKey(player.getItemBySlot(ARMOR[i]).getItem()).equals(id("tidewrought_" + PIECES[i])))
                return false;
        return true;
    }

    private static void set(Player player, Holder<Attribute> attribute, ResourceLocation key, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null)
            return;
        if (amount == 0) {
            instance.removeModifier(key);
        } else if (!instance.hasModifier(key)) {
            instance.addTransientModifier(new AttributeModifier(key, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
