package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Calloy Auto-Planter BE: scans a 5x5 area (radius 2, y-1..y+1) every 40 ticks when >= 8 RPM.
 * Harvests mature {@link CropBlock}s into its 9-slot buffer and replants seeds from the buffer onto empty farmland.
 */
public class CalloyAutoPlanterBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 4.0;
    public static final int INTERVAL = 40;
    public static final int RADIUS = 2;

    public final ItemStackHandler inv = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int cooldown = INTERVAL;

    public CalloyAutoPlanterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler() {
        return inv;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !(level instanceof ServerLevel sl))
            return;
        if (Math.abs(getSpeed()) < 8f)
            return;
        if (--cooldown > 0)
            return;
        cooldown = INTERVAL;

        boolean acted = false;
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx == 0 && dz == 0)
                    continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = worldPosition.offset(dx, dy, dz);
                    BlockState st = sl.getBlockState(p);
                    if (st.getBlock() instanceof CropBlock crop && crop.isMaxAge(st)) {
                        List<ItemStack> drops = Block.getDrops(st, sl, p, null);
                        sl.setBlock(p, crop.getStateForAge(0), Block.UPDATE_ALL);
                        for (ItemStack d : drops) {
                            ItemStack rem = ItemHandlerHelper.insertItemStacked(inv, d.copy(), false);
                            if (!rem.isEmpty())
                                Containers.dropItemStack(sl, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, rem);
                        }
                        acted = true;
                    } else if (st.isAir() && sl.getBlockState(p.below()).getBlock() instanceof FarmBlock) {
                        if (plantSeed(sl, p))
                            acted = true;
                    }
                }
            }
        }
        if (acted)
            sl.playSound(null, worldPosition, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.5f, 1.0f);
    }

    private boolean plantSeed(ServerLevel sl, BlockPos pos) {
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s.isEmpty() || !(s.getItem() instanceof BlockItem bi))
                continue;
            if (bi.getBlock() instanceof CropBlock crop) {
                BlockState planted = crop.defaultBlockState();
                if (planted.canSurvive(sl, pos)) {
                    sl.setBlock(pos, planted, Block.UPDATE_ALL);
                    inv.extractItem(i, 1, false);
                    return true;
                }
            }
        }
        return false;
    }

    public void dropContents() {
        if (level == null || level.isClientSide)
            return;
        for (int i = 0; i < inv.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), inv.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inv", inv.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inv.deserializeNBT(registries, tag.getCompound("Inv"));
    }
}
