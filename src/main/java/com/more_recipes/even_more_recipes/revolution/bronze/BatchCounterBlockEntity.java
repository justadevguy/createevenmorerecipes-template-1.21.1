package com.more_recipes.even_more_recipes.revolution.bronze;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Batch Counter BE: counts items inserted into its pass-through slot and pulses redstone when count reaches target.
 */
public class BatchCounterBlockEntity extends SmartBlockEntity {

    private final ItemStackHandler buffer = new ItemStackHandler(1) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            ItemStack rem = super.insertItem(slot, stack, simulate);
            if (!simulate) {
                int inserted = stack.getCount() - rem.getCount();
                if (inserted > 0) {
                    onItemsCounted(inserted);
                }
            }
            return rem;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };

    private ScrollValueBehaviour targetBatch;
    private int count;
    private int pulseTicks;

    public BatchCounterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        targetBatch = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.batch_counter.target"),
            this,
            new CenteredSideValueBoxTransform((state, dir) -> dir.getAxis().isHorizontal())
        );
        targetBatch.between(1, 64);
        targetBatch.value = 16;
        behaviours.add(targetBatch);
    }

    public IItemHandler getItemHandler(Direction side) {
        return buffer;
    }

    private void onItemsCounted(int amount) {
        int target = targetBatch != null ? targetBatch.getValue() : 16;
        count += amount;
        if (count >= target) {
            count %= target;
            pulseTicks = 10;
            if (level != null && !level.isClientSide) {
                level.setBlock(worldPosition, getBlockState().setValue(BatchCounterBlock.POWERED, true), 3);
            }
        }
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        if (pulseTicks > 0 && --pulseTicks == 0) {
            level.setBlock(worldPosition, getBlockState().setValue(BatchCounterBlock.POWERED, false), 3);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Buffer", buffer.serializeNBT(registries));
        tag.putInt("Count", count);
        tag.putInt("Pulse", pulseTicks);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Buffer")) {
            buffer.deserializeNBT(registries, tag.getCompound("Buffer"));
        }
        count = tag.getInt("Count");
        pulseTicks = tag.getInt("Pulse");
    }
}
