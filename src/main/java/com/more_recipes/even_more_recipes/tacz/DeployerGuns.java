package com.more_recipes.even_more_recipes.tacz;

import java.util.Map;
import java.util.WeakHashMap;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.entity.shooter.LivingEntityBolt;
import com.tacz.guns.entity.shooter.LivingEntityDrawGun;
import com.tacz.guns.entity.shooter.LivingEntityHeat;
import com.tacz.guns.entity.shooter.LivingEntityShoot;
import com.tacz.guns.entity.shooter.ShooterDataHolder;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Deployers that hold a TaCZ gun. In "use" mode each Deployer cycle fires one shot in the direction it faces
 * (DeployerHandlerMixin). The Deployer keeps ammo for its gun in its fake player's inventory instead of
 * ejecting it as overflow (DeployerBlockEntityMixin), funnels can feed that ammo in (DeployerItemHandlerMixin),
 * and an empty magazine is refilled from it.
 *
 * TaCZ updates bolt and heat state in LivingEntity.tick, which Create never runs for its fake player, so
 * {@link #tick} does those updates from the Deployer's tick. TaCZ keeps the state in the shooter's data holder,
 * so its helper classes can be rebuilt around it.
 */
public final class DeployerGuns {

    /** Ammo a gun Deployer keeps besides its magazine, in stacks. */
    public static final int KEPT_AMMO_STACKS = 2;

    /** The gun stack each fake player last drew; TaCZ needs a draw before the first shot. */
    private static final Map<Player, ItemStack> DRAWN = new WeakHashMap<>();

    public static boolean holdsGun(Player player) {
        return IGun.getIGunOrNull(player.getMainHandItem()) != null;
    }

    /** Server tick of a Deployer: draw a newly held gun, and run TaCZ's bolt and heat updates. */
    public static void tick(Player player) {
        ItemStack gun = player.getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null) {
            DRAWN.remove(player);
            return;
        }
        IGunOperator operator = IGunOperator.fromLivingEntity(player);
        drawIfNeeded(player, operator, gun);
        ShooterDataHolder data = operator.getDataHolder();
        LivingEntityDrawGun draw = new LivingEntityDrawGun(player, data);
        LivingEntityShoot shoot = new LivingEntityShoot(player, data, draw);
        new LivingEntityBolt(data, player, draw, shoot).tickBolt();
        new LivingEntityHeat(player, data).tickHeat();
    }

    private static void drawIfNeeded(Player player, IGunOperator operator, ItemStack gun) {
        if (DRAWN.get(player) == gun)
            return;
        operator.draw(player::getMainHandItem);
        DRAWN.put(player, gun);
    }

    /**
     * A use-mode Deployer cycle with a gun: fire once from {@code muzzle} along the fake player's rotation (Create
     * has set it to the Deployer's facing). Out of ammo: refill the magazine from kept ammo, fire next cycle.
     */
    public static void fire(Player player, Vec3 muzzle) {
        ItemStack gun = player.getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null)
            return;
        player.setPos(muzzle.x, muzzle.y, muzzle.z);
        IGunOperator operator = IGunOperator.fromLivingEntity(player);
        drawIfNeeded(player, operator, gun);
        ShootResult result = operator.shoot(player::getXRot, player::getYRot);
        if (result == ShootResult.NO_AMMO)
            refill(player, gun);
        else if (result == ShootResult.NEED_BOLT)
            operator.bolt();
    }

    /** Tops up the gun's magazine from ammo in the fake player's inventory. */
    private static void refill(Player player, ItemStack gun) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack == gun || stack.isEmpty())
                continue;
            AmmoLoading.load(gun, stack, false);
            if (stack.isEmpty())
                inventory.setItem(slot, ItemStack.EMPTY);
        }
    }

    /** True if the item is ammo for the gun the player holds (so the Deployer keeps it). */
    public static boolean isAmmoForHeldGun(Player player, ItemStack stack) {
        ItemStack gun = player.getMainHandItem();
        if (stack.isEmpty() || stack == gun || IGun.getIGunOrNull(gun) == null)
            return false;
        IAmmo ammo = IAmmo.getIAmmoOrNull(stack);
        return ammo != null && ammo.isAmmoOfGun(gun, stack);
    }

    /** Puts ammo for the held gun into the fake player's inventory, up to KEPT_AMMO_STACKS stacks. Returns the rest. */
    public static ItemStack insertAmmo(Player player, ItemStack stack, boolean simulate) {
        Inventory inventory = player.getInventory();
        int kept = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++)
            if (isAmmoForHeldGun(player, inventory.getItem(slot)))
                kept += inventory.getItem(slot).getCount();
        int room = Math.max(0, KEPT_AMMO_STACKS * stack.getMaxStackSize() - kept);
        int toInsert = Math.min(room, stack.getCount());
        if (toInsert <= 0)
            return stack;

        ItemStack remaining = stack.copyWithCount(toInsert);
        for (int slot = 0; slot < inventory.getContainerSize() && !remaining.isEmpty(); slot++) {
            if (slot == inventory.selected)
                continue;
            ItemStack existing = inventory.getItem(slot);
            if (existing.isEmpty()) {
                int moved = Math.min(remaining.getCount(), remaining.getMaxStackSize());
                if (!simulate)
                    inventory.setItem(slot, remaining.copyWithCount(moved));
                remaining.shrink(moved);
            } else if (ItemStack.isSameItemSameComponents(existing, remaining)) {
                int moved = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
                if (moved <= 0)
                    continue;
                if (!simulate)
                    existing.grow(moved);
                remaining.shrink(moved);
            }
        }
        int inserted = toInsert - remaining.getCount();
        return stack.copyWithCount(stack.getCount() - inserted);
    }

    private DeployerGuns() {}
}
