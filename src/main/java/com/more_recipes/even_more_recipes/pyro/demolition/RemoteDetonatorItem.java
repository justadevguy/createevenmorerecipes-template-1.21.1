package com.more_recipes.even_more_recipes.pyro.demolition;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.homestead.mining.BlastingKegBlock;
import com.more_recipes.even_more_recipes.pyro.Ignitable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Remote Detonator: sneak + right-click a Blasting Keg, Quarry / Trench / Terrace Charge, Dynamite Stick or any {@link Ignitable}
 * block (Mortar, Fire Pit, ...) to link it (again to unlink), up to {@value #MAX_LINKS}, all in one dimension. Right-click in the air
 * lights every linked block within {@value #RANGE} blocks of you (loaded chunks only; distance through {@code SableCompat});
 * sneak + right-click in the air clears the links. The links live in the stack's custom data ({@code Links}, {@code Dim}).
 */
public class RemoteDetonatorItem extends Item {

    public static final int MAX_LINKS = 16;
    public static final int RANGE = 64;
    public static final int COOLDOWN = 40;

    public RemoteDetonatorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** True for a block the detonator can link. */
    public static boolean linkable(BlockState state) {
        return state.getBlock() instanceof BlastingKegBlock || state.getBlock() instanceof Ignitable;
    }

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void store(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** The linked positions (never more than {@link #MAX_LINKS}). */
    public static List<BlockPos> links(ItemStack stack) {
        List<BlockPos> out = new ArrayList<>();
        for (long packed : data(stack).getLongArray("Links"))
            out.add(BlockPos.of(packed));
        return out;
    }

    private static void saveLinks(ItemStack stack, String dim, List<BlockPos> links) {
        CompoundTag tag = data(stack);
        tag.putLongArray("Links", links.stream().mapToLong(BlockPos::asLong).toArray());
        tag.putString("Dim", dim);
        store(stack, tag);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || !player.isShiftKeyDown() || !linkable(level.getBlockState(pos)))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack stack = context.getItemInHand();
            String dim = level.dimension().location().toString();
            List<BlockPos> links = data(stack).getString("Dim").equals(dim) ? links(stack) : new ArrayList<>();
            boolean removed = links.remove(pos);
            if (!removed && links.size() >= MAX_LINKS) {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.remote_full", MAX_LINKS), true);
                return InteractionResult.FAIL;
            }
            if (!removed)
                links.add(pos);
            saveLinks(stack, dim, links);
            player.displayClientMessage(Component.translatable(removed ? "createevenmorerecipes.pyro.remote_unlinked"
                : "createevenmorerecipes.pyro.remote_linked", links.size(), MAX_LINKS), true);
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, removed ? 0.8f : 1.4f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(level instanceof ServerLevel server))
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        if (player.isShiftKeyDown()) {
            store(stack, new CompoundTag());
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.remote_cleared"), true);
            return InteractionResultHolder.success(stack);
        }
        List<BlockPos> links = links(stack);
        if (links.isEmpty() || !data(stack).getString("Dim").equals(level.dimension().location().toString())) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.remote_none"), true);
            return InteractionResultHolder.fail(stack);
        }
        int fired = 0;
        double reach = (double) RANGE * RANGE;
        Vec3 here = player.position();
        for (BlockPos pos : links) {
            if (!server.isLoaded(pos) || SableCompat.distanceSqr(server, here, Vec3.atCenterOf(pos)) > reach)
                continue;
            BlockState state = server.getBlockState(pos);
            if (state.getBlock() instanceof BlastingKegBlock keg) {
                if (!state.getValue(BlastingKegBlock.LIT)) {
                    keg.ignite(server, pos, state);
                    fired++;
                }
            } else if (state.getBlock() instanceof Ignitable ignitable && ignitable.canIgnite(server, pos, state)
                && ignitable.ignite(server, pos, state, player))
                fired++;
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        server.playSound(null, player.blockPosition(), SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.PLAYERS, 0.8f, 1.2f);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.remote_fired", fired, links.size()), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("createevenmorerecipes.pyro.remote_links", links(stack).size(), MAX_LINKS)
            .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
