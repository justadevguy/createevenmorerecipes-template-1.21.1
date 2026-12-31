package com.more_recipes.even_more_recipes.logistics2.cannon;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A Landing Net: the target of Package Cannons. Its Package Filter is its address (globs as on a Frogport); an empty
 * slot makes it a <i>fallback</i> net that only gets what no addressed net in range takes. A caught package goes
 * straight into the inventory the net faces; if that is full it waits in the net (up to {@value #MAX_HELD}, pushed again
 * every {@value #PUSH_INTERVAL} ticks), where funnels, hoppers or a Tube Port can also take it. A net that is full,
 * counting the shots already on their way to it, is not aimed at.
 */
public class LandingNetBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_HELD = 8;
    public static final int PUSH_INTERVAL = 10;

    private FilteringBehaviour filtering;
    private final List<ItemStack> held = new ArrayList<>();
    /** Shots on their way here (runtime only: a reload forgets them, which only makes the net look emptier). */
    private int incoming;
    private long caught;
    private String lastAddress = "";
    private int cooldown = PUSH_INTERVAL;
    private int clientHeld;
    private final IItemHandler handler = new HeldHandler();

    public LandingNetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == filterSide(state)))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem);
        behaviours.add(filtering);
    }

    /** The filter sits on the open side (opposite the face it fills). */
    static Direction filterSide(BlockState state) {
        return state.getValue(LandingNetBlock.FACING).getOpposite();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide)
            LandingNets.add(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null && !level.isClientSide)
            LandingNets.remove(this);
    }

    // ---- Targeting ----------------------------------------------------------------------------------------------

    public boolean hasAddress() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    public String address() {
        return hasAddress() ? PackageItem.getAddress(filtering.getFilter()) : "";
    }

    public boolean isFallback() {
        return !hasAddress();
    }

    /** Whether a cannon may aim this package here now. */
    public boolean accepts(ItemStack stack) {
        if (isRemoved() || !PackageItem.isPackage(stack) || held.size() + incoming >= MAX_HELD)
            return false;
        return !hasAddress() || PackageItem.matchAddress(stack, address());
    }

    /** Where shots land: the middle of the net, as a global point. */
    public Vec3 target() {
        return SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition));
    }

    void expect(int delta) {
        incoming = Math.max(0, incoming + delta);
    }

    // ---- Catching -----------------------------------------------------------------------------------------------

    private IItemHandler facedInventory() {
        Direction facing = getBlockState().getValue(LandingNetBlock.FACING);
        return level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
    }

    /** A shot arrives: into the faced inventory, else into the net. False (nothing taken) when both are full. */
    boolean receive(ItemStack stack) {
        IItemHandler inventory = facedInventory();
        ItemStack left = inventory == null ? stack : ItemHandlerHelper.insertItem(inventory, stack, false);
        if (!left.isEmpty()) {
            // Packages never stack, so "left" is the whole package: nothing was taken.
            if (held.size() >= MAX_HELD)
                return false;
            held.add(left);
        }
        caught++;
        lastAddress = PackageItem.getAddress(stack);
        changed();
        if (level instanceof ServerLevel server)
            server.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.WOOL_PLACE,
                net.minecraft.sounds.SoundSource.BLOCKS, 1f, 0.8f);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || held.isEmpty() || --cooldown > 0)
            return;
        cooldown = PUSH_INTERVAL;
        IItemHandler inventory = facedInventory();
        if (inventory == null)
            return;
        boolean moved = false;
        for (int i = held.size() - 1; i >= 0; i--) {
            ItemStack stack = held.get(i);
            ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, false);
            if (left.getCount() == stack.getCount())
                continue;
            moved = true;
            if (left.isEmpty())
                held.remove(i);
            else
                held.set(i, left);
        }
        if (moved)
            changed();
    }

    private void changed() {
        setChanged();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (clientHeld != held.size()) {
            clientHeld = held.size();
            sendData();
        }
    }

    int comparatorOutput() {
        return Math.min(15, (held.size() * 15 + MAX_HELD - 1) / MAX_HELD);
    }

    public long caught() {
        return caught;
    }

    public String lastAddress() {
        return lastAddress;
    }

    public IItemHandler handler() {
        return handler;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server) {
            for (ItemStack stack : held)
                Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, stack);
            held.clear();
        }
    }

    /** What funnels, hoppers and Tube Ports see: the waiting packages, take-only. */
    private class HeldHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return MAX_HELD;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < held.size() ? held.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= held.size() || amount <= 0)
                return ItemStack.EMPTY;
            ItemStack stack = held.get(slot);
            int count = Math.min(amount, stack.getCount());
            ItemStack out = stack.copyWithCount(count);
            if (!simulate) {
                if (count >= stack.getCount())
                    held.remove(slot);
                else
                    stack.shrink(count);
                changed();
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Caught", caught);
        tag.putString("LastAddress", lastAddress);
        if (clientPacket) {
            tag.putInt("Held", held.size());
        } else if (!held.isEmpty()) {
            ListTag list = new ListTag();
            for (ItemStack stack : held)
                list.add(stack.save(registries));
            tag.put("Packages", list);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        caught = tag.getLong("Caught");
        lastAddress = tag.getString("LastAddress");
        if (clientPacket) {
            clientHeld = tag.getInt("Held");
            return;
        }
        held.clear();
        for (Tag entry : tag.getList("Packages", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.parseOptional(registries, (CompoundTag) entry);
            if (!stack.isEmpty())
                held.add(stack);
        }
        clientHeld = held.size();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.package_cannon.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component address = hasAddress()
            ? Component.translatable(key + "address", PackageCannons.shown(address()))
            : Component.translatable(key + "fallback");
        tooltip.add(Component.literal("    ").append(address).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "caught", caught)).withStyle(ChatFormatting.GRAY));
        if (clientHeld > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "held", clientHeld, MAX_HELD))
                .withStyle(ChatFormatting.GOLD));
        return true;
    }
}
