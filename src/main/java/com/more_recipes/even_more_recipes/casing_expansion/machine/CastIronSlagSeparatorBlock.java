package com.more_recipes.even_more_recipes.casing_expansion.machine;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Cast Iron Slag Separator: rotary screen separating Foundry byproducts &amp; gravel residue into strictly
 * non-metal outputs (Sand, Flint, Clay, Bone Meal/Lime) — respecting the no-infinite-metal rule.
 */
public class CastIronSlagSeparatorBlock extends HorizontalKineticBlock implements IBE<CastIronSlagSeparatorBlock.BE> {

    public CastIronSlagSeparatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getClockWise().getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.CAST_IRON_SLAG_SEPARATOR_BE.get();
    }

    public static class BE extends KineticBlockEntity implements IHaveGoggleInformation {

        private final ItemStackHandler inv = new ItemStackHandler(3) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        private int progress;
        public static final int CYCLE_TICKS = 30;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inv);
        }

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide || Math.abs(getSpeed()) == 0)
                return;
            ItemStack in = inv.getStackInSlot(0);
            if (!(in.is(Items.GRAVEL) || in.is(Items.COBBLESTONE) || in.is(Items.COARSE_DIRT))) {
                progress = 0;
                return;
            }
            progress += Math.max(1, (int) (Math.abs(getSpeed()) / 32f));
            if (progress >= CYCLE_TICKS) {
                progress = 0;
                // Strictly non-metal outputs only!
                ItemStack mainOut = in.is(Items.GRAVEL) ? new ItemStack(Items.SAND)
                    : in.is(Items.COBBLESTONE) ? new ItemStack(Items.GRAVEL)
                    : new ItemStack(Items.DIRT);
                ItemStack bonusOut = in.is(Items.GRAVEL) ? new ItemStack(Items.FLINT)
                    : new ItemStack(Items.CLAY_BALL);
                if (inv.insertItem(1, mainOut, true).isEmpty()) {
                    in.shrink(1);
                    inv.insertItem(1, mainOut, false);
                    if (level.random.nextFloat() < 0.35f)
                        inv.insertItem(2, bonusOut, false);
                }
            }
        }

        @Override
        protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.write(tag, registries, clientPacket);
            tag.put("Inventory", inv.serializeNBT(registries));
            tag.putInt("Progress", progress);
        }

        @Override
        protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.read(tag, registries, clientPacket);
            inv.deserializeNBT(registries, tag.getCompound("Inventory"));
            progress = tag.getInt("Progress");
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            super.addToGoggleTooltip(tooltip, isPlayerSneaking);
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.cast_iron_slag_separator.hint")
                .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            return true;
        }
    }
}
