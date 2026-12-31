package com.more_recipes.even_more_recipes.fluids.rubber;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Oil Expansion chat 7, rubber: the Banbury Mixer, Calender, Tyre Press and Tyre Shredder, tyres in three sizes, the
 * Dock Bumper and Waders. See {@code guide/systems/oil-expansion.md}.
 */
public final class RubberWorks {

    public static final WorkshopRecipeType BANBURY_MIXING = WorkshopRecipeType.create("banbury_mixing", BanburyMixing::new);
    public static final WorkshopRecipeType CALENDERING = WorkshopRecipeType.create("calendering", Calendering::new);
    public static final WorkshopRecipeType TYRE_PRESSING = WorkshopRecipeType.create("tyre_pressing", TyrePressing::new);
    public static final WorkshopRecipeType TYRE_SHREDDING = WorkshopRecipeType.create("tyre_shredding", TyreShredding::new);

    private static DeferredItem<Item> simple(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    public static final DeferredItem<Item> CRUMB_RUBBER = simple("crumb_rubber");
    public static final DeferredItem<Item> RUBBER_COMPOUND = simple("rubber_compound");
    public static final DeferredItem<Item> RUBBERISED_FABRIC = simple("rubberised_fabric");
    public static final DeferredItem<Item> TYRE_CORD = simple("tyre_cord");

    private static DeferredBlock<TyreBlock> tyre(String id, int radius, int width) {
        DeferredBlock<TyreBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> new TyreBlock(p, radius, width),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.5f).sound(SoundType.WOOL).noOcclusion());
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    public static final DeferredBlock<TyreBlock> SMALL_TYRE = tyre("small_tyre", 5, 6);
    public static final DeferredBlock<TyreBlock> MEDIUM_TYRE = tyre("medium_tyre", 7, 8);
    public static final DeferredBlock<TyreBlock> LARGE_TYRE = tyre("large_tyre", 8, 12);

