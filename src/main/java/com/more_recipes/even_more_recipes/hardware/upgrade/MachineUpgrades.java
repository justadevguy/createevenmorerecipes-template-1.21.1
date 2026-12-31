package com.more_recipes.even_more_recipes.hardware.upgrade;

import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem.Kind;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Machine Upgrade items (bearing kits, gearsets, spring loaders and the flywheel) fitted to Workshop machines. Fitting and removal
 * are a high-priority right-click event, so they win over every machine's own click behaviour (the Hobber's Hob, the
 * Sifter's mesh, fluid containers) for upgrade items only; the sneak-click with an empty hand takes the last upgrade
 * back first and only then lets the machine's own sneak-click through.
 */
public final class MachineUpgrades {

    /** Stress x0.85. */
    public static final DeferredItem<MachineUpgradeItem> BRONZE_BEARING_KIT = upgrade("bronze_bearing_kit", Kind.BEARING, 1, 0.85f, 0, false);
    /** Stress x0.78. */
    public static final DeferredItem<MachineUpgradeItem> BABBITT_BEARING_KIT = upgrade("babbitt_bearing_kit", Kind.BEARING, 1, 0.78f, 0, false);
    /** Stress x0.70. */
    public static final DeferredItem<MachineUpgradeItem> STEEL_BEARING_KIT = upgrade("steel_bearing_kit", Kind.BEARING, 1, 0.70f, 0, false);
    /** Fortified Steel (between Steel and Titanium): stress x0.62. */
    public static final DeferredItem<MachineUpgradeItem> FORTIFIED_BEARING_KIT = upgrade("fortified_steel_bearing_kit", Kind.BEARING, 1, 0.62f, 0, false);
    /** Stress x0.55. */
    public static final DeferredItem<MachineUpgradeItem> TITANIUM_BEARING_KIT = upgrade("titanium_bearing_kit", Kind.BEARING, 1, 0.55f, 0, false);
    /** Carbon Steel (Industry IV, above Titanium): stress x0.48. */
    public static final DeferredItem<MachineUpgradeItem> CARBON_BEARING_KIT = upgrade("carbon_steel_bearing_kit", Kind.BEARING, 1, 0.48f, 0, false);
    /** Cryosteel (above Carbon Steel): stress x0.42. */
    public static final DeferredItem<MachineUpgradeItem> CRYOSTEEL_BEARING_KIT = upgrade("cryosteel_bearing_kit", Kind.BEARING, 1, 0.42f, 0, false);
    /** Speed x1.25, stress x0.85. */
    public static final DeferredItem<MachineUpgradeItem> INVAR_STABILIZER = upgrade("invar_stabilizer", Kind.GEARSET, 1.25f, 0.85f, 0, false);
    /** Speed x1.5, stress x1.25. */
    public static final DeferredItem<MachineUpgradeItem> STEEL_GEARSET = upgrade("steel_gearset", Kind.GEARSET, 1.5f, 1.25f, 0, false);
    /** Speed x2, stress x1.25. */
    public static final DeferredItem<MachineUpgradeItem> HARDENED_GEARSET = upgrade("hardened_gearset", Kind.GEARSET, 2f, 1.25f, 0, false);
    /** Fortified Steel (between Hardened Steel and Titanium): speed x2.25, stress x1.20. */
    public static final DeferredItem<MachineUpgradeItem> FORTIFIED_GEARSET = upgrade("fortified_steel_gearset", Kind.GEARSET, 2.25f, 1.20f, 0, false);
    /** Speed x2.5, stress x1.15. */
    public static final DeferredItem<MachineUpgradeItem> TITANIUM_GEARSET = upgrade("titanium_gearset", Kind.GEARSET, 2.5f, 1.15f, 0, false);
    /** Carbon Steel (Industry IV, above Titanium): speed x2.75, stress x1.10. */
    public static final DeferredItem<MachineUpgradeItem> CARBON_GEARSET = upgrade("carbon_steel_gearset", Kind.GEARSET, 2.75f, 1.10f, 0, false);
    /** Cryosteel (above Carbon Steel): speed x3.25, stress x1.05. */
    public static final DeferredItem<MachineUpgradeItem> CRYOSTEEL_GEARSET = upgrade("cryosteel_gearset", Kind.GEARSET, 3.25f, 1.05f, 0, false);
    /** Superconducting windings in the drive (top of the gearset ladder): speed x3.75, stress x0.90. */
    public static final DeferredItem<MachineUpgradeItem> SUPERCONDUCTING_GEARSET = upgrade("superconducting_gearset", Kind.GEARSET, 3.75f, 0.90f, 0, false);
    /** Speed x3.0, stress x1.15. */
    public static final DeferredItem<MachineUpgradeItem> CARBIDE_CUTTING_TIP = upgrade("carbide_cutting_tip", Kind.GEARSET, 3.0f, 1.15f, 0, false);
    /** Pushes 16 items per 8 ticks. */
    public static final DeferredItem<MachineUpgradeItem> SPRING_LOADER = upgrade("spring_loader", Kind.LOADER, 1, 1, 16, false);
    /** Pushes 32 items per 8 ticks. */
    public static final DeferredItem<MachineUpgradeItem> SPRING_STEEL_LOADER = upgrade("spring_steel_loader", Kind.LOADER, 1, 1, 32, false);
    /** Pushes 64 and pulls 16 items per 8 ticks. */
    public static final DeferredItem<MachineUpgradeItem> ADVANCED_SPRING_LOADER = upgrade("advanced_spring_loader", Kind.LOADER, 1, 1, 64, true);

