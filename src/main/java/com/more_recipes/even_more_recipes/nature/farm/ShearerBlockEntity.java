package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Shearer: shears every shearable animal in reach (Sheep with wool, Mooshrooms, and any modded {@link IShearable}) and
 * keeps the drops in its nine-slot output buffer. One animal sheared is one job; it stops while the buffer is full.
 * Extract-only item handler.
 */
public class ShearerBlockEntity extends CropAreaBlockEntity {

    @Override
    public boolean isAnimalMachine() {
        return true;
    }

    private static final ItemStack SHEARS = new ItemStack(Items.SHEARS);
    private final IItemHandler outside = restricted(inventory, false, true);

    public ShearerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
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
        int done = 0;
        for (LivingEntity animal : entitiesInReach(server, radius, LivingEntity.class)) {
            if (done >= actions || !hasRoom())
                break;
            if (!(animal instanceof IShearable shearable) || !shearable.isShearable(null, SHEARS, server, animal.blockPosition()))
                continue;
            List<ItemStack> drops = shearable.onSheared(null, SHEARS, server, animal.blockPosition());
            for (ItemStack drop : drops) {
                ItemStack rest = ItemHandlerHelper.insertItemStacked(inventory, drop, false);
                if (!rest.isEmpty())
                    net.minecraft.world.Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, rest);
            }
            done++;
        }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.6f, 1.0f);
    }

    /** At least a few free slots, so a shearing's drops (wool, mushrooms) are never thrown on the floor. */
    private boolean hasRoom() {
        int free = 0;
        for (int i = 0; i < inventory.getSlots(); i++)
            if (inventory.getStackInSlot(i).isEmpty())
                free++;
        return free >= 2;
    }
}
