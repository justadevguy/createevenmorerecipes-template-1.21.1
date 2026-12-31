package com.more_recipes.even_more_recipes.util.tower;

import java.util.Locale;
import java.util.function.Supplier;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A block of a connected tank or store: a square footprint, several blocks high, one set of contents, ports on every face. */
public class TowerBlock<BE extends TowerBlockEntity> extends Block implements IWrenchable, IBE<BE> {

    public enum Part implements StringRepresentable {
        SINGLE, BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    private final TowerSpec spec;
    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<BE>> type;

    public TowerBlock(Properties properties, TowerSpec spec, Class<BE> beClass, Supplier<BlockEntityType<BE>> type) {
        super(properties);
        this.spec = spec;
        this.beClass = beClass;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(PART, Part.SINGLE));
    }

    public TowerSpec spec() {
        return spec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.getBlock() == state.getBlock() || isMoving)
            return;
        withBlockEntityDo(level, pos, TowerBlockEntity::updateConnectivity);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            if (!(level.getBlockEntity(pos) instanceof TowerBlockEntity tower))
                return;
            tower.dropOwnContents();
            level.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(tower);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof TowerBlockEntity tower
            ? tower.click(stack, player, hand)
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> {
            TowerBlockEntity controller = be.getControllerBE();
            return controller == null ? 0 : Mth.lerpDiscrete(controller.fillRatio(), 0, 15);
        }).orElse(0);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return type.get();
    }
}
