package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Stacked Legion munitions: set it on fire or shoot it, then run. It hurts everything near it and breaks no blocks. */
public class AmmoDumpBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final int FUSE = 60, CHAIN = 6;

    public AmmoDumpBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    public static void light(Level level, BlockPos pos, BlockState state, int fuse) {
        if (level.isClientSide || state.getValue(LIT))
            return;
        level.setBlockAndUpdate(pos, state.setValue(LIT, true));
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.5F, 0.8F);
        level.scheduleTick(pos, state.getBlock(), fuse);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LIT) || !(stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        light(level, pos, state, FUSE);
        if (stack.is(Items.FIRE_CHARGE))
            stack.consume(1, player);
        else
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        light(level, hit.getBlockPos(), state, FUSE);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT))
            detonate(level, pos, random);
    }

    /** Runs once, when the fuse is up (a scheduled tick): lights the dumps nearby, bursts and drops what survived. */
    private void detonate(ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-CHAIN, -2, -CHAIN), pos.offset(CHAIN, 2, CHAIN))) {
            BlockState near = level.getBlockState(other);
            if (near.is(this))
                light(level, other.immutable(), near, 10 + random.nextInt(15));
        }
        Vec3 at = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        level.explode(null, at.x, at.y, at.z, 5.0F, Level.ExplosionInteraction.NONE);
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "ruins/chest/dump")));
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).create(LootContextParamSets.CHEST);
        table.getRandomItems(params).forEach(stack -> Block.popResource(level, pos, stack));
        for (ServerPlayer player : level.players())
            if (SableCompat.distanceSqr(level, at, player.position()) <= 32 * 32)
                Ruins.award(player, "war_ruins/sabotage");
    }
}
