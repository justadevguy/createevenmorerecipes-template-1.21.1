package com.more_recipes.even_more_recipes.postal.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.link.LinkExtBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Link Lantern: lights up ({@code LIT}, light 15) and gives 15 on every side but the link's (and to a comparator) for
 * {@value #PULSE_TICKS} ticks every time its Stock Link answers a request (Create's {@code processRequest}, through
 * {@code LinkExt}, the same hook as the Link Ledger), with a soft chime when it lights. It counts the answers. Nothing is
 * looked up while idle: the countdown only runs while lit.
 */
public class LinkLanternBlockEntity extends LinkExtBlockEntity {

    public static final int PULSE_TICKS = 20;

    private int lit;
    private long answers;

    public LinkLanternBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public long answers() {
        return answers;
    }

    @Override
    public void sent(ItemStack stack, int count) {
        answers++;
        boolean wasDark = lit == 0;
        lit = PULSE_TICKS;
        setChanged();
        if (wasDark)
            setLit(true);
    }

    private void setLit(boolean on) {
        if (level == null)
            return;
        BlockState state = getBlockState();
        if (state.hasProperty(LinkLanternBlock.LIT) && state.getValue(LinkLanternBlock.LIT) != on)
            level.setBlock(worldPosition, state.setValue(LinkLanternBlock.LIT, on), Block.UPDATE_CLIENTS);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        sendData(); // the answer count for goggles, at most twice a pulse
        if (on)
            level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.6f, 1.4f);
    }

    @Override
    public int redstoneSignal() {
        return lit > 0 ? 15 : 0;
    }

    @Override
    public int comparatorSignal() {
        return redstoneSignal();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || lit == 0)
            return;
        if (--lit == 0)
            setLit(false);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Lit", lit);
        tag.putLong("Answers", answers);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        lit = tag.getInt("Lit");
        answers = tag.getLong("Answers");
    }

    private MutableComponent answersLine() {
        return Component.translatable("createevenmorerecipes.postal.lantern.answers", answers);
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(answersLine());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        String label = LinkLabelHolder.labelOf(link());
        if (label != null)
            tooltip.add(line(Component.translatable("createevenmorerecipes.postal.lantern.label", label), ChatFormatting.GOLD));
        tooltip.add(line(answersLine(), lit > 0 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
    }
}
