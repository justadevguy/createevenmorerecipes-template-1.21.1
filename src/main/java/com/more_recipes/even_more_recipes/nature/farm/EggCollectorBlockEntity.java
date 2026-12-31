package com.more_recipes.even_more_recipes.nature.farm;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Egg Collector: takes an Egg from every adult Chicken in reach, once per {@value #ANIMAL_COOLDOWN} ticks per chicken
 * (kept in the chicken, so it never doubles with the egg a chicken lays on its own). One egg is one job; it stops while
 * the nine-slot buffer cannot take an Egg. Extract-only item handler.
 */
public class EggCollectorBlockEntity extends CropAreaBlockEntity {

    @Override
    public boolean isAnimalMachine() {
        return true;
    }

    public static final int ANIMAL_COOLDOWN = 3000;
    private static final String KEY = "cemr_egg_until";
    private final IItemHandler outside = restricted(inventory, false, true);

    public EggCollectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return true;
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        long now = server.getGameTime();
        int done = 0;
        for (Chicken chicken : entitiesInReach(server, radius, Chicken.class)) {
            if (done >= actions)
                break;
            if (chicken.isBaby() || !ItemHandlerHelper.insertItemStacked(inventory, new ItemStack(Items.EGG), true).isEmpty()
                || !cooldownOver(chicken, KEY, now, ANIMAL_COOLDOWN))
                continue;
            ItemHandlerHelper.insertItemStacked(inventory, new ItemStack(Items.EGG), false);
            done++;
        }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, 0.5f, 1.0f);
    }
}
