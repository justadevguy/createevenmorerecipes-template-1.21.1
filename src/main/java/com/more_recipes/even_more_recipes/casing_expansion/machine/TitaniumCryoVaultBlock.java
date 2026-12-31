package com.more_recipes.even_more_recipes.casing_expansion.machine;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Titanium Cryo-Preservation Vault: deep bulk single-item drawer-style storage holding up to
 * {@link BE#MAX_ITEMS} (64 stacks = 4096 items) of one item type, directly readable by Create Stock Links
 * and comparators.
 */
public class TitaniumCryoVaultBlock extends Block implements IBE<TitaniumCryoVaultBlock.BE> {

    public TitaniumCryoVaultBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.TITANIUM_CRYO_VAULT_BE.get();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BE be ? be.comparatorOutput() : 0;
    }

    public static class BE extends SmartBlockEntity implements IHaveGoggleInformation {

        public static final int MAX_ITEMS = 4096;

        private ItemStack stored = ItemStack.EMPTY;
        private int count;

        private final IItemHandler handler = new IItemHandler() {
            @Override
            public int getSlots() {
                return 1;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return stored.isEmpty() || count <= 0 ? ItemStack.EMPTY : stored.copyWithCount(count);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (stack.isEmpty())
                    return ItemStack.EMPTY;
                if (!stored.isEmpty() && count > 0 && !ItemStack.isSameItemSameComponents(stored, stack))
                    return stack;
                int space = MAX_ITEMS - count;
                if (space <= 0)
                    return stack;
                int accept = Math.min(space, stack.getCount());
                if (!simulate) {
                    if (stored.isEmpty() || count <= 0)
                        stored = stack.copyWithCount(1);
                    count += accept;
                    setChanged();
                    if (level != null)
                        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                    sendData();
                }
                return accept == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - accept);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (stored.isEmpty() || count <= 0 || amount <= 0)
                    return ItemStack.EMPTY;
                int take = Math.min(amount, Math.min(count, stored.getMaxStackSize()));
                ItemStack out = stored.copyWithCount(take);
                if (!simulate) {
                    count -= take;
                    if (count <= 0) {
                        count = 0;
                        stored = ItemStack.EMPTY;
                    }
                    setChanged();
                    if (level != null)
                        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                    sendData();
                }
                return out;
            }

            @Override
            public int getSlotLimit(int slot) {
                return MAX_ITEMS;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stored.isEmpty() || count <= 0 || ItemStack.isSameItemSameComponents(stored, stack);
            }
        };

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.handler);
        }

        @Override
        public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

        public int count() {
            return count;
        }

        public ItemStack storedItem() {
            return stored;
        }

        public int comparatorOutput() {
            return Math.min(15, Math.round(15f * count / MAX_ITEMS));
        }

        @Override
        protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.write(tag, registries, clientPacket);
            tag.putInt("Count", count);
            if (!stored.isEmpty())
                tag.put("Stored", stored.save(registries));
        }

        @Override
        protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.read(tag, registries, clientPacket);
            count = tag.getInt("Count");
            stored = tag.contains("Stored") ? ItemStack.parseOptional(registries, tag.getCompound("Stored")) : ItemStack.EMPTY;
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_cryo_vault.title")
                .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
            if (stored.isEmpty() || count <= 0) {
                CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_cryo_vault.empty")
                    .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            } else {
                CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_cryo_vault.contents",
                    stored.getHoverName(), count, MAX_ITEMS).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            }
            return true;
        }
    }
}
