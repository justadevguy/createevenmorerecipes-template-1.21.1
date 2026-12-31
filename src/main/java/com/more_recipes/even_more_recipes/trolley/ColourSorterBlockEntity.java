package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Colour Sorter's colours, one per face (-1 = an open exit). A trolley painted one of the 16 dyes leaves through the
 * exits of that colour only; any other trolley (unpainted, or no exit of its colour) through the open exits only. Nothing
 * open and nothing matching = no route (the trolley stays where it is). The twin of the Sorting Yard, which sorts by address.
 */
public class ColourSorterBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private final byte[] colours = {-1, -1, -1, -1, -1, -1};

    public ColourSorterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** The colour of an exit, or null for an open one. */
    public DyeColor colour(Direction side) {
        byte id = colours[side.get3DDataValue()];
        return id < 0 ? null : DyeColor.byId(id);
    }

    /** Sets (or with null clears) the colour of an exit, updates the marker and the routes. */
    void setColour(Direction side, DyeColor colour) {
        byte id = colour == null ? -1 : (byte) colour.getId();
        if (colours[side.get3DDataValue()] == id)
            return;
        colours[side.get3DDataValue()] = id;
        if (level != null)
            level.setBlock(worldPosition, getBlockState().setValue(SortingYardBlock.SORTED.get(side), colour != null), 3);
        invalidateNetwork();
        notifyUpdate();
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        DyeColor paint = TrolleyPaint.dyeOf(stack);
        int matched = 0;
        int open = 0;
        for (Direction dir : Direction.values()) {
            int bit = 1 << dir.get3DDataValue();
            if ((mask & bit) == 0)
                continue;
            DyeColor own = colour(dir);
            if (own == null)
                open |= bit;
            else if (own == paint)
                matched |= bit;
        }
        return matched != 0 ? matched : open;
    }

    @Override
    protected boolean advancesRoundRobin() {
        return true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        boolean any = false;
        for (Direction dir : Direction.values()) {
            DyeColor own = colour(dir);
            if (own == null)
                continue;
            any = true;
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.sorter.exit",
                dir.getName(), Component.translatable("color.minecraft." + own.getName()))).withStyle(ChatFormatting.AQUA));
        }
        if (!any)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.sorter.none"))
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putByteArray("Colours", colours);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        byte[] saved = tag.getByteArray("Colours");
        for (int i = 0; i < 6; i++)
            colours[i] = i < saved.length ? saved[i] : -1;
    }
}
