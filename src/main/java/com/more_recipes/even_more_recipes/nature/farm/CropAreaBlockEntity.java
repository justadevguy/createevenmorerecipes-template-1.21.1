package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Shared base of the Crop Harvester and Crop Planter: a kinetic block entity that, every {@link #interval()} ticks, scans a
 * square area around itself (its own layer and the two below, so farmland under crops is reached) and does up to
 * {@link #actionsPerPass()} jobs there ({@link #pass}).
 * <p>
 * <b>Reach</b>: radius {@code clamp(2 + |rpm| / 32, 2, cap)}: base cap 5 (11 x 11), Compressed cap 7 (15 x 15). Below
 * {@value #MIN_RPM} RPM it does nothing. <b>Speed</b>: base 4 jobs every 40 ticks, Compressed 16 every 20 (8x, matching its
 * 8x stress). Nine item slots: the Harvester's output buffer or the Planter's seed store (see subclasses).
 * <b>Supercompressed</b> (a block registered by {@link WorkshopMachines#registerSuper}): a pass every {@value #SUPER_INTERVAL}
 * ticks (1.5x faster), 32 jobs per pass (2x), 18 slots (2x); the reach stays that of the Compressed machine.
 */
public abstract class CropAreaBlockEntity extends KineticBlockEntity {

    /** Stress per RPM; the Compressed machines have 8x. */
    public static final double STRESS_IMPACT = 4;
    public static final float MIN_RPM = 8;
    public static final int DEPTH = 2;
    public static final int BASE_CAP = 5, COMPRESSED_CAP = 7;
    public static final int BASE_INTERVAL = 40, COMPRESSED_INTERVAL = 20, SUPER_INTERVAL = 13;
    public static final int BASE_ACTIONS = 4, COMPRESSED_ACTIONS = 16;
    public static final int SLOTS = 9;

    protected final boolean compressed;
    /** NONE, COMPRESSED, or SUPER for a Supercompressed block. */
    protected final CompressionTier tier;
    protected final ItemStackHandler inventory;
    private int cooldown;
    /** Fraction of a job left over by the Fertile multiplier. */
    private float workCarry;

    protected CropAreaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.tier = WorkshopMachines.tierOf(compressed, state);
        this.inventory = new ItemStackHandler(tier.slots(SLOTS)) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return acceptsItem(stack);
            }
        };
        this.cooldown = interval();
    }

    public int interval() {
        return tier == CompressionTier.SUPER ? SUPER_INTERVAL : compressed ? COMPRESSED_INTERVAL : BASE_INTERVAL;
    }

    public int actionsPerPass() {
        return compressed ? tier.batch(COMPRESSED_ACTIONS) : BASE_ACTIONS;
    }

    /** Radius in blocks for the current speed, 0 when too slow. */
    public int radius() {
        float rpm = Math.abs(getSpeed());
        if (rpm < MIN_RPM)
            return 0;
        return Mth.clamp(Mth.floor(2 + rpm / 32), 2, compressed ? compressedCap() : baseCap());
    }

    /** Items stored in the nine slots (the Display Source reads this). */
    public int storedItems() {
        int count = 0;
        for (int i = 0; i < inventory.getSlots(); i++)
            count += inventory.getStackInSlot(i).getCount();
        return count;
    }

    /** Radius caps (base / Compressed); the Irrigation Pump reaches further. */
    protected int baseCap() {
        return BASE_CAP;
    }

    protected int compressedCap() {
        return COMPRESSED_CAP;
    }

    /** Whether the item may be inserted into {@link #inventory} (by hand, funnels, arms). */
    protected abstract boolean acceptsItem(ItemStack stack);

    /** One pass over the area: do up to {@code actions} jobs. */
    protected abstract void pass(ServerLevel level, int radius, int actions);

    /** The fluid handler other blocks see (the Milker's tank), null for the others. */
    public net.neoforged.neoforge.fluids.capability.IFluidHandler fluidHandler() {
        return null;
    }

    /**
     * Entities of {@code type} within reach: a box of the radius horizontally and 3 blocks up and down, measured in world
     * space (the machine is projected out of a Sable sub-level, distances go through {@code SableCompat}).
     */
    /** Whether this farming machine works animals (Liquid Experience boosts these, Liquid Light the others). */
    public boolean isAnimalMachine() {
        return false;
    }

    protected <T extends net.minecraft.world.entity.Entity> List<T> entitiesInReach(ServerLevel server, int radius, Class<T> type) {
        net.minecraft.world.phys.Vec3 centre = net.minecraft.world.phys.Vec3.atCenterOf(worldPosition);
        net.minecraft.world.phys.Vec3 world = dev.ryanhcode.sable.companion.SableCompanion.INSTANCE.projectOutOfSubLevel(server, centre);
        double reach = radius + 0.5;
        double limit = 2 * reach * reach + 9;
        return server.getEntitiesOfClass(type, new net.minecraft.world.phys.AABB(world, world).inflate(reach, 3, reach),
            e -> e.isAlive() && com.more_recipes.even_more_recipes.compat.sable.SableCompat.distanceSqr(server, centre, e.position()) <= limit);
    }

    /** Per-animal cooldown kept in the entity's persistent data: true (and re-armed for {@code ticks}) when it has run out. */
    protected static boolean cooldownOver(net.minecraft.world.entity.Entity entity, String key, long now, int ticks) {
        net.minecraft.nbt.CompoundTag data = entity.getPersistentData();
        if (data.getLong(key) > now)
            return false;
        data.putLong(key, now + ticks);
        return true;
    }

    /** The item handler other blocks see: the Harvester lets items out, the Planter lets seeds in. */
    public abstract IItemHandler handler();

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --cooldown > 0)
            return;
        cooldown = interval();
        int radius = radius();
        if (radius > 0 && level instanceof ServerLevel server) {
            // Fertile channel (Maintenance): more jobs per pass; the fraction carries over to the next pass.
            float exact = actionsPerPass() * com.more_recipes.even_more_recipes.maintenance.MachineBuffs.workFactor(this) + workCarry;
            int actions = Mth.floor(exact);
            workCarry = exact - actions;
            pass(server, radius, actions);
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null)
            for (int i = 0; i < inventory.getSlots(); i++)
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, inventory.getStackInSlot(i));
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Inventory", inventory.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tier.addGoggleLine(tooltip);
        int radius = radius();
        if (radius > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.radius", radius, radius * 2 + 1),
                ChatFormatting.GREEN));
        else
            tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.too_slow", (int) MIN_RPM),
                ChatFormatting.GOLD));
        tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.rate", actionsPerPass(), interval()),
            ChatFormatting.GRAY));
        extraGoggleLines(tooltip);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    protected void extraGoggleLines(List<Component> tooltip) {}

    protected static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    /** A view of an {@link ItemStackHandler} that only allows insertion and/or extraction. */
    protected static IItemHandler restricted(ItemStackHandler base, boolean insert, boolean extract) {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return base.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return base.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return insert ? base.insertItem(slot, stack, simulate) : stack;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return extract ? base.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return base.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return insert && base.isItemValid(slot, stack);
            }
        };
    }
}
