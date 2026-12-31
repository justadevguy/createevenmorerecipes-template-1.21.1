package com.more_recipes.even_more_recipes.fluids.mechanics;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.pipes.AxisPipeBlock;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Fluid Expansion F1: what happens to fluid blocks over time. Create's fluid blocks (and our tiered subclasses) get
 * random ticks through {@code mixin/FluidDecayRandomTickMixin}; each random tick (about once a minute per block at
 * the default tick speed) runs {@link #randomTick}:
 * <ul>
 *   <li><b>Melting</b>: a fluid hotter than the tier's {@code maxFluidTemperature} (PVC) melts the block.</li>
 *   <li><b>Corrosion</b>: a corrosive fluid stronger than the tier's resistance (Create's copper, Iron, Bronze and their
 *       Compressed versions resist nothing; every metal tier and PVC resist C1/C2; only PTFE resists superacids, C3)
 *       advances its {@link CorrosionData} stage: 1 rusting, 2 leaking, 3 burst (the block breaks and drops a Corroded
 *       Pipe / Corroded Tank Plate). A superacid in a block that resists nothing advances two stages at once.</li>
 *   <li><b>Gas leaks</b>: a gas in a tank that isn't gas rated (Create's copper, Iron, Galvanized, PVC) loses 10%
 *       of its contents.</li>
 * </ul>
 * Blocks of other mods' namespaces with no {@link FluidTier} (e.g. our Pipe Heater) are left alone; Create's own
 * untiered blocks count as copper. See {@code guide/systems/fluid-expansion.md}, "Mechanics".
 */
public final class FluidDecay {

    /** Set in the mod constructor; vanilla's block-state caches are built earlier and must not see these checks. */
    public static volatile boolean active;

    /** Chance per random tick that a mild (C1) corrosive fluid advances the stage; strong (C2) always does. */
    public static final float MILD_CORROSION_CHANCE = 1 / 3f;
    /** Share of a non-rated tank's gas lost per random tick. */
    public static final float GAS_LEAK_SHARE = 0.10f;
    /** Toxic leaks poison living entities this close (blocks). */
    public static final double TOXIC_RADIUS = 3;

    private static final ResourceLocation CORRODED_PIPE = id("corroded_pipe");
    private static final ResourceLocation CORRODED_TANK_PLATE = id("corroded_tank_plate");
    private static final ResourceLocation PLASTIC_SHEET = id("plastic_sheet");
    private static final ResourceLocation PTFE_SHEET = id("ptfe_sheet");

    private FluidDecay() {}

    /** Whether the block is one of Create's fluid blocks (or a subclass) that this mechanic watches. */
    public static boolean handles(Block block) {
        return block instanceof FluidPipeBlock || block instanceof EncasedPipeBlock || block instanceof AxisPipeBlock
            || block instanceof PumpBlock || block instanceof SmartFluidPipeBlock || block instanceof FluidValveBlock
            || block instanceof FluidTankBlock;
    }

    /** Called from the random-tick mixin for every state {@link #handles} accepts. */
    public static void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Material material = Material.of(state);
        if (material == null)
            return;
        boolean tank = state.getBlock() instanceof FluidTankBlock;
        FluidTankBlockEntity controller = tank ? controller(level, pos) : null;
        if (tank && (controller == null || controller instanceof CreativeFluidTankBlockEntity))
            return;
        FluidStack fluid = tank ? controller.getTankInventory().getFluid() : flowingFluid(level, pos);
        if (fluid.isEmpty())
            return;

        if (fluid.getFluid().getFluidType().getTemperature(fluid) > material.maxTemperature) {
            melt(level, pos, material.meltDrop);
            return;
        }

