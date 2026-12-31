package com.more_recipes.even_more_recipes.logistics2.fluid;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Tank Port: the receiving end of a canister delivery. Packages of canisters it receives (from a Frogport on top, a
 * funnel, a click) are emptied into the tank it faces; the empties wait in its buffer and every
 * {@link #SEND_INTERVAL} ticks it packs them and sends them to the address on its sign (usually the Fluid Packager
 * that filled them), so canisters circulate on their own. Without a sign the empties stay, and once the buffer is
 * full it takes no more packages. Its target inventory shows only those empties, so a Stock Link on it advertises
 * them and nothing else.
 */
public class TankPortBlockEntity extends CanisterPackagerBlockEntity {

    public static final int SEND_INTERVAL = 10;

    private IItemHandler view;
    private int timer;

    public TankPortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerPortCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<TankPortBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }

    @Override
    protected IItemHandler canisterView() {
        if (view == null)
            view = new EmptiesView(this);
        return view;
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide || ++timer % SEND_INTERVAL != 0)
            return;
        sendEmpties();
    }

    private void sendEmpties() {
        if (!heldBox.isEmpty() || animationTicks != 0 || !queuedExitingPackages.isEmpty() || emptiesInBuffer() == 0)
            return;
        updateSignAddress();
        if (signBasedAddress == null || signBasedAddress.isBlank())
            return;
        attemptToSend(null);
    }

    /** Create's redstone pulse would send without checking the sign: empties only ever leave addressed. */
    @Override
    public void activate() {}

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.tank_port")));
        addTankLines(tooltip);
        tooltip.add(signBasedAddress == null || signBasedAddress.isBlank()
            ? Component.literal("    ").append(Component.translatable("createevenmorerecipes.tank_port.no_sign")
                .withStyle(ChatFormatting.GOLD))
            : line("returns", value(signBasedAddress)));
        return true;
    }

    /** The empties, given out (never taken in) for the packager code to pack. */
    private record EmptiesView(TankPortBlockEntity owner) implements CanisterView {

        @Override
        public int getSlots() {
            return owner.buffer().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return owner.buffer().getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return owner.buffer().extractItem(slot, amount, simulate);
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
}
