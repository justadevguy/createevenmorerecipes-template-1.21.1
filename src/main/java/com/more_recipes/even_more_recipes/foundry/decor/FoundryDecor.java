package com.more_recipes.even_more_recipes.foundry.decor;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.foundry.materials.FoundryMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Foundry's F4 decor: Cast Iron Bars, Fence, Lamp Post, Manhole Cover and Radiator, Slag Wool (insulates a Blast
 * Furnace), the Cast Iron Skillet and the Basic Slag bone-meal behaviour. See {@code guide/systems/foundry.md}.
 */
public final class FoundryDecor {

    /** Like vanilla's iron set, but the Manhole Cover can be opened by hand. */
    public static final BlockSetType CAST_IRON_SET = BlockSetType.register(new BlockSetType(
        CreateEvenMoreRecipes.MODID + ":cast_iron", true, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING,
        SoundType.METAL, SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_TRAPDOOR_CLOSE,
        SoundEvents.IRON_TRAPDOOR_OPEN, SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
        SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.0f, 6.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<IronBarsBlock> CAST_IRON_BARS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_bars", IronBarsBlock::new, metal().noOcclusion());
    public static final DeferredBlock<FenceBlock> CAST_IRON_FENCE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_fence", FenceBlock::new, metal());
    public static final DeferredBlock<CastIronLampPostBlock> CAST_IRON_LAMP_POST = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_lamp_post", CastIronLampPostBlock::new, metal().noOcclusion()
            .lightLevel(state -> state.getValue(CastIronLampPostBlock.PART).hasHead() ? 15 : 0));
    public static final DeferredBlock<TrapDoorBlock> CAST_IRON_MANHOLE_COVER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_manhole_cover", props -> new TrapDoorBlock(CAST_IRON_SET, props),
        metal().noOcclusion().isValidSpawn((state, level, pos, type) -> false));
    public static final DeferredBlock<CastIronRadiatorBlock> CAST_IRON_WALL_RADIATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_wall_radiator", CastIronRadiatorBlock::new, metal().noOcclusion());
    public static final DeferredBlock<Block> SLAG_WOOL = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "slag_wool", BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.COLOR_GRAY).strength(0.8f));

    public static final DeferredItem<BlockItem> CAST_IRON_BARS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_BARS);
    public static final DeferredItem<BlockItem> CAST_IRON_FENCE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_FENCE);
    public static final DeferredItem<BlockItem> CAST_IRON_LAMP_POST_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_LAMP_POST);
    public static final DeferredItem<BlockItem> CAST_IRON_MANHOLE_COVER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_MANHOLE_COVER);
    public static final DeferredItem<BlockItem> CAST_IRON_WALL_RADIATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_WALL_RADIATOR);
    public static final DeferredItem<BlockItem> SLAG_WOOL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SLAG_WOOL);

    public static final DeferredItem<CastIronSkilletItem> CAST_IRON_SKILLET = CreateEvenMoreRecipes.ITEMS.registerItem(
        "cast_iron_skillet", CastIronSkilletItem::new, new Item.Properties());

    private FoundryDecor() {}

    /** Called from {@code Foundry.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Foundry.commonSetup()} (inside {@code enqueueWork}): Basic Slag works in a Dispenser. */
    public static void commonSetup() {
        DispenserBlock.registerBehavior(FoundryMaterials.BASIC_SLAG.get(), new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                setSuccess(true);
                Level level = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                if (BoneMealItem.growCrop(stack, level, pos) || BoneMealItem.growWaterPlant(stack, level, pos, (Direction) null)) {
                    if (!level.isClientSide)
                        level.levelEvent(1505, pos, 15);
                } else {
                    setSuccess(false);
                }
                return stack;
            }
        });
    }

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CAST_IRON_BARS_ITEM.toStack());
        items.add(CAST_IRON_FENCE_ITEM.toStack());
        items.add(CAST_IRON_LAMP_POST_ITEM.toStack());
        items.add(CAST_IRON_MANHOLE_COVER_ITEM.toStack());
        items.add(CAST_IRON_WALL_RADIATOR_ITEM.toStack());
        items.add(SLAG_WOOL_ITEM.toStack());
        items.add(CAST_IRON_SKILLET.toStack());
        return items;
    }
}