    /** Superconducting windings in the races (below Cryosteel): stress x0.36. */
    public static final DeferredItem<MachineUpgradeItem> SUPERCONDUCTING_BEARING_KIT = upgrade("superconducting_bearing_kit", Kind.BEARING, 1, 0.36f, 0, false);
    /** A Cryo-Treated saw blade cuts the machine's work: speed x3.5, stress x1.12 (Deep Freeze). */
    public static final DeferredItem<MachineUpgradeItem> CRYO_CUTTING_BLADE = upgrade("cryo_cutting_blade", Kind.GEARSET, 3.5f, 1.12f, 0, false);

    /** Cryo-Treated springs: pushes 128 and pulls 16 items per 8 ticks. */
    public static final DeferredItem<MachineUpgradeItem> CRYO_SPRING_LOADER = upgrade("cryo_spring_loader", Kind.LOADER, 1, 1, 128, true);

    /** Keeps the machine working for 100 ticks at its last speed when the shaft stops; refills after 200 ticks of running. */
    public static final DeferredItem<MachineUpgradeItem> FLYWHEEL_UPGRADE = upgrade("flywheel_upgrade", Kind.FLYWHEEL, 1, 1, 0, false);

    // Small Items chat 4 (`components/`): Servo Kits lower the minimum RPM, Governor Kits cap the speed progress is made at.
    /** Minimum RPM x0.5, stress x1.15. */
    public static final DeferredItem<MachineUpgradeItem> SERVO_KIT = servo("servo_kit", 0.5f, 1.15f);
    /** Minimum RPM x0.25, stress x1.10. */
    public static final DeferredItem<MachineUpgradeItem> PRECISION_SERVO_KIT = servo("precision_servo_kit", 0.25f, 1.10f);
    /** Progress capped at 64 RPM, stress x0.65. */
    public static final DeferredItem<MachineUpgradeItem> GOVERNOR_KIT = governor("governor_kit", 64, 0.65f);
    /** Progress capped at 128 RPM, stress x0.50. */
    public static final DeferredItem<MachineUpgradeItem> PRECISION_GOVERNOR_KIT = governor("precision_governor_kit", 128, 0.50f);

    /** Electrical Steel windings: speed x1.75, stress x0.90, but the machine needs twice its minimum RPM. */
    public static final DeferredItem<MachineUpgradeItem> MOTOR_COIL = CreateEvenMoreRecipes.ITEMS.registerItem("electrical_steel_motor_coil",
        props -> new MachineUpgradeItem(props.stacksTo(16), Kind.MOTOR, 1.75f, 0.90f, 0, false, 2f, 0));

    private MachineUpgrades() {}

