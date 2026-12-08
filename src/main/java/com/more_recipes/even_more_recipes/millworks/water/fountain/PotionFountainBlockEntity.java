package com.more_recipes.even_more_recipes.millworks.water.fountain;

import java.util.List;

import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Potion Fountain: a {@link #CAPACITY} mB fill-only tank of Create's potion fluid. Every {@link #INTERVAL} ticks,
 * with at least {@link #COST} mB and someone in reach, it drains {@link #COST} mB and gives every living entity within
 * {@link #RADIUS} blocks the potion's effects for {@link #DURATION} ticks (instant effects once).
 */
public class PotionFountainBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    public static final int COST = 25;
    public static final int INTERVAL = 40;
    public static final int RADIUS = 4;
    public static final int DURATION = 120;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid() instanceof PotionFluid) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new FillOnly();
    private boolean dirty;
    private int timer;

    public PotionFountainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return handler;
    }

    private PotionContents contents() {
        return tank.getFluid().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (dirty && server.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
        if (tank.getFluidAmount() < COST || ++timer < INTERVAL)
            return;
        timer = 0;
        PotionContents potion = contents();
        if (!potion.hasEffects())
            return;
        AABB box = new AABB(worldPosition).inflate(RADIUS);
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        boolean any = false;
        for (LivingEntity entity : FountainSable.entitiesIn(server, worldPosition, box, LivingEntity.class)) {
            if (SableCompat.distanceSqr(server, centre, entity.position().add(0, entity.getBbHeight() / 2, 0)) > RADIUS * RADIUS)
                continue;
            any = true;
            for (MobEffectInstance effect : potion.getAllEffects()) {
                if (effect.getEffect().value().isInstantenous())
                    effect.getEffect().value().applyInstantenousEffect(null, null, entity, effect.getAmplifier(), 1.0);
                else
                    entity.addEffect(new MobEffectInstance(effect.getEffect(), DURATION, effect.getAmplifier(),
                        effect.isAmbient(), effect.isVisible(), effect.showIcon()));
            }
        }
        if (!any)
            return;
        tank.drain(COST, IFluidHandler.FluidAction.EXECUTE);
        Vec3 top = FountainSable.toGlobal(server, worldPosition, centre.add(0, .35, 0));
        server.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, potion.getColor() | 0xFF000000),
            top.x, top.y, top.z, 12, .3, .1, .3, 1);
        server.sendParticles(ParticleTypes.SPLASH, top.x, top.y, top.z, 10, .3, .1, .3, .1);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        super.read(tag, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        if (tank.isEmpty())
            tooltip.add(Component.literal("    ")
                .append(Component.translatable("createevenmorerecipes.millworks.potion_fountain.empty").withStyle(ChatFormatting.GRAY)));
        return true;
    }

    /** A tank that pipes can fill with potions and nothing can drain. */
    private final class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
