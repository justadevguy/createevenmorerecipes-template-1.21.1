package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Used once: turns into an explorer map that marks the nearest Dread Sanctum. Kept when there is none to find. */
public class DreadChartItem extends Item {

    private static final TagKey<Structure> SANCTUMS = TagKey.create(Registries.STRUCTURE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dread_sanctum"));

    public DreadChartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server))
            return InteractionResultHolder.success(stack);
        BlockPos found = server.findNearestMapStructure(SANCTUMS, player.blockPosition(), 100, false);
        if (found == null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.dread.chart.none"), true);
            return InteractionResultHolder.fail(stack);
        }
        ItemStack map = MapItem.create(server, found.getX(), found.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(server, map);
        MapItemSavedData.addTargetDecoration(map, found, "+", MapDecorationTypes.RED_X);
        map.set(DataComponents.ITEM_NAME, Component.translatable("createevenmorerecipes.dread.chart.map"));
        level.playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.consume(ItemUtils.createFilledResult(stack, player, map));
    }
}
