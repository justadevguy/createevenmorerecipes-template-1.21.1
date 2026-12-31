package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fire Control Panel as an item: sneak + right-click a detector (any redstone source) or an output (Factory Siren, Sprinkler,
 * Warning Beacon) to link it (again to unlink), up to {@link FireControlPanelBlockEntity#MAX_LINKS}; sneak + right-click in the air
 * clears the links. The links go into the panel when it is placed (or into a placed panel, sneak-clicked with this item).
 */
public class FireControlPanelItem extends BlockItem {

    public FireControlPanelItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static List<BlockPos> links(ItemStack stack) {
        List<BlockPos> out = new ArrayList<>();
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null)
            for (long l : data.copyTag().getLongArray("PanelLinks"))
                out.add(BlockPos.of(l));
        return out;
    }

    private static void save(ItemStack stack, List<BlockPos> links) {
        if (links.isEmpty()) {
            clear(stack);
            return;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putLongArray("PanelLinks", links.stream().mapToLong(BlockPos::asLong).toArray());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static void clear(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null)
            return;
        CompoundTag tag = data.copyTag();
        tag.remove("PanelLinks");
        if (tag.isEmpty())
            stack.remove(DataComponents.CUSTOM_DATA);
        else
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack held = context.getItemInHand();
        if (player != null && player.isShiftKeyDown() && state.getBlock() instanceof FireControlPanelBlock && !links(held).isEmpty()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof FireControlPanelBlockEntity be) {
                be.addLinks(links(held), player);
                clear(held);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        FireControl.Role role = FireControl.roleOf(state);
        if (player == null || !player.isShiftKeyDown() || role == FireControl.Role.NONE)
            return super.useOn(context);
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        List<BlockPos> links = links(stack);
        String key;
        if (links.remove(pos))
            key = "createevenmorerecipes.pyro.panel_unlink";
        else if (links.size() >= FireControlPanelBlockEntity.MAX_LINKS) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.panel_full", FireControlPanelBlockEntity.MAX_LINKS), true);
            return InteractionResult.CONSUME;
        } else {
            links.add(pos.immutable());
            key = role == FireControl.Role.INPUT ? "createevenmorerecipes.pyro.panel_link_input" : "createevenmorerecipes.pyro.panel_link_output";
        }
        save(stack, links);
        player.displayClientMessage(Component.translatable(key, state.getBlock().getName(), links.size(), FireControlPanelBlockEntity.MAX_LINKS), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() || links(stack).isEmpty())
            return super.use(level, player, hand);
        if (!level.isClientSide) {
            clear(stack);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.panel_cleared"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int n = links(stack).size();
        if (n > 0)
            tooltip.add(Component.translatable("createevenmorerecipes.pyro.panel_item_links", n, FireControlPanelBlockEntity.MAX_LINKS)
                .withStyle(ChatFormatting.GRAY));
    }
}
