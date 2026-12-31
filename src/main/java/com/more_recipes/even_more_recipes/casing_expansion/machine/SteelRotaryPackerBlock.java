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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Steel Rotary Packer: kinetic-powered transfer/packing helper taking rotation directly on its side shafts
 * (no separate Packager Drive required) to move batches rapidly between adjacent inventories and belts.
 */
public class SteelRotaryPackerBlock extends HorizontalKineticBlock implements IBE<SteelRotaryPackerBlock.BE> {

    public SteelRotaryPackerBlock(Properties properties) {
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
        return CasingExpansion.STEEL_ROTARY_PACKER_BE.get();
    }

    public static class BE extends KineticBlockEntity implements IHaveGoggleInformation {

        private int cooldown;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide || Math.abs(getSpeed()) == 0)
                return;
            if (cooldown-- > 0)
                return;
            cooldown = Math.max(2, 20 - (int) (Math.abs(getSpeed()) / 16f));
            Direction facing = getBlockState().getValue(HORIZONTAL_FACING);
            IItemHandler src = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing.getOpposite()), facing);
            IItemHandler dst = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
            if (src == null || dst == null)
                return;
            int batch = Math.min(64, Math.max(8, (int) (Math.abs(getSpeed()) / 4f)));
            for (int i = 0; i < src.getSlots(); i++) {
                ItemStack peek = src.extractItem(i, batch, true);
                if (peek.isEmpty())
                    continue;
                ItemStack rem = peek.copy();
                for (int t = 0; t < dst.getSlots() && !rem.isEmpty(); t++)
                    rem = dst.insertItem(t, rem, false);
                int moved = peek.getCount() - rem.getCount();
                if (moved > 0) {
                    src.extractItem(i, moved, false);
                    break;
                }
            }
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            super.addToGoggleTooltip(tooltip, isPlayerSneaking);
            int batch = Math.abs(getSpeed()) == 0 ? 0 : Math.min(64, Math.max(8, (int) (Math.abs(getSpeed()) / 4f)));
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_rotary_packer.batch",
                batch).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            return true;
        }
    }
}
