package com.more_recipes.even_more_recipes.workshop.sifter;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import com.more_recipes.even_more_recipes.industry.distillation.PlayerTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.ArrayList;

/**
 * Registration of the Kinetic Sifter and the Compressed Kinetic Sifter, their recipe type ({@code sifting}) and the four
 * meshes (nine ladder rungs from String to Cryosteel plus the Coarse, Fine, Magnetic and Silk side-grades: durability is the
 * number of runs they last).
 */
public final class Sifters {

    public static final WorkshopRecipeType SIFTING = WorkshopRecipeType.create("sifting", SiftingRecipe.Serializer::new);

    public static final Machine<SifterBlock, SifterBlockEntity> SIFTER = WorkshopMachines.register("kinetic_sifter",
        props -> new SifterBlock(props, false),
        (type, pos, state) -> new SifterBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<SifterBlock, SifterBlockEntity> COMPRESSED_SIFTER = WorkshopMachines.register(
        "compressed_kinetic_sifter",
        props -> new SifterBlock(props, true),
        (type, pos, state) -> new SifterBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    /** Uses of each mesh: one per sifted item. */
    public static final int STRING_USES = 64, NETTING_USES = 192, IRON_USES = 768, BRONZE_USES = 2048,
        CAST_IRON_USES = 4096, STEEL_USES = 6144, TITANIUM_USES = 10240, BLAZESTEEL_USES = 16384, CRYOSTEEL_USES = 24576;
    /** Uses of the specialty side-grade meshes. */
    public static final int COARSE_USES = 1024, FINE_USES = 512, MAGNETIC_USES = 1536, SILK_USES = 384;

    public static final DeferredItem<Item> STRING_MESH = mesh("string_mesh", STRING_USES);
    public static final DeferredItem<Item> NETTING_MESH = mesh("netting_mesh", NETTING_USES);
    public static final DeferredItem<Item> IRON_MESH = mesh("iron_mesh", IRON_USES);
    public static final DeferredItem<Item> BRONZE_MESH = mesh("bronze_mesh", BRONZE_USES);
    public static final DeferredItem<Item> CAST_IRON_MESH = mesh("cast_iron_mesh", CAST_IRON_USES);
    public static final DeferredItem<Item> STEEL_MESH = mesh("steel_mesh", STEEL_USES);
    public static final DeferredItem<Item> BLAZESTEEL_MESH = CreateEvenMoreRecipes.ITEMS.registerItem("blazesteel_mesh",
        MeshItem::new, new Item.Properties().durability(BLAZESTEEL_USES).fireResistant());
    public static final DeferredItem<Item> TITANIUM_MESH = mesh("titanium_mesh", TITANIUM_USES);
    public static final DeferredItem<Item> CRYOSTEEL_MESH = mesh("cryosteel_mesh", CRYOSTEEL_USES);
    public static final DeferredItem<Item> COARSE_MESH = mesh("coarse_mesh", COARSE_USES);
    public static final DeferredItem<Item> FINE_MESH = mesh("fine_mesh", FINE_USES);
    public static final DeferredItem<Item> MAGNETIC_MESH = mesh("magnetic_mesh", MAGNETIC_USES);
    public static final DeferredItem<Item> SILK_MESH = mesh("silk_mesh", SILK_USES);

    /** Every mesh (also for other mods' meshes: add them here). */
    public static final TagKey<Item> MESHES = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "meshes"));

    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
        DeferredRegister.create(Registries.TRIGGER_TYPE, CreateEvenMoreRecipes.MODID);
    /** {@code workshop/gold_rush}: a sifter run gave at least one gold nugget (fired for the players near the Sifter). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> SIFTED_GOLD_TRIGGER =
        TRIGGERS.register("sifted_gold", PlayerTrigger::new);
    /** {@code workshop/panning}: a wet sifting recipe (one with a fluid ingredient) completed a run. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> WET_SIFTING_TRIGGER =
        TRIGGERS.register("wet_sifting", PlayerTrigger::new);

    /** Fired near a sifter that finishes a hot wash (a recipe with a lava fluid ingredient, Blazesteel Mesh). */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> HOT_WASH_TRIGGER =
        TRIGGERS.register("hot_wash", PlayerTrigger::new);

    static {
        WorkshopMachines.armPoint("kinetic_sifter", SIFTER.block());
        WorkshopMachines.armPoint("compressed_kinetic_sifter", COMPRESSED_SIFTER.block());
    }

    private Sifters() {}

    private static DeferredItem<Item> mesh(String id, int uses) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, MeshItem::new, new Item.Properties().durability(uses));
    }

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {
        GeneratedMeshes.init();
    }

    /** From {@code Workshop.register}: the advancement triggers. */
    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 for the Compressed sifter. */
    public static void commonSetup() {
        WorkshopMachines.stress(SIFTER.block(), SifterBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_SIFTER.block(), SifterBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, SIFTER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_SIFTER.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(SIFTER.stack(), COMPRESSED_SIFTER.stack(), STRING_MESH.toStack(), NETTING_MESH.toStack(),
            IRON_MESH.toStack(), BRONZE_MESH.toStack(), CAST_IRON_MESH.toStack(), STEEL_MESH.toStack(), TITANIUM_MESH.toStack(),
            BLAZESTEEL_MESH.toStack(), CRYOSTEEL_MESH.toStack(), COARSE_MESH.toStack(), FINE_MESH.toStack(), MAGNETIC_MESH.toStack(),
            SILK_MESH.toStack()));
        GeneratedMeshes.ITEMS.forEach(mesh -> items.add(mesh.toStack()));
        return items;
    }
}
