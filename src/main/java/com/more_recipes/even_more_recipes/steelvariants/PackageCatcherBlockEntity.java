package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import com.simibubi.create.content.logistics.box.PackageEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Nine take-out slots that caught packages go into. */
public class PackageCatcherBlockEntity extends SmartDevice {

    private final ItemStackHandler caught = parts().outputSlots("caught", 9);

    public PackageCatcherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    void catchPackage(PackageEntity pkg) {
        ItemStack box = pkg.getBox();
        if (box.isEmpty())
            return;
        for (int i = 0; i < caught.getSlots(); i++) {
            if (!caught.getStackInSlot(i).isEmpty())
                continue;
            caught.setStackInSlot(i, box.copy());
            pkg.discard();
            level.playSound(null, worldPosition, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1f, 0.8f);
            parts().changed();
            return;
        }
    }
}
