package com.more_recipes.even_more_recipes.travel.launch;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.travel.Travel;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fast Travel chat 5: cannons, markers, nets, angled pads and updraft vents. */
public final class Launchers {

    public static final String TEXT = "createevenmorerecipes.launch.";
    public static final double VENT_STRESS = 4;
    private static final String SOFT_LANDING = "cemr_soft_landing";

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<LaunchCannonBlock> CANNON =
        BLOCKS.registerBlock("launch_cannon", p -> new LaunchCannonBlock(p, CannonTier.STANDARD), props());
    public static final DeferredBlock<LaunchCannonBlock> COMPRESSED_CANNON =
        BLOCKS.registerBlock("compressed_launch_cannon", p -> new LaunchCannonBlock(p, CannonTier.COMPRESSED), props());
    public static final DeferredBlock<LaunchMarkerBlock> MARKER =
        BLOCKS.registerBlock("launch_marker", LaunchMarkerBlock::new, props());
    public static final DeferredBlock<RescueNetBlock> NET = BLOCKS.registerBlock("rescue_net", RescueNetBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).sound(SoundType.WOOL).strength(0.8f).noOcclusion());
    public static final DeferredBlock<AngledLaunchPadBlock> ANGLED_PAD =
        BLOCKS.registerBlock("angled_launch_pad", AngledLaunchPadBlock::new, props());
    public static final DeferredBlock<UpdraftVentBlock> VENT =
        BLOCKS.registerBlock("updraft_vent", UpdraftVentBlock::new, props());

    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = List.of(
        ITEMS.registerSimpleBlockItem(CANNON), ITEMS.registerSimpleBlockItem(COMPRESSED_CANNON),
        ITEMS.registerSimpleBlockItem(MARKER), ITEMS.registerSimpleBlockItem(NET),
        ITEMS.registerSimpleBlockItem(ANGLED_PAD), ITEMS.registerSimpleBlockItem(VENT));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaunchCannonBlockEntity>> CANNON_BE =
        BLOCK_ENTITY_TYPES.register("launch_cannon", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LaunchCannonBlockEntity(Launchers.CANNON_BE.get(), pos, state),
            CANNON.get(), COMPRESSED_CANNON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<UpdraftVentBlockEntity>> VENT_BE =
        BLOCK_ENTITY_TYPES.register("updraft_vent", () -> BlockEntityType.Builder.of(
            (pos, state) -> new UpdraftVentBlockEntity(Launchers.VENT_BE.get(), pos, state), VENT.get()).build(null));

    public static final DeferredHolder<EntityType<?>, EntityType<LaunchRideEntity>> RIDE =
        Travel.ENTITIES.register("launch_ride", () -> EntityType.Builder.<LaunchRideEntity>of(LaunchRideEntity::new, MobCategory.MISC)
            .sized(0.6f, 0.1f)
            .clientTrackingRange(10)
            .updateInterval(20)
            .build("launch_ride"));

    private Launchers() {}

    /** Loading the class adds the blocks, items and entity to our registers. */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(Launchers::onFall);
    }

    public static void commonSetup() {
        for (var cannon : List.of(CANNON, COMPRESSED_CANNON)) {
            double stress = cannon.get().tier().stress;
            BlockStressValues.IMPACTS.register(cannon.get(), () -> stress);
        }
        BlockStressValues.IMPACTS.register(VENT.get(), () -> VENT_STRESS);
    }

    /** The next fall of {@code entity} within 15 seconds does no damage. */
    public static void softLanding(Entity entity) {
        entity.getPersistentData().putLong(SOFT_LANDING, entity.level().getGameTime() + 300);
    }

    private static void onFall(LivingFallEvent event) {
        var data = event.getEntity().getPersistentData();
        if (!data.contains(SOFT_LANDING))
            return;
        if (data.getLong(SOFT_LANDING) >= event.getEntity().level().getGameTime())
            event.setDamageMultiplier(0);
        data.remove(SOFT_LANDING);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.copyOf(BLOCK_ITEMS);
    }
}
