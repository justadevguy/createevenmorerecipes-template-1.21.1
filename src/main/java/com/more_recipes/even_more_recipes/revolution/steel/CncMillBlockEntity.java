package com.more_recipes.even_more_recipes.revolution.steel;

import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import com.more_recipes.even_more_recipes.revolution.RevolutionItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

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
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * CNC Milling Center BE: uses a slotted Machining Blueprint to assemble mechanisms in a single machine.
 * Implements {@link CuttingMachine} for Maintenance Cutting Fluid buffs.
 */
public class CncMillBlockEntity extends KineticBlockEntity implements CuttingMachine {

    public static final double STRESS_IMPACT = 12.0;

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
    private final ItemStackHandler input = new ItemStackHandler(4) {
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
            if (slot < 5) return input.insertItem(slot - 1, stack, simulate);
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= 5 ? output.extractItem(slot - 5, amount, simulate) : ItemStack.EMPTY;
        }
    };

    private float progress;

    public CncMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        if (speed < 1f || isOverStressed()) {
            return;
        }
        ItemStack bp = blueprint.getStackInSlot(0);
        ResourceLocation pattern = bp.isEmpty() ? null : RevolutionItems.getPattern(bp);
        if (pattern == null) {
            progress = 0;
            return;
        }
        CncPlan plan = resolvePlan(pattern.getPath());
        if (plan == null || !hasAllInputs(plan)) {
            progress = 0;
            return;
        }
        progress += speed / 16f;
        if (progress >= 60f) {
            ItemStack result = new ItemStack(plan.output());
            if (!ItemHandlerHelper.insertItemStacked(output, result.copy(), true).isEmpty()) {
                return;
            }
            progress = 0;
            consumeAllInputs(plan);
            ItemHandlerHelper.insertItemStacked(output, result.copy(), false);
        }
    }

    private record CncPlan(Item base, Item part, Item output) {}

    private CncPlan resolvePlan(String path) {
        return switch (path) {
            case "thermal_assembly" -> plan("create:precision_mechanism", "createevenmorerecipes:forged_bronze_sheet", "createevenmorerecipes:thermal_mechanism");
            case "casting_assembly" -> plan("createevenmorerecipes:thermal_mechanism", "createevenmorerecipes:cast_iron_sheet", "createevenmorerecipes:casting_mechanism");
            case "kinetic_assembly" -> plan("createevenmorerecipes:parallel_mechanism", "createevenmorerecipes:steel_sheet", "createevenmorerecipes:kinetic_mechanism");
            case "industrial_assembly" -> plan("createevenmorerecipes:kinetic_mechanism", "createevenmorerecipes:steel_ball_bearing", "createevenmorerecipes:industrial_mechanism");
            default -> null;
        };
    }

    private static CncPlan plan(String baseId, String partId, String outId) {
        Item b = BuiltInRegistries.ITEM.get(ResourceLocation.parse(baseId));
        Item p = BuiltInRegistries.ITEM.get(ResourceLocation.parse(partId));
        Item o = BuiltInRegistries.ITEM.get(ResourceLocation.parse(outId));
        if (b == Items.AIR || p == Items.AIR || o == Items.AIR) {
            return null;
        }
        return new CncPlan(b, p, o);
    }

    private boolean hasAllInputs(CncPlan plan) {
        return countItem(plan.base()) >= 1 && countItem(plan.part()) >= 2;
    }

    private int countItem(Item item) {
        int c = 0;
        for (int i = 0; i < input.getSlots(); i++) {
            ItemStack s = input.getStackInSlot(i);
            if (s.is(item)) {
                c += s.getCount();
            }
        }
        return c;
    }

    private void consumeAllInputs(CncPlan plan) {
        consumeItem(plan.base(), 1);
        consumeItem(plan.part(), 2);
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
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Blueprint")) blueprint.deserializeNBT(registries, tag.getCompound("Blueprint"));
        if (tag.contains("Input")) input.deserializeNBT(registries, tag.getCompound("Input"));
        if (tag.contains("Output")) output.deserializeNBT(registries, tag.getCompound("Output"));
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack bp = blueprint.getStackInSlot(0);
        ResourceLocation pat = bp.isEmpty() ? null : RevolutionItems.getPattern(bp);
        tooltip.add(Component.literal("  Blueprint: " + (pat != null ? pat.getPath() : "None"))
            .withStyle(pat != null ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        return true;
    }
}
