package com.more_recipes.even_more_recipes.frontier2.textile;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Chat 2 of the Frontier + Workshop expansion: cloth and cottage goods. Linen, Hemp and Wool Cloth and Sailcloth (woven in the
 * Loom, recipes in the generator), the Rope Walk (rope, Rope Coil and Tarred Rope), the Rope Ladder, the textile decor
 * (16 Curtains, 16 Rugs, Hammock, Bunting), the Cobbler's Bench (Leather Strap, Leather Belt) and the Hardened Leather set
 * (Tannin Liquor hardens leather in the Tanning Vat). See {@code guide/systems/frontier-workshop.md}.
 */
public final class Textile {

    public static final WorkshopRecipeType ROPE_WALKING = WorkshopRecipeType.create("rope_walking", RopeWalkRecipe::new);
    public static final WorkshopRecipeType COBBLING = WorkshopRecipeType.create("cobbling", CobblingRecipe::new);

    public static final Machine<RopeWalkBlock, RopeWalkBlockEntity> ROPE_WALK = WorkshopMachines.register("rope_walk",
        RopeWalkBlock::new,
        (type, pos, state) -> new RopeWalkBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));
    public static final Machine<CobblerBenchBlock, CobblerBenchBlockEntity> COBBLER_BENCH = WorkshopMachines.register("cobbler_bench",
        CobblerBenchBlock::new,
        (type, pos, state) -> new CobblerBenchBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));

    public static final DeferredItem<Item> LINEN_CLOTH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("linen_cloth");
    public static final DeferredItem<Item> HEMP_CLOTH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hemp_cloth");
    public static final DeferredItem<Item> WOOL_CLOTH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wool_cloth");
    public static final DeferredItem<Item> SAILCLOTH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("sailcloth");
    public static final DeferredItem<Item> TARRED_ROPE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("tarred_rope");
    public static final DeferredItem<Item> LEATHER_STRAP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("leather_strap");
    public static final DeferredItem<Item> LEATHER_BELT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("leather_belt");
    public static final DeferredItem<Item> HARDENED_LEATHER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hardened_leather");

    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    public static final Map<DyeColor, DeferredBlock<CurtainBlock>> CURTAINS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredBlock<CarpetBlock>> RUGS = new EnumMap<>(DyeColor.class);
    public static final DeferredBlock<ShapedBlock> ROPE_COIL = block("rope_coil",
        p -> new ShapedBlock(p, Block.box(2, 0, 2, 14, 10, 14)),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(SoundType.WOOL).noOcclusion());
    public static final DeferredBlock<LadderBlock> ROPE_LADDER = block("rope_ladder", LadderBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.4f).sound(SoundType.WOOL).noOcclusion()
            .pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<AxisDecorBlock> HAMMOCK = block("hammock",
        p -> new AxisDecorBlock(p, Block.box(0, 5, 3, 16, 9, 13), Block.box(3, 5, 0, 13, 9, 16)),
        BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5f).sound(SoundType.WOOL).noOcclusion());
    public static final DeferredBlock<AxisDecorBlock> BUNTING = block("bunting",
        p -> new AxisDecorBlock(p, Block.box(0, 11, 7, 16, 16, 9), Block.box(7, 11, 0, 9, 16, 16)),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.1f).sound(SoundType.WOOL).noOcclusion().noCollission()
            .pushReaction(PushReaction.DESTROY));

    static {
        for (DyeColor dye : DyeColor.values()) {
            CURTAINS.put(dye, block(dye.getName() + "_curtain", CurtainBlock::new, BlockBehaviour.Properties.of().mapColor(dye)
                .strength(0.3f).sound(SoundType.WOOL).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY)));
            RUGS.put(dye, block(dye.getName() + "_rug", CarpetBlock::new, BlockBehaviour.Properties.of().mapColor(dye)
                .strength(0.1f).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
        }
        WorkshopMachines.armPoint("rope_walk", ROPE_WALK.block());
        WorkshopMachines.armPoint("cobbler_bench", COBBLER_BENCH.block());
    }

    /** Hardened Leather: a little under iron (durability factor 14, iron has 15), between leather and iron in protection. */
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);
    public static final int ARMOR_DURABILITY = 14;
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARMOR_MATERIAL = ARMOR_MATERIALS.register("hardened_leather",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 2);
                map.put(ArmorItem.Type.LEGGINGS, 4);
                map.put(ArmorItem.Type.CHESTPLATE, 5);
                map.put(ArmorItem.Type.HELMET, 2);
                map.put(ArmorItem.Type.BODY, 5);
            }),
            12,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(HARDENED_LEATHER.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "hardened_leather"))),
            0.0F,
            0.0F));
    public static final DeferredItem<ArmorItem> HELMET = armor("hardened_leather_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> CHESTPLATE = armor("hardened_leather_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> LEGGINGS = armor("hardened_leather_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> BOOTS = armor("hardened_leather_boots", ArmorItem.Type.BOOTS);

    private Textile() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    private static DeferredItem<ArmorItem> armor(String id, ArmorItem.Type type) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            p -> new ArmorItem(ARMOR_MATERIAL, type, p.durability(type.getDurability(ARMOR_DURABILITY))), new Item.Properties());
    }

    /** Called from {@code Frontier2.init()}: loading the class registers everything above. */
    public static void init() {}

    /** From {@code Frontier2.register}, on the mod bus: the armor material. */
    public static void register(IEventBus modEventBus) {
        ARMOR_MATERIALS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(ROPE_WALK.block(), RopeWalkBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COBBLER_BENCH.block(), CobblerBenchBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(ROPE_WALK.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COBBLER_BENCH.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, ROPE_WALK.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COBBLER_BENCH.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(ROPE_WALK.stack());
        items.add(COBBLER_BENCH.stack());
        for (DeferredItem<Item> item : List.of(LINEN_CLOTH, HEMP_CLOTH, WOOL_CLOTH, SAILCLOTH, TARRED_ROPE, LEATHER_STRAP, LEATHER_BELT,
            HARDENED_LEATHER))
            items.add(item.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        for (DeferredItem<ArmorItem> item : List.of(HELMET, CHESTPLATE, LEGGINGS, BOOTS))
            items.add(item.toStack());
        return items;
    }
}
