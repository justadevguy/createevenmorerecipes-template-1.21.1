package com.more_recipes.even_more_recipes.quartz.citrine;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Photocell's reading: every {@value #CHECK_INTERVAL} ticks (and when the threshold is scrolled) it samples the
 * light in front of its sensor face and outputs it (0 below the threshold). Neighbours are only notified when the
 * output changes.
 */
public class PhotocellBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 20;
    static final String KEY = "createevenmorerecipes.photocell.";

    private ScrollValueBehaviour threshold;
    /** The light in front of the sensor, 0 to 15 (synced for the goggles). */
    private int light;
    /** The redstone output, 0 to 15. */
    private int power;

    public PhotocellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(CHECK_INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(threshold = new ScrollValueBehaviour(Component.translatable(KEY + "threshold"), this, new FrontSlot())
            .between(0, 15)
            .withCallback(value -> evaluate()));
    }

    public int power() {
        return power;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        evaluate();
    }

    private void evaluate() {
        if (level == null || level.isClientSide || threshold == null)
            return;
        BlockState state = getBlockState();
        if (!state.hasProperty(DirectionalBlock.FACING))
            return;
        int measured = level.getRawBrightness(worldPosition.relative(state.getValue(DirectionalBlock.FACING)), level.getSkyDarken());
        int output = measured >= threshold.getValue() ? measured : 0;
        boolean changed = measured != light || output != power;
        boolean outputChanged = output != power;
        light = measured;
        power = output;
        if (changed)
            notifyUpdate();
        if (outputChanged)
            level.updateNeighborsAt(worldPosition, state.getBlock());
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Light", light);
        tag.putInt("Power", power);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        light = tag.getInt("Light");
        power = tag.getInt("Power");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.photocell")));
        CreateLang.builder()
            .add(Component.translatable(KEY + "light").withStyle(ChatFormatting.GRAY)).space()
            .add(Component.literal(String.valueOf(light)).withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable(KEY + "threshold").withStyle(ChatFormatting.GRAY)).space()
            .add(Component.literal(String.valueOf(threshold.getValue())).withStyle(ChatFormatting.AQUA))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable(KEY + "output").withStyle(ChatFormatting.GRAY)).space()
            .add(Component.literal(String.valueOf(power)).withStyle(power > 0 ? ChatFormatting.RED : ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);
        return true;
    }

    /** The value box sits on the sensor face. */
    private static class FrontSlot extends ValueBoxTransform {

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction side = state.getValue(DirectionalBlock.FACING);
            Vec3 location = VecHelper.voxelSpace(8, 8, 6);
            location = VecHelper.rotateCentered(location, AngleHelper.horizontalAngle(side), Direction.Axis.Y);
            return VecHelper.rotateCentered(location, AngleHelper.verticalAngle(side), Direction.Axis.X);
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            Direction side = state.getValue(DirectionalBlock.FACING);
            float yRot = AngleHelper.horizontalAngle(side) + 180;
            float xRot = side == Direction.UP ? 90 : side == Direction.DOWN ? 270 : 0;
            TransformStack.of(ms).rotateYDegrees(yRot).rotateXDegrees(xRot);
        }
    }
}
