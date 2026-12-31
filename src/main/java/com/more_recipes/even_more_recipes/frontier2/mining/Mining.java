package com.more_recipes.even_more_recipes.frontier2.mining;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier2.textile.Textile;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Chat 5 of the Frontier + Workshop expansion: mining and prospecting. Mine Timber decor, the Safety Lamp (a 1000 mB Lamp Oil
 * tank), the Miner's Headlamp (a Hardened Leather helmet with its own oil tank and Night Vision), the Ore Sounder (a capped,
 * cooled-down ore read-out; the Homestead's Surveyor's Transit measures distances and stays as it is), Black Powder and the
 * Quarry Charge (a directional Blasting Keg that bores a 3x3x6 shaft). The numbers are constants of
 * {@code tools/frontier2/gen_f2_mining.py} (lang, JEI and the guide quote them): change both. See
 * {@code guide/systems/frontier-workshop.md}.
 */
public final class Mining {

    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = new ArrayList<>();
    private static final BlockBehaviour.Properties TIMBER_PROPS = BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL)
        .strength(2.0f, 3.0f).sound(SoundType.WOOD);

    // ---- Mine Timber -------------------------------------------------------------------------------------------------------
    public static final DeferredBlock<RotatedPillarBlock> MINE_TIMBER = block("mine_timber", RotatedPillarBlock::new, TIMBER_PROPS);
    public static final DeferredBlock<RotatedPillarBlock> MINE_TIMBER_BEAM = block("mine_timber_beam", RotatedPillarBlock::new, TIMBER_PROPS);
    public static final DeferredBlock<Block> MINE_TIMBER_PLANKING = block("mine_timber_planking", Block::new, TIMBER_PROPS);
    public static final DeferredBlock<StairBlock> MINE_TIMBER_STAIRS = block("mine_timber_stairs",
        p -> new StairBlock(MINE_TIMBER_PLANKING.get().defaultBlockState(), p), TIMBER_PROPS);
    public static final DeferredBlock<SlabBlock> MINE_TIMBER_SLAB = block("mine_timber_slab", SlabBlock::new, TIMBER_PROPS);
    public static final DeferredBlock<Block> MINE_TIMBER_CRIBBING = block("mine_timber_cribbing", Block::new, TIMBER_PROPS);
    public static final DeferredBlock<Block> MINE_TIMBER_BRACE = block("mine_timber_brace", Block::new, TIMBER_PROPS);

    // ---- Safety Lamp -------------------------------------------------------------------------------------------------------
    public static final DeferredBlock<SafetyLampBlock> SAFETY_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock("safety_lamp",
        SafetyLampBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f).sound(SoundType.LANTERN)
            .lightLevel(s -> s.getValue(SafetyLampBlock.LIT) ? 15 : 0).noOcclusion());
    public static final DeferredItem<SafetyLampItem> SAFETY_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem("safety_lamp",
        p -> new SafetyLampItem(SAFETY_LAMP.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SafetyLampBlockEntity>> SAFETY_LAMP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("safety_lamp", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SafetyLampBlockEntity(Mining.SAFETY_LAMP_BE.get(), pos, state), SAFETY_LAMP.get()).build(null));

    // ---- Gear and powder ---------------------------------------------------------------------------------------------------
    public static final DeferredItem<MinersHeadlampItem> MINERS_HEADLAMP = CreateEvenMoreRecipes.ITEMS.registerItem("miners_headlamp",
        p -> new MinersHeadlampItem(Textile.ARMOR_MATERIAL, p.durability(ArmorItem.Type.HELMET.getDurability(Textile.ARMOR_DURABILITY))));
    public static final DeferredItem<OreSounderItem> ORE_SOUNDER = CreateEvenMoreRecipes.ITEMS.registerItem("ore_sounder",
        OreSounderItem::new, new Item.Properties().durability(OreSounderItem.DURABILITY));
    public static final DeferredItem<Item> BLACK_POWDER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("black_powder");

    // ---- Quarry Charge -----------------------------------------------------------------------------------------------------
    public static final DeferredBlock<QuarryChargeBlock> QUARRY_CHARGE = block("quarry_charge", QuarryChargeBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0f).sound(SoundType.WOOD));

    private Mining() {}

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        BLOCK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** Called from {@code Frontier2.init()}: loading the class registers everything above. */
    public static void init() {}

    /** From {@code Frontier2.register}, on the mod bus: the Lamp Oil bucket listener. */
    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(MiningEvents.class);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: Mine Timber burns. */
    public static void commonSetup() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (Block timber : List.of(MINE_TIMBER.get(), MINE_TIMBER_BEAM.get(), MINE_TIMBER_PLANKING.get(), MINE_TIMBER_STAIRS.get(),
            MINE_TIMBER_SLAB.get(), MINE_TIMBER_CRIBBING.get(), MINE_TIMBER_BRACE.get()))
            fire.setFlammable(timber, 5, 5);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SAFETY_LAMP_BE.get(), (be, side) -> be.tank());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new MinersHeadlampItem.LampHandler(stack), MINERS_HEADLAMP);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(SAFETY_LAMP_ITEM.toStack());
        items.add(MINERS_HEADLAMP.toStack());
        items.add(ORE_SOUNDER.toStack());
        items.add(BLACK_POWDER.toStack());
        for (DeferredItem<BlockItem> item : BLOCK_ITEMS)
            items.add(item.toStack());
        return items;
    }
}
