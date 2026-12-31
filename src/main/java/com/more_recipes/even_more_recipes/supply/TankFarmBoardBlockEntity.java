package com.more_recipes.even_more_recipes.supply;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/** Reads the network's tanks every {@link #INTERVAL} ticks: totals for goggles and the Display Link, a fill signal. */
public class TankFarmBoardBlockEntity extends NetworkBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    public static final int GOGGLE_ROWS = 8;

    private List<NetworkTanks.Entry> totals = new ArrayList<>();
    private int signal;
    private int timer;

    public TankFarmBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public List<NetworkTanks.Entry> totals() {
        return totals;
    }

    public int signal() {
        return signal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer % INTERVAL != 0)
            return;
        List<NetworkTanks.Entry> now = NetworkTanks.totals(level, network);
        if (same(now, totals))
            return;
        totals = now;
        long amount = 0;
        long capacity = 0;
        for (NetworkTanks.Entry entry : now) {
            amount += entry.amount();
            capacity += entry.capacity();
        }
        int next = capacity <= 0 || amount <= 0 ? 0 : 1 + (int) (amount * 14 / capacity);
        if (next != signal) {
            signal = next;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        sendData();
    }

    private static boolean same(List<NetworkTanks.Entry> a, List<NetworkTanks.Entry> b) {
        if (a.size() != b.size())
            return false;
        for (int i = 0; i < a.size(); i++)
            if (a.get(i).amount() != b.get(i).amount() || a.get(i).capacity() != b.get(i).capacity()
                || !FluidStack.isSameFluidSameComponents(a.get(i).fluid(), b.get(i).fluid()))
                return false;
        return true;
    }

    /** One line per fluid: "Water 12 B / 16 B". */
    public static Component line(NetworkTanks.Entry entry) {
        return Component.translatable("createevenmorerecipes.tank_farm_board.line", entry.fluid().getHoverName(),
            FluidStock.format(entry.amount()), FluidStock.format(entry.capacity()));
    }

    public void report(Player player) {
        List<NetworkTanks.Entry> now = NetworkTanks.totals(level, network);
        if (now.isEmpty()) {
            player.sendSystemMessage(Component.translatable("createevenmorerecipes.tank_farm_board.none")
                .withStyle(ChatFormatting.GRAY));
            return;
        }
        now.forEach(entry -> player.sendSystemMessage(line(entry)));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.tank_farm_board")));
        if (totals.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.tank_farm_board.none")
                .withStyle(ChatFormatting.GRAY)));
        for (int i = 0; i < Math.min(GOGGLE_ROWS, totals.size()); i++)
            tooltip.add(Component.literal("    ").append(line(totals.get(i)).copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        ListTag list = new ListTag();
        for (NetworkTanks.Entry entry : totals) {
            CompoundTag row = new CompoundTag();
            row.put("Fluid", entry.fluid().save(registries));
            row.putLong("Amount", entry.amount());
            row.putLong("Capacity", entry.capacity());
            list.add(row);
        }
        tag.put("Totals", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        List<NetworkTanks.Entry> rows = new ArrayList<>();
        for (Tag each : tag.getList("Totals", Tag.TAG_COMPOUND)) {
            CompoundTag row = (CompoundTag) each;
            FluidStack fluid = FluidStack.parseOptional(registries, row.getCompound("Fluid"));
            if (!fluid.isEmpty())
                rows.add(new NetworkTanks.Entry(fluid, row.getLong("Amount"), row.getLong("Capacity")));
        }
        totals = rows;
    }
}
