package com.more_recipes.even_more_recipes.extension;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * What an Extension block bolts onto: the host machine type and which of its faces take an extension. An extension's
 * FACING points at its host, the shaft input is on the back. A host face is refused when it carries a shaft (rotation
 * goes there), is the machine's working face (the Press's and Mixer's underside, a Millstone's top and bottom, the
 * pole of a Deployer, the working end of a Saw or Drill) or the machine is a Parallel row member (its row parts
 * occupy the sides). Chat 2 added the specialty hosts: Crushing Wheels, Mechanical Arms, Mechanical Pumps, heaters (the
 * Burner Bellows Extension), Mechanical Crafters and this mod's Workshop machines. Guide:
 * {@code guide/systems/extensions.md}.
 */
public enum ExtensionKind {
    /** Encased Fan: its air current is boosted through {@code FanBoost}, not the Maintenance speed factor. */
    FAN,
    PRESS,
    MIXER,
    MILLSTONE,
    DEPLOYER,
    /** Saws and Drills (everything on {@code BlockBreakingKineticBlockEntity}). */
    CUTTER,
    /** Crushing Wheels (and their Compressed tiers): speed, plus a bonus-output chance on non-metal recipes. */
    CRUSHER,
    /** Mechanical Arms (the Advanced one too; Dual arms are Routed machines and refuse): movement speed. */
    ARM,
    /** Mechanical Pumps and their tiers: pressure, so flow. */
    PUMP,
    /** Heaters (Blaze Burners, the Extreme one, Lava Heaters, Coke Firebox, ...): fuel lasts longer, heat level untouched. */
    BELLOWS,
    /** Mechanical Crafters: countdown speed. */
    CRAFTER,
    /** This mod's own Workshop machines (every kinetic {@link LubricatedMachine}): working speed. */
    MACHINE,
    /** The Compressed Extension: never a host itself, it boosts up to five hosts of the kinds above ({@link #anyHostAt}). */
    COMPRESSED;

    /** Lang segment: {@code press}, {@code cutter}... */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public boolean isHost(@Nullable BlockEntity be) {
        if (be == null || be instanceof RoutedMachine)
            return false;
        return switch (this) {
            case FAN -> be instanceof EncasedFanBlockEntity;
            case PRESS -> be instanceof MechanicalPressBlockEntity;
            case MIXER -> be instanceof MechanicalMixerBlockEntity;
            case MILLSTONE -> be instanceof MillstoneBlockEntity;
            case DEPLOYER -> be instanceof DeployerBlockEntity;
            case CUTTER -> be instanceof BlockBreakingKineticBlockEntity;
            case CRUSHER -> be instanceof CrushingWheelBlockEntity;
            case ARM -> be instanceof ArmBlockEntity;
            case PUMP -> be instanceof PumpBlockEntity;
            case BELLOWS -> MachineBuffs.isHeater(be);
            case CRAFTER -> be instanceof MechanicalCrafterBlockEntity;
            case MACHINE -> be instanceof KineticBlockEntity && be instanceof LubricatedMachine;
            case COMPRESSED -> false;
        };
    }

    /**
     * Whether an extension may touch {@code hostState}'s {@code face} (the host's side facing the extension).
     * Block-state only, so placement and the block entity ask the same question.
     */
    public boolean acceptsFace(LevelReader level, BlockPos hostPos, BlockState hostState, Direction face) {
        if (this == FAN)
            return hostState.getBlock() instanceof EncasedFanBlock
                && hostState.getValue(EncasedFanBlock.FACING).getAxis() != face.getAxis();
        if (hostState.getBlock() instanceof IRotate rotate && rotate.hasShaftTowards(level, hostPos, hostState, face))
            return false;
        return switch (this) {
            case PRESS, MIXER -> face != Direction.DOWN;
            case MILLSTONE -> face.getAxis() != Direction.Axis.Y;
            case DEPLOYER, CUTTER -> !hostState.hasProperty(BlockStateProperties.FACING)
                || hostState.getValue(BlockStateProperties.FACING) != face;
            // Arms, pumps and crafters are cog-like (no shaft faces by IRotate): the rules are spelled out.
            case ARM -> face.getAxis() != Direction.Axis.Y; // only the four sides: the mounting face and the arm's top are refused
            case PUMP -> !hostState.hasProperty(PumpBlock.FACING)
                || hostState.getValue(PumpBlock.FACING).getAxis() != face.getAxis(); // pipes and shaft are on the axis
            case CRAFTER -> !hostState.hasProperty(MechanicalCrafterBlock.HORIZONTAL_FACING)
                || hostState.getValue(MechanicalCrafterBlock.HORIZONTAL_FACING).getAxis() != face.getAxis();
            case BELLOWS -> !(hostState.getBlock() instanceof BlazeBurnerBlock) || face != Direction.UP; // heat goes up
            default -> true;
        };
    }

    /**
     * The host block entity an extension at {@code extensionPos} facing {@code facing} is attached to, or null. The
     * block entity must be the exact host type, its state must accept the face, and the chunk must be loaded.
     */
    public @Nullable BlockEntity hostAt(LevelReader level, BlockPos extensionPos, Direction facing) {
        BlockPos hostPos = extensionPos.relative(facing);
        if (!level.hasChunkAt(hostPos))
            return null;
        BlockEntity be = level.getBlockEntity(hostPos);
        if (!isHost(be) || !acceptsFace(level, hostPos, level.getBlockState(hostPos), facing.getOpposite()))
            return null;
        return be;
    }

    /**
     * The host of any kind (except the fan, which has its own extension, and the Compressed Extension) an extension at
     * {@code extensionPos} reaches through its {@code facing} side, or null: what a Compressed Extension boosts.
     */
    public static @Nullable BlockEntity anyHostAt(LevelReader level, BlockPos extensionPos, Direction facing) {
        BlockPos hostPos = extensionPos.relative(facing);
        if (!level.hasChunkAt(hostPos))
            return null;
        BlockEntity be = level.getBlockEntity(hostPos);
        if (be == null)
            return null;
        BlockState state = level.getBlockState(hostPos);
        for (ExtensionKind kind : values())
            if (kind != FAN && kind != COMPRESSED && kind.isHost(be) && kind.acceptsFace(level, hostPos, state, facing.getOpposite()))
                return be;
        return null;
    }

    /** Placement helper: is there a host on the {@code towards} side of {@code pos}? */
    public boolean hasHost(LevelReader level, BlockPos pos, Direction towards) {
        return hostAt(level, pos, towards) != null;
    }
}
