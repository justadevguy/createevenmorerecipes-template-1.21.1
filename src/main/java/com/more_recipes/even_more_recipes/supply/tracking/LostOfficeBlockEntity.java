package com.more_recipes.even_more_recipes.supply.tracking;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Every {@value #INTERVAL} ticks: picks up packages that have lain loose for {@value #LYING} ticks within
 * {@value #RANGE} blocks, and reads the ledger's overdue shipments for the goggles.
 */
public class LostOfficeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int RANGE = 12;
    public static final int INTERVAL = 40;
    public static final int LYING = 600;
    public static final int SLOTS = 18;
    private static final int LISTED = 5;

    private final ItemStackHandler held = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return PackageItem.isPackage(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    };

    private List<String> late = new ArrayList<>();
    private int lateCount;
    private int heldCount;

    public LostOfficeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(INTERVAL);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<LostOfficeBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.held);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int count() {
        int count = 0;
        for (int slot = 0; slot < held.getSlots(); slot++)
            if (!held.getStackInSlot(slot).isEmpty())
                count++;
        return count;
    }

    public int signal() {
        int count = count();
        return count == 0 ? 0 : 1 + count * 14 / SLOTS;
    }

    public ItemStack takeOne() {
        for (int slot = held.getSlots() - 1; slot >= 0; slot--)
            if (!held.getStackInSlot(slot).isEmpty())
                return held.extractItem(slot, 1, false);
        return ItemStack.EMPTY;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (!(level instanceof ServerLevel server))
            return;
        collect(server);
        long now = server.getServer().overworld().getGameTime();
        List<PackageLedger.Shipment> overdue = PackageLedger.get(server.getServer()).overdue(now, PackageLedger.MAX_RECORDS);
        List<String> rows = overdue.stream().limit(LISTED)
            .map(s -> "#" + s.number + " " + (s.address.isBlank() ? "-" : s.address)).toList();
        if (overdue.size() != lateCount || count() != heldCount || !rows.equals(late)) {
            late = new ArrayList<>(rows);
            lateCount = overdue.size();
            heldCount = count();
            sendData();
        }
    }

    private void collect(ServerLevel server) {
        // Entities live in world space, a block on a sub-level in its plot.
        Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        AABB area = AABB.ofSize(centre, RANGE * 2, RANGE * 2, RANGE * 2);
        for (PackageEntity loose : server.getEntitiesOfClass(PackageEntity.class, area,
            e -> e.isAlive() && !e.isPassenger() && e.tickCount >= LYING && PackageItem.isPackage(e.getBox()))) {
            ItemStack box = loose.getBox().copy();
            if (!ItemHandlerHelper.insertItem(held, box, false).isEmpty())
                return;
            loose.discard();
            Tracking.record(server, box, "recovered", Tracking.place(server, worldPosition),
                PackageLedger.Status.RECOVERED);
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int slot = 0; slot < held.getSlots(); slot++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                held.getStackInSlot(slot));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.lost_package_office")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.lost_office.held",
            heldCount, SLOTS).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.lost_office.overdue",
            lateCount).withStyle(lateCount > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY)));
        for (String row : late)
            tooltip.add(Component.literal("      " + row).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("HeldCount", count());
        tag.putInt("LateCount", lateCount);
        ListTag rows = new ListTag();
        late.forEach(row -> rows.add(StringTag.valueOf(row)));
        tag.put("Late", rows);
        if (!clientPacket)
            tag.put("Held", held.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        heldCount = tag.getInt("HeldCount");
        lateCount = tag.getInt("LateCount");
        late = new ArrayList<>();
        for (Tag row : tag.getList("Late", Tag.TAG_STRING))
            late.add(row.getAsString());
        if (!clientPacket && tag.contains("Held"))
            held.deserializeNBT(registries, tag.getCompound("Held"));
    }
}