    private static DeferredItem<MachineUpgradeItem> servo(String id, float minRpmFactor, float stress) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            props -> new MachineUpgradeItem(props.stacksTo(16), Kind.SERVO, 1, stress, 0, false, minRpmFactor, 0));
    }

    private static DeferredItem<MachineUpgradeItem> governor(String id, float cap, float stress) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            props -> new MachineUpgradeItem(props.stacksTo(16), Kind.GOVERNOR, 1, stress, 0, false, 1, cap));
    }

    private static DeferredItem<MachineUpgradeItem> upgrade(String id, Kind kind, float speed, float stress, int push, boolean pulls) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            props -> new MachineUpgradeItem(props.stacksTo(16), kind, speed, stress, push, pulls));
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, MachineUpgrades::onRightClickBlock);
    }

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(BRONZE_BEARING_KIT.toStack());
        items.add(BABBITT_BEARING_KIT.toStack());
        items.add(STEEL_BEARING_KIT.toStack());
        items.add(FORTIFIED_BEARING_KIT.toStack());
        items.add(TITANIUM_BEARING_KIT.toStack());
        items.add(CARBON_BEARING_KIT.toStack());
        items.add(CRYOSTEEL_BEARING_KIT.toStack());
        items.add(SUPERCONDUCTING_BEARING_KIT.toStack());
        items.add(INVAR_STABILIZER.toStack());
        items.add(STEEL_GEARSET.toStack());
        items.add(HARDENED_GEARSET.toStack());
        items.add(FORTIFIED_GEARSET.toStack());
        items.add(TITANIUM_GEARSET.toStack());
        items.add(CARBON_GEARSET.toStack());
        items.add(CRYOSTEEL_GEARSET.toStack());
        items.add(SUPERCONDUCTING_GEARSET.toStack());
        items.add(CARBIDE_CUTTING_TIP.toStack());
        items.add(CRYO_CUTTING_BLADE.toStack());
        items.add(SPRING_LOADER.toStack());
        items.add(SPRING_STEEL_LOADER.toStack());
        items.add(ADVANCED_SPRING_LOADER.toStack());
        items.add(CRYO_SPRING_LOADER.toStack());
        items.add(FLYWHEEL_UPGRADE.toStack());
        items.add(SERVO_KIT.toStack());
        items.add(PRECISION_SERVO_KIT.toStack());
        items.add(GOVERNOR_KIT.toStack());
        items.add(PRECISION_GOVERNOR_KIT.toStack());
        items.add(MOTOR_COIL.toStack());
        return items;
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isSpectator())
            return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
        if (!(be instanceof WorkshopMachineBlockEntity<?> machine))
            return;
        ItemStack stack = event.getItemStack();
        InteractionResult result = null;
        if (stack.getItem() instanceof MachineUpgradeItem item) {
            if (!player.isShiftKeyDown())
                result = tryFit(player, event.getHand(), machine, item, event.getFace());
        } else if (stack.isEmpty() && player.isShiftKeyDown() && event.getHand() == InteractionHand.MAIN_HAND
            && !machine.upgrades.isEmpty()) {
            result = tryRemove(player, machine);
        }
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    /** Fits the item in {@code hand} (server) and awards the advancement; the client just swings. */
    public static InteractionResult tryFit(Player player, InteractionHand hand, WorkshopMachineBlockEntity<?> machine,
                                           MachineUpgradeItem item, net.minecraft.core.Direction face) {
        if (player.level().isClientSide)
            return InteractionResult.SUCCESS;
        if ((item.kind() == MachineUpgradeItem.Kind.OILER || item.kind() == MachineUpgradeItem.Kind.MENDER)
            && !(machine instanceof SifterBlockEntity)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.upgrade.sifter_only"), true);
            return InteractionResult.FAIL;
        }
        if (!item.fits(machine.getBlockState().getBlock())) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.upgrade.other_machine"), true);
            return InteractionResult.FAIL;
        }
        MachineUpgradeState.Refusal refusal = machine.upgrades.check(item);
        if (refusal != null) {
            player.displayClientMessage(Component.translatable(refusal == MachineUpgradeState.Refusal.FULL
                ? "createevenmorerecipes.upgrade.full" : "createevenmorerecipes.upgrade.duplicate"), true);
            return InteractionResult.FAIL;
        }
        machine.upgrades.fit(item, face, player.getItemInHand(hand));
        if (!player.getAbilities().instabuild)
            player.getItemInHand(hand).shrink(1);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.upgrade.fitted", item.getDescription()), true);
        BlockPos pos = machine.getBlockPos();
        if (machine.getLevel() instanceof ServerLevel server)
            FanAdvancements.awardNear(server, pos.getCenter(), "hardware/machine_upgrade");
        return InteractionResult.SUCCESS;
    }

    /** Gives the last fitted upgrade back to the player. */
    public static InteractionResult tryRemove(Player player, WorkshopMachineBlockEntity<?> machine) {
        if (player.level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack back = machine.upgrades.removeLast();
        if (back.isEmpty())
            return InteractionResult.PASS;
        player.displayClientMessage(Component.translatable("createevenmorerecipes.upgrade.removed", back.getHoverName()), true);
        player.getInventory().placeItemBackInInventory(back);
        return InteractionResult.SUCCESS;
    }
}
