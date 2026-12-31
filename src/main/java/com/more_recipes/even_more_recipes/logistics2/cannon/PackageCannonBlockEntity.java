package com.more_recipes.even_more_recipes.logistics2.cannon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A Package Cannon: a mortar turned by a shaft from below. Packages loaded from its sides are fired, one per reload
 * ({@link CannonTier#reloadTicks}: 10 ticks at 256 RPM), at the nearest Landing Net in range whose address matches (else
 * the nearest fallback net), if the arc to it is clear of blocks. Redstone holds fire.
 * <p>
 * No entity flies: the shot is a saved record that lands after the arc's flight time, and clients draw it from one
 * packet ({@link CannonPackets}). A shot whose net is in an unloaded chunk waits in the air until it loads, one at a
 * full net waits until there is room, one whose net was broken drops where the net stood. Nothing is ever lost:
 * breaking the cannon drops its load and the shots still in the air.
 */
public class PackageCannonBlockEntity extends KineticBlockEntity {

    /** Ticks before a waiting shot tries its net again. */
    public static final int RETRY = 20;
    /** Ticks a line-of-sight result is kept (shorter when a sub-level is involved: it moves). */
    private static final int SIGHT_CACHE = 100;
    private static final int SIGHT_CACHE_MOVING = 10;

    public enum Status { IDLE, NO_POWER, HOLDING, NO_TARGET, BLOCKED, FULL, FIRING }

    private final CannonTier tier;
    private final Loader loader;
    private final List<Shot> shots = new ArrayList<>();
    private final Map<BlockPos, Sight> sight = new HashMap<>();
    private int cooldown;
    private long fired;
    private String lastAddress = "";
    private Status status = Status.IDLE;
    private int clientShots;

    private static final class Shot {
        final long id;
        final ItemStack stack;
        final BlockPos target;
        int left;

        Shot(long id, ItemStack stack, BlockPos target, int left) {
            this.id = id;
            this.stack = stack;
            this.target = target;
            this.left = left;
        }
    }

    private record Sight(boolean clear, long until) {}

    public PackageCannonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, CannonTier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.loader = new Loader(tier.slots);
    }

    public CannonTier tier() {
        return tier;
    }

    /** The item handler on its sides: insert-only, packages only (Cargo Crates for the Heavy one too). */
    public IItemHandler loader() {
        return loader;
    }

    public long fired() {
        return fired;
    }

    public String lastAddress() {
        return lastAddress;
    }

    boolean canLoad(ItemStack stack) {
        return PackageItem.isPackage(stack) && !CargoCrates.isFreight(stack) && (tier.crates || !CargoCrates.isCrate(stack));
    }

    int loaded() {
        int n = 0;
        for (int i = 0; i < loader.getSlots(); i++)
            if (!loader.getStackInSlot(i).isEmpty())
                n++;
        return n;
    }

    int comparatorOutput() {
        int n = loaded();
        return n == 0 ? 0 : Math.max(1, n * 15 / tier.slots);
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (!shots.isEmpty())
            advanceShots();
        if (getSpeed() == 0) {
            setStatus(Status.NO_POWER);
            return;
        }
        if (--cooldown > 0)
            return;
        cooldown = CannonTier.reloadTicks(getSpeed());
        if (level.hasNeighborSignal(worldPosition)) {
            setStatus(Status.HOLDING);
            return;
        }
        if (loaded() == 0) {
            setStatus(Status.IDLE);
            return;
        }
        if (shots.size() >= tier.maxInFlight) {
            setStatus(Status.FULL);
            return;
        }
        fire();
    }

    private void advanceShots() {
        boolean changed = false;
        for (Iterator<Shot> it = shots.iterator(); it.hasNext();) {
            Shot shot = it.next();
            if (--shot.left > 0)
                continue;
            if (land(shot)) {
                it.remove();
                changed = true;
            } else {
                shot.left = RETRY;
            }
        }
        if (changed) {
            setChanged();
            syncShots();
        }
    }

    /** True when the shot is done with (caught, or dropped where its net was). */
    private boolean land(Shot shot) {
        if (!level.isLoaded(shot.target))
            return false;
        BlockEntity be = level.getBlockEntity(shot.target);
        if (be instanceof LandingNetBlockEntity net && !net.isRemoved()) {
            if (!net.receive(shot.stack))
                return false;
            net.expect(-1);
            return true;
        }
        Containers.dropItemStack(level, shot.target.getX() + 0.5, shot.target.getY() + 0.5, shot.target.getZ() + 0.5, shot.stack);
        return true;
    }

    private void fire() {
        Vec3 muzzle = muzzle();
        boolean anyBlocked = false;
        for (int slot = 0; slot < loader.getSlots(); slot++) {
            ItemStack stack = loader.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            Aim aim = aim(stack, muzzle);
            if (aim.net == null) {
                anyBlocked |= aim.blocked;
                continue;
            }
            ItemStack taken = loader.take(slot);
            launch(taken, aim.net, muzzle);
            setStatus(Status.FIRING);
            return;
        }
        setStatus(anyBlocked ? Status.BLOCKED : Status.NO_TARGET);
    }

    private void launch(ItemStack stack, LandingNetBlockEntity net, Vec3 muzzle) {
        CannonArc arc = CannonArc.between(muzzle, net.target());
        int ticks = arc.ticks(tier.speed);
        long id = level.getRandom().nextLong();
        shots.add(new Shot(id, stack, net.getBlockPos(), ticks));
        net.expect(1);
        fired++;
        lastAddress = PackageItem.getAddress(stack);
        setChanged();
        syncShots();
        ServerLevel server = (ServerLevel) level;
        CannonPackets.sendShot(server, worldPosition, net.getBlockPos(), new CannonPackets.Shot(id, stack, arc.from(), arc.to(),
            (float) arc.height(), ticks));
        server.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 1f, 0.6f);
        Vec3 local = localMuzzle();
        server.sendParticles(ParticleTypes.POOF, local.x, local.y, local.z, 6, 0.15, 0.1, 0.15, 0.02);
    }

    private void setStatus(Status next) {
        if (status != next) {
            status = next;
            sendData();
        }
    }

    private void syncShots() {
        if (clientShots != shots.size()) {
            clientShots = shots.size();
            sendData();
        }
    }

    // ---- Aiming -------------------------------------------------------------------------------------------------

    private record Aim(@Nullable LandingNetBlockEntity net, boolean blocked) {}

    private Vec3 localMuzzle() {
        return new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5);
    }

    /** The muzzle as a global point (moved out of a Sable sub-level's plot when the cannon is on one). */
    private Vec3 muzzle() {
        return SableCompat.toGlobal(level, worldPosition, localMuzzle());
    }

    /** The net to fire {@code stack} at: addressed nets first, then fallback ones, nearest first, clear arc only. */
    private Aim aim(ItemStack stack, Vec3 muzzle) {
        double rangeSqr = (double) tier.range * tier.range;
        List<LandingNetBlockEntity> addressed = new ArrayList<>();
        List<LandingNetBlockEntity> fallback = new ArrayList<>();
        Map<LandingNetBlockEntity, Double> distance = new HashMap<>();
        for (LandingNetBlockEntity net : LandingNets.in(level)) {
            if (!net.accepts(stack))
                continue;
            double d = net.target().distanceToSqr(muzzle);
            if (d > rangeSqr || d < 4)
                continue;
            distance.put(net, d);
            (net.isFallback() ? fallback : addressed).add(net);
        }
        boolean blocked = false;
        for (List<LandingNetBlockEntity> group : List.of(addressed, fallback)) {
            group.sort((a, b) -> Double.compare(distance.get(a), distance.get(b)));
            for (LandingNetBlockEntity net : group) {
                if (clearTo(net, muzzle))
                    return new Aim(net, false);
                blocked = true;
            }
            if (!group.isEmpty() && group == addressed && blocked) {
                // An addressed net that is blocked still beats a fallback one: wait for the way to clear.
                return new Aim(null, true);
            }
        }
        return new Aim(null, blocked);
    }

    private boolean clearTo(LandingNetBlockEntity net, Vec3 muzzle) {
        long now = level.getGameTime();
        Sight cached = sight.get(net.getBlockPos());
        if (cached != null && cached.until() > now)
            return cached.clear();
        boolean clear = CannonArc.between(muzzle, net.target()).firstBlock(level, net.getBlockPos()) == null;
        boolean moving = SableCompat.onSubLevel(level, worldPosition) || SableCompat.onSubLevel(level, net.getBlockPos());
        if (sight.size() > 64)
            sight.clear();
        sight.put(net.getBlockPos(), new Sight(clear, now + (moving ? SIGHT_CACHE_MOVING : SIGHT_CACHE)));
        return clear;
    }

    /**
     * A wrench click: shows the arc to every Landing Net in range to that player, green where it is clear and red up to
     * the block in the way, and says how many are clear.
     */
    void showArcs(ServerPlayer player) {
        ServerLevel server = (ServerLevel) level;
        Vec3 muzzle = muzzle();
        double rangeSqr = (double) tier.range * tier.range;
        int total = 0, clear = 0;
        DustParticleOptions green = new DustParticleOptions(new Vector3f(0.35f, 1f, 0.45f), 1f);
        DustParticleOptions red = new DustParticleOptions(new Vector3f(1f, 0.25f, 0.2f), 1f);
        for (LandingNetBlockEntity net : LandingNets.in(level)) {
            if (net.isRemoved() || net.target().distanceToSqr(muzzle) > rangeSqr)
                continue;
            total++;
            CannonArc arc = CannonArc.between(muzzle, net.target());
            Vec3 block = arc.firstBlock(level, net.getBlockPos());
            if (block == null)
                clear++;
            sight.remove(net.getBlockPos());
            for (Vec3 p : arc.points(0.75, block))
                server.sendParticles(player, block == null ? green : red, true, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        player.displayClientMessage(Component.translatable("createevenmorerecipes.package_cannon.arcs", total, clear, tier.range)
            .withStyle(total == 0 ? ChatFormatting.GOLD : ChatFormatting.GREEN), true);
    }

    // ---- Breaking, saving, goggles ------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        if (level == null || level.isClientSide)
            return;
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 0.5, z = worldPosition.getZ() + 0.5;
        for (int i = 0; i < loader.getSlots(); i++)
            Containers.dropItemStack(level, x, y, z, loader.take(i));
        for (Shot shot : shots) {
            if (level.getBlockEntity(shot.target) instanceof LandingNetBlockEntity net)
                net.expect(-1);
            Containers.dropItemStack(level, x, y, z, shot.stack);
        }
        shots.clear();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Fired", fired);
        tag.putString("LastAddress", lastAddress);
        tag.putInt("Status", status.ordinal());
        if (clientPacket) {
            tag.putInt("Shots", shots.size());
            tag.putInt("Loaded", loaded());
            return;
        }
        tag.put("Loader", loader.serializeNBT(registries));
        tag.putInt("Cooldown", cooldown);
        if (!shots.isEmpty()) {
            ListTag list = new ListTag();
            for (Shot shot : shots) {
                CompoundTag entry = new CompoundTag();
                entry.putLong("Id", shot.id);
                entry.put("Stack", shot.stack.save(registries));
                entry.putLong("Target", shot.target.asLong());
                entry.putInt("Left", shot.left);
                list.add(entry);
            }
            tag.put("InFlight", list);
        }
    }

    private int clientLoaded;

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        fired = tag.getLong("Fired");
        lastAddress = tag.getString("LastAddress");
        status = Status.values()[Math.clamp(tag.getInt("Status"), 0, Status.values().length - 1)];
        if (clientPacket) {
            clientShots = tag.getInt("Shots");
            clientLoaded = tag.getInt("Loaded");
            return;
        }
        if (tag.contains("Loader"))
            loader.deserializeNBT(registries, tag.getCompound("Loader"));
        cooldown = tag.getInt("Cooldown");
        shots.clear();
        for (Tag t : tag.getList("InFlight", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            ItemStack stack = ItemStack.parseOptional(registries, entry.getCompound("Stack"));
            if (!stack.isEmpty())
                shots.add(new Shot(entry.getLong("Id"), stack, BlockPos.of(entry.getLong("Target")), Math.max(1, entry.getInt("Left"))));
        }
        clientShots = shots.size();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.package_cannon.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "status." + status.name().toLowerCase()))
            .withStyle(status == Status.FIRING || status == Status.IDLE ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "range", tier.range,
            String.format("%.1f", CannonTier.reloadTicks(getSpeed()) / 20f))).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "loaded", clientLoaded, tier.slots,
            clientShots, tier.maxInFlight)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "fired", fired)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    /** Insert-only from outside; the cannon itself takes with {@link #take}. One package per slot. */
    private final class Loader extends ItemStackHandler {
        Loader(int slots) {
            super(slots);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return canLoad(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        ItemStack take(int slot) {
            ItemStack stack = getStackInSlot(slot);
            setStackInSlot(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }
}
