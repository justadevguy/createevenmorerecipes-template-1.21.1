package com.more_recipes.even_more_recipes.gasworks.acetylene;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Carbide Helmet Lamp: worn on the head, it burns 1 mB of Acetylene a second while it is dark and gives Night
 * Vision. It gives no armour.
 */
public class HelmetLampItem extends AcetyleneToolItem implements Equipable {

    /** It lights up below this light level at the eyes. */
    private static final int DARK = 8;
    /** Night Vision flickers under 200 ticks left, so each second tops it up past that. */
    private static final int EFFECT_TICKS = 240;

    public HelmetLampItem(Properties properties) {
        super(properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 20 != 0 || !(entity instanceof Player player)
            || player.getItemBySlot(EquipmentSlot.HEAD) != stack)
            return;
        if (level.getMaxLocalRawBrightness(BlockPos.containing(player.getEyePosition())) >= DARK)
            return;
        if (spend(stack, player.getAbilities().instabuild, 1))
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EFFECT_TICKS, 0, true, false, true));
    }
}
