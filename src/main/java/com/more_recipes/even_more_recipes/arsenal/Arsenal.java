package com.more_recipes.even_more_recipes.arsenal;

import java.util.List;
import java.util.stream.Stream;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** War Ruins III chat 1: the player's war machines. Art, recipes and text: tools/ruins/gen_arsenal.py. */
public final class Arsenal {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<WarShell>> SHELL = ENTITIES.register("war_shell",
        () -> EntityType.Builder.<WarShell>of(WarShell::new, MobCategory.MISC).sized(0.3F, 0.3F).clientTrackingRange(8)
            .updateInterval(2).build("war_shell"));
    public static final DeferredHolder<EntityType<?>, EntityType<WalkerCompanion>> COMPANION = ENTITIES.register("walker_companion",
        () -> EntityType.Builder.of(WalkerCompanion::new, MobCategory.MISC).sized(0.9F, 1.4F).clientTrackingRange(8)
            .build("walker_companion"));
    public static final DeferredHolder<EntityType<?>, EntityType<ScoutDrone>> DRONE = ENTITIES.register("scout_drone",
        () -> EntityType.Builder.of(ScoutDrone::new, MobCategory.MISC).sized(0.6F, 0.35F).clientTrackingRange(8)
            .build("scout_drone"));

    public static final DeferredHolder<Item, MachineItem> COMPANION_ITEM = ITEMS.register("walker_companion",
        () -> new MachineItem(new Item.Properties().stacksTo(1), COMPANION));
    public static final DeferredHolder<Item, MachineItem> DRONE_ITEM = ITEMS.register("scout_drone",
        () -> new MachineItem(new Item.Properties().stacksTo(1), DRONE));

    public static final BlockKit<WarGunBlock, WarGunBlockEntity> CANNON = gun("field_cannon", false);
    public static final BlockKit<WarGunBlock, WarGunBlockEntity> MORTAR = gun("field_mortar", true);

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateEvenMoreRecipes.MODID);
    public static final DeferredBlock<RazorWireBlock> RAZOR_WIRE = BLOCKS.registerBlock("razor_wire", RazorWireBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 3.0F).sound(SoundType.CHAIN).noCollission().noOcclusion());
    public static final DeferredBlock<LandMineBlock> LAND_MINE = BLOCKS.registerBlock("land_mine", LandMineBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.0F, 1.0F).sound(SoundType.METAL).noCollission().noOcclusion());
    public static final DeferredBlock<TankTrapBlock> TANK_TRAP = BLOCKS.registerBlock("tank_trap", TankTrapBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 8.0F).sound(SoundType.METAL).noOcclusion()
            .requiresCorrectToolForDrops());
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = Stream.of(RAZOR_WIRE, LAND_MINE, TANK_TRAP)
        .map(CreateEvenMoreRecipes.ITEMS::registerSimpleBlockItem).toList();

    private Arsenal() {
    }

    private static BlockKit<WarGunBlock, WarGunBlockEntity> gun(String id, boolean lobbed) {
        return BlockKit.block(id, p -> new WarGunBlock(p, lobbed),
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.5F, 6.0F).sound(SoundType.METAL).noOcclusion())
            .<WarGunBlockEntity>entity(WarGunBlockEntity::new).tab();
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCKS.register(modEventBus);
        modEventBus.addListener(Arsenal::attributes);
        NeoForge.EVENT_BUS.addListener(OwnedMachine::shield);
    }

    public static List<ItemStack> tabItems() {
        return Stream.concat(Stream.of(COMPANION_ITEM.get(), DRONE_ITEM.get()), BLOCK_ITEMS.stream().map(DeferredItem::get))
            .map(ItemStack::new).toList();
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(COMPANION.get(), TamableAnimal.createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ARMOR, 8)
            .add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 24)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.STEP_HEIGHT, 1.0).build());
        event.put(DRONE.get(), TamableAnimal.createMobAttributes().add(Attributes.MAX_HEALTH, 12).build());
    }
}
