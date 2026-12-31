package com.more_recipes.even_more_recipes.logistics2.tube;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Package Tube Junction: one Package Filter slot on the top face. An empty slot is no rule (packages go any way); a
 * filter's address (globs like {@code *} work, a blank filter matches packages without an address) sends matching
 * packages out of {@code output} only and the others through every side but {@code output}.
 */
public class TubeJunctionBlockEntity extends PackagePartBlockEntity implements IHaveGoggleInformation {

    private FilteringBehaviour filtering;

    public TubeJunctionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem)
            .withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    public boolean hasFilter() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    /** The filter's address pattern ("" for a blank filter or none). */
    public String pattern() {
        return hasFilter() ? PackageItem.getAddress(filtering.getFilter()) : "";
    }

    public boolean matches(ItemStack stack) {
        return hasFilter() && PackageItem.matchAddress(stack, pattern());
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        BlockState state = getBlockState();
        int output = 1 << state.getValue(TubeJunctionBlock.OUTPUT).get3DDataValue();
        if (state.getValue(PackagePartBlock.POWERED))
            return mask & ~output;
        if (!hasFilter())
            return mask;
        return matches(stack) ? mask & output : mask & ~output;
    }

    @Override
    protected boolean advancesRoundRobin() {
        return true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(hasFilter()
            ? Component.translatable("createevenmorerecipes.logistics2.tube.junction.routes", PackageTubes.shown(pattern()))
            : Component.translatable("createevenmorerecipes.logistics2.tube.junction.no_rule")).withStyle(ChatFormatting.AQUA));
        if (getBlockState().getValue(PackagePartBlock.POWERED))
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.logistics2.tube.junction.closed")).withStyle(ChatFormatting.GOLD));
        return true;
    }
}
