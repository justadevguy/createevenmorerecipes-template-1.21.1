package com.more_recipes.even_more_recipes.infrastructure.heavy;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Weighs the entities in the 1x2x1 space above the plate every {@link #INTERVAL} ticks (one small AABB query): player 4,
 * other living entity 1 / 2 / 4 by width (under 0.8 / up to 1.4 / over 1.4), item entity count / 16 rounded up, minecart 2,
 * Create contraption (its block count / 8, at least 1). The comparator signal is min(15, total); the Display Source and the
 * goggles show the total.
 */
public class WeighbridgeBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 4;
    private static final double PLATE = 15 / 16d;

    private int weight;

    public WeighbridgeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int weight() {
        return weight;
    }

    public int signal() {
        return Math.min(15, weight);
    }

    /** What one entity weighs (0 for anything that is not counted). */
    public static int weigh(Entity entity) {
        if (entity.isSpectator() || !entity.isAlive())
            return 0;
        if (entity instanceof Player)
            return 4;
        if (entity instanceof ItemEntity item)
            return (item.getItem().getCount() + 15) / 16;
        if (entity instanceof AbstractMinecart)
            return 2;
        if (entity instanceof AbstractContraptionEntity contraption)
            return Math.max(1, contraption.getContraption().getBlocks().size() / 8);
        if (entity instanceof LivingEntity) {
            float width = entity.getBbWidth();
            return width < 0.8f ? 1 : width > 1.4f ? 4 : 2;
        }
        return 0;
    }

    private int measure() {
        BlockPos pos = worldPosition;
        AABB box = new AABB(pos.getX(), pos.getY() + PLATE, pos.getZ(), pos.getX() + 1, pos.getY() + PLATE + 2, pos.getZ() + 1);
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, pos);
        int total = 0;
        if (subLevel == null) {
            for (Entity entity : level.getEntities((Entity) null, box, e -> true))
                total += weigh(entity);
            return total;
        }
        // On a Sable sub-level the plate is at plot coordinates while entities are in the world: look around the
        // plate's world position, then test each entity in the plate's own frame.
        Vec3 world = subLevel.logicalPose().transformPosition(box.getCenter());
        for (Entity entity : level.getEntities((Entity) null, new AABB(world, world).inflate(3), e -> true)) {
            int w = weigh(entity);
            if (w == 0)
                continue;
            Vec3 local = SableCompat.toFrameOf(level, pos, entity.position());
            double half = entity.getBbWidth() / 2;
            if (box.inflate(half, 0, half).contains(local.x, Math.min(Math.max(local.y, box.minY), box.maxY), local.z)
                && local.y >= box.minY - 0.05 && local.y < box.maxY)
                total += w;
        }
        return total;
    }

    public void tick() {
        if (level == null || level.isClientSide || (level.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        int previous = weight;
        weight = measure();
        if (weight == previous)
            return;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        if (Math.min(15, previous) != signal())
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.weighbridge")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.weighbridge.weight")
            .withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(String.valueOf(weight)).withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.weighbridge.signal")
            .withStyle(ChatFormatting.GRAY)).append(" ")
            .append(Component.literal(String.valueOf(signal())).withStyle(ChatFormatting.RED)));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Weight", weight);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        weight = tag.getInt("Weight");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
