package com.more_recipes.even_more_recipes.millworks.water;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * One block of a Water Tower (or Compressed Water Tower). PART (set by the block entity when the column forms) picks the
 * model: legs on the bottom block, a lid on the top one, plain tank in between. Buckets and other fluid items work on any
 * block of the column.
 */
public class WaterTowerBlock extends Block implements IWrenchable, IBE<WaterTowerBlockEntity> {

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

    private final boolean compressed;

    public WaterTowerBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(PART, Part.SINGLE));
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(PART));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.getBlock() == state.getBlock() || isMoving)
            return;
        withBlockEntityDo(level, pos, WaterTowerBlockEntity::updateConnectivity);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, WaterTowerBlockEntity::markTargetDirty);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        WaterTowerBlockEntity be = getBlockEntityOptional(level, pos).map(WaterTowerBlockEntity::getControllerBE).orElse(null);
        if (be == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, be.tank()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Wrenching the top or bottom face splits the tower up again. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace().getAxis() == Direction.Axis.Y) {
            BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
            if (be instanceof WaterTowerBlockEntity tower) {
                ConnectivityHandler.splitMulti(tower);
                tower.removeController(true);
            }
            state = state.setValue(PART, Part.SINGLE);
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof WaterTowerBlockEntity tower))
                return;
            level.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(tower);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> {
            WaterTowerBlockEntity ctrl = be.getControllerBE();
            return ctrl == null ? 0 : ctrl.signal();
        }).orElse(0);
    }

    @Override
    public Class<WaterTowerBlockEntity> getBlockEntityClass() {
        return WaterTowerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WaterTowerBlockEntity> getBlockEntityType() {
        return com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.typeOf(this,
            compressed ? WaterWorks.COMPRESSED_WATER_TOWER_BE.get() : WaterWorks.WATER_TOWER_BE.get());
    }
}
