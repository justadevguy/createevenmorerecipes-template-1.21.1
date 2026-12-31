package com.more_recipes.even_more_recipes.bitsbobs.storage;

import com.more_recipes.even_more_recipes.hardware.nailgun.NailGuns;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

/** What a click with a Nail Gun, Rivet Gun or Bolt Driver does on the Parts Hopper and the Parts Cabinet (server side). */
final class BitsStorageUse {

    private BitsStorageUse() {}

    static void refillGun(IItemHandler source, ItemStack gun, Player player, Level level, BlockPos pos) {
        int gained = NailGuns.refill(source, gun);
        if (gained > 0)
            level.playSound(null, pos, SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.BLOCKS, 0.6f, 1.4f);
        player.displayClientMessage(Component.translatable(gained > 0 ? "createevenmorerecipes.bitsbobs.refill.done"
            : "createevenmorerecipes.bitsbobs.refill.none", gun.getOrDefault(NailGuns.FASTENER_CREDIT.get(), 0)), true);
    }
}
