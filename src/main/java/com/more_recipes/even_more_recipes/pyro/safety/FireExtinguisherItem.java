package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.oilworks.safety.FireFoam;
import com.more_recipes.even_more_recipes.pyro.OpenFireBlock;
import com.more_recipes.even_more_recipes.pyro.charring.TaperBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The Fire Extinguisher: {@link #CAPACITY} mB of Fire Foam (Spout, or right-click a tank of it). Right-click sprays a cone up to
 * {@link #REACH} blocks ahead ({@link #SPRAY_COST} mB, {@link #COOLDOWN} tick cooldown): fire blocks go out, lit campfires, candles,
 * Tapers and open fires (Fire Pit, Bonfire, Fireplace; their fuel stays) are put out, burning mobs stop burning, mobs that water
 * hurts take {@link #WATER_DAMAGE}, and flammable vapour / Oil Slicks at the end of the cone are smothered ({@link FireFoam#smother}).
 */
public class FireExtinguisherItem extends Item {

    public static final int CAPACITY = 2000;
    public static final int SPRAY_COST = 25;
    public static final int REACH = 6;
    public static final int COOLDOWN = 10;
    public static final float WATER_DAMAGE = 3f;
    private static final int BAR_COLOR = 0xF4F4F4;

    public FireExtinguisherItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    /** The item fluid handler: Fire Foam only. */
    public static class Handler extends FluidHandlerItemStack {
        public Handler(ItemStack container) {
            super(Canisters.FLUID_CONTENT, container, CAPACITY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return FireFoam.isFoam(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return FireFoam.isFoam(fluid);
        }
    }

    /** Right-click a block: refill from its tank if it holds foam and we have room, otherwise spray. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        ItemStack stack = context.getItemInHand();
        FluidStack held = contents(stack);
        int space = CAPACITY - held.getAmount();
        if (space <= 0)
            return InteractionResult.PASS;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face);
        if (handler == null)
            return InteractionResult.PASS;
        FluidStack probe = handler.drain(space, IFluidHandler.FluidAction.SIMULATE);
        if (!FireFoam.isFoam(probe))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        FluidStack taken = handler.drain(probe, IFluidHandler.FluidAction.EXECUTE);
        if (taken.isEmpty())
            return InteractionResult.PASS;
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(taken.copyWithAmount(held.getAmount() + taken.getAmount())));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.6f, 1.2f);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        FluidStack held = contents(stack);
        boolean creative = player.getAbilities().instabuild;
        if (!creative && held.getAmount() < SPRAY_COST) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.extinguisher_empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            spray(server, player);
            if (!creative) {
                held.shrink(SPRAY_COST);
                stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held));
            }
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void spray(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double reach = hit.getType() == HitResult.Type.MISS ? REACH : Math.min(REACH, hit.getLocation().distanceTo(eye) + 1);
        boolean fizz = false;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int d = 1; d <= Math.ceil(reach); d++) {
            Vec3 at = eye.add(look.scale(Math.min(d, reach)));
            int r = d < 4 ? 1 : 2;
            BlockPos c = BlockPos.containing(at);
            for (int x = -r; x <= r; x++)
                for (int y = -r; y <= r; y++)
                    for (int z = -r; z <= r; z++)
                        fizz |= douse(level, p.set(c.getX() + x, c.getY() + y, c.getZ() + z), player);
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3 + d, 0.15 * r, 0.15 * r, 0.15 * r, 0.02);
        }
        Vec3 end = eye.add(look.scale(reach));
        for (Entity e : level.getEntities(player, new AABB(eye, end).inflate(1.5))) {
            if (e.isOnFire()) {
                e.clearFire();
                fizz = true;
            }
            if (e instanceof LivingEntity living && living.isSensitiveToWater())
                living.hurt(level.damageSources().playerAttack(player), WATER_DAMAGE);
        }
        FireFoam.smother(level, BlockPos.containing(end), 2);
        level.playSound(null, player.blockPosition(), fizz ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.SNOW_STEP, SoundSource.PLAYERS, 0.7f, 1.4f);
    }

    /** Puts out what is at {@code pos}; true if it was burning. */
    private static boolean douse(ServerLevel level, BlockPos pos, Player player) {
        BlockState s = level.getBlockState(pos);
        if (s.isAir())
            return false;
        if (s.is(BlockTags.FIRE)) {
            level.removeBlock(pos, false);
            return true;
        }
        if (!s.hasProperty(BlockStateProperties.LIT) || !s.getValue(BlockStateProperties.LIT))
            return false;
        if (s.is(BlockTags.CAMPFIRES)) {
            CampfireBlock.dowse(player, level, pos, s);
        } else if (!(s.is(BlockTags.CANDLES) || s.is(BlockTags.CANDLE_CAKES) || s.getBlock() instanceof OpenFireBlock
            || s.getBlock() instanceof TaperBlock))
            return false;
        level.setBlock(pos, s.setValue(BlockStateProperties.LIT, false), Block.UPDATE_ALL_IMMEDIATE);
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !contents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(13, Math.round(13f * contents(stack).getAmount() / CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.pyro.extinguisher_foam", contents(stack).getAmount(), CAPACITY)
            .withStyle(ChatFormatting.GRAY));
    }
}
