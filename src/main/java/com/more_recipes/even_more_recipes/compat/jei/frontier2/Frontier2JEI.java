package com.more_recipes.even_more_recipes.compat.jei.frontier2;

import java.util.List;

import com.more_recipes.even_more_recipes.frontier2.fibre.Fibre;
import com.more_recipes.even_more_recipes.frontier2.fibre.FibreCrops;
import com.more_recipes.even_more_recipes.frontier2.fibre.RettingRecipe;
import com.more_recipes.even_more_recipes.frontier2.fibre.SpinningRecipe;
import com.more_recipes.even_more_recipes.frontier2.textile.CobblingRecipe;
import com.more_recipes.even_more_recipes.frontier2.textile.RopeWalkRecipe;
import com.more_recipes.even_more_recipes.frontier2.gear.FletchingRecipe;
import com.more_recipes.even_more_recipes.frontier2.gear.Gear;
import com.more_recipes.even_more_recipes.frontier2.textile.Textile;
import com.more_recipes.even_more_recipes.frontier2.mining.Mining;
import com.more_recipes.even_more_recipes.frontier2.tiers.Tiers;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.frontier2.wood.ChippingRecipe;
import com.more_recipes.even_more_recipes.frontier2.wood.CooperingRecipe;
import com.more_recipes.even_more_recipes.frontier2.wood.DressingRecipe;
import com.more_recipes.even_more_recipes.frontier2.wood.PlaningRecipe;
import com.more_recipes.even_more_recipes.frontier2.wood.Woodworks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of the Frontier + Workshop expansion: the categories of its machines and the info pages
 * ({@code createevenmorerecipes.info.frontier2.<id>}). Hooked from {@code FrontierJEI}; every chat adds one line per method.
 */
public final class Frontier2JEI {

    private static final String KEY = "createevenmorerecipes.info.frontier2.";

