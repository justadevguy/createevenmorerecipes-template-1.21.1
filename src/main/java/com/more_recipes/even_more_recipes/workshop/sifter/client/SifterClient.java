package com.more_recipes.even_more_recipes.workshop.sifter.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The sifters' moving parts: the sieve (shaft, rim, hub; the Compressed model swaps its textures) and, on top of it, the
 * tray of the fitted mesh (one partial per mesh item, none when no mesh is fitted). Both spin together, drawn by
 * {@link SifterRenderer} without Flywheel and {@link SifterVisual} with it.
 */
public final class SifterClient {

    public static final PartialModel SIEVE = SpinningPartRenderer.partial("kinetic_sifter/sieve");
    public static final PartialModel COMPRESSED_SIEVE = SpinningPartRenderer.partial("compressed_kinetic_sifter/sieve");

    public static final PartialModel TRAY_STRING = SpinningPartRenderer.partial("kinetic_sifter/tray_string");
    public static final PartialModel TRAY_NETTING = SpinningPartRenderer.partial("kinetic_sifter/tray_netting");
    public static final PartialModel TRAY_IRON = SpinningPartRenderer.partial("kinetic_sifter/tray_iron");
    public static final PartialModel TRAY_BRONZE = SpinningPartRenderer.partial("kinetic_sifter/tray_bronze");
    public static final PartialModel TRAY_CAST_IRON = SpinningPartRenderer.partial("kinetic_sifter/tray_cast_iron");
    public static final PartialModel TRAY_STEEL = SpinningPartRenderer.partial("kinetic_sifter/tray_steel");
    public static final PartialModel TRAY_BLAZESTEEL = SpinningPartRenderer.partial("kinetic_sifter/tray_blazesteel");
    /** Any other item that is fitted as a mesh (for example another mod's, in the meshes tag). */
    public static final PartialModel TRAY_DEFAULT = SpinningPartRenderer.partial("kinetic_sifter/tray_default");

    private SifterClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    /** The tray partial for a fitted mesh, or null when the mesh slot is empty. */
    public static PartialModel trayFor(ItemStack mesh) {
        if (mesh.isEmpty())
            return null;
        if (mesh.is(Sifters.STRING_MESH.get())) return TRAY_STRING;
        if (mesh.is(Sifters.NETTING_MESH.get())) return TRAY_NETTING;
        if (mesh.is(Sifters.IRON_MESH.get())) return TRAY_IRON;
        if (mesh.is(Sifters.BRONZE_MESH.get())) return TRAY_BRONZE;
        if (mesh.is(Sifters.CAST_IRON_MESH.get())) return TRAY_CAST_IRON;
        if (mesh.is(Sifters.STEEL_MESH.get())) return TRAY_STEEL;
        if (mesh.is(Sifters.BLAZESTEEL_MESH.get())) return TRAY_BLAZESTEEL;
        return TRAY_DEFAULT;
    }

    /** The Blazesteel tray glows: it is drawn at full brightness. */
    public static boolean glows(ItemStack mesh) {
        return mesh.is(Sifters.BLAZESTEEL_MESH.get());
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Sifters.SIFTER.type().get(), context -> new SifterRenderer(context, SIEVE));
        event.registerBlockEntityRenderer(Sifters.COMPRESSED_SIFTER.type().get(), context -> new SifterRenderer(context, COMPRESSED_SIEVE));
    }

    public static void registerVisuals() {
        visual(Sifters.SIFTER.type().get(), SIEVE);
        visual(Sifters.COMPRESSED_SIFTER.type().get(), COMPRESSED_SIEVE);
    }

    private static void visual(BlockEntityType<SifterBlockEntity> type, PartialModel sieve) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory((context, be, partialTick) -> new SifterVisual(context, be, partialTick, sieve))
            .skipVanillaRender(be -> true)
            .apply();
    }
}
