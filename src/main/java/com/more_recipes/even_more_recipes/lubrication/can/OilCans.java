package com.more_recipes.even_more_recipes.lubrication.can;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Lubrication update: the Oil Can (1,000 mB) and Steel Oil Can (4,000 mB, oils a 3x3x3 area). Hooked into
 * {@code Lubrication} with one line per method. See {@link OilCanItem}.
 */
public final class OilCans {

    public static final int OIL_CAN_CAPACITY = 1000;
    public static final int STEEL_OIL_CAN_CAPACITY = 4000;

    public static final DeferredItem<OilCanItem> OIL_CAN = CreateEvenMoreRecipes.ITEMS.registerItem("oil_can",
        props -> new OilCanItem(props.stacksTo(1), OIL_CAN_CAPACITY, false));
    public static final DeferredItem<OilCanItem> STEEL_OIL_CAN = CreateEvenMoreRecipes.ITEMS.registerItem("steel_oil_can",
        props -> new OilCanItem(props.stacksTo(1), STEEL_OIL_CAN_CAPACITY, true));

    private OilCans() {}

    /** Loading the class registers its blocks, items and block entities. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, OilCans::onRightClickBlock);
    }

    /** In {@code enqueueWork}. */
    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM,
            (stack, ctx) -> new OilCanItem.CanHandler(stack, OIL_CAN_CAPACITY), OIL_CAN);
        event.registerItem(Capabilities.FluidHandler.ITEM,
            (stack, ctx) -> new OilCanItem.CanHandler(stack, STEEL_OIL_CAN_CAPACITY), STEEL_OIL_CAN);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(OIL_CAN.toStack());
        items.add(STEEL_OIL_CAN.toStack());
        return items;
    }

    /** Machines may consume the click in their own useItemOn (Create's Mixer, Deployer, ...), so oil cans go first. */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.isShiftKeyDown())
            return;
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof OilCanItem item))
            return;
        if (Lubrications.machineAt(event.getLevel(), event.getPos()) == null)
            return;
        InteractionResult result = item.useOn(new UseOnContext(player, event.getHand(), event.getHitVec()));
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }
}
