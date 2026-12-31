package com.more_recipes.even_more_recipes.workshop.sensor;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.more_recipes.even_more_recipes.skywar.SkyWar;

/**
 * A sensor of {@code tools/tables/sensors_table.py}: looks at the block in front ({@link #FACING}) on scheduled ticks and gives a
 * redstone signal to every other side. No block entity: the signal is in the block state. An empty hand turns it inside out.
 */
public class SensorBlock extends DirectionalBlock implements IWrenchable {

    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final BooleanProperty INVERTED = BlockStateProperties.INVERTED;
    /** Whether the condition held at the last look (for {@link Output#PULSE} and {@link Output#HOLD}). */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    /** Shape of the signal: the reading itself, on or off, one pulse when it turns on, on and a while longer, or on inside a window. */
    public enum Output { ANALOG, SWITCH, PULSE, HOLD, WINDOW }

    /**
     * @param threshold the reading from which SWITCH, PULSE and HOLD count as on; WINDOW: its first reading
     * @param ticks     length of the pulse, or of the time it holds on; WINDOW: its last reading (below the first: over the wrap)
     * @param interval  ticks between two looks
     * @param range     blocks, for the readings that look for entities
     */
    public record Spec(SensorReading reading, Output output, int threshold, int ticks, int interval, int range,
                       @Nullable Supplier<SoundEvent> sound) {}

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 3, 0, 13, 13, 14), Direction.NORTH);

    private final Spec spec;

    public SensorBlock(Properties properties, Spec spec) {
        super(properties);
        this.spec = spec;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(POWER, 0).setValue(INVERTED, false)
            .setValue(ACTIVE, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(properties -> new SensorBlock(properties, spec));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, POWER, INVERTED, ACTIVE));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    /** Looks at the block it was placed against. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this))
            level.scheduleTick(pos, this, 2);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!newState.is(this) && state.getValue(POWER) > 0)
            level.updateNeighborsAt(pos, this);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction towards = state.getValue(FACING);
        BlockPos at = pos.relative(towards);
        int reading = level.isLoaded(at) ? spec.reading().read(level, pos, at, towards, spec.range()) : 0;
        if (spec.output() == Output.WINDOW) {
            int from = spec.threshold();
            int to = spec.ticks();
            boolean inside = from <= to ? reading >= from && reading <= to : reading >= from || reading <= to;
            reading = inside ? 15 : 0;
        }
        if (state.getValue(INVERTED))
            reading = spec.output() == Output.ANALOG ? 15 - reading : reading >= spec.threshold() ? 0 : 15;
        boolean on = spec.output() == Output.ANALOG ? reading > 0 : reading >= spec.threshold();
        boolean was = state.getValue(ACTIVE);
        int next = spec.interval();
        int power = on ? 15 : 0;
        switch (spec.output()) {
            case ANALOG -> power = reading;
            case SWITCH, WINDOW -> {}
            case PULSE -> {
                power = on && !was ? 15 : 0;
                if (power > 0)
                    next = spec.ticks();
            }
            case HOLD -> {
                if (!on && was) {
                    power = 15;
                    next = spec.ticks();
                }
            }
        }
        if (spec.sound() != null && on && !was)
            level.playSound(null, pos, spec.sound().get(), SoundSource.BLOCKS, 4, 1); // heard 64 blocks away
        if (spec.reading() == SensorReading.FLYERS && on && !was)
            SkyWar.warn(level, pos, spec.range());
        BlockState wanted = state.setValue(POWER, power).setValue(ACTIVE, on);
        if (wanted != state)
            level.setBlock(pos, wanted, power != state.getValue(POWER) ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, next);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean inverted = !state.getValue(INVERTED);
            level.setBlock(pos, state.setValue(INVERTED, inverted), Block.UPDATE_ALL);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.sensor_kit." + (inverted ? "inverted" : "normal")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** {@code side} points from the asking block to this one: every side but the one it looks at. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return side == state.getValue(FACING).getOpposite() ? 0 : state.getValue(POWER);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
