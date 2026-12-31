package com.more_recipes.even_more_recipes.frontier.sprinkler;

import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.frontier.FrontierFluids;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.growing.GrowingBlocks;
import com.more_recipes.even_more_recipes.quartz.verdant.VerdantNozzle;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Irrigation Sprinkler: a copper head on a {@value #CAPACITY} mB tank that sprays a square area around itself
 * (the block's own layer and the two below it, so farmland under crops is reached).
 * <p>
 * <b>Reach</b>: radius {@code r = clamp(2 + |rpm| / 32, 2, 7)} rounded down ({@link #radiusFor}): 2 blocks below
 * 32 RPM, one more every 32 RPM, 7 from 160 RPM, so at most a 15 x 15 x 3 area. Below {@value #MIN_RPM} RPM, or with an empty tank, it does
 * nothing.
 * <p>
 * <b>Every {@value #INTERVAL} ticks</b> it hydrates every farmland in the area (moisture 7, {@value #HYDRATE_COST} mB per
 * farmland that changed), puts out fire blocks and burning entities (free), and gives a random tick to up to
 * {@link Mode#randomTicks} random crop-like blocks ({@link #isGrowable}): 4 per pass for 10 mB with water, 12 per pass for
 * 25 mB with Liquid Fertilizer. The random ticks pick random positions (never scanning the area); only hydration reads
 * the whole area, once per pass. The tank takes water or Liquid Fertilizer, one at a time, from every side but the
 * bottom (the shaft), and cannot be emptied again by pipes.
 * <p>
 * Sable: blocks are read in the sprinkler's own frame; the burning-entity search happens in world space (the head is
 * projected out of a sub-level, distances go through {@link SableCompat}).
 */
public class IrrigationSprinklerBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 2;
    public static final int CAPACITY = 2000;
    /** Below this speed it does nothing. */
    public static final float MIN_RPM = 8;
    public static final int MIN_RADIUS = 2;
    public static final int MAX_RADIUS = 7;
    /** Ticks between passes. */
    public static final int INTERVAL = 40;
    /** The block's own layer and this many below it are watered. */
    public static final int DEPTH = 2;
    /** mB per farmland that changed moisture. */
    public static final int HYDRATE_COST = 1;

    /** What the tank holds: it decides the random ticks given and their price per pass. */
    public enum Mode {
        WATER(4, 10, "water"),
        FERTILIZER(12, 25, "fertilizer");

        /** Random ticks given to growable blocks per pass. */
        public final int randomTicks;
        /** mB paid per pass that ticked at least one block. */
        public final int cost;
        public final String key;

        Mode(int randomTicks, int cost, String key) {
            this.randomTicks = randomTicks;
            this.cost = cost;
            this.key = key;
        }
    }

    /** Radius in blocks for a speed: 2 below 32 RPM, +1 every 32 RPM, 7 from 160 RPM; 0 when too slow. */
    public static int radiusFor(float rpm) {
        return radiusFor(rpm, MAX_RADIUS);
    }

    /** As {@link #radiusFor(float)} with another cap (the Verdant Nozzle raises it to 9). */
    public static int radiusFor(float rpm, int cap) {
        rpm = Math.abs(rpm);
        if (rpm < MIN_RPM)
            return 0;
        return Mth.clamp(Mth.floor(2 + rpm / 32), MIN_RADIUS, cap);
    }

    /** The mode a fluid gives, or null if the tank doesn't take it. */
    public static Mode modeOf(FluidStack stack) {
        if (stack.isEmpty())
            return null;
        Fluid fluid = stack.getFluid();
        if (fluid.isSame(Fluids.WATER))
            return Mode.WATER;
        if (fluid.isSame(FrontierFluids.LIQUID_FERTILIZER.source().get()))
            return Mode.FERTILIZER;
        return null;
    }

    /** Whether a block counts as a crop-like block that random ticks make grow. */
    public static boolean isGrowable(BlockState state) {
        if (!state.isRandomlyTicking())
            return false;
        Block block = state.getBlock();
        if (block instanceof CropBlock || block instanceof StemBlock || block instanceof SaplingBlock
            || block instanceof SugarCaneBlock || block instanceof CactusBlock || block instanceof SweetBerryBushBlock
            || state.is(GrowingBlocks.GROWABLE))
            return true;
        return block instanceof BonemealableBlock && !(block instanceof SpreadingSnowyDirtBlock);
    }

    private final FrontierTier tier;
    private final CompressionTier compressionTier;
    private final FluidTank tank;
    private final IFluidHandler fillOnly;
    private int cooldown;
    private boolean syncPending;
    /** Quartz update (Q10): a fitted Verdant Nozzle raises the radius cap to {@link VerdantNozzle#MAX_RADIUS} and adds random ticks. */
    private boolean verdantNozzle;

    public IrrigationSprinklerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FrontierTier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.compressionTier = WorkshopMachines.tierOf(tier.isCompressed(), state);
        this.cooldown = interval();
        int cap = switch (tier) {
            case BASE -> CAPACITY;
            case CALLOY -> CAPACITY * 2;
            case COMPRESSED -> CAPACITY * 8 * (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_TANK_FACTOR : 1);
        };
        this.tank = new FluidTank(cap, stack -> modeOf(stack) != null) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                syncPending = true;
            }
        };
        fillOnly = OneTankFluidHandler.fillOnly(tank, CAPACITY, stack -> modeOf(stack) != null);
    }

    private int interval() {
        return switch (tier) {
            case BASE -> INTERVAL;
            case CALLOY -> 27;
            case COMPRESSED -> compressionTier == CompressionTier.SUPER ? (int) Math.round(20 / CompressionTier.SUPER_SPEED_FACTOR) : 20;
        };
    }

    public boolean hasVerdantNozzle() {
        return verdantNozzle;
    }

    /** Fits the Verdant Nozzle (server); false if one is already fitted. */
    public boolean fitVerdantNozzle() {
        if (verdantNozzle)
            return false;
        verdantNozzle = true;
        setChanged();
        syncPending = true;
        return true;
    }

    /** The radius for the current speed, with the Verdant Nozzle's higher cap when fitted. */
    public int radius() {
        int bonus = switch (tier) {
            case BASE -> 0;
            case CALLOY -> 2;
            case COMPRESSED -> 4;
        };
        return radiusFor(getSpeed(), (verdantNozzle ? VerdantNozzle.MAX_RADIUS : MAX_RADIUS) + bonus);
    }

    /** Random ticks per pass in a mode, with the Verdant Nozzle's extra ones when fitted. */
    public int randomTicksFor(Mode mode) {
        return mode.randomTicks + (verdantNozzle ? VerdantNozzle.EXTRA_RANDOM_TICKS : 0);
    }

    @Override
    public void destroy() {
        super.destroy();
        if (verdantNozzle && level != null)
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, VerdantNozzle.stack());
    }

    public IFluidHandler fillHandler() {
        return fillOnly;
    }

    public FluidStack fluid() {
        return tank.getFluid();
    }

    /** The mode of the tank's fluid, or null when it is empty. */
    public Mode mode() {
        return modeOf(tank.getFluid());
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
        if (--cooldown > 0)
            return;
        cooldown = interval();
        int radius = radius();
        Mode mode = mode();
        if (radius == 0 || mode == null || !(level instanceof ServerLevel server))
            return;
        pass(server, radius, mode);
    }

    private void pass(ServerLevel server, int radius, Mode mode) {
        int sound = 0;
        boolean ticked = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // One read of the whole area: farmland (hydrate) and fire (put out). At most 15 x 15 x 3 positions.
        for (int dy = 0; dy >= -DEPTH; dy--) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos))
                        continue;
                    BlockState state = server.getBlockState(pos);
                    if (state.getBlock() instanceof FarmBlock) {
                        if (state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE && pay(HYDRATE_COST))
                            server.setBlock(pos, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
                    } else if (state.getBlock() instanceof BaseFireBlock) {
                        server.removeBlock(pos, false);
                        sound++;
                    }
                }
            }
        }

        // Random ticks: random positions, a few attempts per wanted tick, never a scan of the area.
        RandomSource random = server.random;
        int side = radius * 2 + 1;
        int total = randomTicksFor(mode);
        int wanted = total;
        if (tank.getFluidAmount() >= mode.cost) {
            for (int attempt = 0; attempt < total * 4 && wanted > 0; attempt++) {
                pos.set(worldPosition.getX() + random.nextInt(side) - radius,
                    worldPosition.getY() - random.nextInt(DEPTH + 1),
                    worldPosition.getZ() + random.nextInt(side) - radius);
                if (!server.isLoaded(pos))
                    continue;
                BlockState state = server.getBlockState(pos);
                if (!isGrowable(state))
                    continue;
                state.randomTick(server, pos, random);
                if (!ticked && mode == Mode.FERTILIZER)
                    server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                        3, .25, .25, .25, 0);
                ticked = true;
                wanted--;
            }
            if (ticked)
                pay(mode.cost);
        }

        // Burning entities live in world space: project the head out of a Sable sub-level first.
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        Vec3 world = SableCompanion.INSTANCE.projectOutOfSubLevel(server, centre);
        double reach = radius + 0.5;
        double limit = 2 * reach * reach + 4;
        AABB box = new AABB(world, world).inflate(reach, DEPTH + 1, reach).move(0, -DEPTH / 2.0, 0);
        for (Entity entity : server.getEntitiesOfClass(Entity.class, box,
            e -> e.isOnFire() && SableCompat.distanceSqr(server, centre, e.position()) <= limit)) {
            entity.clearFire();
            sound++;
        }
        if (sound > 0)
            server.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f,
                2.2f + random.nextFloat() * 0.4f);
    }

    /** Takes {@code amount} mB from the tank; false (and nothing taken) if it holds less. */
    private boolean pay(int amount) {
        if (tank.getFluidAmount() < amount)
            return false;
        tank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** A cheap ring of splashes at the edge of the reach, and a few droplets at the head. */
    private void clientTick() {
        int radius = radius();
        if (radius == 0 || tank.isEmpty() || level == null || level.getGameTime() % 2 != 0)
            return;
        RandomSource random = level.random;
        boolean fertilizer = mode() == Mode.FERTILIZER;
        double x = worldPosition.getX() + 0.5, z = worldPosition.getZ() + 0.5;
        double y = worldPosition.getY() + 0.05;
        int count = 1 + radius / 3;
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double reach = radius + 0.5 - random.nextDouble() * 0.6;
            level.addParticle(ParticleTypes.SPLASH, x + Math.cos(angle) * reach, y, z + Math.sin(angle) * reach, 0, 0, 0);
            if (fertilizer && random.nextInt(4) == 0)
                level.addParticle(ParticleTypes.HAPPY_VILLAGER, x + Math.cos(angle) * reach, y + 0.3,
                    z + Math.sin(angle) * reach, 0, 0, 0);
        }
        double angle = random.nextDouble() * Mth.TWO_PI;
        level.addParticle(ParticleTypes.FALLING_WATER, x + Math.cos(angle) * 0.7, worldPosition.getY() + 1.0,
            z + Math.sin(angle) * 0.7, 0, 0, 0);
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        if (verdantNozzle)
            compound.putBoolean("VerdantNozzle", true);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        verdantNozzle = compound.getBoolean("VerdantNozzle");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        int radius = radius();
        Mode mode = mode();
        if (radius > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.frontier.sprinkler.radius", radius, radius * 2 + 1),
                ChatFormatting.GREEN));
        else
            tooltip.add(line(Component.translatable("createevenmorerecipes.frontier.sprinkler.too_slow", (int) MIN_RPM),
                ChatFormatting.GOLD));
        if (mode == null) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.frontier.sprinkler.empty"), ChatFormatting.RED));
        } else {
            tooltip.add(line(Component.translatable("createevenmorerecipes.frontier.sprinkler.fluid",
                tank.getFluid().getHoverName(), tank.getFluidAmount(), CAPACITY), ChatFormatting.AQUA));
            tooltip.add(line(Component.translatable("createevenmorerecipes.frontier.sprinkler.mode." + mode.key,
                randomTicksFor(mode), mode.cost), ChatFormatting.GRAY));
        }
        if (verdantNozzle)
            tooltip.add(line(Component.translatable("createevenmorerecipes.quartz.verdant.sprinkler_nozzle"),
                ChatFormatting.GREEN));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }
}
