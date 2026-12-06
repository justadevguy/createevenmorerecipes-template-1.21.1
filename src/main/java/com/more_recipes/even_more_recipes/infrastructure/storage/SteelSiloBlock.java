package com.more_recipes.even_more_recipes.infrastructure.storage;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * One block of a Steel Silo. PART (set by the block entity when the multiblock forms) picks the model: lid, hopper bottom,
 * plain rings; the sides join up through connected textures.
 */
public class SteelSiloBlock extends Block implements IWrenchable, IBE<SteelSiloBlockEntity> {

    public enum Part implements StringRepresentable {
        SINGLE("single"), BOTTOM("bottom"), MIDDLE("middle"), TOP("top");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    public SteelSiloBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, Part.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(PART));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.getBlock() == state.getBlock() || isMoving)
            return;
        withBlockEntityDo(level, pos, SteelSiloBlockEntity::updateConnectivity);
    }

    /** Wrenching the top or bottom face splits the silo up again. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace().getAxis().isVertical()) {
            BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
            if (be instanceof SteelSiloBlockEntity silo) {
                ConnectivityHandler.splitMulti(silo);
                silo.removeController(true);
            }
            state = state.setValue(PART, Part.SINGLE);
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof SteelSiloBlockEntity silo))
                return;
            ItemHelper.dropContents(level, pos, silo.getInventoryOfBlock());
            level.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(silo);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> {
            SteelSiloBlockEntity ctrl = be.getControllerBE();
            return ctrl == null ? 0 : ctrl.signal();
        }).orElse(0);
    }

    @Override
    public Class<SteelSiloBlockEntity> getBlockEntityClass() {
        return SteelSiloBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteelSiloBlockEntity> getBlockEntityType() {
        return InfraStorage.STEEL_SILO_BE.get();
    }
}
