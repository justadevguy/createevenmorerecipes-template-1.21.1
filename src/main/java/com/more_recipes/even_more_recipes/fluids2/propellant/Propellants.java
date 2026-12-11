package com.more_recipes.even_more_recipes.fluids2.propellant;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.nitrator.Nitrating;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Stage X5, Line 8 (Propellants and Fire) of Fluid Expansion II: the Nitrator ({@link Nitrating}), the Propellant Mixer
 * ({@link PropellantMixing}), the Propellant Grain, the four throwables ({@link FlaskItem}, {@link ThrownFlask}), the
 * Signal Flare and the smoke rule ({@link SmokeClouds}). Aggregated by {@code AlchemyStage} with the other X5 lines.
 */
public final class Propellants {

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownFlask>> FLASK = ENTITIES.register("thrown_flask",
        () -> EntityType.Builder.<ThrownFlask>of(ThrownFlask::new, MobCategory.MISC).sized(0.25f, 0.25f)
            .clientTrackingRange(4).updateInterval(10).build("thrown_flask"));

    public static final DeferredItem<Item> PROPELLANT_GRAIN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("propellant_grain");
    public static final DeferredItem<FlaskItem> INCENDIARY_FLASK = CreateEvenMoreRecipes.ITEMS.registerItem("incendiary_flask",
        props -> new FlaskItem(props, FlaskItem.Kind.INCENDIARY));
    public static final DeferredItem<FlaskItem> FIRE_POT = CreateEvenMoreRecipes.ITEMS.registerItem("fire_pot",
        props -> new FlaskItem(props, FlaskItem.Kind.FIRE_POT));
    public static final DeferredItem<FlaskItem> SMOKE_CANISTER = CreateEvenMoreRecipes.ITEMS.registerItem("smoke_canister",
        props -> new FlaskItem(props, FlaskItem.Kind.SMOKE));
    public static final DeferredItem<FlaskItem> FLARE_CARTRIDGE = CreateEvenMoreRecipes.ITEMS.registerItem("flare_cartridge",
        props -> new FlaskItem(props, FlaskItem.Kind.FLARE));

    public static final DeferredBlock<SignalFlareBlock> SIGNAL_FLARE = CreateEvenMoreRecipes.BLOCKS.registerBlock("signal_flare",
        SignalFlareBlock::new, BlockBehaviour.Properties.of().noCollission().noOcclusion().instabreak()
            .lightLevel(state -> 15).pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> SIGNAL_FLARE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SIGNAL_FLARE);

    private Propellants() {}

    public static void init() {
        Nitrating.init();
        PropellantMixing.init();
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    public static void commonSetup() {
        Nitrating.commonSetup();
        PropellantMixing.commonSetup();
        SmokeClouds.init();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Nitrating.registerCapabilities(event);
        PropellantMixing.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Nitrating.tabItems());
        items.addAll(PropellantMixing.tabItems());
        for (DeferredItem<? extends Item> item : List.of(PROPELLANT_GRAIN, INCENDIARY_FLASK, FIRE_POT, SMOKE_CANISTER,
            FLARE_CARTRIDGE, SIGNAL_FLARE_ITEM))
            items.add(item.toStack());
        return items;
    }
}
