package com.more_recipes.even_more_recipes.areakit;

import net.minecraft.util.RandomSource;
import com.more_recipes.even_more_recipes.fitting.FittingState;
import com.more_recipes.even_more_recipes.fitting.Fittable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Works on its area as its {@link AreaDeviceSpec} says. Reach is measured in the world, so it is right on a Sable contraption too. */
public class AreaDeviceBlockEntity extends KineticBlockEntity implements Fittable {

    private static final int LOOK_INTERVAL = 5;

    private final AreaDeviceSpec spec;
    private final int factor;
    private final FluidTank tank;
    private final IFluidHandler fluidHandler;
    private double wait;
    private boolean pulsed;
    private boolean dirty;
    private final FittingState fittings = new FittingState(this);

    @Override
    public FittingState fittings() {
        return fittings;
    }

    public AreaDeviceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        AreaDeviceBlock block = (AreaDeviceBlock) state.getBlock();
        spec = block.spec();
        factor = block.factor();
        tank = new FluidTank(spec.tank * factor * factor, spec::accepts) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fluidHandler = OneTankFluidHandler.fillOnly(tank);
    }

    public @Nullable IFluidHandler fluidHandler() {
        return spec.fluid == null ? null : fluidHandler;
    }

    /** How full it is, 0 to 15. */
    public int signal() {
        return spec.fluid == null || tank.isEmpty() ? 0 : Math.clamp(tank.getFluidAmount() * 15L / tank.getCapacity(), 1, 15);
    }

    /** A new redstone signal. */
    void pulse() {
        pulsed = spec.trigger == AreaDeviceSpec.Trigger.PULSE;
    }

    /** What keeps it from working, a lang key's last part, or null. */
    private @Nullable String blocker() {
        boolean powered = getBlockState().getValue(AreaDeviceBlock.POWERED);
        if (spec.stress > 0 && getSpeed() == 0)
            return "no_speed";
        if (spec.fluid != null && tank.getFluidAmount() < spec.perUse * factor)
            return "no_fluid";
        if (fittings.missing() != null)
            return "needs_part";
        return switch (spec.trigger) {
            case SIGNAL -> powered ? null : "no_signal";
            case NO_SIGNAL -> powered ? "stopped" : null;
            case ALWAYS, PULSE, NEAR -> null;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (wait > 0)
            wait -= spec.stress > 0 ? Math.abs(getSpeed()) / 64 : 1;
        if (wait > 0 || spec.trigger == AreaDeviceSpec.Trigger.PULSE && !pulsed)
            return;
        if (spec.trigger == AreaDeviceSpec.Trigger.NEAR && (level.getGameTime() + worldPosition.asLong()) % LOOK_INTERVAL != 0)
            return;
        pulsed = false;
        if (blocker() == null && work(server)) {
            wait = spec.every / fittings.speedFactor();
            fittings.used(1);
            if (spec.fluid != null)
                tank.drain(spec.perUse * factor, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** One use; false when a NEAR device found nobody. */
    private boolean work(ServerLevel server) {
        Vec3 centre = worldPosition.getCenter(), out = Vec3.atLowerCornerOf(getBlockState().getValue(AreaDeviceBlock.FACING).getNormal());
        Vec3 from = SableCompat.toGlobal(server, worldPosition, spec.beam ? centre.add(out.scale(0.55)) : centre);
        double reach = spec.reach * factor, width = spec.beam ? spec.width : reach;
        Vec3 to = from;
        BlockPos wall = null;
        if (spec.beam) {
            to = SableCompat.toGlobal(server, worldPosition, centre.add(out.scale(0.5 + reach)));
            BlockHitResult hit = server.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (hit.getType() != HitResult.Type.MISS) {
                wall = hit.getBlockPos().relative(hit.getDirection()); // on a Sable contraption the hit has its own coordinates
                double length = Math.sqrt(SableCompat.distanceSqr(server, hit.getLocation(), from));
                to = from.add(to.subtract(from).normalize().scale(Math.min(length, reach)));
            }
        }
        AABB box = new AABB(from, to).inflate(width);
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity entity : server.getEntitiesOfClass(LivingEntity.class, box, spec::targets))
            if (within(entity, from, to, width))
                targets.add(entity);
        if (spec.trigger == AreaDeviceSpec.Trigger.NEAR && targets.isEmpty())
            return false;
        if (spec.omenSeconds > 0 && !giveOmen(targets))
            return false;
        for (LivingEntity entity : targets)
            spec.actions.forEach(action -> action.entity(server, null, entity, from));
        if (spec.clouds)
            for (AreaEffectCloud cloud : server.getEntitiesOfClass(AreaEffectCloud.class, box))
                if (within(cloud, from, to, width))
                    cloud.discard();
        if (spec.blocks)
            for (BlockPos pos : spec.spots > 0 ? picks(server, from, to, width) : cells(from, to, width, wall))
                if (server.isLoaded(pos))
                    spec.actions.forEach(action -> action.block(server, null, pos));
        show(server, from, to, width);
        return true;
    }

    private static final List<String> OMEN_EXTRACTS = List.of("omen_extract", "dark_omen_extract", "deep_omen_extract",
        "grim_omen_extract", "dire_omen_extract");

    /**
     * Gives Bad Omen to each player who lacks it, has a weaker one or one half used up. Players whose omen already turned into a
     * raid or trial omen are left alone. False when nobody got it.
     */
    private boolean giveOmen(List<LivingEntity> targets) {
        int level = Math.max(0, OMEN_EXTRACTS.indexOf(BuiltInRegistries.FLUID.getKey(tank.getFluid().getFluid()).getPath()));
        int ticks = spec.omenSeconds * 20;
        boolean given = false;
        for (LivingEntity entity : targets) {
            if (!(entity instanceof Player player) || player.hasEffect(MobEffects.RAID_OMEN) || player.hasEffect(MobEffects.TRIAL_OMEN))
                continue;
            MobEffectInstance held = player.getEffect(MobEffects.BAD_OMEN);
            if (held == null || held.getAmplifier() < level || held.getAmplifier() == level && held.getDuration() < ticks / 2) {
                player.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, ticks, level));
                given = true;
            }
        }
        return given;
    }

    /** Whether some part of the entity is within {@code width} of the line. */
    private static boolean within(Entity entity, Vec3 from, Vec3 to, double width) {
        AABB body = entity.getBoundingBox();
        Vec3 line = to.subtract(from), middle = body.getCenter();
        double t = line.lengthSqr() < 1.0E-6 ? 0 : Mth.clamp(middle.subtract(from).dot(line) / line.lengthSqr(), 0, 1);
        return body.distanceToSqr(from.add(line.scale(t))) <= width * width;
    }

    /** {@code spec.spots} random places of the area (times the tier), so a wide one costs no more than a narrow one. */
    private List<BlockPos> picks(ServerLevel server, Vec3 from, Vec3 to, double width) {
        List<BlockPos> picks = new ArrayList<>();
        RandomSource random = server.random;
        for (int i = spec.spots * factor; i > 0; i--)
            picks.add(BlockPos.containing(from.lerp(to, random.nextDouble())
                .add((random.nextDouble() * 2 - 1) * width, (random.nextDouble() * 2 - 1) * width, (random.nextDouble() * 2 - 1) * width)));
        return picks;
    }

    private static Set<BlockPos> cells(Vec3 from, Vec3 to, double width, @Nullable BlockPos wall) {
        Set<BlockPos> cells = new HashSet<>();
        int side = Mth.floor(width);
        double length = from.distanceTo(to);
        for (int d = 0; d <= Mth.ceil(length); d++) {
            BlockPos at = BlockPos.containing(length == 0 ? from : from.lerp(to, Math.min(1, d / length)));
            for (BlockPos pos : BlockPos.betweenClosed(at.offset(-side, -side, -side), at.offset(side, side, side)))
                cells.add(pos.immutable());
        }
        if (wall != null)
            cells.add(wall);
        return cells;
    }

    private void show(ServerLevel server, Vec3 from, Vec3 to, double width) {
        if (!(BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse(spec.particle)) instanceof SimpleParticleType particle))
            return;
        if (!spec.beam) {
            server.sendParticles(particle, from.x, from.y, from.z, 12 + (int) (width * 6), width / 2, width / 4, width / 2, 0.02);
            return;
        }
        int steps = Math.max(1, Mth.ceil(from.distanceTo(to) * 2));
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, i / (double) steps);
            server.sendParticles(particle, at.x, at.y, at.z, 2, width / 4, width / 4, width / 4, 0.02);
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        fittings.drop();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (spec.fluid != null)
            tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("Wait", wait);
        fittings.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Tank"))
            tank.readFromNBT(registries, tag.getCompound("Tank"));
        wait = tag.getDouble("Wait");
        fittings.read(tag, registries);
    }

    private MutableComponent status() {
        String blocker = blocker();
        return Component.translatable(AreaKit.KEY + (blocker == null ? "ready" : blocker));
    }

    List<MutableComponent> statusLines() {
        return List.of(status());
    }

    List<MutableComponent> tankLines() {
        return spec.fluid == null ? List.of() : List.of(DisplayKit.tank(tank));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.line(tooltip, status(), blocker() == null ? ChatFormatting.GREEN : ChatFormatting.GOLD);
        if (spec.fluid != null)
            PlumbingText.tank(tooltip, tank);
        fittings.goggles(tooltip);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
