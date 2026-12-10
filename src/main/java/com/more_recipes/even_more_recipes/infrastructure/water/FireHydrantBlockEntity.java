package com.more_recipes.even_more_recipes.infrastructure.water;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Water tank (2000 mB, filled from every side but the front, never drained) and the spray: while powered and holding water
 * it runs every {@value #INTERVAL} ticks, using 5 mB/t. A cone of {@value #LENGTH} blocks and 30 degrees half-angle from the
 * front face puts out fire blocks and burning entities, hydrates farmland and pushes living entities away.
 */
public class FireHydrantBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 2000;
    public static final int INTERVAL = 10;
    public static final int PER_TICK = 5;
    public static final double LENGTH = 8;
    public static final double PUSH = 0.4;
    /** cos(30 degrees) and tan(30 degrees). */
    private static final double COS = Math.cos(Math.toRadians(30)), TAN = Math.tan(Math.toRadians(30));

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private SmartFluidTankBehaviour tank;

    public FireHydrantBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, CAPACITY).forbidExtraction();
        tank.getPrimaryHandler().setValidator(s -> WaterArea.isWater(s)
            || com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.isFoam(s));
        behaviours.add(tank);
    }

    public SmartFluidTank tank() {
        return tank.getPrimaryHandler();
    }

    /** Null on the front face. */
    public IFluidHandler fluidHandlerOn(Direction side) {
        return side == getBlockState().getValue(FireHydrantBlock.FACING) ? null : tank.getCapability();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != 0)
            return;
        BlockState state = getBlockState();
        boolean working = state.getValue(FireHydrantBlock.POWERED) && tank().getFluidAmount() > 0;
        if (state.getValue(FireHydrantBlock.ACTIVE) != working)
            level.setBlock(worldPosition, state.setValue(FireHydrantBlock.ACTIVE, working), Block.UPDATE_CLIENTS);
        if (!working)
            return;
        boolean foam = com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.isFoam(tank().getFluid());
        tank().drain(PER_TICK * INTERVAL, IFluidHandler.FluidAction.EXECUTE);
        spray((ServerLevel) level, state.getValue(FireHydrantBlock.FACING),
            foam ? LENGTH * com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.HYDRANT_FACTOR : LENGTH);
    }

    private void spray(ServerLevel level, Direction facing, double length) {
        Vec3 dir = new Vec3(facing.getStepX(), 0, facing.getStepZ());
        Vec3 origin = Vec3.atCenterOf(worldPosition).add(dir.scale(.5));
        double lateral = length * TAN;
        // The cone's bounding box in the block's own frame.
        double x0 = origin.x - (facing.getStepX() == 0 ? lateral : 0) + Math.min(0, facing.getStepX() * length);
        double x1 = origin.x + (facing.getStepX() == 0 ? lateral : 0) + Math.max(0, facing.getStepX() * length);
        double z0 = origin.z - (facing.getStepZ() == 0 ? lateral : 0) + Math.min(0, facing.getStepZ() * length);
        double z1 = origin.z + (facing.getStepZ() == 0 ? lateral : 0) + Math.max(0, facing.getStepZ() * length);
        AABB box = new AABB(x0, origin.y - lateral, z0, x1, origin.y + lateral, z1);

        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        boolean fizz = false;
        for (int x = (int) Math.floor(box.minX); x < box.maxX; x++)
            for (int y = (int) Math.floor(box.minY); y < box.maxY; y++)
                for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) {
                    if (!inCone(origin, dir, x + .5, y + .5, z + .5, length))
                        continue;
                    BlockState s = level.getBlockState(p.set(x, y, z));
                    if (s.isAir())
                        continue;
                    if (s.is(BlockTags.FIRE)) {
                        level.removeBlock(p, false);
                        fizz = true;
                    } else if (s.getBlock() instanceof FarmBlock && s.getValue(FarmBlock.MOISTURE) < 7) {
                        level.setBlock(p, s.setValue(FarmBlock.MOISTURE, 7), Block.UPDATE_CLIENTS);
                    }
                }

        Vec3 push = WaterArea.dirToGlobal(level, worldPosition, dir).scale(PUSH);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, WaterArea.entityBox(level, worldPosition, box))) {
            Vec3 at = WaterArea.toLocal(level, worldPosition, entity.position().add(0, entity.getBbHeight() / 2, 0));
            if (!inCone(origin, dir, at.x, at.y, at.z, length))
                continue;
            if (entity.isOnFire()) {
                entity.clearFire();
                fizz = true;
            }
            if (entity.isSpectator() || entity instanceof Player player && player.isCreative())
                continue;
            entity.push(push.x, push.y, push.z);
            entity.hurtMarked = true;
        }
        if (length > LENGTH) {
            // Fire Foam: smother vapour and oil slicks along the cone (centre of the reach, radius to cover it)
            BlockPos mid = BlockPos.containing(origin.add(dir.scale(length / 2)));
            com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.smother(level, mid, (int) Math.ceil(length / 2));
        }
        if (fizz)
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, .6f, 1.2f);
    }

    private static boolean inCone(Vec3 origin, Vec3 dir, double x, double y, double z, double length) {
        double vx = x - origin.x, vy = y - origin.y, vz = z - origin.z;
        double along = vx * dir.x + vz * dir.z;
        if (along <= 0 || along > length)
            return false;
        return along >= COS * Math.sqrt(vx * vx + vy * vy + vz * vz);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        FluidStack fluid = tank().getFluid();
        WaterArea.tankLines(tooltip, fluid, CAPACITY);
        WaterArea.line(tooltip, getBlockState().getValue(FireHydrantBlock.ACTIVE)
            ? Component.translatable("createevenmorerecipes.water.spraying", PER_TICK).withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.water.idle").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