    private Frontier2JEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // chat 1: fibre
        categories.add(GridCategory.create(RettingRecipe.class, Fibre.RETTING, Fibre.RETTING_TANK.block()::get, "retting"));
        categories.add(GridCategory.create(SpinningRecipe.class, Fibre.SPINNING, Fibre.SPINNING_WHEEL.block()::get, "spinning"));
        // chat 2: textiles and cobbler
        categories.add(GridCategory.create(RopeWalkRecipe.class, Textile.ROPE_WALKING, Textile.ROPE_WALK.block()::get, "rope_walking"));
        categories.add(GridCategory.create(CobblingRecipe.class, Textile.COBBLING, Textile.COBBLER_BENCH.block()::get, "cobbling"));
        // chat 3: gear
        categories.add(GridCategory.create(FletchingRecipe.class, Gear.FLETCHING, Gear.FLETCHERS_BENCH.block()::get, "fletching"));
        // chat 4: woodworks
        categories.add(GridCategory.create(ChippingRecipe.class, Woodworks.CHIPPING, Woodworks.WOOD_CHIPPER.block()::get, "chipping"));
        categories.add(GridCategory.create(PlaningRecipe.class, Woodworks.PLANING, Woodworks.PLANER.block()::get, "planing"));
        categories.add(GridCategory.create(CooperingRecipe.class, Woodworks.COOPERING, Woodworks.COOPERS_BENCH.block()::get, "coopering"));
        categories.add(GridCategory.create(DressingRecipe.class, Woodworks.DRESSING, Woodworks.STONE_DRESSER.block()::get, "dressing"));
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        // chat 1: fibre
        for (FibreCrops.Crop crop : FibreCrops.CROPS) {
            info(registration, crop.seed().get().getDefaultInstance(), "fibre_seeds");
            info(registration, crop.produce().toStack(), crop.id());
        }
        info(registration, Fibre.RETTING_TANK.stack(), "retting_tank");
        info(registration, Fibre.SPINNING_WHEEL.stack(), "spinning_wheel");
        info(registration, Fibre.RETTED_FLAX.toStack(), "retted_fibre");
        info(registration, Fibre.RETTED_HEMP.toStack(), "retted_fibre");
        info(registration, Fibre.LINEN_THREAD.toStack(), "thread");
        info(registration, Fibre.HEMP_TWINE.toStack(), "thread");
        info(registration, Fibre.WOOL_YARN.toStack(), "thread");
        // chat 2: textiles and cobbler
        info(registration, Textile.ROPE_WALK.stack(), "rope_walk");
        info(registration, Textile.COBBLER_BENCH.stack(), "cobbler_bench");
        for (var cloth : List.of(Textile.LINEN_CLOTH, Textile.HEMP_CLOTH, Textile.WOOL_CLOTH))
            info(registration, cloth.toStack(), "cloth");
        info(registration, Textile.SAILCLOTH.toStack(), "sailcloth");
        info(registration, Textile.TARRED_ROPE.toStack(), "tarred_rope");
        info(registration, Textile.ROPE_COIL.asItem().getDefaultInstance(), "rope_coil");
        info(registration, Textile.ROPE_LADDER.asItem().getDefaultInstance(), "rope_ladder");
        info(registration, Textile.CURTAINS.get(net.minecraft.world.item.DyeColor.WHITE).asItem().getDefaultInstance(), "curtain");
        info(registration, Textile.RUGS.get(net.minecraft.world.item.DyeColor.WHITE).asItem().getDefaultInstance(), "rug");
        info(registration, Textile.HAMMOCK.asItem().getDefaultInstance(), "hammock");
        info(registration, Textile.BUNTING.asItem().getDefaultInstance(), "bunting");
        info(registration, Textile.LEATHER_STRAP.toStack(), "leather_strap");
        info(registration, Textile.LEATHER_BELT.toStack(), "leather_belt");
        info(registration, Textile.HARDENED_LEATHER.toStack(), "hardened_leather");
        // chat 3: gear
        info(registration, Gear.FLETCHERS_BENCH.stack(), "fletchers_bench");
        info(registration, Gear.WATERSKIN.toStack(), "waterskin");
        info(registration, Gear.SATCHEL.toStack(), "satchel");
        info(registration, Gear.QUIVER.toStack(), "quiver");
        for (var arrow : List.of(Gear.COPPER_ARROW, Gear.GALVANIZED_ARROW, Gear.CALLOY_ARROW))
            info(registration, arrow.toStack(), "metal_arrow");
        info(registration, Gear.GALVANIZED_SET.pickaxe.toStack(), "galvanized_gear");
        info(registration, Gear.GALVANIZED_SET.armor.get(net.minecraft.world.item.ArmorItem.Type.HELMET).toStack(), "galvanized_gear");
        info(registration, Gear.BRASS_SET.pickaxe.toStack(), "brass_gear");
        info(registration, Gear.BRASS_SET.armor.get(net.minecraft.world.item.ArmorItem.Type.HELMET).toStack(), "brass_gear");
        // chat 4: woodworks
        info(registration, Woodworks.WOOD_CHIPPER.stack(), "wood_chipper");
        info(registration, Woodworks.PLANER.stack(), "planer");
        info(registration, Woodworks.COOPERS_BENCH.stack(), "coopers_bench");
        info(registration, Woodworks.STONE_DRESSER.stack(), "stone_dresser");
        info(registration, Woodworks.WOODEN_BARREL_ITEM.toStack(), "wooden_barrel");
        info(registration, Woodworks.WOOD_CHIPS.toStack(), "wood_chips");
        info(registration, Woodworks.CHIP_BRIQUETTE.toStack(), "chip_briquette");
        info(registration, Woodworks.VENEER.toStack(), "veneer");
        info(registration, Woodworks.GLUED_VENEER.toStack(), "veneer");
        info(registration, Woodworks.PLYWOOD_SHEET.toStack(), "plywood");
        info(registration, Woodworks.PLYWOOD.get().asItem().getDefaultInstance(), "plywood");
        info(registration, Woodworks.BARREL_STAVE.toStack(), "barrel_parts");
        info(registration, Woodworks.IRON_HOOP.toStack(), "barrel_parts");
        info(registration, Woodworks.ASHLAR.get().asItem().getDefaultInstance(), "ashlar");
        info(registration, Woodworks.ASHLAR_BRICKS.get().asItem().getDefaultInstance(), "ashlar");
        info(registration, Woodworks.THATCH.get().asItem().getDefaultInstance(), "thatch");
        for (var frame : List.of(Woodworks.TIMBER_FRAME, Woodworks.TIMBER_FRAME_CROSS, Woodworks.TIMBER_FRAME_POST))
            info(registration, frame.get().asItem().getDefaultInstance(), "timber_frame");
        // chat 5: mining and prospecting
        info(registration, Mining.SAFETY_LAMP_ITEM.toStack(), "safety_lamp");
        info(registration, Mining.MINERS_HEADLAMP.toStack(), "miners_headlamp");
        info(registration, Mining.ORE_SOUNDER.toStack(), "ore_sounder");
        info(registration, Mining.BLACK_POWDER.toStack(), "black_powder");
        info(registration, Mining.QUARRY_CHARGE.get().asItem().getDefaultInstance(), "quarry_charge");
        for (var timber : List.of(Mining.MINE_TIMBER, Mining.MINE_TIMBER_BEAM, Mining.MINE_TIMBER_PLANKING, Mining.MINE_TIMBER_CRIBBING,
            Mining.MINE_TIMBER_BRACE))
            info(registration, timber.get().asItem().getDefaultInstance(), "mine_timber");
        // chat 6: the tier twins
        for (Tiers.Twin twin : Tiers.TWINS)
            info(registration, twin.machine().stack(), twin.tier() == CompressionTier.CALLOY ? "tier_calloy" : "tier_compressed");
    }

    /** Chat 6: every tier twin is a catalyst of the plain machine's category ({@code createevenmorerecipes:<category>}). */
    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        for (Tiers.Twin twin : Tiers.TWINS)
            registration.getJeiHelpers()
                .getRecipeType(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", twin.category()))
                .ifPresent(type -> registration.addRecipeCatalysts(type, twin.machine().block().get()));
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String page) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + page));
    }
}
