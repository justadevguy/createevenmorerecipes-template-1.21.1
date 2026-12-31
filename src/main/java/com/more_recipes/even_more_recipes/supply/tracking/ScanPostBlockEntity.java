package com.more_recipes.even_more_recipes.supply.tracking;

import com.more_recipes.even_more_recipes.logistics2.inline.InlineBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Records passing packages in the ledger under this post's name. */
public class ScanPostBlockEntity extends InlineBlockEntity implements IHaveGoggleInformation {

    /** How long the comparator reads 15 after a scan. */
    private static final int PULSE = 20;

    private String name = "";
    private String lastAddress = "";
    private int lastNumber;
    private int count;
    private long scannedAt = -PULSE;

    public ScanPostBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String postName() {
        return name.isBlank() ? getBlockState().getBlock().getName().getString() : name;
    }

    public void setName(String name) {
        this.name = name;
        notifyUpdate();
    }

    public String lastAddress() {
        return lastAddress;
    }

    public int lastNumber() {
        return lastNumber;
    }

    public int signal() {
        return level != null && level.getGameTime() - scannedAt < PULSE ? 15 : 0;
    }

    @Override
    protected void passed(ItemStack in, ItemStack out) {
        if (level == null || level.isClientSide || !PackageItem.isPackage(out))
            return;
        int number = Tracking.numberOf(out);
        if (number == 0)
            return;
        Tracking.record(level, out, "scanned", postName() + " (" + Tracking.place(level, worldPosition) + ")",
            PackageLedger.Status.IN_TRANSIT);
        scanned(number, out);
    }

    public int scanByHand(ServerLevel server, ItemStack box) {
        int number = Tracking.scanByHand(server, worldPosition, box, postName());
        scanned(number, box);
        return number;
    }

    private void scanned(int number, ItemStack box) {
        lastNumber = number;
        lastAddress = PackageItem.getAddress(box);
        count++;
        scannedAt = level.getGameTime();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        level.scheduleTick(worldPosition, getBlockState().getBlock(), PULSE);
        notifyUpdate();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    " + postName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.scan_post.count", count)
            .withStyle(ChatFormatting.GRAY)));
        if (lastNumber > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.scan_post.last",
                lastNumber, lastAddress.isBlank() ? "-" : lastAddress).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("PostName", name);
        tag.putString("LastAddress", lastAddress);
        tag.putInt("LastNumber", lastNumber);
        tag.putInt("Count", count);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        name = tag.getString("PostName");
        lastAddress = tag.getString("LastAddress");
        lastNumber = tag.getInt("LastNumber");
        count = tag.getInt("Count");
    }
}
