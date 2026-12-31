package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CompanyLedgerBlockEntity extends ContractBoardBlockEntity {
    public static final int ROWS = 8;

    public record Row(String name, int reputation, int completed, int level) {}

    private List<Row> rows = List.of();

    public CompanyLedgerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(100);
    }

    public List<Row> rows() {
        return rows;
    }

    /** The reputation level (1 to 5) of the best company, three per level. */
    @Override
    public int signal() {
        return rows.isEmpty() ? 0 : rows.getFirst().level() * 3;
    }

    @Override
    protected void refresh() {
        List<Row> now = ContractLedger.get(level.getServer()).top(ROWS).stream()
            .map(a -> new Row(a.name, a.reputation, a.completed, a.level())).toList();
        if (now.equals(rows))
            return;
        rows = now;
        notifyUpdate();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    protected List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.contract.companies").withStyle(ChatFormatting.GOLD));
        if (rows.isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.contract.no_companies"));
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            lines.add(Component.translatable("createevenmorerecipes.contract.company_row", i + 1, row.name(),
                Component.translatable("createevenmorerecipes.contract.level." + row.level()), row.reputation(),
                row.completed()));
        }
        return lines;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag list = new ListTag();
        for (Row row : rows) {
            CompoundTag entry = new CompoundTag();
            entry.putString("Name", row.name());
            entry.putInt("Reputation", row.reputation());
            entry.putInt("Completed", row.completed());
            entry.putInt("Level", row.level());
            list.add(entry);
        }
        tag.put("Companies", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        rows = tag.getList("Companies", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t)
            .map(t -> new Row(t.getString("Name"), t.getInt("Reputation"), t.getInt("Completed"), t.getInt("Level")))
            .toList();
    }
}
