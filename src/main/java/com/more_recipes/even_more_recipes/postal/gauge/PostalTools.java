package com.more_recipes.even_more_recipes.postal.gauge;

import com.more_recipes.even_more_recipes.postal.link.LinkLabelHolder;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The block clicks of chat 5, on {@code RightClickBlock} at HIGH priority: Create's {@code ValueSettingsInputHandler} takes
 * every right-click on a gauge panel at normal priority (so an item's own {@code useOn} never runs there). Recipe Card and
 * Gauge Copier on an active gauge panel (the one under the cursor, Create's {@code FactoryPanelBlock.getTargetedSlot}); a Name
 * Tag on a Stock Link (Link Tag: a renamed tag sets the label and is used up outside creative, a plain one clears it). Both
 * sides cancel; only the server changes anything, after Create's network protection check.
 */
public final class PostalTools {

    private static final String KEY = "createevenmorerecipes.postal.";

    private PostalTools() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PostalTools::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player == null || player.isSpectator())
            return;
        ItemStack held = event.getItemStack();
        boolean card = held.getItem() instanceof RecipeCardItem;
        boolean copier = held.getItem() instanceof GaugeCopierItem;
        boolean tag = held.is(Items.NAME_TAG);
        if (!card && !copier && !tag)
            return;
        Level level = event.getLevel();
        BlockEntity be = level.getBlockEntity(event.getPos());
        if ((card || copier) && be instanceof FactoryPanelBlockEntity gauge) {
            BlockHitResult hit = event.getHitVec();
            FactoryPanelBehaviour panel = gauge.panels.get(
                FactoryPanelBlock.getTargetedSlot(event.getPos(), gauge.getBlockState(), hit.getLocation()));
            if (panel == null || !panel.isActive())
                return;
            cancel(event);
            if (level.isClientSide)
                return;
            if (!Create.LOGISTICS.mayInteract(panel.network, player)) {
                protectedMessage(player);
                return;
            }
            if (card)
                RecipeCardItem.onPanel(held, panel, player);
            else
                GaugeCopierItem.onPanel(held, panel, player);
            return;
        }
        if (tag && be instanceof PackagerLinkBlockEntity link && link instanceof LinkLabelHolder holder) {
            cancel(event);
            if (level.isClientSide)
                return;
            if (!Create.LOGISTICS.mayInteract(link.behaviour.freqId, player)) {
                protectedMessage(player);
                return;
            }
            Component name = held.get(DataComponents.CUSTOM_NAME);
            if (name == null) {
                if (holder.postal$label() == null)
                    return;
                holder.postal$setLabel(null);
                player.displayClientMessage(Component.translatable(KEY + "link_tag.cleared"), true);
            } else {
                holder.postal$setLabel(name.getString());
                if (!player.getAbilities().instabuild)
                    held.shrink(1);
                player.displayClientMessage(Component.translatable(KEY + "link_tag.set", holder.postal$label()), true);
            }
            link.setChanged();
            link.sendData();
        }
    }

    private static void cancel(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static void protectedMessage(Player player) {
        player.displayClientMessage(Component.translatable(KEY + "protected").withStyle(ChatFormatting.RED), true);
    }
}