    public static final DeferredBlock<DockBumperBlock> DOCK_BUMPER = CreateEvenMoreRecipes.BLOCKS.registerBlock("dock_bumper",
        DockBumperBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2f).sound(SoundType.WOOL));
    public static final DeferredItem<BlockItem> DOCK_BUMPER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DOCK_BUMPER);

    public static final DeferredItem<ArmorItem> WADERS = CreateEvenMoreRecipes.ITEMS.registerItem("waders",
        p -> new ArmorItem(ArmorMaterials.LEATHER, ArmorItem.Type.BOOTS, p.durability(ArmorItem.Type.BOOTS.getDurability(15))
            .attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "waders_armor"), 2,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, new AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "waders_wading"), 1,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
                .build())));

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    public static final Machine<BanburyBlock, BanburyBlockEntity> BANBURY = WorkshopMachines.register("banbury_mixer",
        p -> new BanburyBlock(p, false, () -> RubberWorks.BANBURY.type().get()),
        (t, pos, s) -> new BanburyBlockEntity(t, pos, s, false), properties(MapColor.COLOR_BLACK));

    public static final Machine<BanburyBlock, BanburyBlockEntity> COMPRESSED_BANBURY = WorkshopMachines.register("compressed_banbury_mixer",
        p -> new BanburyBlock(p, true, () -> RubberWorks.COMPRESSED_BANBURY.type().get()),
        (t, pos, s) -> new BanburyBlockEntity(t, pos, s, true), properties(MapColor.COLOR_BLACK));

    public static final Machine<CalenderBlock, CalenderBlockEntity> CALENDER = WorkshopMachines.register("calender",
        p -> new CalenderBlock(p, false, () -> RubberWorks.CALENDER.type().get()),
        (t, pos, s) -> new CalenderBlockEntity(t, pos, s, false), properties(MapColor.COLOR_GRAY));

    public static final Machine<CalenderBlock, CalenderBlockEntity> COMPRESSED_CALENDER = WorkshopMachines.register("compressed_calender",
        p -> new CalenderBlock(p, true, () -> RubberWorks.COMPRESSED_CALENDER.type().get()),
        (t, pos, s) -> new CalenderBlockEntity(t, pos, s, true), properties(MapColor.COLOR_GRAY));

    public static final Machine<TyrePressBlock, TyrePressBlockEntity> TYRE_PRESS = WorkshopMachines.register("tyre_press",
        p -> new TyrePressBlock(p, false, () -> RubberWorks.TYRE_PRESS.type().get()),
        (t, pos, s) -> new TyrePressBlockEntity(t, pos, s, false), properties(MapColor.COLOR_RED));

    public static final Machine<TyrePressBlock, TyrePressBlockEntity> COMPRESSED_TYRE_PRESS = WorkshopMachines.register("compressed_tyre_press",
        p -> new TyrePressBlock(p, true, () -> RubberWorks.COMPRESSED_TYRE_PRESS.type().get()),
        (t, pos, s) -> new TyrePressBlockEntity(t, pos, s, true), properties(MapColor.COLOR_RED));

    public static final Machine<ShredderBlock, ShredderBlockEntity> SHREDDER = WorkshopMachines.register("tyre_shredder",
        p -> new ShredderBlock(p, false, () -> RubberWorks.SHREDDER.type().get()),
        (t, pos, s) -> new ShredderBlockEntity(t, pos, s, false), properties(MapColor.COLOR_BROWN));

    public static final Machine<ShredderBlock, ShredderBlockEntity> COMPRESSED_SHREDDER = WorkshopMachines.register("compressed_tyre_shredder",
        p -> new ShredderBlock(p, true, () -> RubberWorks.COMPRESSED_SHREDDER.type().get()),
        (t, pos, s) -> new ShredderBlockEntity(t, pos, s, true), properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("banbury_mixer", BANBURY.block());
        WorkshopMachines.armPoint("compressed_banbury_mixer", COMPRESSED_BANBURY.block());
        WorkshopMachines.armPoint("calender", CALENDER.block());
        WorkshopMachines.armPoint("compressed_calender", COMPRESSED_CALENDER.block());
        WorkshopMachines.armPoint("tyre_press", TYRE_PRESS.block());
        WorkshopMachines.armPoint("compressed_tyre_press", COMPRESSED_TYRE_PRESS.block());
        WorkshopMachines.armPoint("tyre_shredder", SHREDDER.block());
        WorkshopMachines.armPoint("compressed_tyre_shredder", COMPRESSED_SHREDDER.block());
    }

    private RubberWorks() {}

    /** Loading the class adds everything to our registers. */
    public static void init() {}

    public static List<Machine<?, ?>> machines() {
        return List.of(BANBURY, COMPRESSED_BANBURY, CALENDER, COMPRESSED_CALENDER, TYRE_PRESS, COMPRESSED_TYRE_PRESS, SHREDDER, COMPRESSED_SHREDDER);
    }

    public static void commonSetup() {
        WorkshopMachines.stress(BANBURY.block(), BanburyBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_BANBURY.block(), BanburyBlockEntity.STRESS, true);
        WorkshopMachines.stress(CALENDER.block(), CalenderBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_CALENDER.block(), CalenderBlockEntity.STRESS, true);
        WorkshopMachines.stress(TYRE_PRESS.block(), TyrePressBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_TYRE_PRESS.block(), TyrePressBlockEntity.STRESS, true);
        WorkshopMachines.stress(SHREDDER.block(), ShredderBlockEntity.STRESS, false);
        WorkshopMachines.stress(COMPRESSED_SHREDDER.block(), ShredderBlockEntity.STRESS, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<?, ?> machine : machines())
            register(event, machine);
    }

    @SuppressWarnings("unchecked")
    private static <BE extends net.minecraft.world.level.block.entity.BlockEntity> void register(RegisterCapabilitiesEvent event,
                                                                                               Machine<?, BE> machine) {
        WorkshopMachineBlockEntity.registerCapabilities(event, (net.minecraft.world.level.block.entity.BlockEntityType<WorkshopMachineBlockEntity<?>>) (Object) machine.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        machines().forEach(machine -> items.add(machine.stack()));
        for (var item : List.of(CRUMB_RUBBER, RUBBER_COMPOUND, RUBBERISED_FABRIC, TYRE_CORD))
            items.add(item.toStack());
        for (var block : List.of(SMALL_TYRE, MEDIUM_TYRE, LARGE_TYRE, DOCK_BUMPER))
            items.add(new ItemStack(block.get()));
        items.add(WADERS.toStack());
        return items;
    }
}
