package com.more_recipes.even_more_recipes.containerkit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Items that keep items (bags, pouches, kits, lunch boxes), each from one call:
 * <pre>{@code ContainerKit.container("lunch_tin", ContainerSpec.of(1).food().eats());}</pre>
 * The item holds up to six rows in a chest window, takes stacks clicked onto it in an inventory, never holds another
 * container, and can eat from itself, collect pickups or refill the hand ({@link ContainerSpec}). Items, creative tab and
 * events follow from {@link #init} and {@link #tabItems}. Written by {@code tools/tables/containers_table.py}.
 */
public final class ContainerKit {

    private static final List<DeferredItem<ContainerItem>> ALL = new ArrayList<>();
    /** Hands whose stack was just used (server): refilled at the end of the tick if it ran out. */
    private static final Map<UUID, Used> USED = new HashMap<>();

    private record Used(InteractionHand hand, Item item) {}

    private ContainerKit() {}

    public static DeferredItem<ContainerItem> container(String id, ContainerSpec spec) {
        TagKey<Item> holds = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "containers/" + id));
        DeferredItem<ContainerItem> item = CreateEvenMoreRecipes.ITEMS.registerItem(id,
            properties -> new ContainerItem(properties.stacksTo(1), spec, holds));
        ALL.add(item);
        return item;
    }

    /** From the mod constructor. */
    public static void init() {
        GeneratedContainers.init();
        NeoForge.EVENT_BUS.addListener(ContainerKit::pickup);
        NeoForge.EVENT_BUS.addListener(ContainerKit::tick);
        NeoForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player)
                for (InteractionHand hand : InteractionHand.values()) {
                    ItemStack held = player.getItemInHand(hand);
                    if (held.getItem() instanceof net.minecraft.world.item.BlockItem block
                        && block.getBlock() == event.getPlacedBlock().getBlock()) {
                        used(player, hand, held);
                        break;
                    }
                }
        });
        NeoForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Finish event) -> {
            if (event.getEntity() instanceof ServerPlayer player)
                used(player, player.getUsedItemHand(), event.getItem());
        });
        NeoForge.EVENT_BUS.addListener((PlayerDestroyItemEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getHand() != null)
                used(player, event.getHand(), event.getOriginal());
        });
    }

    private static void used(Player player, InteractionHand hand, ItemStack stack) {
        if (!stack.isEmpty() && !(stack.getItem() instanceof ContainerItem))
            USED.put(player.getUUID(), new Used(hand, stack.getItem()));
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (USED.isEmpty() || !(event.getEntity() instanceof ServerPlayer player))
            return;
        Used used = USED.remove(player.getUUID());
        if (used == null || !player.getItemInHand(used.hand()).isEmpty())
            return;
        for (ItemStack stack : player.getInventory().items)
            if (stack.getItem() instanceof ContainerItem container && container.spec.refills && !container.isOpen(player, stack)) {
                ItemStack found = container.takeStack(stack, used.item());
                if (!found.isEmpty()) {
                    player.setItemInHand(used.hand(), found);
                    return;
                }
            }
    }

    private static void pickup(ItemEntityPickupEvent.Pre event) {
        Player player = event.getPlayer();
        ItemEntity entity = event.getItemEntity();
        if (player.level().isClientSide || entity.hasPickUpDelay() || event.canPickup() == TriState.FALSE)
            return;
        ItemStack found = entity.getItem();
        int before = found.getCount();
        ItemStack left = found.copy();
        for (ItemStack stack : player.getInventory().items)
            if (!left.isEmpty() && stack.getItem() instanceof ContainerItem container && container.spec.collects
                && !container.isOpen(player, stack) && container.collects(stack, left))
                left = container.insert(stack, left);
        if (left.getCount() == before)
            return;
        player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.4f);
        player.take(entity, before - left.getCount());
        if (left.isEmpty()) {
            entity.discard();
            event.setCanPickup(TriState.FALSE);
        } else {
            entity.setItem(left);
        }
    }

    public static List<ItemStack> tabItems() {
        return ALL.stream().map(item -> new ItemStack(item.get())).toList();
    }
}
