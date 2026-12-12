package com.more_recipes.even_more_recipes.industry2.world.decor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Steel decor II: Reinforced Steel Door, Steel Hatch, Steel Pipe Rack, Industrial Lamp (light 15), Hazard Stripe Block
 * and Slab, Steel Chimney and Steel Water Tower Tank. Metal sound, hardness 3, pickaxe to drop.
 */
public final class WorldDecor {

    public static final BlockSetType REINFORCED_SET = BlockSetType.register(new BlockSetType(
        CreateEvenMoreRecipes.MODID + ":reinforced_steel", false, false, false, BlockSetType.PressurePlateSensitivity.EVERYTHING,
        SoundType.NETHERITE_BLOCK, SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_TRAPDOOR_CLOSE,
        SoundEvents.IRON_TRAPDOOR_OPEN, SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0f, 6.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    }

    private static DeferredBlock<Block> cube(String id, BlockBehaviour.Properties props) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, Block::new, props);
    }

    public static final DeferredBlock<DoorBlock> REINFORCED_STEEL_DOOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "reinforced_steel_door", props -> new DoorBlock(REINFORCED_SET, props),
        steel().strength(5.0f, 8.0f).noOcclusion().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<TrapDoorBlock> STEEL_HATCH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_hatch", props -> new TrapDoorBlock(REINFORCED_SET, props),
        steel().noOcclusion().isValidSpawn((s, l, p, t) -> false));
    public static final DeferredBlock<Block> STEEL_PIPE_RACK = cube("steel_pipe_rack", steel());
    public static final DeferredBlock<Block> INDUSTRIAL_LAMP = cube("industrial_lamp", steel().lightLevel(s -> 15));
    public static final DeferredBlock<Block> HAZARD_STRIPE_BLOCK = cube("hazard_stripe_block", steel());
    public static final DeferredBlock<SlabBlock> HAZARD_STRIPE_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "hazard_stripe_slab", SlabBlock::new, steel());
    public static final DeferredBlock<Block> STEEL_CHIMNEY = cube("steel_chimney", steel());
    public static final DeferredBlock<Block> STEEL_WATER_TOWER_TANK = cube("steel_water_tower_tank", steel());

    public static final DeferredItem<DoubleHighBlockItem> REINFORCED_STEEL_DOOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "reinforced_steel_door", props -> new DoubleHighBlockItem(REINFORCED_STEEL_DOOR.get(), props), new Item.Properties());
    public static final DeferredItem<BlockItem> STEEL_HATCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_HATCH);
    public static final DeferredItem<BlockItem> STEEL_PIPE_RACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_PIPE_RACK);
    public static final DeferredItem<BlockItem> INDUSTRIAL_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INDUSTRIAL_LAMP);
    public static final DeferredItem<BlockItem> HAZARD_STRIPE_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HAZARD_STRIPE_BLOCK);
    public static final DeferredItem<BlockItem> HAZARD_STRIPE_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HAZARD_STRIPE_SLAB);
    public static final DeferredItem<BlockItem> STEEL_CHIMNEY_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_CHIMNEY);
    public static final DeferredItem<BlockItem> STEEL_WATER_TOWER_TANK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_WATER_TOWER_TANK);

    private WorldDecor() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(REINFORCED_STEEL_DOOR_ITEM.toStack(), STEEL_HATCH_ITEM.toStack(), STEEL_PIPE_RACK_ITEM.toStack(),
            INDUSTRIAL_LAMP_ITEM.toStack(), HAZARD_STRIPE_BLOCK_ITEM.toStack(), HAZARD_STRIPE_SLAB_ITEM.toStack(),
            STEEL_CHIMNEY_ITEM.toStack(), STEEL_WATER_TOWER_TANK_ITEM.toStack());
    }
}
