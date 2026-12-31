package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Reads the well beside it once a second, for goggles, a Display Link and a comparator. */
public class WellLoggerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final String KEY = "createevenmorerecipes.fluids.well_logger.";

    private boolean found;
    private DeepReservoir deep = DeepReservoir.NONE;
    private int shallowDepth;
    private int shallowLeft;
    private int shallowCapacity;

    public WellLoggerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** How full the reservoir the well draws from is, 0 to 15 (0 without a Wellhead). */
    public int signal() {
        if (!found)
            return 0;
        boolean useDeep = deep.accessible();
        int capacity = useDeep ? deep.capacityBuckets() : shallowCapacity;
        double left = useDeep ? deep.remainingMb() / 1000.0 : shallowLeft;
        return capacity <= 0 || left <= 0 ? 0 : (int) Math.min(15, 1 + 14 * left / capacity);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % 20 != 0)
            return;
        CompoundTag before = report();
        int signalBefore = signal();
        read(server);
        if (signalBefore != signal())
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (!before.equals(report())) {
            setChanged();
            sendData();
        }
    }

    private void read(ServerLevel server) {
        found = false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!(server.getBlockEntity(worldPosition.relative(side)) instanceof WellheadBlockEntity well))
                continue;
            ChunkPos pos = well.depositChunk();
            LevelChunk chunk = server.getChunk(pos.x, pos.z);
            OilDeposit shallow = OilDeposits.get(server, chunk);
            deep = DeepReservoirs.get(server, chunk);
            shallowDepth = shallow.exists() ? DeepReservoirs.shallowDepth(server.getSeed(), pos) : 0;
            shallowCapacity = shallow.capacityBuckets();
            shallowLeft = (int) (shallow.remainingMb() / 1000);
            found = true;
            return;
        }
    }

    /** The lines shown by goggles and on a Display Link. */
    public List<MutableComponent> lines() {
        List<MutableComponent> lines = new ArrayList<>();
        if (!found) {
            lines.add(Component.translatable(KEY + "no_well"));
            return lines;
        }
        lines.add(shallowDepth > 0 ? Component.translatable(KEY + "shallow", shallowDepth, shallowLeft, shallowCapacity)
            : Component.translatable(KEY + "no_shallow"));
        lines.add(deep.exists() ? Component.translatable(KEY + "deep", deep.depth(), deep.remainingMb() / 1000, deep.capacityBuckets())
            : Component.translatable(KEY + "no_deep"));
        if (deep.exists())
            lines.add(Component.translatable(KEY + "pressure", deep.currentBar(),
                (int) Math.ceil(deep.depth() * DeepReservoir.FLOW_SHARE)));
        lines.add(Component.translatable(KEY + "hole", deep.drilled(), deep.cased()));
        if (deep.gushing())
            lines.add(Component.translatable(KEY + "gushing"));
        else if (deep.perforated())
            lines.add(Component.translatable(KEY + "perforated"));
        return lines;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        for (MutableComponent line : lines())
            tooltip.add(Component.literal("    ").append(line.withStyle(ChatFormatting.GRAY)));
        return true;
    }

    private CompoundTag report() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Found", found);
        DeepReservoir.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, deep).result().ifPresent(n -> tag.put("Deep", n));
        tag.putInt("ShallowDepth", shallowDepth);
        tag.putInt("ShallowLeft", shallowLeft);
        tag.putInt("ShallowCapacity", shallowCapacity);
        return tag;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Report", report());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        CompoundTag report = tag.getCompound("Report");
        found = report.getBoolean("Found");
        deep = DeepReservoir.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, report.get("Deep")).result().orElse(DeepReservoir.NONE);
        shallowDepth = report.getInt("ShallowDepth");
        shallowLeft = report.getInt("ShallowLeft");
        shallowCapacity = report.getInt("ShallowCapacity");
    }
}
