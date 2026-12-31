package com.more_recipes.even_more_recipes.postal.cart;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.postal.PostalMail;
import com.more_recipes.even_more_recipes.postal.menu.PackageMenu;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * The Parcel Cart (9 slots) and the Freight Cart (27 slots, Steel): minecart containers that carry packages only. Rides vanilla
 * rails. On an unpowered Cart Stop Rail the cart stops and the Cart Docks beside that rail work on it; when they are done (or the
 * hold ran out) the cart rolls on. Nothing here scans: docks are found once, when the cart arrives on the rail.
 */
public class PostalCartEntity extends AbstractMinecartContainer {

    public static final int PARCEL_SLOTS = 9;
    public static final int FREIGHT_SLOTS = 27;
    /** Ticks without dock work before the cart rolls on, and the longest a cart is held at all (30 s). */
    public static final int IDLE_RELEASE = 20;
    public static final int MAX_HOLD = 600;
    private static final double PUSH = 0.25;

    @Nullable
    private BlockPos heldAt;
    private boolean released;
    private long holdStart;
    private long lastTouch;
    private int docks;
    private Vec3 arrivalDir = Vec3.ZERO;

    public PostalCartEntity(EntityType<? extends PostalCartEntity> type, Level level) {
        super(type, level);
    }

    public PostalCartEntity(EntityType<? extends PostalCartEntity> type, Level level, double x, double y, double z) {
        super(type, x, y, z, level);
    }

    public boolean isFreight() {
        return getType() == PostalMail.FREIGHT_CART_ENTITY.get();
    }

    @Override
    public int getContainerSize() {
        return isFreight() ? FREIGHT_SLOTS : PARCEL_SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return PackageItem.isPackage(stack);
    }

    @Override
    public Type getMinecartType() {
        return Type.CHEST;
    }

    @Override
    protected Item getDropItem() {
        return isFreight() ? PostalMail.FREIGHT_CART.get() : PostalMail.PARCEL_CART.get();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return PostalMail.cartDisplayBlock(isFreight()).defaultBlockState();
    }

    @Override
    public int getDefaultDisplayOffset() {
        return 8;
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new PackageMenu(id, inventory, this);
    }

    @Override
    public void stopOpen(Player player) {
        level().gameEvent(GameEvent.CONTAINER_CLOSE, position(), GameEvent.Context.of(player));
    }

    /** The comparator under a held cart reads its fill level, so tell it when the contents change. */
    @Override
    public void setChanged() {
        if (heldAt != null && !level().isClientSide)
            level().updateNeighborsAt(heldAt, PostalMail.CART_STOP_RAIL.get());
    }

    /** Off the held rail: forget it (an integer compare per tick, only while held). */
    @Override
    public void tick() {
        super.tick();
        if (heldAt != null && (Mth.floor(getX()) != heldAt.getX() || Mth.floor(getZ()) != heldAt.getZ())) {
            heldAt = null;
            released = false;
            docks = 0;
        }
    }

    /** While rolling on after a release the cart ignores the rail's braking (and its pass hook). */
    @Override
    public boolean shouldDoRailFunctions() {
        return !released;
    }

    /** Called by the Cart Stop Rail every tick a cart passes it unpowered (server side). */
    public void onStopRail(BlockPos pos) {
        if (heldAt == null || !heldAt.equals(pos)) {
            heldAt = pos.immutable();
            released = false;
            holdStart = level().getGameTime();
            lastTouch = holdStart;
            Vec3 v = getDeltaMovement();
            arrivalDir = v.horizontalDistanceSqr() > 1.0E-6
                ? new Vec3(v.x, 0, v.z).normalize()
                : Vec3.atLowerCornerOf(getDirection().getNormal());
            docks = CartDockBlock.arrive(level(), pos, this);
            level().updateNeighborsAt(pos, PostalMail.CART_STOP_RAIL.get());
        }
        long now = level().getGameTime();
        if (now - holdStart > MAX_HOLD || (docks > 0 && now - lastTouch > IDLE_RELEASE))
            release();
    }

    private void release() {
        released = true;
        setDeltaMovement(arrivalDir.scale(PUSH));
    }

    public boolean isHeldAt(BlockPos pos) {
        return heldAt != null && !released && heldAt.equals(pos);
    }

    /** A dock moved a package: the cart stays. */
    public void dockTouch() {
        lastTouch = level().getGameTime();
    }

    /** First slot that takes a package, or -1. */
    public int firstEmptySlot() {
        for (int i = 0; i < getContainerSize(); i++)
            if (getItem(i).isEmpty())
                return i;
        return -1;
    }
}
