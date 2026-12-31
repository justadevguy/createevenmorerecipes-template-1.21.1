package com.more_recipes.even_more_recipes.gear;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import com.more_recipes.even_more_recipes.court.BoundVex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import javax.annotation.Nullable;

/** A held, thrown or worn item made of a {@link GearSpec}. Worn ones are {@link WornGearItem}. */
public class GearItem extends Item {

    protected final GearSpec spec;

    public GearItem(Properties properties, GearSpec spec) {
        super(spec.use == GearSpec.Use.THROW || spec.use == GearSpec.Use.DRINK && spec.fluid == null ? properties.stacksTo(16)
            : spec.fluid == null && spec.uses > 0 ? properties.durability(spec.uses) : properties.stacksTo(1));
        this.spec = spec;
    }

    public GearSpec spec() {
        return spec;
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    /** The item's tank, for Spouts and Item Drains. */
    public static class Handler extends FluidHandlerItemStack {
        private final GearSpec spec;

        public Handler(ItemStack container, GearSpec spec) {
            super(Canisters.FLUID_CONTENT, container, spec.tank);
            this.spec = spec;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return spec.accepts(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return spec.accepts(fluid);
        }
    }

    /** Takes one use when there is one left; {@code false} when it is empty. Server side. */
    protected boolean spend(ItemStack stack, LivingEntity user, EquipmentSlot slot) {
        if (user instanceof Player player && player.getAbilities().instabuild)
            return true;
        if (spec.fluid != null) {
            FluidStack held = contents(stack);
            if (held.getAmount() < spec.perUse)
                return false;
            held.shrink(spec.perUse);
            stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held));
        } else if (spec.uses > 0)
            stack.hurtAndBreak(1, user, slot);
        return true;
    }

