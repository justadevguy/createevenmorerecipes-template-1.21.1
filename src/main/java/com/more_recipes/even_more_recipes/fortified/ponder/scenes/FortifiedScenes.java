package com.more_recipes.even_more_recipes.fortified.ponder.scenes;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fortified.decor.FortifiedDecor;
import com.more_recipes.even_more_recipes.industry.ponder.IndustryPonderTags;
import com.more_recipes.even_more_recipes.infrastructure.ponder.InfrastructurePonderTags;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetal;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetals;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingBathBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Fortified Steel scenes: nitriding in the Tempering Bath and the casing and decor. Structures:
 * {@code tools/ponder/fortified.py}; text: inline literals numbered by {@code tools/gen_ponder_lang.py}. The numbers in the
 * nitriding text come from {@code recipe/tempering/fortified_steel_ingot.json} (written by
 * {@code tools/alloys/gen_alloy_recipes.py}) and the Tempering Bath's own constants.
 */
public final class FortifiedScenes {

    private FortifiedScenes() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /** Called from {@code FortifiedPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("tempering_bath"), id("compressed_tempering_bath"), id("fortified_steel_ingot"))
            .addStoryBoard("fortified/nitriding", FortifiedScenes::nitriding, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(id("fortified_steel_casing"), id("fortified_steel_encased_shaft"), id("fortified_steel_encased_cogwheel"),
                id("fortified_steel_encased_large_cogwheel"), id("fortified_steel_plating"), id("fortified_steel_plating_slab"),
                id("fortified_steel_plating_stairs"), id("fortified_steel_plating_wall"), id("fortified_steel_grating"),
                id("fortified_steel_catwalk"), id("fortified_steel_catwalk_stairs"), id("fortified_steel_bars"),
                id("fortified_steel_door"), id("fortified_steel_lamp"))
            .addStoryBoard("fortified/decor", FortifiedScenes::decor, InfrastructurePonderTags.INFRASTRUCTURE);
    }

    private static ItemStack ours(String path, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(id(path)), count);
    }

    /**
     * Sets a Tempering Bath's contents the way a client packet would (its handlers are private): two input stacks, one output
     * stack, the tank and the state ({@code IDLE}, {@code RUNNING}).
     */
    private static void bath(CreateSceneBuilder scene, BlockPos pos, ItemStack in0, ItemStack in1, ItemStack out0, FluidStack fluid,
                             String state) {
        scene.world().modifyBlockEntity(pos, TemperingBathBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            ItemStackHandler in = new ItemStackHandler(2);
            in.setStackInSlot(0, in0);
            in.setStackInSlot(1, in1);
            ItemStackHandler out = new ItemStackHandler(4);
            out.setStackInSlot(0, out0);
            FluidTank tank = new FluidTank(4000);
            tank.setFluid(fluid);
            tag.put("InputInv", in.serializeNBT(registries));
            tag.put("OutputInv", out.serializeNBT(registries));
            tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
            tag.putString("State", state);
            be.readClient(tag, registries);
        });
    }

    public static void nitriding(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fortified/nitriding", "Nitriding Fortified Steel");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bathPos = util.grid().at(2, 1, 2);
        BlockPos tankPos = util.grid().at(2, 1, 4);
        Selection drive = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection plumbing = util.select().fromTo(2, 1, 3, 2, 1, 4);
        FluidStack ammonia = new FluidStack(BuiltInRegistries.FLUID.get(id("ammonia")), 1000);
        ItemStack steel = ours("steel_ingot", 1);
        ItemStack salt = ours("salt", 1);
        ItemStack fortified = new ItemStack(UtilityMetals.get(UtilityMetal.FORTIFIED_STEEL).ingot().get());

        scene.idle(5);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("Fortified Steel is Steel with a hard nitrided skin. It is made in a Tempering Bath, which is turned from the side and needs at least 32 RPM.");
        scene.idle(120);

        scene.world().showSection(plumbing, Direction.NORTH);
        scene.world().modifyBlockEntity(tankPos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(new FluidStack(ammonia.getFluid(), 4000), FluidAction.EXECUTE));
        bath(scene, bathPos, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ammonia, "IDLE");
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 3), Direction.WEST))
            .text("Pipe Ammonia in from a tank. The bath holds up to 4000 mB, a Compressed one 16000 mB.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(bathPos, Direction.UP), Pointing.DOWN, 40).rightClick().withItem(steel);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(bathPos, Direction.UP), Pointing.DOWN, 40).rightClick().withItem(salt);
        scene.idle(10);
        bath(scene, bathPos, steel, salt, ItemStack.EMPTY, ammonia, "RUNNING");
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("Each cycle turns 1 Steel Ingot, 1 Salt and 250 mB of Ammonia into 1 Fortified Steel Ingot in 7 seconds at 32 RPM, faster when turned faster. A Compressed bath works 16 cycles at once.");
        scene.idle(150);

        bath(scene, bathPos, ItemStack.EMPTY, ItemStack.EMPTY, fortified, ammonia, "IDLE");
        scene.effects().indicateSuccess(bathPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(bathPos))
            .text("Fortified Steel sits between Steel and Titanium. It casts, remelts and works like them, but nothing turns it back into Steel, and Titanium does not need it.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void decor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fortified/decor", "Fortified Steel Casing and Decor");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos topShaft = util.grid().at(1, 2, 1);
        Selection drive = util.select().fromTo(1, 0, 1, 1, 2, 1);
        Selection casing = util.select().position(3, 1, 1);
        Selection door = util.select().fromTo(5, 1, 1, 5, 2, 1);
        Selection plain = util.select().fromTo(0, 1, 3, 2, 1, 3);
        Selection walk = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection rest = util.select().fromTo(5, 1, 3, 6, 1, 3);

        scene.idle(5);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);
        scene.world().showSection(casing, Direction.DOWN);
        scene.overlay().showControls(util.vector().blockSurface(topShaft, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(FortifiedDecor.FORTIFIED_CASING.get()));
        scene.idle(10);
        scene.world().replaceBlocks(util.select().position(topShaft),
            FortifiedDecor.FORTIFIED_ENCASED_SHAFT.get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y), true);
        scene.world().setKineticSpeed(drive, 16);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(topShaft))
            .text("A Fortified Steel Casing is an Andesite Casing with a Fortified Steel Sheet. Apply it to a Shaft, Cogwheel or Large Cogwheel to encase it, as with any casing. The shaft keeps turning, and neighbouring casings join up.");
        scene.idle(140);

        scene.world().showSection(plain, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(walk, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(rest, Direction.DOWN);
        scene.world().showSection(door, Direction.DOWN);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 3)))
            .text("The same teal metal makes Plating (with slab, stairs and wall), Grating, Catwalks and their stairs, Bars, a Door and a Lamp. All of them are broken fastest with a pickaxe.");
        scene.idle(150);
        scene.markAsFinished();
    }
}
