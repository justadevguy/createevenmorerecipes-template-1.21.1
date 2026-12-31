package com.more_recipes.even_more_recipes.casing_expansion.machine;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Titanium Centrifugal Sorter: high-speed multi-output sorter moving up to 64 items every 2 ticks across its
 * horizontal faces (matching faces first, overflow downward).
 */
public class TitaniumCentrifugalSorterBlock extends Block implements IBE<TitaniumCentrifugalSorterBlock.BE> {

    public TitaniumCentrifugalSorterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.TITANIUM_CENTRIFUGAL_SORTER_BE.get();
    }

    public static class BE extends SmartBlockEntity {

        private final ItemStackHandler inv = new ItemStackHandler(8) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        private int cooldown;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inv);
        }

        @Override
        public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide || cooldown-- > 0)
                return;
            cooldown = 2;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack stack = inv.getStackInSlot(slot);
                if (stack.isEmpty())
                    continue;
                for (Direction dir : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.DOWN}) {
                    IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(dir), dir.getOpposite());
                    if (target == null)
                        continue;
                    ItemStack toSend = stack.copyWithCount(Math.min(64, stack.getCount()));
                    ItemStack rem = toSend;
                    for (int t = 0; t < target.getSlots() && !rem.isEmpty(); t++)
                        rem = target.insertItem(t, rem, false);
                    int moved = toSend.getCount() - rem.getCount();
                    if (moved > 0) {
                        stack.shrink(moved);
                        setChanged();
                        return;
                    }
                }
            }
        }

        @Override
        protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.write(tag, registries, clientPacket);
            tag.put("Inventory", inv.serializeNBT(registries));
        }

        @Override
        protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.read(tag, registries, clientPacket);
            inv.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
