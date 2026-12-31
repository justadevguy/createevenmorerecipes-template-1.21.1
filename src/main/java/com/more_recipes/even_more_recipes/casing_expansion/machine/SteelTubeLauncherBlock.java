package com.more_recipes.even_more_recipes.casing_expansion.machine;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Steel Pneumatic Tube Launcher: shoots single stacks/packages straight toward a facing partner launcher up to
 * {@link BE#MAX_RANGE} blocks away using timer-based server transfer (zero physical entity spam). Distance checks
 * go through {@link SableCompat}.
 */
public class SteelTubeLauncherBlock extends Block implements IBE<SteelTubeLauncherBlock.BE> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public SteelTubeLauncherBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.STEEL_TUBE_LAUNCHER_BE.get();
    }

    public static class BE extends SmartBlockEntity implements IHaveGoggleInformation {

        public static final int MAX_RANGE = 24;

        private final ItemStackHandler buffer = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
        private int flightTicks;
        private int lastDistance;
        private ItemStack inTransit = ItemStack.EMPTY;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.buffer);
        }

        @Override
        public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

        private BlockPos findTarget() {
            Direction dir = getBlockState().getValue(FACING);
            for (int d = 1; d <= MAX_RANGE; d++) {
                BlockPos check = worldPosition.relative(dir, d);
                if (!level.isLoaded(check))
                    break;
                BlockState s = level.getBlockState(check);
                if (s.getBlock() instanceof SteelTubeLauncherBlock
                    && SableCompat.distanceSqr(level, worldPosition, check) <= MAX_RANGE * MAX_RANGE) {
                    lastDistance = d;
                    return check;
                }
            }
            return null;
        }

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide)
                return;
            if (!inTransit.isEmpty()) {
                if (--flightTicks <= 0) {
                    BlockPos target = findTarget();
                    if (target != null && level.getBlockEntity(target) instanceof BE partner) {
                        ItemStack rem = partner.buffer.insertItem(0, inTransit, false);
                        if (rem.isEmpty()) {
                            inTransit = ItemStack.EMPTY;
                            setChanged();
                        } else {
                            inTransit = rem;
                            flightTicks = 10;
                        }
                    } else {
                        flightTicks = 20;
                    }
                }
                return;
            }
            ItemStack queued = buffer.getStackInSlot(0);
            if (!queued.isEmpty() && findTarget() != null) {
                inTransit = buffer.extractItem(0, queued.getCount(), false);
                flightTicks = Math.max(4, lastDistance / 2);
                setChanged();
            }
        }

        @Override
        protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.write(tag, registries, clientPacket);
            tag.put("Buffer", buffer.serializeNBT(registries));
            tag.putInt("FlightTicks", flightTicks);
            tag.putInt("LastDist", lastDistance);
            if (!inTransit.isEmpty())
                tag.put("InTransit", inTransit.save(registries));
        }

        @Override
        protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.read(tag, registries, clientPacket);
            buffer.deserializeNBT(registries, tag.getCompound("Buffer"));
            flightTicks = tag.getInt("FlightTicks");
            lastDistance = tag.getInt("LastDist");
            inTransit = tag.contains("InTransit") ? ItemStack.parseOptional(registries, tag.getCompound("InTransit")) : ItemStack.EMPTY;
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_tube_launcher.range",
                MAX_RANGE).withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
            if (!inTransit.isEmpty())
                CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_tube_launcher.transit",
                    inTransit.getCount(), flightTicks).withStyle(ChatFormatting.GOLD)).forGoggles(tooltip);
            return true;
        }
    }
}
