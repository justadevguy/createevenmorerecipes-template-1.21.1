package com.more_recipes.even_more_recipes.linkkit;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One end of a link, placed against the block it serves ({@code FACING} points at that block). */
public class LinkEndBlock extends DirectionalBlock implements IBE<LinkEndBlockEntity>, IWrenchable {

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 3, 0, 13, 13, 10), Direction.NORTH);

    private final LinkSpec spec;
    private final Supplier<? extends Item> line;
    private final Supplier<BlockEntityType<LinkEndBlockEntity>> type;

    public LinkEndBlock(Properties properties, LinkSpec spec, Supplier<? extends Item> line, Supplier<BlockEntityType<LinkEndBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.line = line;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public LinkSpec spec() {
        return spec;
    }

    public Item line() {
        return line.get();
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(properties -> new LinkEndBlock(properties, spec, line, type));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** Turns the flow round; a sneaking click still takes the block off. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide)
            withBlockEntityDo(level, context.getClickedPos(), end -> {
                end.setSending(!end.isSending());
                if (context.getPlayer() != null)
                    context.getPlayer().displayClientMessage(Component.translatable(LinkKit.KEY + (end.isSending() ? "sends" : "receives")), true);
            });
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return spec.carries() == LinkSpec.Carries.REDSTONE;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return spec.carries() == LinkSpec.Carries.REDSTONE && level.getBlockEntity(pos) instanceof LinkEndBlockEntity end ? end.signal() : 0;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<LinkEndBlockEntity> getBlockEntityClass() {
        return LinkEndBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LinkEndBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
