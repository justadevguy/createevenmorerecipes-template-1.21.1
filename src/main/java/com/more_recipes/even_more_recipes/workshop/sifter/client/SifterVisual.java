package com.more_recipes.even_more_recipes.workshop.sifter.client;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Both sifters with Flywheel on: the spinning sieve (Create's single-axis visual) plus a second rotating instance for the
 * tray of the fitted mesh. Every frame it compares the item in the mesh slot with the one it built the tray for, and on a
 * change deletes the old tray and builds the new one (none when the slot is empty). The Blazesteel tray stays at full
 * brightness.
 */
public class SifterVisual extends SingleAxisRotatingVisual<SifterBlockEntity> implements SimpleDynamicVisual {

    @Nullable
    private RotatingInstance tray;
    /** The mesh item the current tray was built for (null = none); only meaningful once {@link #trayBuilt}. */
    @Nullable
    private Item fitted;
    private boolean trayBuilt, trayGlows;

    public SifterVisual(VisualizationContext context, SifterBlockEntity blockEntity, float partialTick, PartialModel sieve) {
        super(context, blockEntity, partialTick, Models.partial(sieve));
        refreshTray();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        refreshTray();
    }

    private void refreshTray() {
        ItemStack mesh = blockEntity.inputInv.getStackInSlot(SifterBlockEntity.MESH_SLOT);
        Item item = mesh.isEmpty() ? null : mesh.getItem();
        if (trayBuilt && item == fitted)
            return;
        trayBuilt = true;
        fitted = item;
        if (tray != null) {
            tray.delete();
            tray = null;
        }
        PartialModel model = SifterClient.trayFor(mesh);
        if (model == null)
            return;
        trayGlows = SifterClient.glows(mesh);
        tray = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(model))
            .createInstance()
            .rotateToFace(Direction.UP, rotationAxis())
            .setup(blockEntity)
            .setPosition(getVisualPosition());
        applyOverstressEffect(blockEntity, tray);
        relightTray();
    }

    private void relightTray() {
        if (tray == null)
            return;
        if (trayGlows)
            FlatLit.relight(LightTexture.FULL_BRIGHT, tray);
        else
            relight(tray);
    }

    @Override
    public void update(float pt) {
        super.update(pt);
        if (tray != null)
            tray.setup(blockEntity).setChanged();
    }

    @Override
    public void tick(TickableVisual.Context context) {
        super.tick(context);
        if (tray != null)
            applyOverstressEffect(blockEntity, tray);
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relightTray();
    }

    @Override
    protected void _delete() {
        super._delete();
        if (tray != null) {
            tray.delete();
            tray = null;
        }
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        if (tray != null)
            consumer.accept(tray);
    }
}
