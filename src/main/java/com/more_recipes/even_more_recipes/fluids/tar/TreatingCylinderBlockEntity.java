package com.more_recipes.even_more_recipes.fluids.tar;

import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.coke_oven.TreatedWood;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Pressure Treating Cylinder: no power. Every {@link #CYCLE} ticks it soaks a charge of up to {@link #BATCH} planks
 * or logs in Creosote. Planks come out treated ({@link #PLANK_MB} mB each), a log as {@link #LOG_YIELD} Treated Planks
 * ({@link #LOG_MB} mB).
 */
public class TreatingCylinderBlockEntity extends BlockEntity implements CompressedMachine, IHaveGoggleInformation {

    public static final int CYCLE = 100;
    public static final int BATCH = 16;
    public static final int PLANK_MB = 30;
    public static final int LOG_MB = 100;
    public static final int LOG_YIELD = 5;

    private final boolean compressed;
    private final int batch;
    public final FluidTank tank;
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Automation: insert logs or planks into slot 0, take only from slot 1. */
    public final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 && takes(stack) ? items.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? items.extractItem(1, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && takes(stack);
        }
    };

    public TreatingCylinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.batch = compressed ? BATCH * 4 : BATCH;
        this.tank = new FluidTank(compressed ? 32000 : 4000,
            stack -> stack.getFluid() == WorkshopFluids.CREOSOTE.source().get()) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (level != null)
                    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 2);
            }
        };
    }

    public static boolean takes(ItemStack stack) {
        return stack.is(ItemTags.LOGS) || stack.is(ItemTags.PLANKS) && !stack.is(TreatedWood.PLANKS.get().asItem());
    }

    public void serverTick() {
        if (level.getGameTime() % CYCLE != 0)
            return;
        ItemStack in = items.getStackInSlot(0);
        if (in.isEmpty() || !takes(in))
            return;
        boolean log = in.is(ItemTags.LOGS);
        int cost = log ? LOG_MB : PLANK_MB;
        int yield = log ? LOG_YIELD : 1;
        ItemStack out = items.getStackInSlot(1);
        ItemStack product = new ItemStack(TreatedWood.PLANKS.get());
        int room = out.isEmpty() ? product.getMaxStackSize() : out.is(product.getItem()) ? out.getMaxStackSize() - out.getCount() : 0;
        int count = Math.min(Math.min(batch, in.getCount()), Math.min(room / yield, tank.getFluidAmount() / cost));
        if (count <= 0)
            return;
        tank.drain(count * cost, IFluidHandler.FluidAction.EXECUTE);
        items.extractItem(0, count, false);
        items.insertItem(1, product.copyWithCount(count * yield), false);
    }

    public ItemStack insert(ItemStack stack) {
        return takes(stack) ? items.insertItem(0, stack, false) : stack;
    }

    /** The product, or the waiting charge when there is none. */
    public ItemStack takeOut() {
        int slot = items.getStackInSlot(1).isEmpty() ? 0 : 1;
        return items.extractItem(slot, 64, false);
    }

    public List<ItemStack> contents() {
        return List.of(items.getStackInSlot(0), items.getStackInSlot(1));
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("     " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB")
            .withStyle(ChatFormatting.GOLD));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tank.writeToNBT(registries, tag);
        tag.put("Items", items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag);
        items.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
