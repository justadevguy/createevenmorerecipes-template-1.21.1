package com.more_recipes.even_more_recipes.trades.fibre;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Knitted wear (Knit Cap, Scarf, Knit Socks): an item that sits in an armor slot (shift-click, right-click or the slot itself)
 * and is drawn as its item model there. It has no armor value; being in the item tag {@code minecraft:freeze_immune_wearables} it
 * stops powder snow from freezing the wearer, like leather armor.
 */
public class KnitwearItem extends Item implements Equipable {

    private final EquipmentSlot slot;

    public KnitwearItem(Properties properties, EquipmentSlot slot) {
        super(properties.stacksTo(1));
        this.slot = slot;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return slot;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }
}
