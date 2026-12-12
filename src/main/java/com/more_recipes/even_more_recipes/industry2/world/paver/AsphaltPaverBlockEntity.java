package com.more_recipes.even_more_recipes.industry2.world.paver;

import java.util.List;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Asphalt Paver: 9 slots of Asphalt. Every {@value #INTERVAL} ticks, while turning at {@value #MIN_RPM} RPM or more
 * and with no redstone signal, it lays Asphalt on the 3 ground blocks of the row one block ahead (dirt, grass, gravel,
 * sand, stone, path; only where the block above is free), 1 Asphalt each. It is a plain block entity tick, so it works
 * unchanged on a contraption that carries it forward.
 */
public class AsphaltPaverBlockEntity extends KineticBlockEntity {

    public static final int INTERVAL = 20;
    public static final float MIN_RPM = 16;
    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;

    public final ItemStackHandler inventory = new ItemStackHandler(9) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(AsphaltPavers.ASPHALT_ITEM.get());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int timer;

    public AsphaltPaverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || Math.abs(getSpeed()) < MIN_RPM)
            return;
        if (++timer < INTERVAL)
            return;
        timer = 0;
        if (level.hasNeighborSignal(worldPosition))
            return;
        pave();
    }

    /** True for the ground this machine replaces. */
    public static boolean paveable(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.STONE)
            || state.is(Blocks.DIRT_PATH);
    }

    private void pave() {
        Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        Direction side = facing.getClockWise();
        BlockPos row = worldPosition.relative(facing).below();
        boolean laid = false;
        for (int offset = -1; offset <= 1; offset++) {
            BlockPos ground = row.relative(side, offset);
            BlockPos above = ground.above();
            BlockState aboveState = level.getBlockState(above);
            if (!paveable(level.getBlockState(ground)) || !(aboveState.isAir() || (aboveState.canBeReplaced() && aboveState.getFluidState().isEmpty())))
                continue;
            if (!takeAsphalt())
                break;
            level.setBlock(ground, AsphaltPavers.ASPHALT.get().defaultBlockState(), Block.UPDATE_ALL);
            laid = true;
        }
        if (laid)
            level.playSound(null, worldPosition, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.7f, 0.8f);
    }

    private boolean takeAsphalt() {
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                inventory.extractItem(slot, 1, false);
                return true;
            }
        return false;
    }

    private int asphaltCount() {
        int count = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            count += inventory.getStackInSlot(slot).getCount();
        return count;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.asphalt_paver.stock", asphaltCount())));
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            Block.popResource(level, worldPosition, inventory.getStackInSlot(slot));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Inventory", inventory.serializeNBT(registries));
        compound.putInt("Timer", timer);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        timer = compound.getInt("Timer");
    }
}
