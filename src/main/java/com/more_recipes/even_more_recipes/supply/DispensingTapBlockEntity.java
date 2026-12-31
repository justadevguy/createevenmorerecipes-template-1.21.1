package com.more_recipes.even_more_recipes.supply;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;

import java.util.List;
import com.more_recipes.even_more_recipes.supply.control.Reservations;

/**
 * Dispensing Tap: fills the container in the player's hand straight from the network's tanks (the ones behind Fluid
 * Stock Links, same dimension). The fluid is the marker's set on it, else the container's own, else the network's only
 * one.
 */
public class DispensingTapBlockEntity extends NetworkBlockEntity {

    private FluidStack filter = FluidStack.EMPTY;

    public DispensingTapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidStack filter() {
        return filter;
    }

    public boolean accepts(ItemStack stack) {
        return stack.getItem() instanceof FluidMarkerItem || stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
    }

    public void use(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.getItem() instanceof FluidMarkerItem) {
            filter = FluidStock.fluid(stack);
            setChanged();
            player.displayClientMessage(filter.isEmpty()
                ? Component.translatable("createevenmorerecipes.dispensing_tap.cleared")
                : Component.translatable("createevenmorerecipes.dispensing_tap.set", filter.getHoverName()), true);
            return;
        }
        FluidStack wanted = filter;
        if (wanted.isEmpty())
            wanted = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        if (wanted.isEmpty()) {
            List<NetworkTanks.Entry> totals = NetworkTanks.totals(level, network);
            if (totals.size() == 1)
                wanted = totals.get(0).fluid();
            else {
                say(player, totals.isEmpty() ? "empty" : "pick");
                return;
            }
        }
        if (getBlockState().is(SupplyChain.COMPRESSED_DISPENSING_TAP.get()) && stack.getCount() > 1) {
            fillStack(player, hand, wanted);
            return;
        }
        FluidActionResult result = FluidUtil.tryFillContainerAndStow(stack, source(wanted),
            new PlayerMainInvWrapper(player.getInventory()), Integer.MAX_VALUE, player, true);
        if (!result.isSuccess()) {
            say(player, "none");
            return;
        }
        player.setItemInHand(hand, result.getResult());
        level.playSound(null, worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1f, 1f);
    }

    /** The network's tanks of one fluid, less what is reserved. */
    private IFluidHandler source(FluidStack wanted) {
        ItemStack standIn = FluidStock.of(wanted);
        int limit = Integer.MAX_VALUE;
        if (Reservations.reserved(network, standIn) > 0)
            limit = Reservations.free(network, standIn, NetworkTanks.totals(level, network).stream()
                .filter(entry -> FluidStack.isSameFluidSameComponents(entry.fluid(), FluidStock.fluid(standIn)))
                .mapToInt(entry -> (int) Math.min(Integer.MAX_VALUE, entry.amount())).sum());
        return new Source(NetworkTanks.handlers(level, network), wanted, limit);
    }

    /** The Compressed tap fills the whole held stack, one container at a time, while the tanks have enough. */
    private void fillStack(Player player, InteractionHand hand, FluidStack wanted) {
        PlayerMainInvWrapper inventory = new PlayerMainInvWrapper(player.getInventory());
        int filled = 0;
        for (int left = player.getItemInHand(hand).getCount(); left > 0; left--) {
            // A fresh source each time: the reservation limit counts what was already taken.
            FluidActionResult result = FluidUtil.tryFillContainerAndStow(player.getItemInHand(hand), source(wanted),
                inventory, Integer.MAX_VALUE, player, true);
            if (!result.isSuccess())
                break;
            player.setItemInHand(hand, result.getResult());
            filled++;
        }
        if (filled == 0)
            say(player, "none");
        else
            level.playSound(null, worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1f, 1f);
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable("createevenmorerecipes.dispensing_tap." + key)
            .withStyle(ChatFormatting.RED), true);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!filter.isEmpty())
            tag.put("Filter", filter.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        filter = tag.contains("Filter") ? FluidStack.parseOptional(registries, tag.getCompound("Filter")) : FluidStack.EMPTY;
    }

    /** The tanks' stock of one fluid as a single drain-only tank. */
    private record Source(List<IFluidHandler> tanks, FluidStack fluid, int limit) implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.isSameFluidSameComponents(resource, fluid) ? drain(resource.getAmount(), action)
                : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            maxDrain = Math.min(maxDrain, limit);
            int total = 0;
            for (IFluidHandler tank : tanks) {
                if (total >= maxDrain)
                    break;
                total += tank.drain(fluid.copyWithAmount(maxDrain - total), action).getAmount();
            }
            return total == 0 ? FluidStack.EMPTY : fluid.copyWithAmount(total);
        }
    }
}