    private boolean ready(ItemStack stack, Player player) {
        return spec.fluid == null || player.getAbilities().instabuild || contents(stack).getAmount() >= spec.perUse;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        if (spec.fluid != null && fill(level, context, stack))
            return InteractionResult.sidedSuccess(level.isClientSide);
        if (spec.use != GearSpec.Use.TOOL || !player.mayUseItemAt(pos, context.getClickedFace(), stack))
            return InteractionResult.PASS;
        BlockState state = level.getBlockState(pos);
        for (GearSpec.Change change : spec.changes) {
            if (!change.matches(state) || state.is(change.result()))
                continue;
            if (!ready(stack, player)) {
                empty(level, player);
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                BlockState result = change.result().withPropertiesOf(state);
                level.setBlock(pos, result, Block.UPDATE_ALL);
                level.playSound(null, pos, result.getSoundType(level, pos, player).getPlaceSound(), SoundSource.BLOCKS, 0.8f, 1f);
                spend(stack, player, LivingEntity.getSlotForHand(context.getHand()));
                player.getCooldowns().addCooldown(this, spec.cooldown);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** Fills the item from the clicked tank. */
    private boolean fill(Level level, UseOnContext context, ItemStack stack) {
        FluidStack held = contents(stack);
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, context.getClickedPos(), context.getClickedFace());
        if (handler == null || held.getAmount() >= spec.tank)
            return false;
        int space = spec.tank - held.getAmount();
        FluidStack found = held.isEmpty() ? handler.drain(space, IFluidHandler.FluidAction.SIMULATE)
            : handler.drain(held.copyWithAmount(space), IFluidHandler.FluidAction.SIMULATE);
        if (!spec.accepts(found))
            return false;
        if (!level.isClientSide) {
            FluidStack taken = handler.drain(found, IFluidHandler.FluidAction.EXECUTE);
            if (taken.isEmpty())
                return false;
            stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(taken.copyWithAmount(held.getAmount() + taken.getAmount())));
            level.playSound(null, context.getClickedPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.6f, 1.2f);
        }
        return true;
    }

    private static void empty(Level level, Player player) {
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.gear.empty"), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (spec.use == GearSpec.Use.DRINK) {
            if (ready(stack, player))
                return ItemUtils.startUsingInstantly(level, player, hand);
            empty(level, player);
            return InteractionResultHolder.fail(stack);
        }
        if (spec.use == GearSpec.Use.CAST) {
            if (!ready(stack, player)) {
                empty(level, player);
                return InteractionResultHolder.fail(stack);
            }
            if (level instanceof ServerLevel server) {
                spec.actions.forEach(action -> action.entity(server, player, player, player.getEyePosition()));
                spend(stack, player, LivingEntity.getSlotForHand(hand));
                player.getCooldowns().addCooldown(this, spec.cooldown);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (spec.use != GearSpec.Use.SPRAY && spec.use != GearSpec.Use.THROW)
            return InteractionResultHolder.pass(stack);
        if (!ready(stack, player)) {
            empty(level, player);
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            if (spec.use == GearSpec.Use.SPRAY) {
                spray(server, player);
                spend(stack, player, LivingEntity.getSlotForHand(hand));
            } else {
                ThrownGear thrown = new ThrownGear(level, player);
                thrown.setItem(stack);
                thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.3f, 1);
                level.addFreshEntity(thrown);
                level.playSound(null, player.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.5f, 0.6f);
                stack.consume(1, player);
            }
            player.getCooldowns().addCooldown(this, spec.cooldown);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return spec.use == GearSpec.Use.DRINK ? UseAnim.DRINK : super.getUseAnimation(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return spec.use == GearSpec.Use.DRINK ? 32 : super.getUseDuration(stack, entity);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (spec.use != GearSpec.Use.DRINK)
            return super.finishUsingItem(stack, level, user);
        if (level instanceof ServerLevel server)
            spec.actions.forEach(action -> action.entity(server, user, user, user.position()));
        if (spec.fluid != null) { // a flask: a swig from its tank, the item stays
            if (!level.isClientSide)
                spend(stack, user, EquipmentSlot.MAINHAND);
            return stack;
        }
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (user instanceof Player player)
            return ItemUtils.createFilledResult(stack, player, bottle);
        stack.shrink(1);
        return stack.isEmpty() ? bottle : stack;
    }

    private void spray(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(spec.range)), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        boolean blocked = hit.getType() != HitResult.Type.MISS;
        double reach = blocked ? Math.min(spec.range, Math.sqrt(SableCompat.distanceSqr(level, hit.getLocation(), eye))) : spec.range;
        Vec3 end = eye.add(look.scale(reach));
        Set<BlockPos> cells = new HashSet<>();
        for (int d = 1; d <= Mth.ceil(reach); d++) {
            Vec3 at = eye.add(look.scale(Math.min(d, reach)));
            around(cells, BlockPos.containing(at), 1);
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3, 0.15, 0.15, 0.15, 0.02);
        }
        if (blocked)
            around(cells, hit.getBlockPos().relative(hit.getDirection()), 1); // on a Sable contraption the hit has its own coordinates
        level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.4f, 1.4f);
        apply(level, player, eye, new AABB(eye, end).inflate(1), cells);
    }

    static void around(Set<BlockPos> cells, BlockPos centre, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-radius, -radius, -radius), centre.offset(radius, radius, radius)))
            cells.add(pos.immutable());
    }

    /** All actions on every living entity in the box (not the user, nor players they may not harm) and on the cells. */
    void apply(ServerLevel level, @Nullable LivingEntity user, Vec3 from, AABB box, Set<BlockPos> cells) {
        for (Entity entity : level.getEntities(user, box))
            if (entity instanceof LivingEntity target && target.isAlive()
                && !(target instanceof Player other && user instanceof Player player && !player.canHarmPlayer(other))
                && (!spec.hostile || target instanceof Enemy && !BoundVex.isBound(target)))
                spec.actions.forEach(action -> action.entity(level, user, target, from));
        if (spec.self && user != null && box.intersects(user.getBoundingBox()) && user.isAlive())
            spec.actions.forEach(action -> action.entity(level, user, user, from));
        for (BlockPos pos : cells)
            if (level.isLoaded(pos))
                spec.actions.forEach(action -> action.block(level, user, pos));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (spec.fluid != null)
            tooltip.add(Component.translatable("createevenmorerecipes.gear.tank", contents(stack).getAmount(), spec.tank));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return spec.fluid != null ? !contents(stack).isEmpty() : super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return spec.fluid != null ? Math.round(13f * contents(stack).getAmount() / spec.tank) : super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return spec.fluid != null ? 0x6FA8DC : super.getBarColor(stack);
    }
}
