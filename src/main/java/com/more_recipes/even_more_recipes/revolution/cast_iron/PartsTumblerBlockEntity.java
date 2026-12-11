package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Parts Tumbler BE: tumbles sand/gravel/slag/cobblestone into Casting Sand & Basic Slag (zero metal output).
 */
public class PartsTumblerBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 4.0;

    private final ItemStackHandler input = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler output = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final IItemHandler combined = new CombinedInvWrapper(input, output) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? input.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot > 0 ? output.extractItem(slot - 1, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private float progress;

    public PartsTumblerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combined;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        ItemStack in = input.getStackInSlot(0);
        if (speed < 1f || isOverStressed() || in.isEmpty()) {
            progress = 0;
            return;
        }
        ItemStack outStack = resolveOutput(in);
        if (outStack.isEmpty()) {
            progress = 0;
            return;
        }
        progress += speed / 16f;
        if (progress >= 30f) {
            if (!ItemHandlerHelper.insertItemStacked(output, outStack.copy(), true).isEmpty()) {
                return;
            }
            progress = 0;
            input.extractItem(0, 1, false);
            ItemHandlerHelper.insertItemStacked(output, outStack.copy(), false);
        }
    }

    private ItemStack resolveOutput(ItemStack in) {
        if (in.is(Items.SAND) || in.is(Items.RED_SAND)) {
            Item sand = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "casting_sand"));
            return sand != Items.AIR ? new ItemStack(sand) : ItemStack.EMPTY;
        }
        if (in.is(Items.GRAVEL) || in.is(Items.COBBLESTONE)) {
            Item slag = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "basic_slag"));
            return slag != Items.AIR ? new ItemStack(slag) : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = input.insertItem(0, stack.copy(), false);
        if (!player.isCreative()) {
            player.setItemInHand(hand, rem);
        }
    }

    public void extractToPlayer(Player player) {
        for (int i = 0; i < output.getSlots(); i++) {
            ItemStack extracted = output.extractItem(i, 64, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                return;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Input")) {
            input.deserializeNBT(registries, tag.getCompound("Input"));
        }
        if (tag.contains("Output")) {
            output.deserializeNBT(registries, tag.getCompound("Output"));
        }
        progress = tag.getFloat("Progress");
    }
}
