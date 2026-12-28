package com.more_recipes.even_more_recipes.gametest;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.ponder.scenes.GeneratedMachineScenes;
import com.mojang.blaze3d.platform.NativeImage;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.ClientCommandHandler;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.more_recipes.even_more_recipes.linkkit.LinkEndBlock;
import com.more_recipes.even_more_recipes.linkkit.LinkEndBlockEntity;
import com.more_recipes.even_more_recipes.storagekit.StorageBlockEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Pictures of blocks in a real world, for {@code python3 tools/check_client.py --world}: opens a new flat world, places the listed
 * blocks in pages of {@link #COLUMNS} x {@link #ROWS}, saves one picture per page, then the item icons, then mobs standing in a row
 * and structures (outside and cut open, {@link StructureShots}), and closes the game.
 * Does nothing unless the system property {@link #PROPERTY} names the list file (one {@code block <id>}, {@code item <id>} or
 * {@code flywheel_off} per line); the pictures go next to that file. Client only.
 */
public final class WorldShots {
    public static final String PROPERTY = "emr.worldshots";
    /** The world's folder in {@code run/saves}; the script deletes it before each run. */
    private static final String WORLD = "createevenmorerecipes_shots";
    private static final Logger LOGGER = LoggerFactory.getLogger("worldshots");

    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    private static final int SPACING = 3;
    private static final int FLOOR = 100;
    /** Client ticks for the sections to be drawn and block entities to reach the client. */
    private static final int SETTLE = 60;

    private static Path folder;
    private static final List<Block> BLOCKS = new ArrayList<>();
    private static final List<ItemStack> ITEMS = new ArrayList<>();
    /** Machines whose table scene gets a picture. */
    private static final List<ResourceLocation> SCENES = new ArrayList<>();
    private static final List<Integer> LENGTHS = new ArrayList<>();
    private static boolean flywheelOffPass;
    private static final StructureShots SHOTS = new StructureShots();

    private enum Phase { TITLE, JOIN, PLACE, SHOOT, ICONS, SHOOT_ICONS, PONDER, SHOOT_PONDER, SCENE, SHOOT_SCENE, DONE }

    private static Phase phase = Phase.TITLE;
    private static int wait = 40;
    private static int page;
    private static String suffix = "";

    private WorldShots() {}

    /** Called from the client mod constructor. */
    public static void init() {
        String list = System.getProperty(PROPERTY);
        if (list == null)
            return;
        folder = Path.of(list).toAbsolutePath().getParent();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> tick(Path.of(list)));
    }

    private static void tick(Path list) {
        Minecraft mc = Minecraft.getInstance();
        if (phase == Phase.DONE || mc.getOverlay() != null || --wait > 0)
            return;
        try {
            step(mc, list);
        } catch (IOException | RuntimeException e) {
            LOGGER.error("SHOTS FAILED", e);
            finish(mc);
        }
    }

    private static void step(Minecraft mc, Path list) throws IOException {
        switch (phase) {
            case TITLE -> {
                if (mc.screen == null)
                    return;
                read(list);
                mc.options.pauseOnLostFocus = false;
                mc.options.renderDistance().set(4);
                mc.options.fov().set(40);
                mc.getTutorial().setStep(TutorialSteps.NONE);
                phase = Phase.JOIN;
                mc.createWorldOpenFlows().createFreshLevel(WORLD,
                    new LevelSettings(WORLD, GameType.SPECTATOR, false, SHOTS.mobs.isEmpty() ? Difficulty.PEACEFUL : Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(0, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(),
                    mc.screen);
            }
            case JOIN -> {
                if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null || mc.screen != null)
                    return;
                mc.options.hideGui = true;
                next(BLOCKS.isEmpty() ? Phase.ICONS : Phase.PLACE, 20);
            }
            case PLACE -> {
                mc.getSingleplayerServer().execute(() -> place(mc.getSingleplayerServer().overworld(),
                    mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(), onPage(BLOCKS, page, COLUMNS * ROWS)));
                next(Phase.SHOOT, page == 0 ? SETTLE * 2 : SETTLE);
            }
            case SHOOT -> {
                List<Block> shown = onPage(BLOCKS, page, COLUMNS * ROWS);
                for (int i = 0; i < shown.size(); i++) {
                    if (!mc.level.getBlockState(spot(i)).is(shown.get(i)))
                        LOGGER.warn("SHOTS block-gone {}", BuiltInRegistries.BLOCK.getKey(shown.get(i)));
                }
                save(mc, "blocks" + suffix);
                if (++page * COLUMNS * ROWS < BLOCKS.size()) {
                    next(Phase.PLACE, 1);
                } else if (flywheelOffPass) {
                    flywheelOffPass = false;
                    suffix = "-flywheel-off";
                    page = 0;
                    ClientCommandHandler.runCommand("flywheel backend flywheel:off");
                    next(Phase.PLACE, 20);
                } else {
                    page = 0;
                    next(ITEMS.isEmpty() ? Phase.PONDER : Phase.ICONS, 1);
                }
            }
            case ICONS -> {
                mc.options.hideGui = false;
                mc.setScreen(new Icons(onPage(ITEMS, page, Icons.PER_PAGE)));
                next(Phase.SHOOT_ICONS, 10);
            }
            case SHOOT_ICONS -> {
                save(mc, "icons");
                if (++page * Icons.PER_PAGE < ITEMS.size())
                    next(Phase.ICONS, 1);
                else {
                    page = 0;
                    next(Phase.PONDER, 1);
                }
            }
            case PONDER -> {
                if (page == 0)
                    playTableScenes();
                if (page >= SCENES.size()) {
                    page = 0;
                    mc.setScreen(null);
                    mc.options.hideGui = true;
                    next(Phase.SCENE, 5);
                    return;
                }
                PonderUI screen = PonderUI.of(SCENES.get(page));
                mc.setScreen(screen);
                screen.seekToTime(LENGTHS.get(page) * 3 / 5);
                next(Phase.SHOOT_PONDER, 60);
            }
            case SHOOT_PONDER -> {
                save(mc, "ponder");
                page++;
                next(Phase.PONDER, 1);
            }
            case SCENE -> {
                if (page >= SHOTS.size()) {
                    finish(mc);
                    return;
                }
                if (SHOTS.far(page))
                    mc.options.renderDistance().set(10);
                mc.getSingleplayerServer().execute(() -> SHOTS.set(page, mc.getSingleplayerServer().overworld(),
                    mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst()));
                next(Phase.SHOOT_SCENE, SHOTS.far(page) ? SETTLE * 4 : SETTLE * 2);
            }
            case SHOOT_SCENE -> {
                save(mc, "scene");
                page++;
                next(Phase.SCENE, 1);
            }
            default -> {}
        }
    }

    private static void next(Phase to, int ticks) {
        phase = to;
        wait = ticks;
    }

    /**
     * Plays every scene of the Ponder table (tools/tables/ponder_table.py) from start to end without a screen, so that a broken one
     * fails the run; the changed plain machines among them also get a picture.
     */
    private static void playTableScenes() {
        for (String id : GeneratedMachineScenes.ITEMS) {
            ResourceLocation item = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id);
            try {
                int ticks = 0;
                for (PonderScene scene : PonderIndex.getSceneAccess().compile(item)) {
                    scene.begin();
                    for (ticks = 0; !scene.isFinished() && ticks < 10_000; ticks++)
                        scene.tick();
                    if (!scene.isFinished())
                        throw new IllegalStateException("the scene never ends");
                    LOGGER.info("SHOTS ponder {} {} ticks", id, ticks);
                }
                if (!id.startsWith("compressed_") && ITEMS.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).equals(item))) {
                    SCENES.add(item);
                    LENGTHS.add(ticks);
                }
            } catch (RuntimeException e) {
                LOGGER.error("SHOTS ponder-fail {}", id, e);
            }
        }
    }

    private static void finish(Minecraft mc) {
        phase = Phase.DONE;
        LOGGER.info("SHOTS DONE");
        mc.stop();
    }

    private static void read(Path list) throws IOException {
        for (String line : Files.readAllLines(list)) {
            String[] words = line.trim().split(" ");
            if (words[0].equals("flywheel_off"))
                flywheelOffPass = true;
            if (words.length < 2)
                continue;
            ResourceLocation id = ResourceLocation.parse(words[1]);
            if (SHOTS.read(words[0], id))
                continue;
            if (words[0].equals("block"))
                BuiltInRegistries.BLOCK.getOptional(id).ifPresentOrElse(BLOCKS::add, () -> LOGGER.warn("SHOTS unknown {} {}", words[0], id));
            else
                BuiltInRegistries.ITEM.getOptional(id).ifPresentOrElse(item -> ITEMS.add(new ItemStack(item)), () -> LOGGER.warn("SHOTS unknown {} {}", words[0], id));
        }
    }

    private static <T> List<T> onPage(List<T> all, int page, int size) {
        return all.subList(Math.min(page * size, all.size()), Math.min((page + 1) * size, all.size()));
    }

    /** Reads like a page: the first block is far left, the last near right (the camera looks south, so east is left). */
    private static BlockPos spot(int index) {
        return new BlockPos(-(index % COLUMNS) * SPACING, FLOOR + 1, -(index / COLUMNS) * SPACING);
    }

    private static void place(ServerLevel level, ServerPlayer player, List<Block> blocks) {
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.setDayTime(5000);
        for (BlockPos pos : BlockPos.betweenClosed(-COLUMNS * SPACING - 2, FLOOR, -ROWS * SPACING - 2, 5, FLOOR + 5, 5)) {
            level.removeBlockEntity(pos);
            level.setBlock(pos, (pos.getY() == FLOOR ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        for (int i = 0; i < blocks.size(); i++)
            level.setBlock(spot(i), blocks.get(i).defaultBlockState(), Block.UPDATE_ALL);
        for (int i = 0; i < blocks.size(); i++) // something to show in every storage block
            if (level.getBlockEntity(spot(i)) instanceof StorageBlockEntity store)
                for (Item item : List.of(Items.EMERALD, Items.IRON_PICKAXE, Items.OAK_PLANKS, Items.BOOK, Items.CLOCK, Items.BIRCH_PLANKS))
                    ItemHandlerHelper.insertItem(store.handler(), new ItemStack(item, store.spec().limit()), false);
        for (int i = 0; i < blocks.size(); i++) // a second end for each link, so that its line shows
            if (blocks.get(i) instanceof LinkEndBlock) {
                BlockPos up = spot(i).offset(-2, 2, 0);
                level.setBlock(up, blocks.get(i).defaultBlockState(), Block.UPDATE_ALL);
                if (level.getBlockEntity(spot(i)) instanceof LinkEndBlockEntity from && level.getBlockEntity(up) instanceof LinkEndBlockEntity to)
                    LinkEndBlockEntity.link(from, to, 1);
            }
        double middle = -(COLUMNS - 1) * SPACING / 2.0 + 0.5;
        // Frames the whole page at the field of view set above.
        player.teleportTo(level, middle, FLOOR + 6.85, -(ROWS - 1) * SPACING - 5.4, 0, 38);
    }

    private static void save(Minecraft mc, String name) throws IOException {
        Path file = folder.resolve("%s-%02d.png".formatted(name, page + 1));
        try (NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(file);
        }
        LOGGER.info("SHOTS saved {}", file.getFileName());
    }

    /** Item icons, three times their size, in reading order. */
    private static final class Icons extends Screen {
        private static final int ACROSS = 8;
        private static final int PER_PAGE = ACROSS * 4;
        private static final int CELL = 20;
        private final List<ItemStack> stacks;

        private Icons(List<ItemStack> stacks) {
            super(Component.empty());
            this.stacks = stacks;
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xFF8B8B8B);
            float scale = Math.min(width / (float) (ACROSS * CELL), height / (float) (PER_PAGE / ACROSS * CELL));
            graphics.pose().pushPose();
            graphics.pose().scale(scale, scale, 1);
            for (int i = 0; i < stacks.size(); i++)
                graphics.renderItem(stacks.get(i), i % ACROSS * CELL + 2, i / ACROSS * CELL + 2);
            graphics.pose().popPose();
        }
    }
}
