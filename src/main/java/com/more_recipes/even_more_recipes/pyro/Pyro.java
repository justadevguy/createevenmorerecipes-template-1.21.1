package com.more_recipes.even_more_recipes.pyro;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Pyro, the combustion update (plan memory {@code pyro-plan}, guide {@code guide/systems/pyro.md}). Chat 2 (Open Fires): Fire Pit,
 * Bonfire, Fireplace + Mantel, Pitch Torch, Oil Sconce, Flue Pipe, Hand Warmer and the Warmth effect. Chat 1: the foundation. The Fire
 * Mechanism (Brass tier, mid) and the Combustion Mechanism (Steel era, a Thermal Mechanism inside) that gate everything after,
 * the ignition tools, the Fuel Briquette Press with the fuels it makes, the Ash Pan and Soot. Hooked from {@code Frontier} with
 * one line per method, like {@code Trades}. Numbers (burn times, odds, capacities) are constants here, in {@link PyroFuels},
 * {@link IgnitionToolItem}, {@link OilLighterItem} and {@code tools/pyro/gen_pyro_chat1.py}: change them together.
 */
public final class Pyro {

    // ---- Mechanisms ---------------------------------------------------------------------------------------------------
    public static final DeferredItem<Item> FIRE_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fire_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_FIRE_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "incomplete_fire_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> COMBUSTION_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("combustion_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_COMBUSTION_MECHANISM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "incomplete_combustion_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    // ---- Ignition tools -------------------------------------------------------------------------------------------------
    public static final DeferredItem<IgnitionToolItem> FLINT_STRIKER = CreateEvenMoreRecipes.ITEMS.registerItem("flint_striker",
        p -> new IgnitionToolItem(p, IgnitionToolItem.Kind.STRIKER));
    public static final DeferredItem<IgnitionToolItem> TINDERBOX = CreateEvenMoreRecipes.ITEMS.registerItem("tinderbox",
        p -> new IgnitionToolItem(p, IgnitionToolItem.Kind.TINDERBOX));
    public static final DeferredItem<OilLighterItem> OIL_LIGHTER = CreateEvenMoreRecipes.ITEMS.registerItem("oil_lighter",
        OilLighterItem::new);
    public static final TagKey<Item> TINDER = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "tinder"));

    // ---- Fuels and soot --------------------------------------------------------------------------------------------------
    public static final DeferredItem<Item> FIRELOG = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("firelog");
    public static final DeferredItem<Item> PITCH_BRAND = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("pitch_brand");
    public static final DeferredItem<Item> COAL_BRICK = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("coal_brick");
    public static final DeferredItem<Item> FUEL_PELLET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fuel_pellet");
    public static final DeferredItem<Item> SOOT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("soot");

    // ---- Ash Pan ------------------------------------------------------------------------------------------------------
    public static final DeferredBlock<AshPanBlock> ASH_PAN = CreateEvenMoreRecipes.BLOCKS.registerBlock("ash_pan", AshPanBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f, 4f).sound(SoundType.METAL).requiresCorrectToolForDrops()
            .noOcclusion());
    public static final DeferredItem<BlockItem> ASH_PAN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASH_PAN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AshPanBlockEntity>> ASH_PAN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("ash_pan", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AshPanBlockEntity(Pyro.ASH_PAN_BE.get(), pos, state), ASH_PAN.get()).build(null));

    // ---- Open fires (chat 2): Fire Pit, Bonfire, Fireplace share one block class and one block entity type ----------------
    private static BlockBehaviour.Properties fireProps(OpenFireBlock.Kind kind, MapColor colour, SoundType sound) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(colour).strength(2f, 6f).sound(sound).noOcclusion()
            .lightLevel(state -> OpenFireBlock.lightOf(state, kind));
        return kind == OpenFireBlock.Kind.BONFIRE ? props : props.requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<OpenFireBlock> FIRE_PIT = CreateEvenMoreRecipes.BLOCKS.registerBlock("fire_pit",
        p -> new OpenFireBlock(p, OpenFireBlock.Kind.FIRE_PIT), fireProps(OpenFireBlock.Kind.FIRE_PIT, MapColor.STONE, SoundType.STONE));
    public static final DeferredBlock<OpenFireBlock> BONFIRE = CreateEvenMoreRecipes.BLOCKS.registerBlock("bonfire",
        p -> new OpenFireBlock(p, OpenFireBlock.Kind.BONFIRE), fireProps(OpenFireBlock.Kind.BONFIRE, MapColor.PODZOL, SoundType.WOOD));
    public static final DeferredBlock<OpenFireBlock> FIREPLACE = CreateEvenMoreRecipes.BLOCKS.registerBlock("fireplace",
        p -> new OpenFireBlock(p, OpenFireBlock.Kind.FIREPLACE), fireProps(OpenFireBlock.Kind.FIREPLACE, MapColor.COLOR_RED, SoundType.STONE));
    public static final DeferredItem<BlockItem> FIRE_PIT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIRE_PIT);
    public static final DeferredItem<BlockItem> BONFIRE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BONFIRE);
    public static final DeferredItem<BlockItem> FIREPLACE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIREPLACE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OpenFireBlockEntity>> OPEN_FIRE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("open_fire", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OpenFireBlockEntity(Pyro.OPEN_FIRE_BE.get(), pos, state), FIRE_PIT.get(), BONFIRE.get(), FIREPLACE.get())
            .build(null));

    public static final DeferredBlock<MantelBlock> MANTEL = CreateEvenMoreRecipes.BLOCKS.registerBlock("mantel", MantelBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 3f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> MANTEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MANTEL);

    // ---- Flue Pipe, torches, sconce -----------------------------------------------------------------------------------------
    public static final DeferredBlock<FluePipeBlock> FLUE_PIPE = CreateEvenMoreRecipes.BLOCKS.registerBlock("flue_pipe", FluePipeBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5f, 4f).sound(SoundType.METAL).requiresCorrectToolForDrops()
            .noOcclusion());
    public static final DeferredItem<BlockItem> FLUE_PIPE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLUE_PIPE);

    public static final DeferredBlock<TorchBlock> PITCH_TORCH = CreateEvenMoreRecipes.BLOCKS.registerBlock("pitch_torch",
        p -> new TorchBlock(ParticleTypes.FLAME, p), BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(s -> 15)
            .sound(SoundType.WOOD).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
    public static final DeferredBlock<WallTorchBlock> PITCH_TORCH_WALL = CreateEvenMoreRecipes.BLOCKS.registerBlock("pitch_torch_wall",
        p -> new WallTorchBlock(ParticleTypes.FLAME, p), BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(s -> 15)
            .sound(SoundType.WOOD).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
    public static final DeferredItem<StandingAndWallBlockItem> PITCH_TORCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem("pitch_torch",
        p -> new StandingAndWallBlockItem(PITCH_TORCH.get(), PITCH_TORCH_WALL.get(), p, Direction.DOWN));

    public static final DeferredBlock<OilSconceBlock> OIL_SCONCE = CreateEvenMoreRecipes.BLOCKS.registerBlock("oil_sconce", OilSconceBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1f).sound(SoundType.METAL).noOcclusion()
            .lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? OilSconceBlock.LIGHT : 0));
    public static final DeferredItem<BlockItem> OIL_SCONCE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OIL_SCONCE);

    // ---- Hand Warmer ---------------------------------------------------------------------------------------------------------
    public static final DeferredItem<HandWarmerItem> HAND_WARMER = CreateEvenMoreRecipes.ITEMS.registerItem("hand_warmer", HandWarmerItem::new);

    // ---- Fuel Briquette Press (Workshop machine base, Andesite tier) ------------------------------------------------------
    public static final WorkshopRecipeType BRIQUETTING = WorkshopRecipeType.create("briquetting", Briquetting::new);

    public static final class Briquetting extends TradeRecipe {
        public Briquetting(ProcessingRecipeParams params) { super(BRIQUETTING, params, 3, 1); }
    }

    public static final double PRESS_STRESS = 4;
    public static final MachineLayout PRESS_LAYOUT = MachineLayout.items(3, 4).withInputTank(1000);

    public static final class PressBE extends TradeBlockEntity {
        public PressBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, PRESS_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return BRIQUETTING; }
    }

    public static final Machine<TradeBlock, PressBE> BRIQUETTE_PRESS = WorkshopMachines.register("fuel_briquette_press",
        p -> new TradeBlock(p, () -> Pyro.BRIQUETTE_PRESS.type().get()), PressBE::new, WorkshopMachines.properties(MapColor.COLOR_GRAY));

    static {
        WorkshopMachines.armPoint("fuel_briquette_press", BRIQUETTE_PRESS.block());
    }

    private Pyro() {}

    /** Called from {@code Frontier.register(modEventBus)}: the Warmth effect. */
    public static void register(IEventBus modEventBus) {
        Warmth.register(modEventBus);
        PyroConfig.register();
        com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.register(modEventBus);
        com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.register(modEventBus);
        com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.register(modEventBus);
        com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.register();
    }

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {
        com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks.init();
        com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition.init();
        com.more_recipes.even_more_recipes.pyro.engines.PyroEngines.init();
        com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.init();
        com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.init();
        com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.init();
        com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.init();
        com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades.init();
        com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(BRIQUETTE_PRESS.block(), PRESS_STRESS, false);
        DisplaySource.BY_BLOCK.add(BRIQUETTE_PRESS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks.commonSetup();
        com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition.commonSetup();
        com.more_recipes.even_more_recipes.pyro.engines.PyroEngines.commonSetup();
        com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.commonSetup();
        com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.commonSetup();
        com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, BRIQUETTE_PRESS.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ASH_PAN_BE.get(), (pan, side) -> pan.items());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OPEN_FIRE_BE.get(), (fire, side) -> fire.automation());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new OilLighterItem.Handler(stack), OIL_LIGHTER);
        com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.engines.PyroEngines.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades.registerCapabilities(event);
        com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(BRIQUETTE_PRESS.stack());
        items.add(ASH_PAN_ITEM.toStack());
        for (DeferredItem<? extends Item> item : List.of(FIRE_MECHANISM, COMBUSTION_MECHANISM, FLINT_STRIKER, TINDERBOX, OIL_LIGHTER,
            FIRELOG, PITCH_BRAND, COAL_BRICK, FUEL_PELLET, SOOT, FIRE_PIT_ITEM, BONFIRE_ITEM, FIREPLACE_ITEM, MANTEL_ITEM, FLUE_PIPE_ITEM,
            PITCH_TORCH_ITEM, OIL_SCONCE_ITEM, HAND_WARMER))
            items.add(item.toStack());
        items.addAll(com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.engines.PyroEngines.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.heat.PyroHeat.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.charring.PyroCharring.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.safety.PyroSafety.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.weapons.PyroWeapons.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.pyro.upgrades.PyroTwins.tabItems());
        return items;
    }
}
