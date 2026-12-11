package com.more_recipes.even_more_recipes.revolution.steel;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.revolution.RevolutionFluids;
import com.more_recipes.even_more_recipes.revolution.RevolutionItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Industrial Welding Station BE: uses Fuel Gas / Producer Gas + a Machining Blueprint to weld casings and bulk pipes.
 */
public class WeldingStationBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 10.0;

    private final ItemStackHandler blueprint = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(RevolutionItems.MACHINING_BLUEPRINT.get());
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final ItemStackHandler input = new ItemStackHandler(2) {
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
    private final IItemHandler combined = new CombinedInvWrapper(blueprint, input, output) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == 0) return blueprint.insertItem(0, stack, simulate);
            if (slot < 3) return input.insertItem(slot - 1, stack, simulate);
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 3 ? output.extractItem(slot - 3, amount, simulate) : ItemStack.EMPTY;
        }
    };
    private final SmartFluidTank gasTank = new SmartFluidTank(2000, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(IndustryFluids.FUEL_GAS.source().get())
                || stack.getFluid().isSame(RevolutionFluids.PRODUCER_GAS.source().get());
        }
    };

    private float progress;

    public WeldingStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler(Direction side) {
        return combined;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return gasTank;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1f || isOverStressed() || gasTank.getFluidAmount() < 20) {
            return;
        }
        ItemStack bp = blueprint.getStackInSlot(0);
        ResourceLocation pattern = bp.isEmpty() ? null : RevolutionItems.getPattern(bp);
        if (pattern == null) {
            progress = 0;
            return;
        }
        WeldPlan plan = resolvePlan(pattern.getPath());
        if (plan == null || countItem(plan.in1()) < plan.c1() || countItem(plan.in2()) < plan.c2()) {
            progress = 0;
            return;
        }
        progress += speed / 16f;
        if (progress >= 40f) {
            ItemStack result = new ItemStack(plan.out(), plan.outCount());
            if (!ItemHandlerHelper.insertItemStacked(output, result.copy(), true).isEmpty()) {
                return;
            }
            progress = 0;
            gasTank.drain(20, IFluidHandler.FluidAction.EXECUTE);
            consumeItem(plan.in1(), plan.c1());
            consumeItem(plan.in2(), plan.c2());
            ItemHandlerHelper.insertItemStacked(output, result.copy(), false);
        }
    }

    private record WeldPlan(Item in1, int c1, Item in2, int c2, Item out, int outCount) {}

    private WeldPlan resolvePlan(String path) {
        return switch (path) {
            case "steel_casing_weld" -> plan("createevenmorerecipes:steel_sheet", 4, "create:andesite_casing", 1, "createevenmorerecipes:steel_casing", 1);
            case "bulk_pipes_weld" -> plan("createevenmorerecipes:steel_sheet", 1, "createevenmorerecipes:cast_iron_fluid_pipe", 8, "createevenmorerecipes:steel_fluid_pipe", 8);
            case "heavy_frame_weld" -> plan("createevenmorerecipes:steel_sheet", 4, "createevenmorerecipes:steel_rod", 4, "createevenmorerecipes:steel_sheet_block", 1);
            default -> null;
        };
    }

    private static WeldPlan plan(String i1, int c1, String i2, int c2, String out, int outCount) {
        Item a = BuiltInRegistries.ITEM.get(ResourceLocation.parse(i1));
        Item b = BuiltInRegistries.ITEM.get(ResourceLocation.parse(i2));
        Item o = BuiltInRegistries.ITEM.get(ResourceLocation.parse(out));
        if (a == Items.AIR || b == Items.AIR || o == Items.AIR) {
            return null;
        }
        return new WeldPlan(a, c1, b, c2, o, outCount);
    }

    private int countItem(Item item) {
        int c = 0;
        for (int i = 0; i < input.getSlots(); i++) {
            ItemStack s = input.getStackInSlot(i);
            if (s.is(item)) c += s.getCount();
        }
        return c;
    }

    private void consumeItem(Item item, int needed) {
        for (int i = 0; i < input.getSlots() && needed > 0; i++) {
            ItemStack s = input.getStackInSlot(i);
            if (s.is(item)) {
                int take = Math.min(needed, s.getCount());
                input.extractItem(i, take, false);
                needed -= take;
            }
        }
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = stack.is(RevolutionItems.MACHINING_BLUEPRINT.get())
            ? blueprint.insertItem(0, stack.copy(), false)
            : ItemHandlerHelper.insertItem(input, stack.copy(), false);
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
        ItemStack bp = blueprint.extractItem(0, 1, false);
        if (!bp.isEmpty()) {
            player.getInventory().placeItemBackInInventory(bp);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Blueprint", blueprint.serializeNBT(registries));
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.put("Gas", gasTank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Blueprint")) blueprint.deserializeNBT(registries, tag.getCompound("Blueprint"));
        if (tag.contains("Input")) input.deserializeNBT(registries, tag.getCompound("Input"));
        if (tag.contains("Output")) output.deserializeNBT(registries, tag.getCompound("Output"));
        if (tag.contains("Gas")) gasTank.readFromNBT(registries, tag.getCompound("Gas"));
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Fuel Gas: " + gasTank.getFluidAmount() + " / 2000 mB")
            .withStyle(ChatFormatting.YELLOW));
        return true;
    }
}
