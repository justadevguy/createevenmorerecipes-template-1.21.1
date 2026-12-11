package com.more_recipes.even_more_recipes.fluids2.mending;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Mending Bath (non-kinetic): a 4000 mB tank of Liquid Experience that repairs ONE damaged item at a time, 2 durability
 * per 10 mB (5 mB per durability point), at 10 durability per 2 ticks (100 durability a second). Enchantments stay. An
 * Experience Nugget (30 mB) or a Bottle o' Enchanting (70 mB, leaves a Glass Bottle) put in is turned into fluid.
 */
public class MendingBathBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int MB_PER_DURABILITY = 5;
    public static final int DURABILITY_PER_STEP = 10;
    public static final int STEP_TICKS = 2;
    public static final int NUGGET_MB = 30;
    public static final int BOTTLE_MB = 70;

    private static final ResourceLocation NUGGET = ResourceLocation.fromNamespaceAndPath("create", "experience_nugget");

    public final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid() == Fluids2.LIQUID_EXPERIENCE.source().get()) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    /** The item being mended (one). */
    public final ItemStackHandler workInv = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
    /** Slot 0: mended items; slot 1: Glass Bottles left by Bottles o' Enchanting. */
    public final ItemStackHandler outputInv = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
    private final IFluidHandler fluidHandler = new BathFluids();
    private final IItemHandler allItems = new BathItems(true, true);
    private final IItemHandler inOnly = new BathItems(true, false);
    private final IItemHandler outOnly = new BathItems(false, true);
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);

    private boolean levelInit;
    private boolean dirty;
    private boolean working;

    public MendingBathBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler(@Nullable Direction side) {
        if (side == null)
            return allItems;
        return side == getBlockState().getValue(MendingBathBlock.FACING) || side == Direction.DOWN ? outOnly : inOnly;
    }

    public boolean isWorking() {
        return working;
    }

    /** MB of Liquid Experience an XP item is worth, 0 if it is none. */
    public static int xpValue(ItemStack stack) {
        if (stack.is(Items.EXPERIENCE_BOTTLE))
            return BOTTLE_MB;
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(NUGGET) ? NUGGET_MB : 0;
    }

    public static boolean isMendable(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && stack.isDamaged();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            fluidLevel.tickChaser();
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        long time = level.getGameTime();
        if (time % STEP_TICKS == 0)
            mend();
        if (time % 4 == 0)
            eject();
    }

    private void mend() {
        ItemStack stack = workInv.getStackInSlot(0);
        boolean was = working;
        if (stack.isEmpty()) {
            working = false;
        } else if (!isMendable(stack)) {
            // Fully repaired (or no longer damaged): move to the output.
            if (outputInv.insertItem(0, stack, true).isEmpty()) {
                outputInv.insertItem(0, stack, false);
                workInv.setStackInSlot(0, ItemStack.EMPTY);
                level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.4f, 1.2f);
            }
            working = false;
        } else {
            int affordable = tank.getFluidAmount() / MB_PER_DURABILITY;
            int points = Math.min(Math.min(DURABILITY_PER_STEP, stack.getDamageValue()), affordable);
            if (points <= 0) {
                working = false;
            } else {
                tank.drain(points * MB_PER_DURABILITY, IFluidHandler.FluidAction.EXECUTE);
                stack.setDamageValue(stack.getDamageValue() - points);
                workInv.setStackInSlot(0, stack);
                working = true;
            }
        }
        if (was != working)
            markDirty();
    }

    private void eject() {
        for (int slot = 0; slot < outputInv.getSlots(); slot++) {
            ItemStack out = outputInv.getStackInSlot(slot);
            if (out.isEmpty())
                continue;
            Direction facing = getBlockState().getValue(MendingBathBlock.FACING);
            BlockPos target = worldPosition.relative(facing);
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, target, facing.getOpposite());
            if (handler != null) {
                ItemStack rest = ItemHandlerHelper.insertItemStacked(handler, out.copyWithCount(1), false);
                if (rest.isEmpty())
                    outputInv.extractItem(slot, 1, false);
            } else if (level.getBlockState(target).getCollisionShape(level, target).isEmpty()) {
                Vec3 at = Vec3.atCenterOf(worldPosition).add(facing.getStepX() * 0.6, -0.2, facing.getStepZ() * 0.6);
                ItemEntity entity = new ItemEntity(level, at.x, at.y, at.z, outputInv.extractItem(slot, 1, false));
                entity.setDeltaMovement(facing.getStepX() * 0.1, 0.05, facing.getStepZ() * 0.1);
                level.addFreshEntity(entity);
            }
            return;
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, workInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Work", workInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        compound.putBoolean("Working", working);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        workInv.deserializeNBT(registries, compound.getCompound("Work"));
        outputInv.deserializeNBT(registries, compound.getCompound("Output"));
        working = compound.getBoolean("Working");
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            float target = tank.getFluidAmount() / (float) tank.getCapacity();
            if (levelInit)
                fluidLevel.chase(target, 0.3, Chaser.EXP);
            else
                fluidLevel.startWithValue(target);
            levelInit = true;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ItemStack stack = workInv.getStackInSlot(0);
        if (!stack.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.mending.mending",
                stack.getHoverName(), stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage()))
                .withStyle(working ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        if (!stack.isEmpty() && isMendable(stack) && tank.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.mending.empty"))
                .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** One tank, fill only (Liquid Experience). */
    private class BathFluids implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    /** Slot 0 takes a damaged item or an XP item; slot 1 is the output (mended items, then Glass Bottles). */
    private class BathItems implements IItemHandler {
        private final boolean in;
        private final boolean out;

        BathItems(boolean in, boolean out) {
            this.in = in;
            this.out = out;
        }

        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot == INPUT_SLOT)
                return workInv.getStackInSlot(0);
            ItemStack first = outputInv.getStackInSlot(0);
            return first.isEmpty() ? outputInv.getStackInSlot(1) : first;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!in || slot != INPUT_SLOT || stack.isEmpty())
                return stack;
            int xp = xpValue(stack);
            if (xp > 0) {
                int fits = tank.getSpace() / xp;
                int use = Math.min(stack.getCount(), fits);
                if (use <= 0)
                    return stack;
                if (!simulate) {
                    tank.fill(new FluidStack(Fluids2.LIQUID_EXPERIENCE.source().get(), xp * use), IFluidHandler.FluidAction.EXECUTE);
                    if (stack.is(Items.EXPERIENCE_BOTTLE))
                        ItemHandlerHelper.insertItemStacked(new SlotView(outputInv, 1), new ItemStack(Items.GLASS_BOTTLE, use), false);
                }
                return use >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - use);
            }
            if (isMendable(stack) && workInv.getStackInSlot(0).isEmpty() && stack.getCount() == 1) {
                if (!simulate)
                    workInv.setStackInSlot(0, stack.copy());
                return ItemStack.EMPTY;
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!out || slot != OUTPUT_SLOT)
                return ItemStack.EMPTY;
            ItemStack first = outputInv.extractItem(0, amount, simulate);
            return first.isEmpty() ? outputInv.extractItem(1, amount, simulate) : first;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == INPUT_SLOT ? 64 : 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return in && slot == INPUT_SLOT && (xpValue(stack) > 0 || isMendable(stack));
        }
    }

    /** A one-slot view of an item handler (for the stacked insert into the bottle slot). */
    private record SlotView(ItemStackHandler inv, int slot) implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int s) {
            return inv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int s, ItemStack stack, boolean simulate) {
            return inv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int s, int amount, boolean simulate) {
            return inv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int s) {
            return inv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int s, ItemStack stack) {
            return inv.isItemValid(slot, stack);
        }
    }
}
