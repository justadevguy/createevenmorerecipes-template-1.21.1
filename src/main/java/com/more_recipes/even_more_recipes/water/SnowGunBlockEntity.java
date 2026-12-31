package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.minecraft.world.level.block.SnowLayerBlock;

/** While powered, blows its water out as snow over the ground in front of it. */
public class SnowGunBlockEntity extends SmartDevice {
    public static final int REACH = 8;
    public static final int USE = 25;
    public static final int DEEPEST = 3;
    private final FluidTank water = parts.input("water", 4000, stack -> stack.getFluid().isSame(Fluids.WATER));

    public SnowGunBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || server.getGameTime() % 4 != 0 || water.getFluidAmount() < USE
            || server.dimensionType().ultraWarm() || !server.hasNeighborSignal(worldPosition))
            return;
        Direction facing = getBlockState().getValue(HorizontalFacingBlock.FACING);
        Direction side = facing.getClockWise();
        RandomSource random = server.random;
        int far = 1 + random.nextInt(REACH);
        BlockPos column = worldPosition.relative(facing, far).relative(side, random.nextInt(far + 1) - far / 2);
        server.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5 + facing.getStepX(), worldPosition.getY() + 1.0,
            worldPosition.getZ() + 0.5 + facing.getStepZ(), 8, 0.4, 0.3, 0.4, 0.05);
        if (server.isLoaded(column) && settle(server, column))
            parts.changed();
    }

    private boolean settle(ServerLevel server, BlockPos column) {
        BlockPos at = server.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
        if (Math.abs(at.getY() - worldPosition.getY()) > REACH)
            return false;
        BlockState state = server.getBlockState(at);
        BlockState next;
        if (state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) < DEEPEST)
            next = state.setValue(SnowLayerBlock.LAYERS, state.getValue(SnowLayerBlock.LAYERS) + 1);
        else if (state.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(server, at))
            next = Blocks.SNOW.defaultBlockState();
        else
            return false;
        water.drain(USE, IFluidHandler.FluidAction.EXECUTE);
        server.setBlockAndUpdate(at, next);
        return true;
    }
}
