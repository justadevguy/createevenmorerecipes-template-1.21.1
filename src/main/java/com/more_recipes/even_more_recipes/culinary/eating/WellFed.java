package com.more_recipes.even_more_recipes.culinary.eating;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The Well Fed variety bonus (Culinary chat 1; no mixin, no spoilage). Every food a player eats goes into a list of their last
 * {@value #WINDOW} foods (a player attachment, lost on death). The number of different foods in that list is the variety:
 * 3 or 4 different give level I, 5 or 6 level II, 7 or 8 level III; a Feast adds one level (max IV). Well Fed gives one heart
 * per level and lasts 1 minute (Snack), 5 minutes (Meal) or 10 minutes (Feast); a Snack only counts toward the list unless the
 * variety is already high. Eating the same food over and over keeps the variety at 1, so there is no bonus.
 */
public final class WellFed {

    /** How many of the last foods the variety looks at. */
    public static final int WINDOW = 8;
    public static final int MAX_LEVEL = 4;

    /** Foods that never count (spoiled or dangerous ones), so eating them neither adds variety nor gives a bonus. */
    public static final TagKey<Item> IGNORED = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "well_fed_ignored"));

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<MobEffect, WellFedEffect> WELL_FED = EFFECTS.register("well_fed", WellFedEffect::new);
    /** The last foods a player ate, oldest first (synced to the client for the HUD of Culinary II chat 5). */
    public static final Supplier<AttachmentType<List<ResourceLocation>>> RECENT_FOODS = ATTACHMENTS.register("recent_foods",
        () -> AttachmentType.builder(() -> List.<ResourceLocation>of()).serialize(ResourceLocation.CODEC.listOf())
            .sync(ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list())).build());

    private WellFed() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
        ATTACHMENTS.register(modEventBus);
    }

    /** Whether this stack is a food that takes part in the variety bonus. */
    public static boolean counts(ItemStack stack) {
        return stack.has(DataComponents.FOOD) && !stack.is(IGNORED);
    }

    /** The Well Fed level a variety and a tier give (0 = none). */
    public static int level(int variety, FoodTier tier) {
        int base = variety >= 7 ? 3 : variety >= 5 ? 2 : variety >= 3 ? 1 : 0;
        if (tier == FoodTier.SNACK && base < 2)
            return 0;
        if (base == 0)
            return 0;
        return Math.min(MAX_LEVEL, base + tier.bonusLevels());
    }

    /** Called on the server when {@code player} has finished eating or drinking {@code eaten}. */
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (!counts(eaten))
            return;
        FoodProperties food = eaten.get(DataComponents.FOOD);
        List<ResourceLocation> recent = new ArrayList<>(player.getData(RECENT_FOODS));
        recent.add(BuiltInRegistries.ITEM.getKey(eaten.getItem()));
        while (recent.size() > WINDOW)
            recent.remove(0);
        player.setData(RECENT_FOODS, List.copyOf(recent));
        int variety = new HashSet<>(recent).size();
        FoodTier tier = FoodTier.of(food);
        int level = level(variety, tier);
        if (level <= 0)
            return;
        player.addEffect(new MobEffectInstance(WELL_FED, tier.ticks(), level - 1, false, true, true));
        player.displayClientMessage(Component.translatable("createevenmorerecipes.well_fed.gain", level, variety, WINDOW), true);
    }
}
