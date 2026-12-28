package com.more_recipes.even_more_recipes.command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** {@code /cemr locate structure <id|#tag> [n]}: the n-th closest structure, 1 being the closest. */
public final class LocateStructureCommand {
    public static final int MAX_N = 10;
    /** Rings of placement regions searched around the player, as far as vanilla /locate goes. */
    private static final int MAX_RINGS = 100;

    private static final DynamicCommandExceptionType INVALID = new DynamicCommandExceptionType(
        id -> Component.translatableEscape("commands.locate.structure.invalid", id));
    private static final DynamicCommandExceptionType NOT_FOUND = new DynamicCommandExceptionType(
        id -> Component.translatableEscape("commands.locate.structure.not_found", id));
    private static final Dynamic2CommandExceptionType TOO_FEW = new Dynamic2CommandExceptionType(
        (count, id) -> Component.translatableEscape("createevenmorerecipes.command.locate.too_few", count, id));

    public record Found(BlockPos pos, Holder<Structure> structure, long distanceSqr) {}

    public static void register(RegisterCommandsEvent event) {
        for (String root : new String[] {"cemr", "createevenmorerecipes"}) {
            event.getDispatcher().register(Commands.literal(root)
                .then(Commands.literal("locate").requires(source -> source.hasPermission(2))
                    .then(Commands.literal("structure")
                        .then(Commands.argument("structure", ResourceOrTagKeyArgument.resourceOrTagKey(Registries.STRUCTURE))
                            .executes(context -> run(context, 1))
                            .then(Commands.argument("n", IntegerArgumentType.integer(1, MAX_N))
                                .executes(context -> run(context, IntegerArgumentType.getInteger(context, "n"))))))));
        }
    }

    private static int run(CommandContext<CommandSourceStack> context, int n) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ResourceOrTagKeyArgument.Result<Structure> argument =
            ResourceOrTagKeyArgument.getResourceOrTagKey(context, "structure", Registries.STRUCTURE, INVALID);
        ServerLevel level = source.getLevel();
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Optional<? extends HolderSet<Structure>> holders = argument.unwrap().map(
            key -> registry.getHolder(key).map(HolderSet::direct), registry::getTag);
        if (holders.isEmpty()) {
            throw INVALID.create(argument.asPrintable());
        }
        BlockPos origin = BlockPos.containing(source.getPosition());
        List<Found> found = nearest(level, holders.get(), origin, n);
        if (found.isEmpty()) {
            throw NOT_FOUND.create(argument.asPrintable());
        }
        if (found.size() < n) {
            throw TOO_FEW.create(found.size(), argument.asPrintable());
        }
        Found result = found.get(n - 1);
        int x = result.pos().getX();
        int z = result.pos().getZ();
        int distance = Mth.floor(Math.sqrt(result.distanceSqr()));
        String name = argument.unwrap().map(key -> key.location().toString(),
            tag -> "#" + tag.location() + " (" + result.structure().getRegisteredName() + ")");
        Component coordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", x, "~", z))
            .withStyle(style -> style.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + x + " ~ " + z))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.coordinates.tooltip"))));
        source.sendSuccess(() -> Component.translatable("createevenmorerecipes.command.locate.success",
            n, name, coordinates, distance), false);
        return distance;
    }

    /**
     * Up to {@code n} structures of the set, closest first by horizontal distance. Unlike vanilla's search, which returns
     * at the first ring with a hit, this goes on until no further ring can hold anything closer than the n-th one.
     */
    public static List<Found> nearest(ServerLevel level, HolderSet<Structure> structures, BlockPos origin, int n) {
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        Map<StructurePlacement, Set<Holder<Structure>>> placements = new LinkedHashMap<>();
        for (Holder<Structure> structure : structures) {
            for (StructurePlacement placement : state.getPlacementsForStructure(structure)) {
                placements.computeIfAbsent(placement, p -> new LinkedHashSet<>()).add(structure);
            }
        }

        List<Found> best = new ArrayList<>();
        List<Map.Entry<RandomSpreadStructurePlacement, Set<Holder<Structure>>>> spread = new ArrayList<>();
        placements.forEach((placement, set) -> {
            if (placement instanceof RandomSpreadStructurePlacement random) {
                spread.add(Map.entry(random, set));
            } else if (placement instanceof ConcentricRingsStructurePlacement rings) {
                List<ChunkPos> positions = state.getRingPositionsFor(rings);
                if (positions != null) {
                    positions.stream()
                        .sorted(Comparator.comparingLong(chunk -> distanceSqr(origin, rings.getLocatePos(chunk))))
                        .forEach(chunk -> check(level, set, rings, chunk, origin, n, best));
                }
            }
        });

        int chunkX = SectionPos.blockToSectionCoord(origin.getX());
        int chunkZ = SectionPos.blockToSectionCoord(origin.getZ());
        for (int ring = 0; ring <= MAX_RINGS; ring++) {
            boolean searching = false;
            for (var entry : spread) {
                RandomSpreadStructurePlacement placement = entry.getKey();
                // nothing in this ring is nearer than this (one chunk of slack for the positions within a chunk)
                long nearestPossible = Math.max(0, (long) (ring - 1) * placement.spacing() - 1) * 16;
                if (best.size() >= n && nearestPossible * nearestPossible > best.get(n - 1).distanceSqr()) {
                    continue;
                }
                searching = true;
                for (int dx = -ring; dx <= ring; dx++) {
                    boolean edge = dx == -ring || dx == ring;
                    for (int dz = -ring; dz <= ring; dz += edge || ring == 0 ? 1 : 2 * ring) {
                        ChunkPos chunk = placement.getPotentialStructureChunk(state.getLevelSeed(),
                            chunkX + placement.spacing() * dx, chunkZ + placement.spacing() * dz);
                        check(level, entry.getValue(), placement, chunk, origin, n, best);
                    }
                }
            }
            if (!searching) {
                break;
            }
        }
        return best.subList(0, Math.min(n, best.size()));
    }

    /** Adds the structure starting in this chunk, if there is one that could be among the n closest. */
    private static void check(ServerLevel level, Set<Holder<Structure>> structures, StructurePlacement placement,
                              ChunkPos chunk, BlockPos origin, int n, List<Found> best) {
        BlockPos pos = placement.getLocatePos(chunk);
        long distance = distanceSqr(origin, pos);
        // checked before the presence test, which may have to generate the chunk's structure starts
        if (best.size() >= n && distance >= best.get(n - 1).distanceSqr()) {
            return;
        }
        StructureManager manager = level.structureManager();
        for (Holder<Structure> structure : structures) {
            StructureCheckResult result = manager.checkStructurePresence(chunk, structure.value(), placement, false);
            if (result == StructureCheckResult.START_NOT_PRESENT) {
                continue;
            }
            if (result == StructureCheckResult.CHUNK_LOAD_NEEDED) {
                ChunkAccess access = level.getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS);
                StructureStart start = manager.getStartForStructure(SectionPos.bottomOf(access), structure.value(), access);
                if (start == null || !start.isValid()) {
                    continue;
                }
            }
            if (best.stream().noneMatch(other -> other.pos().equals(pos) && other.structure().equals(structure))) {
                best.add(new Found(pos, structure, distance));
                best.sort(Comparator.comparingLong(Found::distanceSqr));
            }
            return;
        }
    }

    private static long distanceSqr(BlockPos from, BlockPos to) {
        long dx = to.getX() - from.getX();
        long dz = to.getZ() - from.getZ();
        return dx * dx + dz * dz;
    }

    private LocateStructureCommand() {}
}
