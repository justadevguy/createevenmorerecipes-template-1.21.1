package com.more_recipes.even_more_recipes.gametest;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.more_recipes.even_more_recipes.acts.Acts;
import java.util.TreeMap;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.ChunkPos;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.util.Annotations;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import com.more_recipes.even_more_recipes.mobkit.MobKit;
import com.more_recipes.even_more_recipes.dread.DreadSwap;
import com.more_recipes.even_more_recipes.ruins.GeneratedTrialRooms;
import com.more_recipes.even_more_recipes.ruins.TrialRooms;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import com.more_recipes.even_more_recipes.ruins.AlarmBellBlockEntity;

/**
 * Permanent runtime smoke tests: they run the mod's own code in a real server world, which the static
 * {@code tools/check_*.py} scripts cannot do. Run with {@code python3 tools/check_boot.py --gametest}
 * (or {@code ./gradlew runGameTestServer}). Rules: {@code guide/testing.md}.
 *
 * <p>Every test collects ALL problems it finds, logs each one, and fails once at the end with the first few, so one
 * run shows the whole list instead of the first bug only. The tests only look at this mod's own ids.
 */
@GameTestHolder(CreateEvenMoreRecipes.MODID)
@PrefixGameTestTemplate(false)
public class SmokeGameTests {
    private static final Logger LOGGER = LoggerFactory.getLogger("createevenmorerecipes/smoketest");
    private static final String TEMPLATE = "smoke";
    /** A few ticks of every block entity's ticker, enough for first-tick setup and one processing step. */
    private static final int TICKS_PER_BLOCK = 20;
    /** Block states past this are skipped per block (a block with 100k states would stall the test). */
    private static final int MAX_STATES_PER_BLOCK = 4096;
    private static final BlockPos REL = new BlockPos(4, 1, 4);

    private static boolean own(ResourceLocation id) {
        return CreateEvenMoreRecipes.MODID.equals(id.getNamespace());
    }

    private static List<Map.Entry<ResourceLocation, Block>> ownBlocks() {
        List<Map.Entry<ResourceLocation, Block>> out = new ArrayList<>();
        for (var e : BuiltInRegistries.BLOCK.entrySet()) {
            if (own(e.getKey().location())) {
                out.add(Map.entry(e.getKey().location(), e.getValue()));
            }
        }
        return out;
    }

    /** Collects problems; {@link #finish} fails the test when there are any. */
    static final class Problems {
        final String test;
        final List<String> list = new ArrayList<>();

        Problems(String test) {
            this.test = test;
        }

        void add(String what, String msg) {
            String line = what + ": " + msg;
            list.add(line);
            LOGGER.error("[{}] {}", test, line);
        }

        void attempt(String what, Runnable r) {
            try {
                r.run();
            } catch (Throwable t) {
                add(what, t.getClass().getSimpleName() + ": " + t.getMessage());
            }
        }

        void finish(GameTestHelper helper, int checked) {
            LOGGER.info("[{}] checked {}, {} problem(s)", test, checked, list.size());
            if (list.isEmpty()) {
                helper.succeed();
                return;
            }
            StringBuilder sb = new StringBuilder(list.size() + " problem(s) in " + test + " (all are in the log); first ones:");
            for (int i = 0; i < Math.min(10, list.size()); i++) {
                // The framework writes this text into a book, which has a size limit.
                sb.append("\n  ").append(list.get(i), 0, Math.min(80, list.get(i).length()));
            }
            helper.fail(sb.toString());
        }
    }

    // ---- blocks -----------------------------------------------------------------------------------------------

