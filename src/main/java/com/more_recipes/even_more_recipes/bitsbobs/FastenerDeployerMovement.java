package com.more_recipes.even_more_recipes.bitsbobs;

import com.more_recipes.even_more_recipes.hardware.nailgun.NailGuns;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * What a Fastener Deployer does on a moving contraption: each time its active area (the block in front of its nozzle) enters a
 * new block, it glues that block to the one beyond it (a Nail Gun's 1x1x2 box), paying with nails, rivets or bolts from
 * the contraption's storage ({@link NailGuns#payExact}). The nozzle must face SIDEWAYS at what it passes (a wall beside the
 * track): faced along the travel it would only meet the wall once and push it. Pairs already glued (Create's own
 * {@code isGlued} test) and pairs with fewer than two solid blocks are skipped. Server only.
 */
public class FastenerDeployerMovement implements MovementBehaviour {

    @Override
    public Vec3 getActiveAreaOffset(MovementContext context) {
        return Vec3.atLowerCornerOf(context.state.getValue(DirectionalBlock.FACING).getNormal());
    }

    @Override
    public void visitNewPosition(MovementContext context, BlockPos pos) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.contraption == null || context.contraption.getStorage() == null)
            return;
        Vec3 normal = context.rotation.apply(Vec3.atLowerCornerOf(context.state.getValue(DirectionalBlock.FACING).getNormal()));
        Direction face = Direction.getNearest(normal.x, normal.y, normal.z);
        AABB box = SuperGlueEntity.span(pos, pos.relative(face));
        if (NailGuns.countSolid(level, box) < 2 || SuperGlueEntity.isGlued(level, pos, face, null))
            return;
        IItemHandler inventory = context.contraption.getStorage().getAllItems();
        if (!NailGuns.payExact(inventory, 2))
            return;
        SuperGlueEntity glue = new SuperGlueEntity(level, box);
        level.addFreshEntity(glue);
        glue.playPlaceSound();
        glue.spawnParticles();
    }
}
