package com.more_recipes.even_more_recipes.kinetic.treadwheel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The Treadwheel's generator: whatever stands on top of it turns it. The first living entity on top counts, and the
 * stress capacity depends on its size (bounding box width x width x height): small (chickens, rabbits) 64 SU,
 * medium (pigs, sheep, villagers, players) 256 SU, large (cows, horses) 512 SU, all at {@value #RPM} RPM. Players
 * only count while they are actually moving. A walker that steps off keeps the wheel turning for
 * {@value #GRACE_TICKS} ticks, so a wobbling animal doesn't make it stutter.
 */
public class TreadwheelBlockEntity extends GeneratingKineticBlockEntity {

    public static final int RPM = 16;
    public static final int GRACE_TICKS = 10;
    /** Total stress capacity (SU) at {@link #RPM}, by size class 1 to 3 (index 0 is unused). */
    public static final int[] CAPACITY = {0, 512, 2048, 4096};
    /** A player must cover this much ground per tick to count as walking. */
    private static final double PLAYER_MOVE = 0.01;

    /** Size class 0 (empty), 1 small, 2 medium, 3 large. */
    private int size;
    private int idleTicks;
    private @Nullable ResourceLocation walkerType;
    private final Map<UUID, double[]> lastPositions = new HashMap<>();

    public TreadwheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Size class of an entity: bounding box width squared times height. */
    public static int sizeClass(LivingEntity entity) {
        float volume = entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight();
        return volume < 0.2f ? 1 : volume < 1.1f ? 2 : 3;
    }

    public int size() {
        return size;
    }

    @Override
    public float getGeneratedSpeed() {
        return size > 0 ? RPM : 0;
    }

    /** SU per RPM: the size class's total capacity spread over {@link #RPM}. */
    @Override
    public float calculateAddedStressCapacity() {
        float capacity = CAPACITY[Math.max(0, Math.min(3, size))] / (float) RPM;
        lastCapacityProvided = capacity;
        return capacity;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        LivingEntity walker = findWalker();
        int newSize = size;
        boolean changed = false;
        if (walker != null) {
            idleTicks = 0;
            newSize = sizeClass(walker);
            ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(walker.getType());
            if (!type.equals(walkerType)) {
                walkerType = type;
                changed = true;
            }
        } else if (size > 0 && ++idleTicks >= GRACE_TICKS) {
            newSize = 0;
            walkerType = null;
        }
        if (newSize != size) {
            size = newSize;
            updateGeneratedRotation();
            changed = true;
        }
        if (changed)
            sendData();
    }

    /** The first living entity standing on the wheel (players only while moving). */
    private @Nullable LivingEntity findWalker() {
        BlockPos pos = worldPosition;
        double topY = pos.getY() + TreadwheelBlock.HEIGHT / 16.0;
        AABB area = new AABB(pos.getX() - .5, topY - .15, pos.getZ() - .5, pos.getX() + 1.5, topY + .4, pos.getZ() + 1.5);
        Map<UUID, double[]> seen = new HashMap<>();
        LivingEntity found = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (e.isSpectator() || !e.isAlive() || e instanceof ArmorStand || !e.onGround() || e.isPassenger())
                continue;
            // Centre of the entity over this block, feet on its top.
            if (e.getBlockX() != pos.getX() || e.getBlockZ() != pos.getZ() || Math.abs(e.getY() - topY) > .1)
                continue;
            if (e instanceof Player) {
                double[] last = lastPositions.get(e.getUUID());
                seen.put(e.getUUID(), new double[] {e.getX(), e.getZ()});
                if (last == null || Math.hypot(e.getX() - last[0], e.getZ() - last[1]) < PLAYER_MOVE)
                    continue;
            }
            if (found == null)
                found = e;
        }
        lastPositions.clear();
        lastPositions.putAll(seen);
        return found;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Size", size);
        if (walkerType != null)
            compound.putString("Walker", walkerType.toString());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        size = compound.getInt("Size");
        walkerType = compound.contains("Walker") ? ResourceLocation.tryParse(compound.getString("Walker")) : null;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component walker;
        if (size == 0 || walkerType == null) {
            walker = Component.translatable("createevenmorerecipes.treadwheel.nobody").withStyle(ChatFormatting.DARK_GRAY);
        } else {
            Component name = BuiltInRegistries.ENTITY_TYPE.getOptional(walkerType).map(EntityType::getDescription)
                .orElse(Component.literal(walkerType.toString()));
            walker = Component.empty().append(name).append(" (")
                .append(Component.translatable("createevenmorerecipes.treadwheel.size." + size)).append(")")
                .withStyle(ChatFormatting.AQUA);
        }
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.treadwheel.walker", walker))
            .withStyle(ChatFormatting.GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
