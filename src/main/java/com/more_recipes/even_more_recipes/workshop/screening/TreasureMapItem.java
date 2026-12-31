package com.more_recipes.even_more_recipes.workshop.screening;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * A map to a buried cache. The first use picks a spot 80 to 240 blocks away (stored on the stack), later uses say the way,
 * and a use within {@link #REACH} blocks of it (any height) pays out the cache loot table and uses the map up.
 */
public class TreasureMapItem extends Item {

    private static final int REACH = 4, MIN = 80, MAX = 240;
    private static final String[] WAYS = {"east", "south_east", "south", "south_west", "west", "north_west", "north", "north_east"};
    private static final String KEY = "createevenmorerecipes.treasure_map.";
    private static final ResourceKey<LootTable> CACHE = ResourceKey.create(Registries.LOOT_TABLE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "treasure/map_cache"));

    public TreasureMapItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack map = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server))
            return InteractionResultHolder.success(map);
        CompoundTag tag = map.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.contains("X") || !level.dimension().location().toString().equals(tag.getString("Dimension"))) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            int distance = MIN + level.random.nextInt(MAX - MIN);
            tag.putInt("X", (int) Math.floor(player.getX() + Math.cos(angle) * distance));
            tag.putInt("Z", (int) Math.floor(player.getZ() + Math.sin(angle) * distance));
            tag.putString("Dimension", level.dimension().location().toString());
            map.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            say(player, Component.translatable(KEY + "marked", distance));
            return InteractionResultHolder.consume(map);
        }
        double dx = tag.getInt("X") + 0.5 - player.getX(), dz = tag.getInt("Z") + 0.5 - player.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > REACH) {
            int way = Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)), WAYS.length);
            say(player, Component.translatable(KEY + "point", (int) distance, Component.translatable(KEY + WAYS[way])));
            return InteractionResultHolder.consume(map);
        }
        LootParams params = new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, player.position())
            .create(LootContextParamSets.CHEST);
        for (ItemStack found : server.getServer().reloadableRegistries().getLootTable(CACHE).getRandomItems(params))
            player.getInventory().placeItemBackInInventory(found);
        level.playSound(null, player.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.PLAYERS, 1, 0.8f);
        say(player, Component.translatable(KEY + "found"));
        if (!player.isCreative())
            map.shrink(1);
        return InteractionResultHolder.consume(map);
    }

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }
}
