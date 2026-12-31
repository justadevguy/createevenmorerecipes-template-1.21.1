package com.more_recipes.even_more_recipes.multiblocks;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Structure Projector: right-click any Grand Multiblock Controller to validate it immediately,
 * report exact missing block counts and dimensions, and highlight missing shell positions with
 * translucent flame/spark markers (using {@link SableCompat} for safe world-space checks).
 */
public class StructureProjectorItem extends Item {

    public StructureProjectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof MultiblockControllerBlockEntity controller))
            return InteractionResult.PASS;

        if (!level.isClientSide && level instanceof ServerLevel server) {
            controller.scanNow();
            Player player = context.getPlayer();
            MultiblockDef def = controller.def();
            if (controller.isFormed()) {
                if (player != null) {
                    player.displayClientMessage(
                        Component.literal(def.displayName + " (" + def.width + "x" + def.height + "x" + def.depth
                            + ") formed! Hatch tier: " + controller.hatchMultiplier() + "x.")
                            .withStyle(ChatFormatting.GREEN), true);
                }
            } else {
                List<BlockPos> missing = controller.missingPositions(24);
                int totalMissing = controller.missingCount();
                if (player != null) {
                    Vec3 playerPos = player.position();
                    if (SableCompat.distanceSqr(server, Vec3.atCenterOf(pos), playerPos) < 64.0 * 64.0) {
                        for (BlockPos m : missing) {
                            server.sendParticles(ParticleTypes.END_ROD,
                                m.getX() + 0.5, m.getY() + 0.5, m.getZ() + 0.5,
                                2, 0.15, 0.15, 0.15, 0.01);
                        }
                    }
                    player.displayClientMessage(
                        Component.literal(def.displayName + " (" + def.width + "x" + def.height + "x" + def.depth
                            + "): missing " + totalMissing + " " + def.wallId + " / hatch block(s).")
                            .withStyle(ChatFormatting.GOLD), true);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
