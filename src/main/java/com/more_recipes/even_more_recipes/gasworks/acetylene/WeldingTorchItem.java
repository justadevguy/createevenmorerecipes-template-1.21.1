package com.more_recipes.even_more_recipes.gasworks.acetylene;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.mechanics.CorrosionData;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidDecay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The Welding Torch: right-click a rusting or leaking pipe, pump, valve or tank to weld it sound (no Pipe Patch needed),
 * or right-click the air with a damaged metal tool or armour piece (tag {@code weldable}) in the other hand to repair it.
 */
public class WeldingTorchItem extends AcetyleneToolItem {

    public static final TagKey<Item> WELDABLE = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "weldable"));
    public static final int PATCH_COST = 50;
    public static final int REPAIR_COST = 50;
    public static final int REPAIR_AMOUNT = 50;
    private static final int COOLDOWN = 10;

    public WeldingTorchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        if (player != null && level instanceof ServerLevel server && FluidDecay.handles(level.getBlockState(pos).getBlock())) {
            CorrosionData data = CorrosionData.get(server);
            if (data.stage(pos) > 0 && spend(stack, player.getAbilities().instabuild, PATCH_COST)) {
                data.clear(pos);
                server.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.6f);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.gasworks.welded"), true);
                return InteractionResult.CONSUME;
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack torch = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        boolean creative = player.getAbilities().instabuild;
        if (!other.is(WELDABLE) || !other.isDamaged() || (!creative && contents(torch).getAmount() < REPAIR_COST))
            return InteractionResultHolder.pass(torch);
        if (!level.isClientSide) {
            spend(torch, creative, REPAIR_COST);
            other.setDamageValue(Math.max(0, other.getDamageValue() - REPAIR_AMOUNT));
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.4f, 1.6f);
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResultHolder.sidedSuccess(torch, level.isClientSide);
    }
}
