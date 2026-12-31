package com.more_recipes.even_more_recipes.postal.gauge;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.logext.LogExtBlock;
import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Gauge Status Frame: a Factory Gauge plate (Logistics Extensions framework) whose glowing border shows the gauge's state:
 * green (every panel with an item satisfied), amber (short but a delivery covers it, or paused by redstone), red (short with
 * nothing on its way), dark (no panel has an item). The block entity sets {@link #STATUS}; it gives light {@value #LIGHT} while
 * not dark.
 */
public class GaugeStatusBlock extends LogExtBlock {

    public static final int LIGHT = 7;

    public enum Status implements StringRepresentable {
        OFF(0), RED(5), AMBER(10), GREEN(15);

        /** The comparator signal for the state. */
        public final int signal;

        Status(int signal) {
            this.signal = signal;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        /** The state of a gauge's active panels (a few booleans each: the gauge's own stock check fills them). */
        public static Status of(List<FactoryPanelBehaviour> panels) {
            boolean any = false;
            boolean amber = false;
            for (FactoryPanelBehaviour panel : panels) {
                if (panel.getFilter().isEmpty())
                    continue;
                any = true;
                if (panel.satisfied)
                    continue;
                if (panel.redstonePowered || panel.promisedSatisfied)
                    amber = true;
                else
                    return RED;
            }
            return !any ? OFF : amber ? AMBER : GREEN;
        }
    }

    public static final EnumProperty<Status> STATUS = EnumProperty.create("status", Status.class);

    public GaugeStatusBlock(BlockBehaviour.Properties properties, LogExtKind kind,
                            Supplier<BlockEntityType<LogExtBlockEntity>> type) {
        super(properties, kind, type);
        registerDefaultState(defaultBlockState().setValue(STATUS, Status.OFF).setValue(FACING, Direction.DOWN));
    }

    public static BlockBehaviour.Properties light(BlockBehaviour.Properties properties) {
        return properties.lightLevel(state -> state.getValue(STATUS) == Status.OFF ? 0 : LIGHT);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STATUS);
    }
}
