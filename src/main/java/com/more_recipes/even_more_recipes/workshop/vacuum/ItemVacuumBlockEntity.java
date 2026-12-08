package com.more_recipes.even_more_recipes.workshop.vacuum;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.quartz.ender.EnderLens;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Andesite / Brass / Galvanized Item Vacuum ({@link VacuumTier}): pulls dropped items and experience orbs towards
 * itself and keeps them in a buffer (9 slots, 18 for Galvanized) that funnels, chutes and arms can empty.
 * <p>
 * <b>Reach</b>: a SPHERE centred on the block. Its radius is linear in |RPM|: 2 blocks at 16 RPM up to 8 blocks at
 * 256 RPM (Galvanized: 3 up to 12; {@link VacuumTier#radiusFor}); below {@value #MIN_RPM} RPM it does nothing. Everything inside drifts towards the
 * block's centre (the velocity is set every tick) and is absorbed within {@link #ABSORB_RANGE} blocks of it. Items
 * with a pickup delay (a player's throw) and items that don't fit the buffer are left alone; the Brass and Galvanized
 * filter slot (any Create filter) limits which items count. A vacuum on a Sable sub-level works in world space: its centre is
 * projected out of the plot first.
 * <p>
 * <b>Speed</b>: the Andesite vacuum absorbs ONE item per tick (from the nearest stack in range) and one orb; the Brass
 * and Galvanized ones absorb whole stacks of up to {@link VacuumTier#perTick} item entities (and as many orbs) per tick.
 * <p>
 * <b>Experience</b>: orbs are turned into Create's Experience Nuggets ({@value #XP_PER_NUGGET} points each, as
 * Create's nugget gives when used); the 0-2 points left over are kept (saved) until the next orb completes a nugget.
 * Orbs are only taken while their nuggets fit the buffer. The filter does not apply to experience.
 */
public class ItemVacuumBlockEntity extends KineticBlockEntity {

    /** Buffer slots of the Andesite and Brass tiers ({@link VacuumTier#slots} has each tier's). */
    public static final int SLOTS = 9;
    /** Below this speed it does nothing. */
    public static final float MIN_RPM = VacuumTier.MIN_RPM;
    /** Items and orbs closer than this to the centre are absorbed. */
    public static final double ABSORB_RANGE = 1.1;
    /** At most this many entities are pulled (the nearest) each tick, so a pile of items can't lag the server. */
    private static final int MAX_PULLED = 64;
    /** Points of experience in one Nugget of Experience (Create's {@code ExperienceNuggetItem}: 3 per nugget). */
    public static final int XP_PER_NUGGET = 3;

    private static final ResourceLocation ADVANCEMENT =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "workshop/item_vacuum");

    public final ItemStackHandler buffer;

    private final IItemHandler extractOnly = new ExtractOnly();
    private final VacuumTier tier;
    /** Brass and Galvanized only (null for Andesite). */
    private @Nullable FilteringBehaviour filtering;
    /** Experience points not yet worth a nugget (0..2), or waiting for room in the buffer. */
    private int xp;
    private boolean syncPending;
    private boolean awarded;
    /** Quartz Q9: a fitted Ender Lens widens the reach by {@link EnderLens#EXTRA_RADIUS} blocks. */
    private boolean enderLens;
    /** Ticks to skip before the next scan: an empty scan backs off, so idle vacuums are cheap. */
    private int idle;

    public ItemVacuumBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, VacuumTier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.buffer = new ItemStackHandler(tier.slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                syncPending = true;
            }
        };
    }

    public VacuumTier tier() {
        return tier;
    }

    /** Pull radius in blocks at a speed (0 when too slow). */
    public double radiusFor(float rpm) {
        double radius = tier.radiusFor(rpm);
        // Quartz Q9: a fitted Ender Lens adds 2 blocks (only while the vacuum runs at all).
        return radius > 0 && enderLens ? radius + EnderLens.EXTRA_RADIUS : radius;
    }

    public boolean hasEnderLens() {
        return enderLens;
    }

    /** Fits the Ender Lens (server); false if one is already fitted. */
    public boolean fitEnderLens() {
        if (enderLens)
            return false;
        enderLens = true;
        setChanged();
        notifyUpdate();
        return true;
    }

    public IItemHandler handler() {
        return extractOnly;
    }

    public int storedXp() {
        return xp;
    }

    /** The filter slot (null for Andesite). */
    public @Nullable FilteringBehaviour filtering() {
        return filtering;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Runs inside Create's constructor, so the tier isn't set yet: ask the block.
        if (getBlockState().getBlock() instanceof ItemVacuumBlock block && block.tier().filter) {
            filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP));
            behaviours.add(filtering);
        }
        super.addBehaviours(behaviours);
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (syncPending && level.getGameTime() % 5 == 0) {
            syncPending = false;
            sendData();
        }
        double radius = radiusFor(getSpeed());
        if (radius == 0)
            return;
        // A full buffer only looks again now and then.
        if (isFull() && level.getGameTime() % 20 != 0)
            return;
        if (idle > 0) {
            idle--;
            return;
        }
        vacuum(radius);
    }

    private boolean isFull() {
        for (int slot = 0; slot < buffer.getSlots(); slot++) {
            ItemStack stack = buffer.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getCount() < buffer.getSlotLimit(slot) && stack.getCount() < stack.getMaxStackSize())
                return false;
        }
        return true;
    }

    private void vacuum(double radius) {
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        // Entities live in world space; on a Sable sub-level the block's own coordinates are in a far-away plot.
        Vec3 world = SableCompanion.INSTANCE.projectOutOfSubLevel(level, centre);
        AABB box = new AABB(world, world).inflate(radius);
        double radiusSqr = radius * radius;
        float rpm = Math.abs(getSpeed());

        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box, item -> wants(item)
            && SableCompat.distanceSqr(level, centre, item.position()) <= radiusSqr);
        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, box, orb -> orb.isAlive() && canTakeXp(orb.getValue())
            && SableCompat.distanceSqr(level, centre, orb.position()) <= radiusSqr);
        if (items.isEmpty() && orbs.isEmpty()) {
            idle = 3;
            return;
        }

        boolean absorbedAny = false;
        int budget = tier.perTick;
        List<Entity> pulled = new ArrayList<>();
        items.sort(Comparator.comparingDouble(item -> item.position().distanceToSqr(world)));
        for (ItemEntity item : items) {
            if (budget > 0 && item.position().distanceToSqr(world) <= ABSORB_RANGE * ABSORB_RANGE && absorb(item, tier.perAbsorb)) {
                budget--;
                absorbedAny = true;
                if (item.isAlive())
                    pulled.add(item);
            } else {
                pulled.add(item);
            }
        }
        budget = tier.perTick;
        orbs.sort(Comparator.comparingDouble(orb -> orb.position().distanceToSqr(world)));
        for (ExperienceOrb orb : orbs) {
            if (budget > 0 && orb.position().distanceToSqr(world) <= ABSORB_RANGE * ABSORB_RANGE && canTakeXp(orb.getValue())) {
                xp += orb.getValue();
                orb.discard();
                settleXp();
                budget--;
                absorbedAny = true;
            } else {
                pulled.add(orb);
            }
        }

        double strength = 0.08 + 0.22 * Math.min(1, rpm / 256);
        for (int i = 0; i < Math.min(pulled.size(), MAX_PULLED); i++)
            pull(pulled.get(i), world, strength);

        if (absorbedAny) {
            if (level.getGameTime() % 3 == 0)
                level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.12f,
                    0.8f + level.random.nextFloat() * 0.6f);
            award();
        }
    }

    /** An item entity this vacuum would take: no pickup delay, passes the filter, and some of it fits. */
    private boolean wants(ItemEntity item) {
        if (!item.isAlive() || item.hasPickUpDelay() || item.getPersistentData().contains("PreventRemoteMovement"))
            return false;
        ItemStack stack = item.getItem();
        if (stack.isEmpty() || filtering != null && !filtering.test(stack))
            return false;
        return ItemHandlerHelper.insertItemStacked(buffer, stack.copyWithCount(1), true).isEmpty();
    }

    /** Moves up to {@code max} items of the entity into the buffer; false if nothing moved. */
    private boolean absorb(ItemEntity item, int max) {
        ItemStack stack = item.getItem();
        int attempt = Math.min(max, stack.getCount());
        ItemStack left = ItemHandlerHelper.insertItemStacked(buffer, stack.copyWithCount(attempt), false);
        int moved = attempt - left.getCount();
        if (moved <= 0)
            return false;
        if (moved >= stack.getCount())
            item.discard();
        else
            item.setItem(stack.copyWithCount(stack.getCount() - moved));
        return true;
    }

    private static void pull(Entity entity, Vec3 target, double strength) {
        Vec3 delta = target.subtract(entity.position().add(0, entity.getBbHeight() / 2, 0));
        double distance = delta.length();
        if (distance < 1.0E-3)
            return;
        // Gentler right at the block, so entities don't jitter against it.
        double scale = strength * Math.min(1, 0.25 + distance / 2);
        entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5).add(delta.scale(scale / distance)));
        entity.hurtMarked = true;
    }

    // ---- Experience ---------------------------------------------------------------------------------------------

    /** Whether the nuggets of the stored points plus {@code value} points fit the buffer. */
    private boolean canTakeXp(int value) {
        int nuggets = (xp + value) / XP_PER_NUGGET;
        if (nuggets == 0)
            return true;
        return ItemHandlerHelper.insertItemStacked(buffer, new ItemStack(AllItems.EXP_NUGGET.get(), nuggets), true).isEmpty();
    }

    /** Turns stored points into nuggets as far as the buffer has room. */
    private void settleXp() {
        int nuggets = xp / XP_PER_NUGGET;
        if (nuggets == 0)
            return;
        ItemStack left = ItemHandlerHelper.insertItemStacked(buffer, new ItemStack(AllItems.EXP_NUGGET.get(), nuggets), false);
        xp -= (nuggets - left.getCount()) * XP_PER_NUGGET;
        syncPending = true;
        setChanged();
    }

    // ---- Awards -------------------------------------------------------------------------------------------------

    /** The first collected item or orb: awards players within 16 blocks (measured through Sable). */
    private void award() {
        if (awarded || !(level instanceof ServerLevel server))
            return;
        awarded = true;
        AdvancementHolder advancement = server.getServer().getAdvancements().get(ADVANCEMENT);
        if (advancement == null)
            return;
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        for (ServerPlayer player : server.players()) {
            if (player.isSpectator() || SableCompat.distanceSqr(server, centre, player.position()) > 16 * 16)
                continue;
            if (!player.getAdvancements().getOrStartProgress(advancement).isDone())
                player.getAdvancements().award(advancement, "done");
        }
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Glyphs drift in from the edge of the reach and are sucked into the block. */
    private void clientTick() {
        double radius = radiusFor(getSpeed());
        if (radius == 0 || level == null)
            return;
        RandomSource random = level.random;
        int count = 1 + (int) (Math.abs(getSpeed()) / 96);
        for (int i = 0; i < count; i++) {
            // A random point inside the sphere; the particle starts there and converges on the centre.
            double dx = random.nextGaussian(), dy = random.nextGaussian(), dz = random.nextGaussian();
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length < 1.0E-3)
                continue;
            double reach = radius * (0.35 + 0.65 * random.nextDouble());
            level.addParticle(ParticleTypes.ENCHANT, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, dx / length * reach, dy / length * reach, dz / length * reach);
        }
    }

    // ---- Inventory ----------------------------------------------------------------------------------------------

    /** An empty-handed click: the whole buffer goes to the player. */
    public void giveBuffer(Player player) {
        for (int slot = 0; slot < buffer.getSlots(); slot++) {
            ItemStack stack = buffer.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            player.getInventory().placeItemBackInInventory(stack.copy());
            buffer.setStackInSlot(slot, ItemStack.EMPTY);
        }
        settleXp();
        notifyUpdate();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, buffer);
        if (enderLens && level != null)
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, EnderLens.stack());
        if (xp > 0 && level instanceof ServerLevel server)
            ExperienceOrb.award(server, Vec3.atCenterOf(worldPosition), xp);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Buffer", buffer.serializeNBT(registries));
        compound.putInt("Xp", xp);
        if (enderLens)
            compound.putBoolean("EnderLens", true);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        buffer.deserializeNBT(registries, compound.getCompound("Buffer"));
        xp = compound.getInt("Xp");
        enderLens = compound.getBoolean("EnderLens");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        double radius = radiusFor(getSpeed());
        if (radius > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.workshop.vacuum.radius",
                String.format("%.1f", radius)), ChatFormatting.GREEN));
        else
            tooltip.add(line(Component.translatable("createevenmorerecipes.workshop.vacuum.too_slow", (int) MIN_RPM),
                ChatFormatting.GOLD));
        int used = 0;
        int slots = buffer.getSlots();
        for (int slot = 0; slot < slots; slot++)
            if (!buffer.getStackInSlot(slot).isEmpty())
                used++;
        tooltip.add(line(Component.translatable("createevenmorerecipes.workshop.vacuum.buffer", used, slots),
            used == slots ? ChatFormatting.RED : ChatFormatting.GRAY));
        if (enderLens)
            tooltip.add(line(Component.translatable("createevenmorerecipes.quartz.ender.lens.goggles", EnderLens.EXTRA_RADIUS),
                ChatFormatting.DARK_AQUA));
        if (xp > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.workshop.vacuum.xp", xp), ChatFormatting.DARK_GREEN));
        if (filtering != null && !filtering.getFilter().isEmpty())
            tooltip.add(line(Component.translatable("createevenmorerecipes.workshop.vacuum.filter",
                filtering.getFilter().getHoverName()), ChatFormatting.DARK_GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    /** The buffer as seen from outside: take only. */
    private class ExtractOnly implements IItemHandler {

        @Override
        public int getSlots() {
            return buffer.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return buffer.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack out = buffer.extractItem(slot, amount, simulate);
            if (!simulate && !out.isEmpty() && xp >= XP_PER_NUGGET)
                settleXp();
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return buffer.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
