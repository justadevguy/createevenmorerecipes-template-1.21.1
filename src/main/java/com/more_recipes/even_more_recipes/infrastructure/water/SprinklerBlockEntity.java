package com.more_recipes.even_more_recipes.infrastructure.water;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.gui.AllIcons;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The tank and the timed area effect of both sprinklers. Every {@code tier.interval} ticks (and only then) it drains
 * {@code interval x use} mB, runs ONE box loop (farmland moisture 7, fire blocks out, one random crop gets a random
 * tick) and ONE entity query (burning entities out), or with a potion fluid applies the potion's effects for 5 s.
 * The Steel Sprinkler adds a mode: Always (on unless powered), Redstone (on while powered), Fire (on for 10 s after a
 * fire block or burning entity shows up in range, ignores redstone).
 */
public class SprinklerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int FIRE_TICKS = 200;
    public static final int EFFECT_TICKS = 100;

    public enum Mode implements INamedIconOptions {
        ALWAYS(AllIcons.I_ACTIVE, "always"),
        REDSTONE(AllIcons.I_PASSIVE, "redstone"),
        FIRE(AllIcons.I_FX_FIELD_ON, "fire");

        private final AllIcons icon;
        private final String id;

        Mode(AllIcons icon, String id) {
            this.icon = icon;
            this.id = id;
        }

        @Override
        public AllIcons getIcon() {
            return icon;
        }

        @Override
        public String getTranslationKey() {
            return "createevenmorerecipes.steel_sprinkler.mode." + id;
        }
    }

    private final SprinklerTier tier;
    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private SmartFluidTankBehaviour tank;
    private @Nullable ScrollOptionBehaviour<Mode> mode;
    private int fireTimer;

    public SprinklerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tier = tierOf(state);
    }

    private static SprinklerTier tierOf(BlockState state) {
        return state.getBlock() instanceof SprinklerBlock block ? block.tier() : SprinklerTier.BRONZE;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        SprinklerTier t = tierOf(getBlockState());
        tank = SmartFluidTankBehaviour.single(this, t.capacity).forbidExtraction();
        tank.getPrimaryHandler().setValidator(s -> WaterArea.isSprinklerFluid(s)
            || com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.isFoam(s));
        behaviours.add(tank);
        if (t.hasMode) {
            mode = new ScrollOptionBehaviour<>(Mode.class, Component.translatable("createevenmorerecipes.steel_sprinkler.mode"),
                this, new SideSlot());
            behaviours.add(mode);
        }
    }

    public SmartFluidTank tank() {
        return tank.getPrimaryHandler();
    }

    public IFluidHandler fluidHandler() {
        return tank.getCapability();
    }

    private Mode currentMode() {
        return mode == null ? Mode.ALWAYS : mode.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % tier.interval != 0)
            return;
        run((ServerLevel) level);
    }

    private void run(ServerLevel level) {
        BlockState state = getBlockState();
        boolean powered = state.getValue(SprinklerBlock.POWERED);
        boolean hasFluid = tank().getFluidAmount() > 0;
        boolean foam = hasFluid && com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.isFoam(tank().getFluid());
        AABB box = area(state, foam ? com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.SPRINKLER_BONUS : 0);
        boolean enabled;
        switch (currentMode()) {
            case REDSTONE -> enabled = powered;
            case FIRE -> {
                if (fireTimer > 0)
                    fireTimer -= tier.interval;
                else if (hasFluid && fireInRange(level, box))
                    fireTimer = FIRE_TICKS;
                enabled = fireTimer > 0;
            }
            default -> enabled = !powered;
        }
        // Pyro: a Fire Control Panel in alarm makes a linked sprinkler spray whatever its mode
        if (com.more_recipes.even_more_recipes.pyro.safety.FireControl.driven(level, worldPosition))
            enabled = true;
        boolean working = enabled && hasFluid;
        setActive(state, working);
        if (!working)
            return;

        FluidStack fluid = tank().getFluid().copy();
        boolean potion = WaterArea.isPotion(fluid);
        tank().drain((potion ? tier.potionPerTick : tier.waterPerTick) * tier.interval, IFluidHandler.FluidAction.EXECUTE);
        if (potion)
            applyPotion(level, box, fluid);
        else {
            water(level, box);
            if (foam)
                com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.smother(level, worldPosition,
                    tier.radius + com.more_recipes.even_more_recipes.oilworks.safety.FireFoam.SPRINKLER_BONUS);
        }
    }

    /** The reach in the block's own frame: floor sprinklers reach 1 below and radius up, ceiling ones the mirror. */
    private AABB area(BlockState state, int bonus) {
        int r = tier.radius + bonus;
        boolean up = state.getValue(SprinklerBlock.FACING) == Direction.UP;
        int y0 = worldPosition.getY() - (up ? 1 : r + 1);
        int y1 = worldPosition.getY() + (up ? r : 1);
        return new AABB(worldPosition.getX() - r, y0, worldPosition.getZ() - r,
            worldPosition.getX() + r + 1, y1 + 1, worldPosition.getZ() + r + 1);
    }

    private boolean fireInRange(ServerLevel level, AABB box) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = (int) box.minX; x < box.maxX; x++)
            for (int y = (int) box.minY; y < box.maxY; y++)
                for (int z = (int) box.minZ; z < box.maxZ; z++)
                    if (level.getBlockState(p.set(x, y, z)).is(BlockTags.FIRE))
                        return true;
        return !burning(level, box).isEmpty();
    }

    private List<Entity> burning(ServerLevel level, AABB box) {
        return level.getEntities((Entity) null, WaterArea.entityBox(level, worldPosition, box),
            e -> e.isOnFire() && inBox(level, box, e));
    }

    private boolean inBox(ServerLevel level, AABB box, Entity e) {
        return box.contains(WaterArea.toLocal(level, worldPosition, e.position().add(0, e.getBbHeight() / 2, 0)));
    }

    private void water(ServerLevel level, AABB box) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockPos crop = null;
        int crops = 0;
        boolean fizz = false;
        for (int x = (int) box.minX; x < box.maxX; x++)
            for (int y = (int) box.minY; y < box.maxY; y++)
                for (int z = (int) box.minZ; z < box.maxZ; z++) {
                    BlockState s = level.getBlockState(p.set(x, y, z));
                    if (s.isAir())
                        continue;
                    if (s.is(BlockTags.FIRE)) {
                        level.removeBlock(p, false);
                        fizz = true;
                    } else if (s.getBlock() instanceof FarmBlock) {
                        if (s.getValue(FarmBlock.MOISTURE) < 7)
                            level.setBlock(p, s.setValue(FarmBlock.MOISTURE, 7), Block.UPDATE_CLIENTS);
                    } else if (s.is(BlockTags.CROPS) && s.isRandomlyTicking() && level.random.nextInt(++crops) == 0) {
                        crop = p.immutable();
                    }
                }
        if (crop != null)
            level.getBlockState(crop).randomTick(level, crop, level.random);
        for (Entity e : burning(level, box)) {
            e.clearFire();
            fizz = true;
        }
        if (fizz)
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, .5f, 1.4f);
    }

    private void applyPotion(ServerLevel level, AABB box, FluidStack fluid) {
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, WaterArea.entityBox(level, worldPosition, box),
            e -> inBox(level, box, e));
        if (entities.isEmpty())
            return;
        for (MobEffectInstance effect : WaterArea.potionOf(fluid).getAllEffects()) {
            MobEffect type = effect.getEffect().value();
            for (LivingEntity entity : entities) {
                if (type.isInstantenous())
                    type.applyInstantenousEffect(null, null, entity, effect.getAmplifier(), 1.0);
                else
                    entity.addEffect(new MobEffectInstance(effect.getEffect(), EFFECT_TICKS, effect.getAmplifier()));
            }
        }
    }

    private void setActive(BlockState state, boolean active) {
        if (state.getValue(SprinklerBlock.ACTIVE) != active)
            level.setBlock(worldPosition, state.setValue(SprinklerBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("FireTimer", fireTimer);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        fireTimer = compound.getInt("FireTimer");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        FluidStack fluid = tank().getFluid();
        WaterArea.tankLines(tooltip, fluid, tier.capacity);
        if (tier.hasMode)
            WaterArea.line(tooltip, Component.translatable("createevenmorerecipes.steel_sprinkler.mode").withStyle(ChatFormatting.GRAY)
                .append(" ").append(Component.translatable(currentMode().getTranslationKey()).withStyle(ChatFormatting.AQUA)));
        boolean active = getBlockState().getValue(SprinklerBlock.ACTIVE);
        int use = WaterArea.isPotion(fluid) ? tier.potionPerTick : tier.waterPerTick;
        WaterArea.line(tooltip, active
            ? Component.translatable("createevenmorerecipes.water.spraying", use).withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.water.idle").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    /** The mode's value box on the sides of the head. */
    private static class SideSlot extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 6, 14);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction.getAxis().isHorizontal();
        }
    }
}
