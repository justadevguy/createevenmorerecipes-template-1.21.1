package com.more_recipes.even_more_recipes.workshop.client;

import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;
import com.more_recipes.even_more_recipes.workshop.machine.kit.MachineKit;
import com.more_recipes.even_more_recipes.workshop.machine.kit.RowKit;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Client only: the spinning bottom half-shaft of every {@link MachineKit} machine. */
public final class MachineKitClient {

    private MachineKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MachineKitClient::registerRenderers);
        modEventBus.addListener(MachineKitClient::clientSetup);
    }

    /** Makes the renderer; {@code shaftSide} is where its shaft goes in. */
    @FunctionalInterface
    public interface RendererFactory {
        KitMachineRenderer create(BlockEntityRendererProvider.Context context, Direction shaftSide);
    }

    private static final Map<String, RendererFactory> CUSTOM = new ConcurrentHashMap<>();

    /** Gives all three tiers of a machine their own renderer. Call it from a client init that runs in the mod constructor. */
    public static void renderer(MachineKit.Tiers machine, RendererFactory renderer) {
        CUSTOM.put(machine.id(), renderer);
    }

    private static Direction shaftSide(MachineKit.Tiers tiers) {
        return tiers.layout().heated() ? Direction.UP : Direction.DOWN;
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (MachineKit.Tiers tiers : MachineKit.all()) {
            Direction side = shaftSide(tiers);
            RendererFactory custom = CUSTOM.get(tiers.id());
            for (var machine : tiers.machines())
                event.registerBlockEntityRenderer(machine.type().get(),
                    context -> custom == null ? new BottomShaftRenderer<>(context, side) : custom.create(context, side));
        }
        for (RowKit.Rows rows : RowKit.all())
            for (var row : rows.machines())
                event.registerBlockEntityRenderer(row.master().type().get(),
                    context -> new BottomShaftRenderer<>(context, shaftSide(rows.tiers())));
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (MachineKit.Tiers tiers : MachineKit.all()) {
                boolean custom = CUSTOM.containsKey(tiers.id());
                for (var machine : tiers.machines())
                    SimpleBlockEntityVisualizer.builder(machine.type().get())
                        .factory(BottomShaftRenderer.visual(shaftSide(tiers)))
                        .skipVanillaRender(be -> !custom)
                        .apply();
            }
            for (RowKit.Rows rows : RowKit.all())
                for (var row : rows.machines())
                    SimpleBlockEntityVisualizer.builder(row.master().type().get())
                        .factory(BottomShaftRenderer.visual(shaftSide(rows.tiers())))
                        .skipVanillaRender(be -> true)
                        .apply();
        });
    }
}
