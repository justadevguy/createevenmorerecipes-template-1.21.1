package com.more_recipes.even_more_recipes.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/**
 * The mob and structure pictures of {@link WorldShots}. A mob page is up to {@link #ACROSS} mobs standing still in a row; a
 * structure (a configured one, or a template such as trial/x) gets three pictures: from outside, from above with the upper half
 * taken off, and from above cut down to head height.
 */
final class StructureShots {
    private static final int ACROSS = 5;
    private static final int FLOOR = 100;
    private static final Logger LOGGER = LoggerFactory.getLogger("worldshots");

    final List<ResourceLocation> mobs = new ArrayList<>();
    private final List<ResourceLocation> structures = new ArrayList<>();
    private BoundingBox box;

    boolean read(String kind, ResourceLocation id) {
        if (kind.equals("mob"))
            mobs.add(id);
        else if (kind.equals("structure"))
            structures.add(id);
        else
            return false;
        return true;
    }

    private int mobPages() {
        return (mobs.size() + ACROSS - 1) / ACROSS;
    }

    int size() {
        return mobPages() + structures.size() * 3;
    }

    boolean far(int page) {
        return page >= mobPages();
    }

    void set(int page, ServerLevel level, ServerPlayer player) {
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
        level.setDayTime(5000);
        List<Entity> old = new ArrayList<>();
        level.getEntities().getAll().forEach(e -> {
            if (!(e instanceof Player))
                old.add(e);
        });
        old.forEach(Entity::discard);
        if (page < mobPages())
            row(page, level, player);
        else
            structure((page - mobPages()) / 3, (page - mobPages()) % 3, level, player);
    }

    private void row(int page, ServerLevel level, ServerPlayer player) {
        int z = 200;
        for (BlockPos pos : BlockPos.betweenClosed(-10, FLOOR, z - 8, 10, FLOOR, z + 4))
            level.setBlock(pos, Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
        List<ResourceLocation> shown = mobs.subList(page * ACROSS, Math.min((page + 1) * ACROSS, mobs.size()));
        for (int i = 0; i < shown.size(); i++) {
            double x = ((shown.size() - 1) / 2.0 - i) * 2.2; // first on the left of the picture
            Entity entity = BuiltInRegistries.ENTITY_TYPE.get(shown.get(i))
                .spawn(level, BlockPos.containing(x, FLOOR + 1, z), MobSpawnType.COMMAND);
            if (entity == null) {
                LOGGER.warn("SHOTS unknown mob {}", shown.get(i));
                continue;
            }
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
                mob.yBodyRot = 180;
                mob.yHeadRot = 180;
            }
            entity.moveTo(x + 0.5, FLOOR + 1, z + 0.5, 180, 0);
        }
        player.teleportTo(level, 0.5, FLOOR + 2.6, z - 8, 0, 8);
    }

    private void structure(int index, int view, ServerLevel level, ServerPlayer player) {
        ResourceLocation id = structures.get(index);
        if (view == 0) {
            box = place(level, id, new BlockPos(1000 * (index + 1), FLOOR, 1000));
            if (box == null)
                LOGGER.error("SHOTS structure-fail {}", id);
        }
        if (box == null)
            return;
        int span = Math.max(box.getXSpan(), box.getZSpan());
        double cx = box.minX() + box.getXSpan() / 2.0;
        double cz = box.minZ() + box.getZSpan() / 2.0;
        if (view == 0) {
            double away = span * 1.5 + box.getYSpan();
            player.teleportTo(level, cx, box.minY() + box.getYSpan() / 2.0 + away * 0.55 - 1.6, cz + away * 0.83, 180, 33);
            return;
        }
        int cut = view == 1 ? box.minY() + Math.max(6, box.getYSpan() / 2) : box.minY() + 4;
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), cut, box.minZ(), box.maxX(), box.maxY(), box.maxZ()))
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        player.teleportTo(level, cx, cut + span * 1.4, cz, 180, 90);
    }

    private BoundingBox place(ServerLevel level, ResourceLocation id, BlockPos at) {
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
        if (structure == null) {
            var template = level.getStructureManager().get(id);
            if (template.isEmpty())
                return null;
            var settings = new StructurePlaceSettings();
            load(level, template.get().getBoundingBox(settings, at));
            template.get().placeInWorld(level, at, at, settings, level.getRandom(), Block.UPDATE_CLIENTS);
            return template.get().getBoundingBox(settings, at);
        }
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = structure.generate(level.registryAccess(), generator, generator.getBiomeSource(),
            level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), new ChunkPos(at), 0, level,
            biome -> true);
        if (!start.isValid())
            return null;
        // The pieces themselves: the start's own box is 12 blocks wider all round where the terrain adapts.
        BoundingBox bounds = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox).toList())
            .orElseThrow();
        load(level, bounds);
        ChunkPos.rangeClosed(chunk(bounds.minX(), bounds.minZ()), chunk(bounds.maxX(), bounds.maxZ())).forEach(c ->
            start.placeInChunk(level, level.structureManager(), generator, level.getRandom(),
                new BoundingBox(c.getMinBlockX(), level.getMinBuildHeight(), c.getMinBlockZ(), c.getMaxBlockX(),
                    level.getMaxBuildHeight(), c.getMaxBlockZ()), c));
        return bounds;
    }

    private static ChunkPos chunk(int x, int z) {
        return new ChunkPos(x >> 4, z >> 4);
    }

    private static void load(ServerLevel level, BoundingBox bounds) {
        ChunkPos.rangeClosed(chunk(bounds.minX(), bounds.minZ()), chunk(bounds.maxX(), bounds.maxZ()))
            .forEach(c -> level.getChunk(c.x, c.z));
    }
}
