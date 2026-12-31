package com.more_recipes.even_more_recipes.workshop.meshes;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Repairs a worn mesh by hand: hold the kit in one hand and the mesh in the other, or click a Sifter with it. It gives
 * back a fixed number of uses, so it is worth much less on a high mesh than its Trip Anvil part.
 */
public class MeshPatchKitItem extends Item {

    private final int restores;

    public MeshPatchKitItem(Properties properties, int restores) {
        super(properties);
        this.restores = restores;
    }

    /** Server: patches {@code mesh} in place and uses up one kit; false if it is not a worn mesh. */
    public boolean patch(Player player, ItemStack kit, ItemStack mesh) {
        if (!mesh.is(Sifters.MESHES) || !mesh.isDamaged())
            return false;
        mesh.setDamageValue(Math.max(0, mesh.getDamageValue() - restores));
        if (!player.getAbilities().instabuild)
            kit.shrink(1);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1, 1);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack kit = player.getItemInHand(hand);
        ItemStack mesh = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!mesh.is(Sifters.MESHES) || !mesh.isDamaged())
            return InteractionResultHolder.pass(kit);
        if (!level.isClientSide)
            patch(player, kit, mesh);
        return InteractionResultHolder.sidedSuccess(kit, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("createevenmorerecipes.mesh_patch_kit.restores", restores)
            .withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