    /** Every state of every block answers shape / render / cost queries without throwing. */
    @GameTest(template = TEMPLATE, batch = "smoke_states", timeoutTicks = 1200)
    public static void everyBlockStateAnswersQueries(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(REL);
        Problems p = new Problems("block_states");
        int checked = 0;
        for (var entry : ownBlocks()) {
            Block block = entry.getValue();
            int n = 0;
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (++n > MAX_STATES_PER_BLOCK) {
                    break;
                }
                checked++;
                p.attempt(entry.getKey() + " " + state, () -> {
                    state.getShape(level, pos);
                    state.getCollisionShape(level, pos, CollisionContext.empty());
                    state.getVisualShape(level, pos, CollisionContext.empty());
                    state.getRenderShape();
                    state.getDestroySpeed(level, pos);
                    state.getLightEmission(level, pos);
                    state.getSoundType();
                });
            }
            p.attempt(entry.getKey() + " clone item", () -> block.getCloneItemStack(level, pos, block.defaultBlockState()));
        }
        p.finish(helper, checked);
    }

    /**
     * Every block placed in a real world: block entity created, valid for its state, saves and reloads, its ticker
     * runs for a while, the drops resolve, and it breaks cleanly. This is the test that catches a new block
     * entity that forgot a field in save/load or a ticker that throws on its first tick.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_place", timeoutTicks = 2400)
    public static void everyBlockPlacesTicksAndBreaks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(REL);
        Problems p = new Problems("block_place");
        int checked = 0;
        for (var entry : ownBlocks()) {
            Block block = entry.getValue();
            String id = entry.getKey().toString();
            BlockState state = block.defaultBlockState();
            checked++;
            try {
                level.setBlock(pos, state, 3);
                BlockState placed = level.getBlockState(pos);
                BlockEntity be = level.getBlockEntity(pos);
                // Some blocks only have a block entity in some states (Create's tracks, HAS_BE): newBlockEntity says.
                boolean wantsBe = block instanceof EntityBlock eb && eb.newBlockEntity(pos, state) != null;
                if (wantsBe) {
                    if (be == null) {
                        p.add(id, "should have a block entity but none exists after placing");
                    } else {
                        checkBlockEntity(p, id, level, pos, placed, be);
                    }
                } else if (be != null) {
                    p.add(id, "has no block entity in this state but " + be.getType() + " exists");
                }
                p.attempt(id + " drops", () -> Block.getDrops(placed, level, pos, level.getBlockEntity(pos)));
            } catch (Throwable t) {
                p.add(id, "placing failed: " + t);
            } finally {
                try {
                    level.removeBlock(pos, false);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                } catch (Throwable t) {
                    p.add(id, "breaking failed: " + t);
                }
            }
        }
        p.finish(helper, checked);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void checkBlockEntity(Problems p, String id, ServerLevel level, BlockPos pos, BlockState state, BlockEntity be) {
        if (!be.getType().isValid(state)) {
            p.add(id, "block entity " + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()) + " is not valid for this block");
        }
        p.attempt(id + " save/load", () -> {
            CompoundTag saved = be.saveWithFullMetadata(level.registryAccess());
            BlockEntity copy = BlockEntity.loadStatic(pos, state, saved.copy(), level.registryAccess());
            if (copy == null) {
                throw new IllegalStateException("loadStatic returned null for " + saved);
            }
            CompoundTag again = copy.saveWithFullMetadata(level.registryAccess());
            // Loading may ADD normalised defaults (Create writes Inventory:[] or empty Frequency tags only after a
            // load), so only a key that is lost or changed counts: that is data the block entity does not persist.
            for (String key : saved.getAllKeys()) {
                if (!again.contains(key) || !saved.get(key).equals(again.get(key))) {
                    throw new IllegalStateException("key '" + key + "' lost or changed by save/load: " + saved.get(key)
                        + " -> " + again.get(key));
                }
            }
            be.getUpdateTag(level.registryAccess());
        });
        if (state.getBlock() instanceof EntityBlock eb) {
            BlockEntityTicker ticker = eb.getTicker(level, state, be.getType());
            if (ticker != null) {
                p.attempt(id + " ticker", () -> {
                    for (int i = 0; i < TICKS_PER_BLOCK; i++) {
                        ticker.tick(level, pos, state, be);
                    }
                });
            }
        }
    }

    /** Every block that should drop something has a loot table that loads (an empty one means a file is missing). */
    @GameTest(template = TEMPLATE, batch = "smoke_loot")
    public static void everyBlockHasLootTable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Problems p = new Problems("loot_tables");
        int checked = 0;
        for (var entry : ownBlocks()) {
            Block block = entry.getValue();
            if (block.getLootTable() == BuiltInLootTables.EMPTY) {
                continue; // deliberately drops nothing
            }
            checked++;
            LootTable table = level.getServer().reloadableRegistries().getLootTable(block.getLootTable());
            if (table == LootTable.EMPTY) {
                p.add(entry.getKey().toString(), "loot table " + block.getLootTable().location() + " is missing");
            }
        }
        p.finish(helper, checked);
    }

    /** From this hardness (stone) a block is a chore to break by hand. */
    private static final float HARD = 1.5F;

    /**
     * A hard block that no tool digs faster: it is in no {@code minecraft:mineable/*} tag. Soft blocks (cakes, rugs,
     * plants, wool) need no tag.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_dig_speed")
    public static void everyHardBlockHasAFasterTool(GameTestHelper helper) {
        ItemStack[] tools = { new ItemStack(Items.NETHERITE_PICKAXE), new ItemStack(Items.NETHERITE_AXE),
            new ItemStack(Items.NETHERITE_SHOVEL), new ItemStack(Items.NETHERITE_HOE), new ItemStack(Items.SHEARS) };
        Problems p = new Problems("dig_speed");
        int checked = 0;
        for (var entry : ownBlocks()) {
            BlockState state = entry.getValue().defaultBlockState();
            float hardness = entry.getValue().defaultDestroyTime();
            if (hardness < HARD || entry.getValue() instanceof LiquidBlock) {
                continue;
            }
            checked++;
            if (Stream.of(tools).noneMatch(tool -> tool.getDestroySpeed(state) > 1)) {
                p.add(entry.getKey().toString(), "hardness " + hardness + " but in no minecraft:mineable/* tag, so no tool digs it faster");
            }
        }
        p.finish(helper, checked);
    }

    /**
     * Every blockstate file belongs to a registered block and every item model to an item (or to another item model that
     * names it as an override or parent): anything else is left over from a rename. The item model of a block without an
     * item (a belt funnel, a wall torch) is unused but harmless.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_stale_assets")
    public static void everyAssetHasItsBlockOrItem(GameTestHelper helper) {
        Problems p = new Problems("stale_assets");
        Path assets = ModList.get().getModFileById(CreateEvenMoreRecipes.MODID).getFile().findResource("assets", CreateEvenMoreRecipes.MODID);
        Set<String> states = fileNames(assets.resolve("blockstates"));
        for (String name : states) {
            if (!BuiltInRegistries.BLOCK.containsKey(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name))) {
                p.add("blockstates/" + name, "no such block is registered");
            }
        }
        Set<String> models = fileNames(assets.resolve("models/item"));
        Set<String> unknown = new HashSet<>(models);
        unknown.removeIf(name -> {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
            return BuiltInRegistries.ITEM.containsKey(id) || BuiltInRegistries.BLOCK.containsKey(id);
        });
        if (!unknown.isEmpty()) {
            String prefix = CreateEvenMoreRecipes.MODID + ":item/";
            for (String name : models) {
                p.attempt("models/item/" + name, () -> {
                    try (Reader reader = Files.newBufferedReader(assets.resolve("models/item/" + name + ".json"))) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        if (json.has("parent")) {
                            unknown.remove(json.get("parent").getAsString().replace(prefix, ""));
                        }
                        if (json.has("overrides")) {
                            json.getAsJsonArray("overrides").forEach(override ->
                                unknown.remove(override.getAsJsonObject().get("model").getAsString().replace(prefix, "")));
                        }
                    } catch (java.io.IOException e) {
                        throw new java.io.UncheckedIOException(e);
                    }
                });
            }
        }
        unknown.forEach(name -> p.add("models/item/" + name, "no such item is registered and no item model uses it"));
        p.finish(helper, states.size() + models.size());
    }

    /** The names, without {@code .json}, of the files directly in a folder. */
    private static Set<String> fileNames(Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(".json"))
                .map(name -> name.substring(0, name.length() - 5)).collect(java.util.stream.Collectors.toSet());
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /**
     * Every block that needs the right tool to drop is dropped by some vanilla netherite tool: one that is in no
     * {@code minecraft:mineable/*} tag drops nothing in survival, whatever it is mined with.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_tools")
    public static void everyToolBlockHasAToolThatMinesIt(GameTestHelper helper) {
        ItemStack[] tools = { new ItemStack(Items.NETHERITE_PICKAXE), new ItemStack(Items.NETHERITE_AXE),
            new ItemStack(Items.NETHERITE_SHOVEL), new ItemStack(Items.NETHERITE_HOE) };
        Problems p = new Problems("tool_drops");
        int checked = 0;
        for (var entry : ownBlocks()) {
            Block block = entry.getValue();
            BlockState state = block.defaultBlockState();
            if (!state.requiresCorrectToolForDrops() || block.getLootTable() == BuiltInLootTables.EMPTY
                || block.defaultDestroyTime() < 0) {
                continue; // drops by hand, deliberately drops nothing, or cannot be broken
            }
            checked++;
            boolean mined = false;
            for (ItemStack tool : tools) {
                mined |= tool.isCorrectToolForDrops(state);
            }
            if (!mined) {
                p.add(entry.getKey().toString(), "needs the correct tool but is in no minecraft:mineable/* tag, so it never drops");
            }
        }
        p.finish(helper, checked);
    }

    /**
     * Rotating and mirroring a block turns its {@code facing} (and {@code axis}) with it. Without a {@code rotate}
     * override (vanilla's DirectionalBlock has none) the block faces the wrong way in a rotated schematic or structure
     * and after a contraption is taken apart at an angle.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_rotation")
    public static void everyFacingBlockRotates(GameTestHelper helper) {
        Problems p = new Problems("rotation");
        int checked = 0;
        for (var entry : ownBlocks()) {
            String id = entry.getKey().toString();
            BlockState base = entry.getValue().defaultBlockState();
            for (Property<?> property : base.getProperties()) {
                if (property.getName().equals("facing") && property.getValueClass() == Direction.class) {
                    checked++;
                    p.attempt(id, () -> checkFacing(p, id, base, property));
                } else if (property.getName().equals("axis") && property.getValueClass() == Direction.Axis.class) {
                    checked++;
                    p.attempt(id, () -> checkAxis(p, id, base, property));
                } else if (property.getName().equals("positive") && property.getValueClass() == Boolean.class) {
                    checked++;
                    p.attempt(id, () -> checkLaneSide(p, id, base, property));
                }
            }
        }
        p.finish(helper, checked);
    }

    @SuppressWarnings("unchecked")
    private static void checkFacing(Problems p, String id, BlockState base, Property<?> property) {
        Property<Direction> facing = (Property<Direction>) property;
        String owner = " (" + base.getBlock().getClass().getSimpleName() + ")";
        for (Direction direction : facing.getPossibleValues()) {
            BlockState state = base.setValue(facing, direction);
            for (Rotation rotation : Rotation.values()) {
                BlockState turned = state.rotate(rotation);
                if (turned.hasProperty(facing) && turned.getValue(facing) != rotation.rotate(direction)) {
                    p.add(id, "facing " + direction + " becomes " + turned.getValue(facing) + " under rotation " + rotation + owner);
                    return;
                }
            }
            for (Mirror mirror : Mirror.values()) {
                BlockState turned = state.mirror(mirror);
                if (turned.hasProperty(facing) && turned.getValue(facing) != mirror.mirror(direction)) {
                    p.add(id, "facing " + direction + " becomes " + turned.getValue(facing) + " under mirror " + mirror + owner);
                    return;
                }
            }
        }
    }

    /** A side lane finds its machine through {@code positive}: a half turn, and one of the two mirrors, swap the side. */
    private static void checkLaneSide(Problems p, String id, BlockState base, Property<?> positive) {
        Object side = base.getValue(positive);
        boolean mirrored = base.mirror(Mirror.LEFT_RIGHT).getValue(positive) != side;
        if (base.rotate(Rotation.CLOCKWISE_180).getValue(positive) == side
            || mirrored == (base.mirror(Mirror.FRONT_BACK).getValue(positive) != side)) {
            p.add(id, "keeps its side of the row when it is turned or mirrored (" + base.getBlock().getClass().getSimpleName() + ")");
        }
    }

    @SuppressWarnings("unchecked")
    private static void checkAxis(Problems p, String id, BlockState base, Property<?> property) {
        Property<Direction.Axis> axis = (Property<Direction.Axis>) property;
        for (Direction.Axis value : axis.getPossibleValues()) {
            BlockState turned = base.setValue(axis, value).rotate(Rotation.CLOCKWISE_90);
            Direction.Axis expected = Rotation.CLOCKWISE_90.rotate(Direction.get(Direction.AxisDirection.POSITIVE, value)).getAxis();
            if (turned.hasProperty(axis) && turned.getValue(axis) != expected) {
                p.add(id, "axis " + value + " becomes " + turned.getValue(axis) + " under a quarter turn ("
                    + base.getBlock().getClass().getSimpleName() + ")");
                return;
            }
        }
    }

    /**
     * Every blockstate JSON fits its block, by the rules of the client's model loader (which only logs a mistake and
     * shows the missing model): no property or value the block does not have, and with {@code variants} exactly one
     * variant for every state. The files are read from the mod itself, so this needs no client.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_blockstates")
    public static void everyBlockstateFileFitsItsBlock(GameTestHelper helper) {
        Problems p = new Problems("blockstate_files");
        var modFile = ModList.get().getModFileById(CreateEvenMoreRecipes.MODID).getFile();
        int checked = 0;
        for (var entry : ownBlocks()) {
            String id = entry.getKey().toString();
            Path file = modFile.findResource("assets", CreateEvenMoreRecipes.MODID, "blockstates", entry.getKey().getPath() + ".json");
            if (!Files.exists(file)) {
                p.add(id, "has no blockstate file");
                continue;
            }
            checked++;
            p.attempt(id, () -> {
                JsonObject json;
                try (Reader reader = Files.newBufferedReader(file)) {
                    json = JsonParser.parseReader(reader).getAsJsonObject();
                } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
                StateDefinition<Block, BlockState> states = entry.getValue().getStateDefinition();
                if (json.has("variants")) {
                    checkVariants(p, id, states, json.getAsJsonObject("variants").keySet());
                }
                if (json.has("multipart")) {
                    for (JsonElement part : json.getAsJsonArray("multipart")) {
                        if (part.getAsJsonObject().has("when")) {
                            checkCondition(p, id, states, part.getAsJsonObject().getAsJsonObject("when"));
                        }
                    }
                }
            });
        }
        p.finish(helper, checked);
    }

    private static void checkVariants(Problems p, String id, StateDefinition<Block, BlockState> states, Set<String> variants) {
        List<Map<Property<?>, Comparable<?>>> selectors = new ArrayList<>();
        Set<String> unknown = new LinkedHashSet<>(); // each mistake once, not once per variant
        for (String variant : variants) {
            Map<Property<?>, Comparable<?>> selector = new HashMap<>();
            for (String term : variant.split(",")) {
                if (term.isEmpty()) {
                    continue;
                }
                String[] pair = term.split("=", 2);
                Property<?> property = states.getProperty(pair[0]);
                Comparable<?> value = property == null || pair.length < 2 ? null : property.getValue(pair[1]).orElse(null);
                if (value == null) {
                    unknown.add(unknown(states, pair[0], pair.length < 2 ? "" : pair[1]));
                } else {
                    selector.put(property, value);
                }
            }
            selectors.add(selector);
        }
        unknown.forEach(msg -> p.add(id, "variants: " + msg));
        if (!unknown.isEmpty()) {
            return; // the loader drops the whole file; the states it leaves without a model are not news
        }
        int missing = 0;
        int doubled = 0;
        BlockState firstMissing = null;
        BlockState firstDoubled = null;
        for (BlockState state : states.getPossibleStates()) {
            int hits = 0;
            for (var selector : selectors) {
                if (selector.entrySet().stream().allMatch(e -> state.getValue(e.getKey()).equals(e.getValue()))) {
                    hits++;
                }
            }
            if (hits == 0 && missing++ == 0) {
                firstMissing = state;
            } else if (hits > 1 && doubled++ == 0) {
                firstDoubled = state;
            }
        }
        if (missing > 0) {
            p.add(id, "no variant for " + missing + " state(s), first " + firstMissing);
        }
        if (doubled > 0) {
            p.add(id, "more than one variant for " + doubled + " state(s), first " + firstDoubled);
        }
    }

    /** A multipart {@code when}: {@code property: "a|b"} or {@code "!a"} pairs, or a list of conditions under OR / AND. */
    private static void checkCondition(Problems p, String id, StateDefinition<Block, BlockState> states, JsonObject when) {
        for (var e : when.entrySet()) {
            if (e.getKey().equals("OR") || e.getKey().equals("AND")) {
                for (JsonElement inner : e.getValue().getAsJsonArray()) {
                    checkCondition(p, id, states, inner.getAsJsonObject());
                }
                continue;
            }
            Property<?> property = states.getProperty(e.getKey());
            String values = e.getValue().getAsString();
            for (String value : (values.startsWith("!") ? values.substring(1) : values).split("\\|")) {
                if (property == null || property.getValue(value).isEmpty()) {
                    p.add(id, "multipart when: " + unknown(states, e.getKey(), value));
                }
            }
        }
    }

    private static String unknown(StateDefinition<Block, BlockState> states, String property, String value) {
        return states.getProperty(property) == null
                ? "unknown property '" + property + "' (the block has " + states.getProperties().stream().map(Property::getName).toList() + ")"
                : "unknown value '" + value + "' of property '" + property + "'";
    }

    /** Every block entity type of the mod is valid for at least one block (a type nothing uses is a wiring slip). */
    @GameTest(template = TEMPLATE, batch = "smoke_types")
    public static void everyBlockEntityTypeHasBlocks(GameTestHelper helper) {
        Problems p = new Problems("block_entity_types");
        int checked = 0;
        for (var e : BuiltInRegistries.BLOCK_ENTITY_TYPE.entrySet()) {
            if (!own(e.getKey().location())) {
                continue;
            }
            checked++;
            BlockEntityType<?> type = e.getValue();
            boolean any = false;
            for (var b : BuiltInRegistries.BLOCK) {
                if (type.isValid(b.defaultBlockState())) {
                    any = true;
                    break;
                }
            }
            if (!any) {
                p.add(e.getKey().location().toString(), "no block uses this block entity type");
            }
        }
        p.finish(helper, checked);
    }

    // ---- items -----------------------------------------------------------------------------------------------

    /** Every item makes a stack, builds its name and tooltip, and survives an NBT round trip. */
    @GameTest(template = TEMPLATE, batch = "smoke_items", timeoutTicks = 1200)
    public static void everyItemBuildsStackAndTooltip(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Problems p = new Problems("items");
        int checked = 0;
        for (var e : BuiltInRegistries.ITEM.entrySet()) {
            if (!own(e.getKey().location())) {
                continue;
            }
            checked++;
            Item item = e.getValue();
            String id = e.getKey().location().toString();
            p.attempt(id, () -> {
                ItemStack stack = item.getDefaultInstance();
                if (stack.isEmpty()) {
                    throw new IllegalStateException("default instance is empty");
                }
                stack.getHoverName();
                stack.getTooltipLines(Item.TooltipContext.of(level), null, TooltipFlag.NORMAL);
                Tag saved = stack.save(level.registryAccess());
                ItemStack back = ItemStack.parse(level.registryAccess(), saved).orElseThrow(() -> new IllegalStateException("cannot parse " + saved));
                if (!ItemStack.matches(stack, back)) {
                    throw new IllegalStateException("NBT round trip changed the stack: " + saved);
                }
            });
        }
        p.finish(helper, checked);
    }

    /**
     * Every item of the mod is listed in a creative tab. JEI's item list is built from the creative tabs only (not
     * from the registry), so an item missing from every tab is invisible in JEI: it cannot be searched and its
     * recipes and uses cannot be looked up. Also fails when a tab crashes while building (JEI then drops the whole
     * tab) or lists an item twice (vanilla throws, which cuts the tab off at that point).
     * Items that are meant to stay hidden go in {@link #HIDDEN_FROM_TABS}, with the reason.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_tabs", timeoutTicks = 1200)
    public static void everyItemIsInACreativeTab(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Problems p = new Problems("creative_tabs");
        Set<Item> listed = new HashSet<>();
        CreateEvenMoreRecipes.TAB_DUPLICATES.clear();
        p.attempt("rebuild", () -> CreativeModeTabs.tryRebuildTabContents(FeatureFlags.DEFAULT_FLAGS, true, level.registryAccess()));
        for (String dup : CreateEvenMoreRecipes.TAB_DUPLICATES) {
            p.add(dup, "is added to the Create tab twice (two tabItems() lists both contain it; drop one)");
        }
        for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
            if (tab.getType() != CreativeModeTab.Type.CATEGORY) {
                continue;
            }
            p.attempt("tab " + tab.getDisplayName().getString(), () -> {
                for (ItemStack stack : tab.getDisplayItems()) {
                    listed.add(stack.getItem());
                }
                for (ItemStack stack : tab.getSearchTabDisplayItems()) {
                    listed.add(stack.getItem());
                }
            });
        }
        Set<Item> hiddenInJei = new HashSet<>();
        for (ItemStack stack : OreProcessing.hiddenItems()) {
            hiddenInJei.add(stack.getItem());
        }
        int checked = 0;
        for (var e : BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id = e.getKey().location();
            if (!own(id)) {
                continue;
            }
            checked++;
            if (!listed.contains(e.getValue()) && !HIDDEN_FROM_TABS.contains(id.getPath())
                && !id.getPath().startsWith("incomplete_") && !hiddenInJei.contains(e.getValue())) {
                p.add(id.toString(), "is in no creative tab, so JEI does not list it (add it to its holder's tabItems(), "
                    + "or to HIDDEN_FROM_TABS in SmokeGameTests if it is meant to stay hidden)");
            }
        }
        p.finish(helper, checked);
    }

    /**
     * Own item paths that are meant to be missing from every creative tab (and from JEI). Not listed here, and
     * skipped anyway: every {@code incomplete_*} sequenced-assembly intermediate (Create hides its own too), and the
     * ore-refining items of metals no loaded mod provides (OreProcessing.hiddenItems(), removed from JEI on purpose).
     */
    private static final Set<String> HIDDEN_FROM_TABS = Set.of(
        "cluster_bomblet",  // the payload a Cluster Rocket scatters; spawned by the rocket, not a player item
        "mesh_frame",       // left by a broken mesh, carrying which one; never exists blank
        "cargo_crate",      // a filled crate carrying its contents, made by the Cargo network, never crafted empty
        "freight_container", "pallet", // the same for freight: made by the Container Packager and Pallet Wrapper
        "fluid_stock",      // the virtual stock entry a fluid has on a network (FluidStockItem), never obtainable
        "contract_clipboard", // handed out by the Freight Office with its contract; a blank one does nothing
        "sealed_crate"); // the same: handed out with a courier contract

    // ---- recipes ---------------------------------------------------------------------------------------------

    /** Tags of metals only other mods add: the recipes that take them wait for such a mod, so here the tags are empty. */
    private static final Pattern OTHER_MODS_METALS = Pattern.compile(
        "c:(ores|raw_materials|storage_blocks)/(raw_)?(aluminum|lead|nickel|osmium|silver|tin|uranium)");

    /**
     * An ingredient that no item matches. {@code getItems()} cannot tell: for an empty tag NeoForge returns a Barrier
     * named after the tag.
     */
    private static void checkIngredient(Problems p, String id, Ingredient ingredient) {
        if (ingredient.isEmpty() || !ingredient.hasNoItems()) {
            return;
        }
        if (!ingredient.isCustom() && ingredient.getValues().length > 0 && Stream.of(ingredient.getValues()).allMatch(value ->
            value instanceof Ingredient.TagValue tag && OTHER_MODS_METALS.matcher(tag.tag().location().toString()).matches())) {
            return;
        }
        p.add(id, "an ingredient matches no item (empty tag?): "
            + (ingredient.isCustom() ? ingredient.getCustomIngredient() : List.of(ingredient.getValues())));
    }

    /** Create accepts a result id that does not exist (an item of a mod that may be missing) and then makes nothing. */
    private static void checkOutputs(Problems p, String id, List<ProcessingOutput> outputs) {
        for (ProcessingOutput output : outputs) {
            if (output.getStack().isEmpty()) {
                p.add(id, "a result is no existing item (misspelled id?)");
            }
        }
    }

    private static void checkProcessing(Problems p, String id, ProcessingRecipe<?, ?> recipe) {
        checkOutputs(p, id, recipe.getRollableResults());
        recipe.getFluidIngredients().forEach(fluid -> {
            if (fluid.ingredient().hasNoFluids()) {
                p.add(id, "a fluid ingredient matches no fluid (empty tag?)");
            }
        });
        recipe.getFluidResults().forEach(fluid -> {
            if (fluid.isEmpty()) {
                p.add(id, "an empty fluid result");
            }
        });
    }

    /** Every recipe of the mod: each ingredient matches something that exists, each result is an item that exists. */
    @GameTest(template = TEMPLATE, batch = "smoke_recipes", timeoutTicks = 1200)
    public static void everyRecipeIsUsable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Problems p = new Problems("recipes");
        int checked = 0;
        for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
            if (!own(holder.id())) {
                continue;
            }
            checked++;
            Recipe<?> recipe = holder.value();
            String id = holder.id().toString();
            p.attempt(id, () -> {
                for (Ingredient ingredient : new LinkedHashSet<>(recipe.getIngredients())) {
                    checkIngredient(p, id, ingredient);
                }
                if (recipe instanceof ProcessingRecipe<?, ?> processing) {
                    checkProcessing(p, id, processing);
                }
                if (recipe instanceof SequencedAssemblyRecipe assembly) {
                    checkIngredient(p, id, assembly.getIngredient());
                    checkOutputs(p, id, assembly.resultPool);
                    for (SequencedRecipe<?> step : assembly.getSequence()) {
                        step.getRecipe().getIngredients().forEach(ingredient -> checkIngredient(p, id, ingredient));
                        checkProcessing(p, id, step.getRecipe());
                    }
                }
                // Special recipes (CustomRecipe) build their result in assemble(), so their static result is empty.
                if (recipe.getType() == RecipeType.CRAFTING && !(recipe instanceof CustomRecipe)
                    && recipe.getResultItem(level.registryAccess()).isEmpty()) {
                    throw new IllegalStateException("crafting recipe with an empty result");
                }
            });
        }
        p.finish(helper, checked);
    }

    // ---- advancements, mixins --------------------------------------------------------------------------------

    /**
     * Every advancement file loaded, with its display. A bad icon id drops the whole display without a log line: the
     * advancement (or, for a root, its tab) is then missing from the screen.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_advancements")
    public static void everyAdvancementKeepsItsDisplay(GameTestHelper helper) {
        Problems p = new Problems("advancements");
        Path root = ModList.get().getModFileById(CreateEvenMoreRecipes.MODID).getFile()
            .findResource("data", CreateEvenMoreRecipes.MODID, "advancement");
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(file -> file.toString().endsWith(".json")).toList();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        for (Path file : files) {
            String path = root.relativize(file).toString().replace('\\', '/').replaceFirst("\\.json$", "");
            p.attempt(path, () -> {
                JsonObject json;
                try (Reader reader = Files.newBufferedReader(file)) {
                    json = JsonParser.parseReader(reader).getAsJsonObject();
                } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
                AdvancementHolder holder = helper.getLevel().getServer().getAdvancements()
                    .get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path));
                if (holder == null) {
                    p.add(path, "did not load");
                } else if (json.has("display") && holder.value().display().isEmpty()) {
                    p.add(path, "lost its display when it loaded (an icon id that does not exist?)");
                }
                if (holder != null && json.has("criteria")) {
                    JsonElement loaded = Advancement.CODEC.encodeStart(helper.getLevel().registryAccess()
                        .createSerializationContext(JsonOps.INSTANCE), holder.value()).getOrThrow();
                    if (count(loaded.getAsJsonObject().get("criteria"), "items") < count(json.get("criteria"), "items")) {
                        p.add(path, "lost an item condition when it loaded (an item id that does not exist?)");
                    }
                }
            });
        }
        p.finish(helper, files.size());
    }

    /** How often {@code key} is used in the JSON. */
    private static int count(JsonElement json, String key) {
        int found = 0;
        if (json.isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray()) {
                found += count(element, key);
            }
        } else if (json.isJsonObject()) {
            for (var member : json.getAsJsonObject().entrySet()) {
                found += (member.getKey().equals(key) ? 1 : 0) + count(member.getValue(), key);
            }
        }
        return found;
    }

    /** The class names in the {@code @Mixin} annotation of a compiled mixin (a mixin class itself can never be loaded). */
    private static Set<String> mixinTargets(Path file) {
        ClassNode node = new ClassNode();
        try {
            new ClassReader(Files.readAllBytes(file)).accept(node, ClassReader.SKIP_CODE);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        Set<String> names = new HashSet<>();
        AnnotationNode mixin = Annotations.getInvisible(node, Mixin.class);
        List<Type> types = Annotations.getValue(mixin, "value");
        if (types != null) {
            types.forEach(type -> names.add(type.getClassName()));
        }
        List<String> strings = Annotations.getValue(mixin, "targets");
        if (strings != null) {
            strings.forEach(name -> names.add(name.replace('/', '.')));
        }
        return names;
    }

    /**
     * Loads every class a common mixin targets, so a mixin that no longer fits fails here and not when a player first
     * meets that class. {@code tools/check_boot.py} then compares the applied mixins in the log with the config. Mixin's
     * own audit() is no help: it also loads the targets of other mods, and one of Sable's exists only on a client.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_mixins", timeoutTicks = 1200)
    public static void everyCommonMixinApplies(GameTestHelper helper) {
        Problems p = new Problems("mixins");
        Set<String> targets = new HashSet<>();
        var modFile = ModList.get().getModFileById(CreateEvenMoreRecipes.MODID).getFile();
        JsonObject config;
        try (Reader reader = Files.newBufferedReader(modFile.findResource(CreateEvenMoreRecipes.MODID + ".mixins.json"))) {
            config = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        String folder = config.get("package").getAsString().replace('.', '/') + "/";
        for (JsonElement mixin : config.getAsJsonArray("mixins")) {
            String name = mixin.getAsString();
            p.attempt(name, () -> {
                Set<String> found = mixinTargets(modFile.findResource(folder + name.replace('.', '/') + ".class"));
                if (found.isEmpty()) {
                    throw new IllegalStateException("no @Mixin target found");
                }
                targets.addAll(found);
            });
        }
        for (String target : targets) {
            p.attempt(target, () -> {
                try {
                    Class.forName(target, false, SmokeGameTests.class.getClassLoader());
                } catch (ClassNotFoundException e) {
                    throw new IllegalStateException(e);
                }
            });
        }
        p.finish(helper, targets.size());
    }

    // ---- structures ---------------------------------------------------------------------------------------------

    private static final List<String> FROZEN_ROOMS = List.of("frost_gate", "glacier_galleries", "frozen_cistern", "frozen_gauntlet",
        "thaw_puzzle", "snowdrift_passage", "ice_bridge", "buried_engine", "frozen_archive", "hoarfrost_barracks", "deep_vault", "snowdrift_passage", "ice_bridge");
    private static final List<String> DROWNED_ROOMS = List.of("sluice_gate", "flooded_galleries", "tide_chamber", "sunken_strongroom",
        "drowned_alcove", "leaking_passage", "grate_bridge", "flooding_gauntlet", "valve_puzzle", "harbourmaster_hall", "pump_works",
        "sunken_archive", "divers_barracks", "abyssal_lock");

    /**
     * Every structure template of ours (the ruins of structures_table.py and the Dread Sanctum) is placed: its trial
     * spawners keep their mob lists (a config that fails to parse silently becomes empty), every mob exists, and every
     * chest, spawner reward and vault names a loot table that exists.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_structures", timeoutTicks = 1200)
    public static void everyRuinPlacesWithItsSpawnersAndLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Problems p = new Problems("structures");
        List<ResourceLocation> templates = level.getStructureManager().listTemplates()
            .filter(id -> own(id) && id.getPath().contains("/")).sorted().toList();
        BlockPos origin = helper.absolutePos(REL);
        int checked = 0;
        for (ResourceLocation id : templates) {
            BlockPos at = new BlockPos(origin.getX() + 2000, 150, origin.getZ() + 2000 * ++checked);
            p.attempt(id.toString(), () -> {
                StructureTemplate template = level.getStructureManager().get(id).orElseThrow();
                template.placeInWorld(level, at, at, new StructurePlaceSettings().setIgnoreEntities(true), level.random, 2);
                Vec3i size = template.getSize();
                int spawners = 0;
                for (BlockPos pos : BlockPos.betweenClosed(at, at.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be instanceof TrialSpawnerBlockEntity) {
                        spawners++;
                        CompoundTag saved = be.saveWithoutMetadata(level.registryAccess());
                        if (Stream.concat(FROZEN_ROOMS.stream(), DROWNED_ROOMS.stream()).anyMatch(room -> id.getPath().equals("trial/" + room))) {
                            if (!DreadSwap.corruptSpawner(level, pos.immutable())) {
                                p.add(id.toString(), "a spawner a Dread trial cannot take over");
                            }
                            level.setBlockAndUpdate(pos, Blocks.TRIAL_SPAWNER.defaultBlockState());
                            be = level.getBlockEntity(pos);
                            be.loadWithComponents(saved, level.registryAccess());
                        }
                        CompoundTag tag = be.saveWithoutMetadata(level.registryAccess());
                        for (String key : new String[] {"normal_config", "ominous_config"}) {
                            // Vanilla leaves ominous_config out when it equals the normal one.
                            if (key.equals("normal_config") || tag.contains(key)) {
                                checkSpawnerConfig(p, level, id + " " + key, tag.getCompound(key));
                            }
                        }
                    } else if (be instanceof RandomizableContainerBlockEntity chest && chest.getLootTable() != null) {
                        checkLootTable(p, level, id.toString(), chest.getLootTable().location());
                    } else if (be instanceof WarDrumBlockEntity drum && !(be instanceof com.more_recipes.even_more_recipes.eventkit.EventBlockEntity)) { // a table event has its waves in its spec
                        if (drum.waveCount() == 0) {
                            p.add(id + " drum", "no waves");
                        }
                        drum.waves().forEach(wave -> wave.stream().filter(mob -> EntityType.byString(mob).isEmpty())
                            .forEach(mob -> p.add(id + " drum", "no entity " + mob)));
                        checkLootTable(p, level, id + " drum", ResourceLocation.parse(drum.reward()));
                    } else if (be instanceof AlarmBellBlockEntity bell) {
                        if (bell.mobs().isEmpty()) {
                            p.add(id + " bell", "calls nobody");
                        }
                        bell.mobs().stream().filter(mob -> EntityType.byString(mob).isEmpty())
                            .forEach(mob -> p.add(id + " bell", "no entity " + mob));
                    } else if (be instanceof VaultBlockEntity) {
                        CompoundTag config = be.saveWithoutMetadata(level.registryAccess()).getCompound("config");
                        // Vanilla saves neither its default loot table (the trial chamber reward) nor its default Trial Key.
                        if (config.contains("loot_table")) {
                            checkLootTable(p, level, id + " vault", ResourceLocation.parse(config.getString("loot_table")));
                        }
                        String key = config.contains("key_item") ? config.getCompound("key_item").getString("id") : "minecraft:trial_key";
                        if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(key))) {
                            p.add(id + " vault", "no key item " + key);
                        }
                    }
                }
                if (spawners == 0 && !id.getPath().startsWith("trial/")) { // a trial room may be a quiet one
                    p.add(id.toString(), "no trial spawner");
                }
            });
        }
        if (templates.isEmpty()) {
            p.add("structures", "no templates found");
        }
        p.finish(helper, checked);
    }

    /**
     * Trial chambers are generated (not placed) until one holds the Frost Gate with all three branches of the Frozen Vaults
     * behind it: the wing is a jigsaw of our own pools hung on a room of a vanilla pool, and it can silently stop at the gate.
     */
    @GameTest(template = TEMPLATE, batch = "smoke_structures", timeoutTicks = 1200)
    public static void theFrozenVaultsGenerateBehindTheirGate(GameTestHelper helper) {
        wingGenerates(helper, "frost_gate", List.of("glacier_galleries", "frozen_cistern", "icebound_reliquary"),
            List.of("frozen_gauntlet", "thaw_puzzle", "rimewarden_hall", "buried_engine", "frozen_archive",
                "hoarfrost_barracks", "deep_vault", "snowdrift_passage", "ice_bridge"));
    }

    /** The same for the Sluice Gate and the Drowned Vaults behind it. */
    @GameTest(template = TEMPLATE, batch = "smoke_structures", timeoutTicks = 1200)
    public static void theDrownedVaultsGenerateBehindTheirGate(GameTestHelper helper) {
        wingGenerates(helper, "sluice_gate", List.of("flooded_galleries", "tide_chamber", "sunken_strongroom"),
            List.of("leaking_passage", "grate_bridge", "flooding_gauntlet", "valve_puzzle", "harbourmaster_hall", "pump_works",
                "sunken_archive", "divers_barracks", "abyssal_lock"));
    }

    /** The same for the Furnace Gate and the Ember Foundry behind it. */
    @GameTest(template = TEMPLATE, batch = "smoke_structures", timeoutTicks = 1200)
    public static void theEmberFoundryGeneratesBehindItsGate(GameTestHelper helper) {
        wingGenerates(helper, "furnace_gate", List.of("slag_galleries", "damper_hall", "sealed_melt_store"),
            List.of("overflow_passage", "chain_bridge", "overheat_yard", "mould_floor", "forgemaster_hall", "ore_hoist",
                "pattern_loft", "stokers_barracks", "crucible_antechamber", "crucible_hall"));
    }

    private static void wingGenerates(GameTestHelper helper, String gate, List<String> branches, List<String> deep) {
        List<String> all = new ArrayList<>(deep);
        all.addAll(branches);
        all.add(gate);
        ServerLevel level = helper.getLevel();
        Structure chambers = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .getOrThrow(BuiltinStructures.TRIAL_CHAMBERS);
        var generator = level.getChunkSource().getGenerator();
        Map<String, Integer> found = new TreeMap<>();
        int gates = 0, whole = 0, tried = 0;
        while (tried < 400 && (whole < 3 || !found.keySet().containsAll(deep))) {
            StructureStart start = chambers.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), 7919L * ++tried, new ChunkPos(tried * 64, 0), 0,
                level, biome -> true);
            Set<String> rooms = new HashSet<>();
            for (StructurePiece piece : start.getPieces()) {
                String element = piece instanceof PoolElementStructurePiece p ? p.getElement().toString() : "";
                for (String room : all) {
                    if (element.contains("trial/" + room)) {
                        rooms.add(room);
                    }
                }
            }
            rooms.forEach(room -> found.merge(room, 1, Integer::sum));
            gates += rooms.contains(gate) ? 1 : 0;
            whole += rooms.containsAll(branches) ? 1 : 0;
        }
        CreateEvenMoreRecipes.LOGGER.info("[{}] {} chambers: {} with a whole wing, rooms {}", gate, tried, whole, found);
        if (whole == 0 || !found.keySet().containsAll(deep)) {
            helper.fail(tried + " chambers, " + gates + " with " + gate + ", " + whole + " whole, or a room missing: " + found);
        }
        helper.succeed();
    }

    /** A tide lever's two halves: draining leaves marks where the water was (and empties waterlogged blocks), filling restores it. */
    @GameTest(template = TEMPLATE, batch = "smoke_structures")
    public static void theTideDrainsAndFillsABasin(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos from = helper.absolutePos(REL);
        for (BlockPos at : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(5, 2, 1))) {
            boolean inside = at.getX() >= from.getX() && at.getX() < from.getX() + 5 && at.getY() >= from.getY()
                && at.getZ() == from.getZ();
            level.setBlockAndUpdate(at, inside ? Blocks.WATER.defaultBlockState() : Blocks.STONE.defaultBlockState());
        }
        Block clam = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "snapping_clam"));
        level.setBlockAndUpdate(from.east(2), clam.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        Acts.blocks(level, from.west(), "minecraft:water", "minecraft:light", 2);
        for (int x = 0; x < 5; x++) {
            if (!level.getFluidState(from.east(x)).isEmpty()) {
                helper.fail("water left after draining, " + x + " along");
            }
        }
        Acts.blocks(level, from.west(), "minecraft:light", "minecraft:water", 2);
        if (!level.getBlockState(from.east(4)).is(Blocks.WATER) || !level.getBlockState(from.east(2)).is(clam)) {
            helper.fail("filling did not restore the basin, or washed the clam away");
        }
        helper.succeed();
    }

    /** A damper lever drains a lava channel to light (flowing lava too) and it does not come back. */
    @GameTest(template = TEMPLATE, batch = "smoke_structures", timeoutTicks = 200)
    public static void theDampersDrainALavaChannel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos from = helper.absolutePos(REL);
        for (BlockPos at : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(5, 1, 1))) {
            boolean inside = at.getX() >= from.getX() && at.getX() < from.getX() + 5 && at.getY() >= from.getY()
                && at.getZ() == from.getZ();
            level.setBlockAndUpdate(at, inside ? (at.getY() == from.getY() ? Blocks.LAVA : Blocks.AIR).defaultBlockState()
                : Blocks.STONE.defaultBlockState());
        }
        Acts.blocks(level, from.west(), "minecraft:lava", "minecraft:light", 2);
        helper.runAfterDelay(60, () -> {
            for (int x = 0; x < 5; x++) {
                if (!level.getFluidState(from.east(x)).isEmpty()) {
                    helper.fail("lava left after draining, " + x + " along");
                }
            }
            helper.succeed();
        });
    }

    private static void checkSpawnerConfig(Problems p, ServerLevel level, String what, CompoundTag config) {
        ListTag potentials = config.getList("spawn_potentials", Tag.TAG_COMPOUND);
        if (potentials.isEmpty()) {
            p.add(what, "no spawn potentials (did the config fail to parse?)");
        }
        for (int i = 0; i < potentials.size(); i++) {
            String mob = potentials.getCompound(i).getCompound("data").getCompound("entity").getString("id");
            if (EntityType.byString(mob).isEmpty()) {
                p.add(what, "no entity " + mob);
            }
        }
        ListTag rewards = config.getList("loot_tables_to_eject", Tag.TAG_COMPOUND);
        for (int i = 0; i < rewards.size(); i++) {
            checkLootTable(p, level, what, ResourceLocation.parse(rewards.getCompound(i).getString("data")));
        }
    }

    private static void checkLootTable(Problems p, ServerLevel level, String what, ResourceLocation table) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, table);
        if (level.getServer().reloadableRegistries().getLootTable(key) == LootTable.EMPTY) {
            p.add(what, "no loot table " + table);
        }
    }

    /** Every enemy of the enemy table spawns, lives through its powers for a while and holds what its line says. */
    @GameTest(template = TEMPLATE, batch = "smoke_enemies", timeoutTicks = 200)
    public static void everyTableEnemySpawnsAndTicks(GameTestHelper helper) {
        Problems p = new Problems("enemies");
        List<Mob> spawned = new ArrayList<>();
        MobKit.MOBS.forEach((id, type) -> p.attempt(id, () -> {
            Entity entity = type.get().spawn(helper.getLevel(), helper.absolutePos(REL), MobSpawnType.TRIGGERED);
            if (entity instanceof Mob mob) {
                String holds = MobKit.spec(type.get()).holds();
                if (!holds.isEmpty() && java.util.stream.Stream.of(mob.getMainHandItem(), mob.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)) // a banner is worn
                    .noneMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(holds))) {
                    p.add(id, "does not hold " + holds);
                }
                spawned.add(mob);
            } else {
                p.add(id, "did not spawn");
            }
        }));
        for (TrialRooms.Room room : GeneratedTrialRooms.ROOMS) {
            if (helper.getLevel().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL)
                .get(ResourceLocation.parse(room.pool())) == null) {
                p.add(room.id(), "no pool " + room.pool());
            }
        }
        helper.runAfterDelay(60, () -> {
            spawned.forEach(Entity::discard);
            p.finish(helper, spawned.size());
        });
    }
}
