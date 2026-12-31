package com.more_recipes.even_more_recipes.fluids.lube;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;

/** A wax crayon: colours sign text like a dye, without being one (so it never counts as a dye in recipes). */
public class CrayonItem extends Item implements SignApplicator {

    private final DyeColor color;

    public CrayonItem(Properties properties, DyeColor color) {
        super(properties);
        this.color = color;
    }

    @Override
    public boolean tryApplyToSign(Level level, SignBlockEntity sign, boolean front, Player player) {
        if (!sign.updateText(text -> text.setColor(color), front))
            return false;
        level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
        return true;
    }
}
