package com.more_recipes.even_more_recipes.culinary2.dining.client;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.eating.WellFed;
import com.more_recipes.even_more_recipes.culinary2.dining.BalancedDiet;
import com.more_recipes.even_more_recipes.culinary2.dining.FoodGroup;
import com.more_recipes.even_more_recipes.culinary2.dining.FoodJournal;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Client side of Culinary II chat 5 (Dining): the nutrition, food group and journal lines on food tooltips, the Well Fed / Balanced Diet
 * overlay and the Food Journal screen. Nothing here runs unless a food is hovered or one of the two effects is active; the overlay only
 * draws.
 */
public final class DiningClient {

    private static final ResourceLocation HUD = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "well_fed_hud");

    /** The last recent-foods list the groups were worked out for (the attachment hands out a new list on every change). */
    private static List<ResourceLocation> cachedFoods;
    private static Set<FoodGroup> cachedGroups = Set.of();

    private DiningClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DiningClient::registerLayers);
        NeoForge.EVENT_BUS.addListener(DiningClient::onTooltip);
    }

    /** From the Food Journal item (client side only). */
    public static void openJournal() {
        Minecraft.getInstance().setScreen(new JournalScreen());
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(HUD, DiningClient::renderHud);
    }

    // ---- tooltips -----------------------------------------------------------------------------------------------

    private static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null)
            return;
        List<Component> tip = event.getToolTip();
        tip.add(Component.translatable("createevenmorerecipes.food_info", food.nutrition(),
            String.format(Locale.ROOT, "%.1f", food.nutrition() * food.saturation() * 2)).withStyle(ChatFormatting.GRAY));
        Set<FoodGroup> groups = FoodGroup.of(stack);
        if (!groups.isEmpty()) {
            MutableComponent line = Component.translatable("createevenmorerecipes.food_groups").withStyle(ChatFormatting.GRAY);
            boolean first = true;
            for (FoodGroup group : groups) {
                line.append(first ? " " : ", ");
                line.append(Component.translatable(group.langKey()).withColor(group.colour()));
                first = false;
            }
            tip.add(line);
        }
        Player player = Minecraft.getInstance().player;
        if (player != null && stack.is(FoodJournal.FOODS) && !player.getData(FoodJournal.ENTRIES).contains(BuiltInRegistries.ITEM.getKey(stack.getItem())))
            tip.add(Component.translatable("createevenmorerecipes.journal.tooltip_new").withStyle(ChatFormatting.GOLD));
    }

    // ---- overlay ------------------------------------------------------------------------------------------------

    private static void renderHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.screen != null)
            return;
        MobEffectInstance wellFed = player.getEffect(WellFed.WELL_FED);
        MobEffectInstance balanced = player.getEffect(BalancedDiet.EFFECT);
        if (wellFed == null && balanced == null)
            return;
        List<ResourceLocation> recent = player.getData(WellFed.RECENT_FOODS);
        if (recent != cachedFoods) {
            cachedFoods = recent;
            cachedGroups = FoodGroup.of(recent);
        }
        Font font = mc.font;
        int x = 6;
        int y = 6;
        if (wellFed != null) {
            g.drawString(font, Component.translatable("createevenmorerecipes.hud.well_fed", roman(wellFed.getAmplifier() + 1), time(wellFed.getDuration()))
                .withStyle(ChatFormatting.GOLD), x, y, 0xFFFFFF, true);
            y += 10;
        }
        if (balanced != null) {
            g.drawString(font, Component.translatable("createevenmorerecipes.hud.balanced", roman(balanced.getAmplifier() + 1), time(balanced.getDuration()))
                .withStyle(ChatFormatting.GREEN), x, y, 0xFFFFFF, true);
            y += 10;
        }
        int px = x;
        for (FoodGroup group : FoodGroup.values()) {
            boolean have = cachedGroups.contains(group);
            g.fill(px, y, px + 9, y + 5, 0xFF000000);
            g.fill(px + 1, y + 1, px + 8, y + 4, have ? 0xFF000000 | group.colour() : 0xFF3A3A3A);
            px += 11;
        }
        g.drawString(font, Component.translatable("createevenmorerecipes.hud.groups", cachedGroups.size(), FoodGroup.values().length)
            .withStyle(ChatFormatting.GRAY), px + 2, y - 2, 0xFFFFFF, true);
    }

    private static String roman(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            default -> Integer.toString(level);
        };
    }

    private static String time(int ticks) {
        int seconds = ticks / 20;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }
}
