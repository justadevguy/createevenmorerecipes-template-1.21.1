package com.more_recipes.even_more_recipes.travel.wear;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

/**
 * What worn boots do each tick. Players move on their own client, so grinding and climbing run for the local player;
 * the speed attributes are set on the server, which syncs them. Rails are only found in the world, not on Sable
 * sub-levels.
 */
final class WearableTicks {

    private static final TagKey<Block> ROADS = tag("skate_surfaces");
    private static final TagKey<Block> MAGNETIC = tag("magnetic_surfaces");

    private static final ResourceLocation SPEED = id("skate_speed");
    private static final ResourceLocation STEP = id("skate_step");
    private static final ResourceLocation GRIP = id("magnet_grip");

    private static final double GRIND_START = 0.25;
    private static final double GRIND_ACCEL = 0.02;
    private static final double GRIND_MAX = 0.7;
    private static final double CLIMB = 0.15;
    private static final double SLIDE = 0.1;

    /** The local player's speed along the rail; 0 when not grinding. */
    private static double grind;

    private WearableTicks() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    private static TagKey<Block> tag(String path) {
        return TagKey.create(Registries.BLOCK, id(path));
    }

    static void before(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        Item boots = player.getItemBySlot(EquipmentSlot.FEET).getItem();
        boolean busy = player.isPassenger() || player.isSpectator() || player.getAbilities().flying || player.isFallFlying();
        if (player.isLocalPlayer()) {
            if (!busy && boots == Wearables.RAIL_GRINDERS.get() && !player.isShiftKeyDown() && !player.isInWater())
                grind(player);
            else
                grind = 0;
        }
        if (!busy && boots == Wearables.MAGNET_BOOTS.get() && touchesMetal(player)) {
            player.resetFallDistance();
            if (player.isLocalPlayer())
                climb(player, CLIMB);
        }
        if (!busy && boots instanceof ClimbingBootsItem climbing && touches(player, climbing.surfaces)) {
            player.resetFallDistance();
            if (player.isLocalPlayer())
                climb(player, climbing.speed);
        }
    }

    static void after(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide)
            return;
        Item boots = player.getItemBySlot(EquipmentSlot.FEET).getItem();
        SkatesItem.Tier skates = boots instanceof SkatesItem item ? item.tier : null;
        // In the air the last ground keeps counting, so a jump does not stall the skates.
        if (skates == null || player.onGround()) {
            double speed = 0;
            if (skates != null)
                speed = player.getBlockStateOn().is(ROADS) ? skates.roadBonus : skates.groundBonus;
            modify(player, Attributes.MOVEMENT_SPEED, SPEED, speed, Operation.ADD_MULTIPLIED_TOTAL);
        }
        modify(player, Attributes.STEP_HEIGHT, STEP, skates == null ? 0 : skates.step, Operation.ADD_VALUE);
        boolean gripping = boots == Wearables.MAGNET_BOOTS.get() && player.getBlockStateOn().is(MAGNETIC);
        modify(player, Attributes.KNOCKBACK_RESISTANCE, GRIP, gripping ? 1 : 0, Operation.ADD_VALUE);
    }

    private static void modify(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount,
            Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null)
            return;
        AttributeModifier current = instance.getModifier(id);
        if (amount == 0) {
            if (current != null)
                instance.removeModifier(id);
        } else if (current == null || current.amount() != amount) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    private static boolean touchesMetal(Player player) {
        return touches(player, MAGNETIC);
    }

    /** A block of the tag (null: any block with a collision shape) at the player's sides. */
    private static boolean touches(Player player, @Nullable TagKey<Block> tag) {
        AABB box = player.getBoundingBox().inflate(0.08, 0, 0.08);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ)))
            if (pos.getY() + 1 > box.minY + 0.1 && grips(player.level(), pos, tag))
                return true;
        return false;
    }

    private static boolean grips(Level level, BlockPos pos, @Nullable TagKey<Block> tag) {
        BlockState state = level.getBlockState(pos);
        return tag == null ? !state.getCollisionShape(level, pos).isEmpty() : state.is(tag);
    }

    /** Walks up a metal wall: push into it to climb, sneak to hold, else slide slowly. */
    private static void climb(Player player, double speed) {
        Vec3 motion = player.getDeltaMovement();
        double y;
        if (player.horizontalCollision)
            y = player.isShiftKeyDown() ? 0 : speed;
        else if (player.onGround() || motion.y > 0)
            return;
        else
            y = player.isShiftKeyDown() ? 0 : Math.max(motion.y, -SLIDE);
        player.setDeltaMovement(motion.x, y, motion.z);
    }

    /** Pushes the player along the rail under their feet, faster the longer they stay on it. */
    private static void grind(Player player) {
        BlockPos pos = player.blockPosition();
        BlockState state = player.level().getBlockState(pos);
        if (!(state.getBlock() instanceof BaseRailBlock)) {
            pos = pos.below();
            state = player.level().getBlockState(pos);
        }
        Vec3 motion = player.getDeltaMovement();
        double flat = motion.horizontalDistance();
        if (!(state.getBlock() instanceof BaseRailBlock rail) || player.horizontalCollision
                || grind == 0 && !player.isSprinting() && flat < GRIND_START) {
            grind = 0;
            return;
        }
        RailShape shape = rail.getRailDirection(state, player.level(), pos, null);
        Vec3[] ends = ends(shape);
        Vec3 heading = flat > 0.05 ? motion : player.getLookAngle();
        Vec3 exit = dot(heading, ends[0]) >= dot(heading, ends[1]) ? ends[0] : ends[1];
        Vec3 target = Vec3.atBottomCenterOf(pos).add(exit.x * 0.8, 0, exit.z * 0.8);
        Vec3 along = new Vec3(target.x - player.getX(), 0, target.z - player.getZ()).normalize();
        grind = Math.min(GRIND_MAX, grind == 0 ? Math.max(flat, GRIND_START) : grind + GRIND_ACCEL);
        double y = motion.y;
        if (shape.isAscending()) {
            boolean uphill = exit.y > 0;
            y = uphill ? grind : -grind;
        }
        player.setDeltaMovement(along.x * grind, y, along.z * grind);
        player.resetFallDistance();
    }

    private static double dot(Vec3 a, Vec3 b) {
        return a.x * b.x + a.z * b.z;
    }

    /** The two ways off a rail, as unit steps; y is 1 for the raised end of a slope. */
    private static Vec3[] ends(RailShape shape) {
        Vec3 north = new Vec3(0, 0, -1), south = new Vec3(0, 0, 1), west = new Vec3(-1, 0, 0), east = new Vec3(1, 0, 0);
        return switch (shape) {
            case NORTH_SOUTH -> new Vec3[] {north, south};
            case EAST_WEST -> new Vec3[] {west, east};
            case ASCENDING_EAST -> new Vec3[] {east.add(0, 1, 0), west};
            case ASCENDING_WEST -> new Vec3[] {west.add(0, 1, 0), east};
            case ASCENDING_NORTH -> new Vec3[] {north.add(0, 1, 0), south};
            case ASCENDING_SOUTH -> new Vec3[] {south.add(0, 1, 0), north};
            case SOUTH_EAST -> new Vec3[] {south, east};
            case SOUTH_WEST -> new Vec3[] {south, west};
            case NORTH_WEST -> new Vec3[] {north, west};
            case NORTH_EAST -> new Vec3[] {north, east};
        };
    }
}
