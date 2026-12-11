package com.more_recipes.even_more_recipes.fluids2.propellant;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A throwable of the Propellants line: Incendiary Flask, Fire Pot, Smoke Canister, Flare Cartridge. Stacks to 16. */
public class FlaskItem extends Item {

    /** What the thrown item does where it lands. */
    public enum Kind { INCENDIARY, FIRE_POT, SMOKE, FLARE }

    private final Kind kind;

    public FlaskItem(Properties properties, Kind kind) {
        super(properties.stacksTo(16));
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPLASH_POTION_THROW,
            SoundSource.PLAYERS, 0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        if (!level.isClientSide) {
            ThrownFlask flask = new ThrownFlask(level, player);
            flask.setItem(stack);
            flask.shootFromRotation(player, player.getXRot(), player.getYRot(), -10.0f, 0.8f, 1.0f);
            level.addFreshEntity(flask);
        }
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
