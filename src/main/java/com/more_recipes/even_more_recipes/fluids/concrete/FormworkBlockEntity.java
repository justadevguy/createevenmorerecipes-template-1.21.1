package com.more_recipes.even_more_recipes.fluids.concrete;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.decor.ConcreteDecor;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Formwork's block entity: a 250 mB fill-only tank (Liquid Concrete only) and a one-slot dye holder and a one-slot rebar holder (Reinforced Concrete). When the tank
 * is full a timer runs; after {@value #SET_TICKS} ticks the block is replaced by concrete (the dye in the slot, if any,
 * is used up). The tank is synced for the renderer.
 */
public class FormworkBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 250;
    public static final int SET_TICKS = 600;

    public final FluidTank tank;
    public final ItemStackHandler dyeInv;
    /** F11b: one Steel Rod or Rebar (Industry IV's Rebar Mill) makes the pour Reinforced Concrete. */
    public final ItemStackHandler rebarInv;
    /** Item tag {@code createevenmorerecipes:rebar}: {@code #gated/rods/steel} and {@code createevenmorerecipes:rebar}. */
    public static final TagKey<net.minecraft.world.item.Item> REBAR =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "rebar"));
    private final IFluidHandler fillOnly = new FillOnly();
    private final IItemHandler dyeOnly = new DyeOnly();
    private int settingTicks;
    private boolean dirty;

    public FormworkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, stack -> stack.getFluid() == ExpansionFluids.LIQUID_CONCRETE.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        dyeInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof DyeItem;
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        rebarInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(REBAR);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fillOnly;
    }

    public IItemHandler itemHandler() {
        return dyeOnly;
    }

    public boolean isFull() {
        return tank.getFluidAmount() >= CAPACITY;
    }

    public int setPercent() {
        return Math.min(100, settingTicks * 100 / SET_TICKS);
    }

    /**
     * The block the Formwork turns into: Reinforced Concrete with a rebar (steel rod) in its slot, else poured concrete in
     * the dye's colour (light gray without a dye).
     */
    private Block resultBlock() {
        if (!rebarInv.getStackInSlot(0).isEmpty())
            return ConcreteDecor.REINFORCED_CONCRETE.get();
        ItemStack dye = dyeInv.getStackInSlot(0);
        DyeColor colour = dye.getItem() instanceof DyeItem item ? item.getDyeColor() : DyeColor.LIGHT_GRAY;
        return ConcreteDecor.POURED.get(colour).block().get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (!isFull()) {
            settingTicks = 0;
            return;
        }
        if (++settingTicks >= SET_TICKS) {
            Block result = resultBlock();
            ItemStack dye = dyeInv.getStackInSlot(0);
            if (!rebarInv.getStackInSlot(0).isEmpty())
                rebarInv.extractItem(0, 1, false);
            else if (dye.getItem() instanceof DyeItem)
                dyeInv.extractItem(0, 1, false);
            // The remaining dye is dropped by destroy() when the block entity goes.
            level.setBlock(worldPosition, result.defaultBlockState(), 3);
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
        ItemHelper.dropContents(level, worldPosition, dyeInv);
        ItemHelper.dropContents(level, worldPosition, rebarInv);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("SettingTicks", settingTicks);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Dye", dyeInv.serializeNBT(registries));
        compound.put("Rebar", rebarInv.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        settingTicks = compound.getInt("SettingTicks");
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        dyeInv.deserializeNBT(registries, compound.getCompound("Dye"));
        rebarInv.deserializeNBT(registries, compound.getCompound("Rebar"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.formwork.fill",
            tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.GOLD)));
        ItemStack dye = dyeInv.getStackInSlot(0);
        tooltip.add(Component.literal("    ").append(dye.isEmpty()
            ? Component.translatable("createevenmorerecipes.formwork.no_dye").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.formwork.dye", dye.getHoverName()).withStyle(ChatFormatting.GRAY)));
        ItemStack rebar = rebarInv.getStackInSlot(0);
        tooltip.add(Component.literal("    ").append(rebar.isEmpty()
            ? Component.translatable("createevenmorerecipes.formwork.no_rebar").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.formwork.rebar", rebar.getHoverName()).withStyle(ChatFormatting.AQUA)));
        if (isFull())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.formwork.setting",
                setPercent()).withStyle(ChatFormatting.YELLOW)));
        return true;
    }

    /** Pipes and Spouts fill it with Liquid Concrete; nothing comes out. */
    private class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isFull() && settingTicks > 0 ? 0 : tank.fill(resource, action);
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

    /** A funnel or arm may load dyes (slot 0) and a rebar (slot 1); nothing comes out. */
    private class DyeOnly implements IItemHandler {
        private ItemStackHandler inv(int slot) {
            return slot == 0 ? dyeInv : rebarInv;
        }

        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inv(slot).getStackInSlot(0);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return inv(slot).insertItem(0, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inv(slot).getSlotLimit(0);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return inv(slot).isItemValid(0, stack);
        }
    }
}
