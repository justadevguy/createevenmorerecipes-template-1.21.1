package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.ruins.Ruins;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;

/** Where a waygate leads. A gatehouse gate finds the Sanctum on first use and sets a return gate there. */
public class DreadWaygateBlockEntity extends SmartBlockEntity {
    private static final TagKey<Structure> SANCTUM = TagKey.create(Registries.STRUCTURE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dread_sanctum"));
    private static final String TEXT = "createevenmorerecipes.dread.waygate.";
    private BlockPos target;

    public DreadWaygateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    void send(ServerLevel server, ServerPlayer player) {
        if (target == null || !(server.getBlockEntity(target) instanceof DreadWaygateBlockEntity)) {
            target = open(server);
            setChanged();
        }
        if (target == null || !(server.getBlockEntity(target) instanceof DreadWaygateBlockEntity far)) {
            player.displayClientMessage(Component.translatable(TEXT + "none"), true);
            return;
        }
        // the far gate remembers who came last, so the way back leads here
        far.target = worldPosition;
        far.setChanged();
        BlockPos landing = beside(server, target);
        player.teleportTo(landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5);
        player.resetFallDistance();
        server.playSound(null, landing, SoundEvents.PORTAL_TRAVEL, SoundSource.BLOCKS, 0.4F, 1.4F);
        Ruins.award(player, "dread/waygate");
    }

    /** The return gate of the nearest Sanctum, placed now if it has none. */
    BlockPos open(ServerLevel server) {
        Vec3 here = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        BlockPos found = server.findNearestMapStructure(SANCTUM, BlockPos.containing(here), 100, false);
        if (found == null)
            return null;
        ChunkPos at = new ChunkPos(found);
        ChunkAccess chunkStarts = server.getChunk(at.x, at.z, ChunkStatus.STRUCTURE_STARTS);
        StructureStart start = null;
        for (Holder<Structure> structure : server.registryAccess().registryOrThrow(Registries.STRUCTURE).getTagOrEmpty(SANCTUM)) {
            StructureStart candidate = chunkStarts.getStartForStructure(structure.value());
            if (candidate != null && candidate.isValid())
                start = candidate;
        }
        if (start == null)
            return null;
        // the piece itself: the start's own box is grown by the terrain adaptation and takes in caves outside
        BoundingBox box = start.getPieces().getFirst().getBoundingBox();
        List<BlockPos> spawners = new java.util.ArrayList<>();
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++)
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                LevelChunk chunk = server.getChunk(x, z);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (!box.isInside(be.getBlockPos()))
                        continue;
                    if (be instanceof DreadWaygateBlockEntity)
                        return be.getBlockPos();
                    if (server.getBlockState(be.getBlockPos()).getBlock().getDescriptionId().contains("trial_spawner"))
                        spawners.add(be.getBlockPos());
                }
            }
        BlockPos best = null;
        double bestScore = -Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(box.minX() + 1, box.minY() + 1, box.minZ() + 1, box.maxX() - 1, box.maxY() - 2,
                box.maxZ() - 1)) {
            if (!roomFor(server, pos) || !roofed(server, pos) || !roomFor(server, pos.north()) && !roomFor(server, pos.south()))
                continue;
            double clear = 144;
            for (BlockPos spawner : spawners)
                clear = Math.min(clear, spawner.distSqr(pos));
            // far from the spawners first, then near the middle and on the lowest floor
            double score = clear * 10 - pos.distSqr(box.getCenter()) * 0.1 - (pos.getY() - box.minY()) * 20;
            if (score > bestScore) {
                bestScore = score;
                best = pos.immutable();
            }
        }
        if (best != null)
            server.setBlockAndUpdate(best, DreadSpire.WAYGATE.block().get().defaultBlockState());
        return best;
    }

    private static boolean roomFor(ServerLevel server, BlockPos feet) {
        return server.getBlockState(feet.below()).isFaceSturdy(server, feet.below(), Direction.UP)
            && server.getBlockState(feet).isAir() && server.getBlockState(feet.above()).isAir();
    }

    /** Inside a room, not out on top of something. */
    private static boolean roofed(ServerLevel server, BlockPos feet) {
        for (int up = 2; up < 12; up++)
            if (!server.getBlockState(feet.above(up)).is(Blocks.AIR) && !server.getBlockState(feet.above(up)).is(Blocks.CAVE_AIR))
                return true;
        return false;
    }

    /** A free spot next to a gate; on top of it when walled in. */
    private static BlockPos beside(ServerLevel server, BlockPos gate) {
        for (Direction side : new Direction[] {Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST})
            if (roomFor(server, gate.relative(side)))
                return gate.relative(side);
        return gate.above();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (target != null)
            tag.put("Target", NbtUtils.writeBlockPos(target));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        target = NbtUtils.readBlockPos(tag, "Target").orElse(null);
    }
}
