package com.more_recipes.even_more_recipes.gear;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.more_recipes.even_more_recipes.canister.Canisters;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** Gear in an armour slot: its actions work on the wearer once a second. */
public class WornGearItem extends GearItem implements Equipable {

    public WornGearItem(Properties properties, GearSpec spec) {
        super(properties, spec);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return spec.slot;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean selected) {
        if (level instanceof ServerLevel server && entity.tickCount % 20 == 0 && entity instanceof LivingEntity wearer
            && wearer.getItemBySlot(spec.slot) == stack) {
            if (spec.use == GearSpec.Use.TANK)
                refill(stack, wearer);
            else if (spend(stack, wearer, spec.slot))
                spec.actions.forEach(action -> action.entity(server, wearer, wearer, wearer.position()));
        }
    }

    /** Tops up what the wearer holds, when it takes this fluid. */
    private void refill(ItemStack tank, LivingEntity wearer) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = wearer.getItemInHand(hand);
            if (!(held.getItem() instanceof GearItem gear) || gear.spec.fluid == null || gear.spec.use == GearSpec.Use.TANK)
                continue;
            FluidStack mine = contents(tank), theirs = contents(held);
            if (!gear.spec.accepts(mine) || !theirs.isEmpty() && !FluidStack.isSameFluidSameComponents(mine, theirs))
                continue;
            int moved = Math.min(Math.min(spec.perUse, mine.getAmount()), gear.spec.tank - theirs.getAmount());
            if (moved <= 0)
                continue;
            held.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(mine.copyWithAmount(theirs.getAmount() + moved)));
            tank.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(mine.copyWithAmount(mine.getAmount() - moved)));
        }
    }
}
