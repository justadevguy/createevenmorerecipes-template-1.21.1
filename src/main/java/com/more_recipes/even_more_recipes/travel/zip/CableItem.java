package com.more_recipes.even_more_recipes.travel.zip;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Rope or steel cable: click one anchor, then another, to string a line between them. */
public class CableItem extends Item {

    private final boolean steel;

    public CableItem(Properties properties, boolean steel) {
        super(properties);
        this.steel = steel;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player == null || !(level.getBlockEntity(pos) instanceof CableAnchorBlockEntity anchor))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        BlockPos first = tag.contains("Anchor") ? BlockPos.of(tag.getLong("Anchor")) : null;
        if (first == null || first.equals(pos)
                || !(level.getBlockEntity(first) instanceof CableAnchorBlockEntity other)) {
            tag.putLong("Anchor", pos.asLong());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            message(player, "first", CableMath.maxSpan(steel));
            return InteractionResult.SUCCESS;
        }

        String problem = null;
        int cost = CableMath.cost(first, pos);
        if (anchor.linkTo(first) != null)
            problem = "linked";
        else if (!SableCompat.sameFrame(level, first, pos))
            problem = "frame";
        else if (CableMath.length(first, pos) > CableMath.maxSpan(steel))
            problem = "too_long";
        else if (anchor.links().size() >= anchor.maxLinks() || other.links().size() >= other.maxLinks())
            problem = "full";
        else if (!player.hasInfiniteMaterials() && stack.getCount() < cost)
            problem = "short";
        else if (obstructed(level, first, pos))
            problem = "blocked";
        if (problem != null) {
            message(player, problem, cost);
            return InteractionResult.SUCCESS;
        }

        anchor.add(first, steel, cost);
        other.add(pos, steel, cost);
        stack.remove(DataComponents.CUSTOM_DATA);
        stack.consume(cost, player);
        level.playSound(null, pos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1, 0.9f);
        message(player, "strung", cost);
        return InteractionResult.SUCCESS;
    }

    private static void message(Player player, String key, int number) {
        player.displayClientMessage(Component.translatable(Ziplines.TEXT + key, number), true);
    }

    /** Whether a block with a collision shape sits on the cable's curve, away from the two anchors. */
    private boolean obstructed(Level level, BlockPos a, BlockPos b) {
        double length = CableMath.length(a, b);
        for (double along = 1; along < length - 1; along += 0.5) {
            Vec3 point = CableMath.point(a, b, steel, along / length);
            BlockPos at = BlockPos.containing(point);
            if (!at.equals(a) && !at.equals(b) && !level.getBlockState(at).getCollisionShape(level, at).isEmpty())
                return true;
        }
        return false;
    }
}
