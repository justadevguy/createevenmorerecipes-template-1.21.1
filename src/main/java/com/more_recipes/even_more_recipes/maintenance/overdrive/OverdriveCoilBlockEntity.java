package com.more_recipes.even_more_recipes.maintenance.overdrive;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffItem;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Overdrive Coil: 9 slots of Overdrive Charges (funnels and hoppers fill it). On a rising redstone edge every
 * machine on its six faces that can take a burst gets one charge (the best one held first, one item each).
 */
public class OverdriveCoilBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int SLOTS = 9;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isCharge(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    };

    public OverdriveCoilBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isCharge(ItemStack stack) {
        return stack.getItem() instanceof BuffItem item && item.grade().channel() == BuffChannel.OVERDRIVE;
    }

    public ItemStackHandler inventory() {
        return inventory;
    }

    public int chargeCount() {
        int count = 0;
        for (int i = 0; i < SLOTS; i++)
            count += inventory.getStackInSlot(i).getCount();
        return count;
    }

    public int comparatorSignal() {
        int count = chargeCount();
        return count <= 0 ? 0 : Math.min(15, 1 + count * 14 / (SLOTS * 64));
    }

    /** The redstone pulse: bursts every neighbour that accepts a charge. Returns how many machines were charged. */
    public int fire() {
        if (level == null || level.isClientSide)
            return 0;
        List<BlockEntity> done = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            BlockEntity machine = MachineBuffs.targetAt(level, worldPosition.relative(direction), BuffChannel.OVERDRIVE);
            if (machine == null || done.contains(machine))
                continue;
            int slot = bestSlot(machine);
            if (slot < 0)
                continue;
            BuffItem charge = (BuffItem) inventory.getStackInSlot(slot).getItem();
            if (!MachineBuffs.apply(machine, charge.grade(), charge.grade().ticks()))
                continue;
            inventory.extractItem(slot, 1, false);
            done.add(machine);
            if (level instanceof ServerLevel server) {
                BlockPos at = machine.getBlockPos();
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5,
                    12, 0.4, 0.4, 0.4, 0.05);
            }
        }
        if (!done.isEmpty())
            level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.7f, 1.6f);
        return done.size();
    }

    /** The slot of the longest charge {@code machine} would accept now, or -1. */
    private int bestSlot(BlockEntity machine) {
        int best = -1;
        int bestTicks = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!(stack.getItem() instanceof BuffItem item) || !MachineBuffs.canApply(machine, item.grade()))
                continue;
            if (item.grade().ticks() > bestTicks) {
                best = i;
                bestTicks = item.grade().ticks();
            }
        }
        return best;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Charges", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("Charges"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.maintenance.overdrive_coil.charges", chargeCount())).withStyle(ChatFormatting.LIGHT_PURPLE));
        return true;
    }
}
