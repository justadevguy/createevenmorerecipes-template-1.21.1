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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Cast Iron Bulk Compactor: heavy slow kinetic block that compacts 4x or 9x bulk non-metal materials
 * (Clay→Clay Block, Sand→Sandstone, Gravel→Flint-free compact stone, Slag/Ash/Brick blocks). Zero ore/metal loops.
 */
public class CastIronCompactorBlock extends HorizontalKineticBlock implements IBE<CastIronCompactorBlock.BE> {

    public CastIronCompactorBlock(Properties properties) {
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
        return CasingExpansion.CAST_IRON_COMPACTOR_BE.get();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BE be ? be.progressComparator() : 0;
    }

    public static class BE extends KineticBlockEntity implements IHaveGoggleInformation {

        private final ItemStackHandler inv = new ItemStackHandler(2) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        private int progress;
        public static final int CYCLE_TICKS = 40;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inv);
        }

        public int progressComparator() {
            return Math.min(15, Math.round(15f * progress / CYCLE_TICKS));
        }

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide || Math.abs(getSpeed()) == 0)
                return;
            ItemStack in = inv.getStackInSlot(0);
            ItemStack out = resultFor(in);
            if (out.isEmpty() || !canInsertOutput(out)) {
                progress = 0;
                return;
            }
            progress += Math.max(1, (int) (Math.abs(getSpeed()) / 32f));
            if (progress >= CYCLE_TICKS) {
                progress = 0;
                in.shrink(costFor(in));
                inv.insertItem(1, out.copy(), false);
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }

        private boolean canInsertOutput(ItemStack out) {
            return inv.insertItem(1, out, true).isEmpty();
        }

        private static int costFor(ItemStack in) {
            if (in.is(Items.CLAY_BALL) || in.is(Items.SAND) || in.is(Items.RED_SAND) || in.is(Items.SNOWBALL))
                return 4;
            return 9;
        }

        private static ItemStack resultFor(ItemStack in) {
            if (in.is(Items.CLAY_BALL) && in.getCount() >= 4)
                return new ItemStack(Items.CLAY);
            if (in.is(Items.SAND) && in.getCount() >= 4)
                return new ItemStack(Items.SANDSTONE);
            if (in.is(Items.RED_SAND) && in.getCount() >= 4)
                return new ItemStack(Items.RED_SANDSTONE);
            if (in.is(Items.SNOWBALL) && in.getCount() >= 4)
                return new ItemStack(Items.SNOW_BLOCK);
            if (in.is(Items.BONE_MEAL) && in.getCount() >= 9)
                return new ItemStack(Items.BONE_BLOCK);
            if (in.is(Items.WHEAT) && in.getCount() >= 9)
                return new ItemStack(Items.HAY_BLOCK);
            if (in.is(Items.COAL) && in.getCount() >= 9)
                return new ItemStack(Items.COAL_BLOCK);
            return ItemStack.EMPTY;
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
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.cast_iron_compactor.progress",
                Math.min(100, Math.round(100f * progress / CYCLE_TICKS))).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            return true;
        }
    }
}
