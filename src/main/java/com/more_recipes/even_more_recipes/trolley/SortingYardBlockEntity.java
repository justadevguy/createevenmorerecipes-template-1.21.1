package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Sorting Yard's addresses, one per face ("" = an open exit). A trolley whose address matches some exits leaves
 * through those only; any other trolley (and one with no address) through the open exits only. Nothing open and nothing
 * matching = no route (the trolley stays where it is).
 */
public class SortingYardBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private final String[] addresses = {"", "", "", "", "", ""};

    public SortingYardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public String address(Direction side) {
        return addresses[side.get3DDataValue()];
    }

    /** Sets (or with "" clears) the address of an exit, updates the marker and the routes. */
    void setAddress(Direction side, String address) {
        if (address(side).equals(address))
            return;
        addresses[side.get3DDataValue()] = address;
        if (level != null) {
            BlockState state = getBlockState();
            level.setBlock(worldPosition, state.setValue(SortingYardBlock.SORTED.get(side), !address.isEmpty()), 3);
        }
        SortingYardBlock.changed(this);
        notifyUpdate();
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        String address = TrolleyItem.address(stack);
        int matched = 0;
        int open = 0;
        for (Direction dir : Direction.values()) {
            int bit = 1 << dir.get3DDataValue();
            if ((mask & bit) == 0)
                continue;
            String own = address(dir);
            if (own.isEmpty())
                open |= bit;
            else if (!address.isEmpty() && PackageItem.matchAddress(address, own))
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
            String own = address(dir);
            if (own.isEmpty())
                continue;
            any = true;
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.yard.exit",
                dir.getName(), own))
                .withStyle(ChatFormatting.AQUA));
        }
        if (!any)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.yard.none"))
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        for (int i = 0; i < 6; i++)
            if (!addresses[i].isEmpty())
                tag.putString("Exit" + i, addresses[i]);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        for (int i = 0; i < 6; i++)
            addresses[i] = tag.getString("Exit" + i);
    }
}
