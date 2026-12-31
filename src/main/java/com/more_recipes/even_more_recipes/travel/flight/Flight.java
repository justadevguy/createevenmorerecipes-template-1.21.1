package com.more_recipes.even_more_recipes.travel.flight;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.EnumMap;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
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
import net.neoforged.neoforge.registries.DeferredRegister;

/** Fast Travel chat 6: gliders, jetpacks, the Glider Booster and the Fuelling Stand. */
public final class Flight {

    private static final DeferredRegister<ArmorMaterial> MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JETPACK_MATERIAL = material("jetpack", 3);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TITANIUM_MATERIAL = material("titanium_jetpack", 6);

    public static final DeferredItem<GliderItem> CANVAS_GLIDER = ITEMS.registerItem(GliderItem.Tier.CANVAS.id,
        p -> new GliderItem(p, GliderItem.Tier.CANVAS,
            () -> Ingredient.of(net.minecraft.world.item.Items.LEATHER)), new Item.Properties());
    public static final DeferredItem<GliderItem> STEEL_GLIDER = ITEMS.registerItem(GliderItem.Tier.STEEL.id,
        p -> new GliderItem(p, GliderItem.Tier.STEEL, () -> Ingredient.of(TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gated/plates/steel")))), new Item.Properties());

    public static final DeferredItem<JetpackItem> JETPACK = jetpack(JetpackItem.Tier.STANDARD);
    public static final DeferredItem<JetpackItem> TITANIUM_JETPACK = jetpack(JetpackItem.Tier.TITANIUM);

    public static final DeferredItem<GliderBoosterItem> BOOSTER =
        ITEMS.registerItem("glider_booster", GliderBoosterItem::new, new Item.Properties());

    public static final DeferredBlock<FuellingStandBlock> STAND = BLOCKS.registerBlock("fuelling_stand",
        FuellingStandBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER)
            .strength(2.0f, 6.0f).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> STAND_ITEM = ITEMS.registerSimpleBlockItem(STAND);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuellingStandBlockEntity>> STAND_BE =
        BLOCK_ENTITY_TYPES.register("fuelling_stand", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FuellingStandBlockEntity(Flight.STAND_BE.get(), pos, state), STAND.get()).build(null));

    private Flight() {}

    public static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String id, int chestDefence) {
        return MATERIALS.register(id, () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                for (ArmorItem.Type type : ArmorItem.Type.values())
                    map.put(type, chestDefence);
            }),
            5,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.EMPTY,
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id))),
            0f,
            0f));
    }

    private static DeferredItem<JetpackItem> jetpack(JetpackItem.Tier tier) {
        var material = tier == JetpackItem.Tier.TITANIUM ? TITANIUM_MATERIAL : JETPACK_MATERIAL;
        return ITEMS.registerItem(tier.id, p -> new JetpackItem(material, tier, p), new Item.Properties().stacksTo(1));
    }

    /** Loading the class adds the blocks and items to our registers. */
    public static void init(IEventBus modEventBus) {
        MATERIALS.register(modEventBus);
        modEventBus.addListener(Flight::registerCapabilities);
        modEventBus.addListener(JetpackThrust::register);
        NeoForge.EVENT_BUS.addListener(JetpackThrust::tick);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM,
            (stack, ctx) -> new FlightTank.Handler(stack, ((FlightTank.Holder) stack.getItem()).capacity()),
            JETPACK, TITANIUM_JETPACK, BOOSTER);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STAND_BE.get(), (be, side) -> be.pipeHandler());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(CANVAS_GLIDER, STEEL_GLIDER, JETPACK, TITANIUM_JETPACK, BOOSTER, STAND_ITEM);
    }
}
