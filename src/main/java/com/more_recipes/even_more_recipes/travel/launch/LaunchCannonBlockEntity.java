package com.more_recipes.even_more_recipes.travel.launch;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Holds the cannon's target marker and fires whoever uses it (or stands on it on a redstone pulse). */
public class LaunchCannonBlockEntity extends KineticBlockEntity {

    private BlockPos target;

    public LaunchCannonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private CannonTier tier() {
        return ((LaunchCannonBlock) getBlockState().getBlock()).tier();
    }

    public BlockPos target() {
        return target;
    }

    public void setTarget(BlockPos pos) {
        target = pos;
        setChanged();
        sendData();
    }

    /** Why a marker cannot be aimed at, or null. */
    public String refusal(BlockPos marker) {
        if (!SableCompat.sameFrame(level, worldPosition, marker))
            return "frame";
        if (Vec3.atCenterOf(worldPosition).distanceTo(Vec3.atCenterOf(marker)) > tier().range)
            return "too_far";
        return null;
    }

    /** Fires {@code passenger}; returns the reason it could not, or null. */
    public String launch(LivingEntity passenger) {
        if (Math.abs(getSpeed()) < CannonTier.MIN_RPM || isOverStressed())
            return "unpowered";
        if (target == null)
            return "no_target";
        if (level.isLoaded(target) && !(level.getBlockState(target).getBlock() instanceof LaunchMarkerBlock))
            return "marker_gone";
        String refusal = refusal(target);
        if (refusal != null)
            return refusal;
        if (passenger.isPassenger())
            return "riding";
        Vec3 from = Vec3.atBottomCenterOf(worldPosition.above());
        Vec3 to = Vec3.atBottomCenterOf(target).add(0, LaunchMarkerBlock.HEIGHT, 0);
        LaunchArc arc = LaunchArc.find(level, from, to);
        if (arc == null)
            return "blocked";
        LaunchRideEntity.spawn(level, worldPosition, target, arc, tier().speed(getSpeed()), passenger);
        level.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.6f, 1.6f);
        return null;
    }

    /** Redstone pulse: everything standing on the muzzle flies. */
    public void launchStanding() {
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.above())))
            launch(entity);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(target == null
            ? Component.translatable(Launchers.TEXT + "goggles_no_target")
            : Component.translatable(Launchers.TEXT + "goggles_target", target.getX(), target.getY(), target.getZ())));
        tooltip.add(Component.literal("    ").append(Component.translatable(Launchers.TEXT + "goggles_range", (int) tier().range)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (target != null)
            tag.putLong("Target", target.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        target = tag.contains("Target") ? BlockPos.of(tag.getLong("Target")) : null;
    }
}
