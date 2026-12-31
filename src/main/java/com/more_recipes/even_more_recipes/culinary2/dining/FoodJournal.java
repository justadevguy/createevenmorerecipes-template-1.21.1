package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The Food Journal (Culinary II chat 5): a player attachment that remembers every food of the {@code culinary_foods} tag the player has
 * ever eaten (kept on death, synced to the client for the journal screen). Event driven: one list lookup per meal, nothing ticks.
 * Milestones ({@link #MILESTONES}) only give a message; the {@value #HAT_MILESTONE}th food also gives the cosmetic Chef's Hat once
 * (the list never shrinks, so the number is crossed once). No gem, metal or food reward exists.
 */
public final class FoodJournal {

    public static final List<Integer> MILESTONES = List.of(25, 50, 100, 150, 200);
    public static final int HAT_MILESTONE = 100;
    /** Every food the journal tracks. */
    public static final TagKey<Item> FOODS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "culinary_foods"));

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    /** The foods a player has eaten, oldest first. */
    public static final Supplier<AttachmentType<List<ResourceLocation>>> ENTRIES = ATTACHMENTS.register("food_journal",
        () -> AttachmentType.builder(() -> List.<ResourceLocation>of()).serialize(ResourceLocation.CODEC.listOf())
            .sync(ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list())).copyOnDeath().build());

    public static final DeferredItem<FoodJournalItem> JOURNAL = CreateEvenMoreRecipes.ITEMS.registerItem("food_journal", FoodJournalItem::new,
        new Item.Properties().stacksTo(1));
    public static final DeferredItem<ChefHatItem> CHEFS_HAT = CreateEvenMoreRecipes.ITEMS.registerItem("chefs_hat", ChefHatItem::new,
        new Item.Properties().stacksTo(1));

    private FoodJournal() {}

    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
    }

    /** Loading the class registers the items. */
    public static void init() {}

    /** How many foods the journal tracks (the size of the {@code culinary_foods} tag). */
    public static int total() {
        return BuiltInRegistries.ITEM.getTag(FOODS).map(set -> set.size()).orElse(0);
    }

    /** Called on the server when a player has finished eating {@code eaten}. */
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (!eaten.is(FOODS))
            return;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(eaten.getItem());
        List<ResourceLocation> entries = player.getData(ENTRIES);
        if (new HashSet<>(entries).contains(id))
            return;
        List<ResourceLocation> next = new ArrayList<>(entries);
        next.add(id);
        player.setData(ENTRIES, List.copyOf(next));
        int count = next.size();
        player.displayClientMessage(Component.translatable("createevenmorerecipes.journal.new", eaten.getHoverName(), count, total()), true);
        if (MILESTONES.contains(count)) {
            player.sendSystemMessage(Component.translatable("createevenmorerecipes.journal.milestone", count));
            if (count == HAT_MILESTONE) {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(CHEFS_HAT.get()));
                player.sendSystemMessage(Component.translatable("createevenmorerecipes.journal.hat"));
            }
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(JOURNAL.toStack(), CHEFS_HAT.toStack());
    }
}
