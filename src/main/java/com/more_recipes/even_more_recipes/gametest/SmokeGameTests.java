package com.more_recipes.even_more_recipes.gametest;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    private static final class Problems {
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
                sb.append("\n  ").append(list.get(i));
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
        "cargo_crate");     // a filled crate carrying its contents, made by the Cargo network, never crafted empty

    // ---- recipes ---------------------------------------------------------------------------------------------

    /** Every recipe of the mod loaded, and no ingredient is an empty tag (such a recipe can never be used). */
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
                for (Ingredient ingredient : recipe.getIngredients()) {
                    if (!ingredient.isEmpty() && ingredient.getItems().length == 0) {
                        throw new IllegalStateException("an ingredient matches no item (empty tag?): " + Ingredient.CODEC.encodeStart(
                                level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), ingredient)
                                .result().map(Object::toString).orElse("?"));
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
}
