package com.more_recipes.even_more_recipes.compressed_packager;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlock.Status;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Packager Drive: a stress consumer ({@link PackagerDriveBlock#STRESS_IMPACT} SU per RPM, registered in
 * commonSetup) whose speed sets how fast the Compressed Packager it faces works. It keeps its
 * {@link PackagerDriveBlock#STATUS} lamp up to date on the server and shows its speed-up on goggles.
 */
public class PackagerDriveBlockEntity extends KineticBlockEntity {

    /** RPM per extra 1x of packager speed: 32 RPM = 2x, 128 RPM = 5x, 256 RPM = 9x. */
    public static final float RPM_PER_STEP = 32;

    /**
     * Set when the speed or the block in front changed. The lamp is updated on the next tick rather than at once,
     * so the block state never changes in the middle of Create's speed propagation.
     */
    private boolean statusDirty = true;

    public PackagerDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 1 + |RPM| / 32. getSpeed() is 0 while the network is overstressed, so that falls back to Create's speed. */
    public float speedMultiplier() {
        return 1 + Math.abs(getSpeed()) / RPM_PER_STEP;
    }

    /** Whether a Compressed Packager is in front of this drive (whether or not the drive is turning). */
    public boolean facesPackager() {
        return level != null
            && PackagerDriveBlock.isPackagerTowards(level, worldPosition, getBlockState().getValue(PackagerDriveBlock.FACING));
    }

    public void queueStatusUpdate() {
        statusDirty = true;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        statusDirty = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (statusDirty && level != null && !level.isClientSide) {
            statusDirty = false;
            updateStatus();
        }
    }

    /** Also catches becoming overstressed, which changes getSpeed() without a speed change. */
    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            updateStatus();
    }

    private void updateStatus() {
        BlockState state = getBlockState();
        if (!state.hasProperty(PackagerDriveBlock.STATUS))
            return;
        Status status = getSpeed() == 0 ? Status.IDLE : facesPackager() ? Status.LINKED : Status.UNLINKED;
        // Same block and axis, so Create keeps the kinetic network as it is (KineticBlock.onPlace).
        if (state.getValue(PackagerDriveBlock.STATUS) != status)
            level.setBlock(worldPosition, state.setValue(PackagerDriveBlock.STATUS, status), Block.UPDATE_ALL);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);

        if (!facesPackager()) {
            goggleLine(tooltip, Component.translatable("tooltip.createevenmorerecipes.packager_drive.no_packager")
                .withStyle(ChatFormatting.GOLD));
        } else {
            goggleLine(tooltip, Component.translatable("tooltip.createevenmorerecipes.packager_drive.speedup",
                String.format(Locale.ROOT, "%.1f", speedMultiplier())).withStyle(ChatFormatting.GRAY));
            if (getSpeed() == 0)
                goggleLine(tooltip, Component.translatable("tooltip.createevenmorerecipes.packager_drive.no_rotation")
                    .withStyle(ChatFormatting.GOLD));
        }
        goggleLine(tooltip, Component.translatable("tooltip.createevenmorerecipes.packager_drive.per_rpm",
            (int) RPM_PER_STEP).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    private static void goggleLine(List<Component> tooltip, Component line) {
        CreateLang.builder().add(line).forGoggles(tooltip);
    }

    /**
     * Client: a few cardboard crumbs around the seam with the packager when it finishes a package, so a running
     * drive visibly feeds its packager. Called by {@link CompressedPackagerBlockEntity}.
     */
    public void spawnPackageParticles() {
        if (level == null || getSpeed() == 0)
            return;
        Direction facing = getBlockState().getValue(PackagerDriveBlock.FACING);
        Vec3 seam = Vec3.atCenterOf(worldPosition).add(Vec3.atLowerCornerOf(facing.getNormal()).scale(0.5));
        BlockParticleOption crumbs = new BlockParticleOption(ParticleTypes.BLOCK, AllBlocks.CARDBOARD_BLOCK.getDefaultState());
        RandomSource random = level.random;
        // The two axes across the seam; each crumb starts on one edge of it and drifts outward.
        Direction.Axis[] across = Direction.Plane.HORIZONTAL.test(facing)
            ? new Direction.Axis[] {facing.getClockWise().getAxis(), Direction.Axis.Y}
            : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z};
        for (int i = 0; i < 3; i++) {
            Direction.Axis edgeAxis = across[random.nextInt(2)];
            Direction.Axis alongAxis = edgeAxis == across[0] ? across[1] : across[0];
            double side = random.nextBoolean() ? 0.52 : -0.52;
            Vec3 pos = seam
                .add(axisVector(edgeAxis, side))
                .add(axisVector(alongAxis, random.nextDouble() - 0.5));
            Vec3 motion = axisVector(edgeAxis, side * 0.1);
            level.addParticle(crumbs, pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
        }
    }

    private static Vec3 axisVector(Direction.Axis axis, double length) {
        return new Vec3(axis.choose(length, 0, 0), axis.choose(0, length, 0), axis.choose(0, 0, length));
    }
}
