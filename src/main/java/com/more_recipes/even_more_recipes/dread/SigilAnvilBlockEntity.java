package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Fits a sigil into Dreadite gear; gear that has one and no sigil waiting has it taken out again. */
public class SigilAnvilBlockEntity extends KineticDevice {
    private final ItemStackHandler gear;
    private final ItemStackHandler sigil;
    private final ItemStackHandler out;

    public SigilAnvilBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        gear = parts.inputSlots("gear", 1, DreadSigils::isGear);
        sigil = parts.inputSlots("sigil", 1, stack -> !DreadSigils.sigilOf(stack).isEmpty());
        out = parts.outputSlots("result", 2);
        parts.cycle(100).minRpm(16).perRpm(32).when(() -> fitting() || removing())
            .room(() -> out.getStackInSlot(0).isEmpty() && out.getStackInSlot(1).isEmpty())
            .then(this::work);
    }

    private boolean fitting() {
        ItemStack piece = gear.getStackInSlot(0);
        return !piece.has(DreadSigils.SIGIL.get())
            && DreadSigils.fits(piece, DreadSigils.sigilOf(sigil.getStackInSlot(0)));
    }

    private boolean removing() {
        return gear.getStackInSlot(0).has(DreadSigils.SIGIL.get()) && sigil.getStackInSlot(0).isEmpty();
    }

    private void work() {
        ItemStack piece = gear.getStackInSlot(0);
        if (fitting()) {
            out.setStackInSlot(0, DreadSigils.fitted(piece, DreadSigils.sigilOf(sigil.getStackInSlot(0))));
            sigil.extractItem(0, 1, false);
        } else if (removing()) {
            out.setStackInSlot(0, DreadSigils.stripped(piece));
            out.setStackInSlot(1, DreadSigils.item(piece.get(DreadSigils.SIGIL.get())));
        } else {
            return;
        }
        gear.extractItem(0, 1, false);
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.3F);
    }
}
