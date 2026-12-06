package com.more_recipes.even_more_recipes.frontier.glassworks;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * FR14 Glassworks: registration of the Glassworks (Brass) and the Compressed Glassworks (Bronze), and their recipe type
 * {@code glassblowing}. See {@code guide/systems/frontier.md}.
 */
public final class Glassworks {

    public static final WorkshopRecipeType GLASSBLOWING = WorkshopRecipeType.create("glassblowing", GlassblowingRecipe::new);

    public static final Machine<GlassworksBlock, GlassworksBlockEntity> GLASSWORKS = WorkshopMachines.register("glassworks",
        props -> new GlassworksBlock(props, false),
        (type, pos, state) -> new GlassworksBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.GOLD));
    public static final Machine<GlassworksBlock, GlassworksBlockEntity> COMPRESSED_GLASSWORKS = WorkshopMachines.register(
        "compressed_glassworks",
        props -> new GlassworksBlock(props, true),
        (type, pos, state) -> new GlassworksBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("glassworks", GLASSWORKS.block());
        WorkshopMachines.armPoint("compressed_glassworks", COMPRESSED_GLASSWORKS.block());
    }

    private Glassworks() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /**
     * Called from {@code Frontier.register()}: nothing of its own to bind. The recipe type and the Mechanical Arm points
     * ride the Workshop's registers ({@code WorkshopRecipeType}, {@code WorkshopMachines}).
     */
    public static void register(IEventBus modEventBus) {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM (32 compressed), and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(GLASSWORKS.block(), GlassworksBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_GLASSWORKS.block(), GlassworksBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.add(GLASSWORKS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_GLASSWORKS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, GLASSWORKS.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_GLASSWORKS.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(GLASSWORKS.stack(), COMPRESSED_GLASSWORKS.stack());
    }
}