        int corrosion = FluidHazards.corrosionLevel(fluid);
        if (corrosion > material.resistance && (corrosion >= 2 || random.nextFloat() < MILD_CORROSION_CHANCE)
            && !CorrosionData.get(level).isPlated(pos)
            && !(corrosion < 2 && CorrosionData.get(level).isCoated(pos))) {
            int stage = CorrosionData.get(level).advance(pos);
            // Fluid Expansion III: a superacid in copper, iron or bronze eats two stages per tick.
            if (corrosion >= FluidHazards.SUPERACID && material.resistance == 0 && stage < CorrosionData.BURST)
                stage = CorrosionData.get(level).advance(pos);
            if (stage >= CorrosionData.BURST) {
                burst(level, pos, tank, fluid);
                return;
            }
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3f, 1.6f);
        }

        if (CorrosionData.get(level).stage(pos) >= CorrosionData.LEAKING)
            leak(level, pos, controller, fluid);

        if (tank && !material.gasRated && FluidHazards.isGas(fluid)) {
            int lost = Math.max(1, Math.round(fluid.getAmount() * GAS_LEAK_SHARE));
            controller.getTankInventory().drain(lost, FluidAction.EXECUTE);
            vent(level, pos, fluid);
        }
    }

    /** A leaking (stage 2) block: tanks lose fluid (spilled as a world block when the fluid has one); pipes drip. */
    private static void leak(ServerLevel level, BlockPos pos, @Nullable FluidTankBlockEntity controller,
                             FluidStack fluid) {
        if (FluidHazards.isGas(fluid)) {
            vent(level, pos, fluid);
            if (controller != null)
                controller.getTankInventory().drain(Math.max(1, fluid.getAmount() / 10), FluidAction.EXECUTE);
            return;
        }
        if (controller == null)
            return;
        BlockState spill = fluid.getFluid().defaultFluidState().createLegacyBlock();
        if (spill.isAir() || fluid.getAmount() < 1000) {
            int lost = Math.min(fluid.getAmount(), 250);
            controller.getTankInventory().drain(lost, FluidAction.EXECUTE);
            com.more_recipes.even_more_recipes.oilworks.safety.OilSafety.deposit(level, pos, fluid, lost);
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(level.random)) {
            BlockPos target = pos.relative(side);
            if (!level.isLoaded(target))
                continue;
            BlockState there = level.getBlockState(target);
            if (!there.canBeReplaced() || !there.getFluidState().isEmpty())
                continue;
            controller.getTankInventory().drain(1000, FluidAction.EXECUTE);
            level.setBlockAndUpdate(target, spill);
            return;
        }
    }

    /** Stage 3: the block breaks and drops scrap; Create's tank/pipe code handles the rest. */
    private static void burst(ServerLevel level, BlockPos pos, boolean tank, FluidStack fluid) {
        CorrosionData.get(level).clear(pos);
        level.destroyBlock(pos, false);
        drop(level, pos, tank ? CORRODED_TANK_PLATE : CORRODED_PIPE);
        level.playSound(null, pos, SoundEvents.ANVIL_BREAK, SoundSource.BLOCKS, 0.6f, 0.7f);
        com.more_recipes.even_more_recipes.fluids.FluidExpansionAdvancements.CORRODED.get().triggerNear(level, pos);
        if (FluidHazards.isGas(fluid))
            vent(level, pos, fluid);
    }

    /** A fluid too hot for the block (PVC, PTFE): it melts away and leaves a Plastic Sheet (PTFE: a PTFE Sheet). */
    private static void melt(ServerLevel level, BlockPos pos, ResourceLocation leftover) {
        CorrosionData.get(level).clear(pos);
        level.destroyBlock(pos, false);
        drop(level, pos, leftover);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12,
            0.3, 0.3, 0.3, 0.02);
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 0.8f);
    }

    /** Escaping gas: a puff of cloud particles, and toxic gases poison living entities nearby. */
    public static void vent(ServerLevel level, BlockPos pos, FluidStack fluid) {
        com.more_recipes.even_more_recipes.oilworks.safety.OilSafety.deposit(level, pos, fluid,
            Math.max(100, fluid.getAmount() / 10));
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 6, 0.3, 0.2,
            0.3, 0.01);
        if (FluidHazards.isToxic(fluid))
            poison(level, pos);
        com.more_recipes.even_more_recipes.fluids2.leak.LeakEffects.apply(level, pos, fluid); // Fluid Expansion II X5
    }

    /** Poison I (5 s) for living entities within {@link #TOXIC_RADIUS}, distance measured through Sable. */
    public static void poison(Level level, BlockPos pos) {
        Vec3 centre = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(TOXIC_RADIUS);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity entity : entities) {
            if (SableCompat.distanceSqr(level, centre, entity.position()) <= TOXIC_RADIUS * TOXIC_RADIUS)
                entity.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        }
    }

    /** The first fluid flowing through any face of a pipe-like block, or empty. */
    public static FluidStack flowingFluid(Level level, BlockPos pos) {
        FluidTransportBehaviour pipe = FluidPropagator.getPipe(level, pos);
        if (pipe == null)
            return FluidStack.EMPTY;
        for (Direction side : Direction.values()) {
            PipeConnection.Flow flow = pipe.getFlow(side);
            if (flow != null && flow.fluid != null && !flow.fluid.isEmpty())
                return flow.fluid;
        }
        return FluidStack.EMPTY;
    }

    private static @Nullable FluidTankBlockEntity controller(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof FluidTankBlockEntity tank ? tank.getControllerBE() : null;
    }

    private static void drop(ServerLevel level, BlockPos pos, ResourceLocation itemId) {
        Item item = BuiltInRegistries.ITEM.get(itemId);
        if (item != null && item != net.minecraft.world.item.Items.AIR)
            Block.popResource(level, pos, new ItemStack(item));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", path);
    }

    /** The properties of the block's material that the mechanics read. */
    /** {@code resistance}: the highest corrosion level the material resists (see {@code FluidTier.Material.corrosionResistance}). */
    private record Material(int resistance, boolean gasRated, int maxTemperature, ResourceLocation meltDrop) {
        private static final Material CREATE_COPPER = new Material(0, false, Integer.MAX_VALUE, PLASTIC_SHEET);

        /** The block's material: its tier's, copper for Create's own blocks, null (skip) for anything else. */
        static @Nullable Material of(BlockState state) {
            FluidTier tier = FluidTier.of(state);
            if (tier != null)
                return new Material(tier.corrosionResistance(), tier.gasRated(), tier.material.maxFluidTemperature,
                    tier.material == FluidTier.Material.PTFE ? PTFE_SHEET : PLASTIC_SHEET);
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            return "create".equals(key.getNamespace()) ? CREATE_COPPER : null;
        }
    }
}
