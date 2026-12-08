package com.more_recipes.even_more_recipes.quartz.citrine;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.infrastructure.signals.FloodlightBlock;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The block entity of an Infrastructure Floodlight (added by the Quartz update's Citrine stage). It holds the fitted
 * Citrine Lens and, while the floodlight is lit with a lens, tracks the {@code minecraft:light} blocks of its beam:
 * level 15 in air every {@value #SPACING} blocks along its facing, up to {@value #RANGE} blocks, stopping at the
 * first solid block. {@link #refresh()} is the only place that touches the world, and the Floodlight only calls it
 * when LIT changes, the lens is fitted or taken out, or the block is broken: nothing runs per tick. A block placed
 * into the beam later does not move it (a light it replaces is simply dropped from the list when the beam goes out).
 */
public class FloodlightLensBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int RANGE = 32;
    public static final int SPACING = 4;
    static final String KEY = "createevenmorerecipes.citrine_lens.";

    private ItemStack lens = ItemStack.EMPTY;
    private final List<BlockPos> lights = new ArrayList<>();

    public FloodlightLensBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean hasLens() {
        return !lens.isEmpty();
    }

    /** Fits a lens (a copy of one) and lights the beam if the floodlight is on. Server only. */
    public void fitLens(ItemStack stack) {
        lens = stack.copyWithCount(1);
        sync();
        refresh();
    }

    /** Takes the lens out and puts the beam out. Server only. */
    public ItemStack removeLens() {
        ItemStack taken = lens;
        lens = ItemStack.EMPTY;
        sync();
        refresh();
        return taken;
    }

    /** Called when the floodlight is broken: puts the beam out and drops the lens. Server only. */
    public void onBroken() {
        clearLights();
        if (!lens.isEmpty() && level != null)
            Block.popResource(level, worldPosition, lens);
        lens = ItemStack.EMPTY;
    }

    /** Rebuilds the beam for the current state: lit with a lens makes it, anything else clears it. Server only. */
    public void refresh() {
        if (level == null || level.isClientSide)
            return;
        clearLights();
        BlockState state = getBlockState();
        if (lens.isEmpty() || !state.hasProperty(FloodlightBlock.LIT) || !state.getValue(FloodlightBlock.LIT))
            return;
        Direction facing = state.getValue(FloodlightBlock.FACING);
        BlockState light = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15);
        for (int i = 1; i <= RANGE; i++) {
            BlockPos at = worldPosition.relative(facing, i);
            if (!level.hasChunkAt(at))
                break;
            BlockState there = level.getBlockState(at);
            if (there.canOcclude())
                break;
            if (i % SPACING == 0 && there.isAir()) {
                level.setBlock(at, light, Block.UPDATE_ALL);
                lights.add(at);
            }
        }
        setChanged();
        sync();
    }

    private void clearLights() {
        if (lights.isEmpty())
            return;
        for (BlockPos at : lights)
            if (level != null && level.hasChunkAt(at) && level.getBlockState(at).is(Blocks.LIGHT))
                level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        lights.clear();
        setChanged();
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!lens.isEmpty())
            tag.put("Lens", lens.save(registries));
        if (!lights.isEmpty())
            tag.putLongArray("Lights", lights.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lens = tag.contains("Lens") ? ItemStack.parseOptional(registries, tag.getCompound("Lens")) : ItemStack.EMPTY;
        lights.clear();
        for (long packed : tag.getLongArray("Lights"))
            lights.add(BlockPos.of(packed));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.floodlight")));
        if (lens.isEmpty()) {
            CreateLang.builder().add(Component.translatable(KEY + "none").withStyle(ChatFormatting.DARK_GRAY)).forGoggles(tooltip, 1);
            return true;
        }
        CreateLang.builder()
            .add(Component.translatable(KEY + "lens").withStyle(ChatFormatting.GRAY)).space()
            .add(lens.getHoverName().copy().withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        if (!lights.isEmpty())
            CreateLang.builder()
                .add(Component.translatable(KEY + "beam", lights.size()).withStyle(ChatFormatting.YELLOW))
                .forGoggles(tooltip, 1);
        return true;
    }
}
