package com.more_recipes.even_more_recipes.culinary.chocolate;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** A chocolate egg: eating it also hands over one prize from the {@code gameplay/surprise_egg} loot table. */
public class SurpriseEggItem extends Item {

    public static final ResourceKey<LootTable> PRIZES = ResourceKey.create(Registries.LOOT_TABLE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gameplay/surprise_egg"));

    public SurpriseEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack rest = super.finishUsingItem(stack, level, entity);
        if (level instanceof ServerLevel server && entity instanceof Player player) {
            LootParams params = new LootParams.Builder(server)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.GIFT);
            server.getServer().reloadableRegistries().getLootTable(PRIZES).getRandomItems(params)
                .forEach(prize -> ItemHandlerHelper.giveItemToPlayer(player, prize));
        }
        return rest;
    }
}
