package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

/** Average ripeness of the crops in the field in front: {@value #WIDTH} wide, {@value #WIDTH} deep, at the panel's height and
 * the two layers below. Lamp and signal when every crop is ripe. */
public class CropMeterBlockEntity extends PanelBlockEntity {

    public static final int WIDTH = 9;

    private long scanned = Long.MIN_VALUE;
    private Reading last = Reading.EMPTY;

    public CropMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    protected Reading measure() {
        long time = level.getGameTime();
        if (scanned == Long.MIN_VALUE || time - scanned >= 20) {
            last = scan();
            scanned = time;
        }
        return last;
    }

    private Reading scan() {
        Direction facing = getBlockState().getValue(PanelBlock.FACING);
        Direction side = facing.getClockWise();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        float sum = 0;
        int crops = 0, ripe = 0;
        for (int ahead = 0; ahead < WIDTH; ahead++)
            for (int across = -WIDTH / 2; across <= WIDTH / 2; across++)
                for (int down = 0; down <= 2; down++) {
                    at.setWithOffset(worldPosition, facing.getStepX() * ahead + side.getStepX() * across, -down,
                        facing.getStepZ() * ahead + side.getStepZ() * across);
                    if (!level.isLoaded(at))
                        continue;
                    float age = ripeness(level.getBlockState(at));
                    if (age < 0)
                        continue;
                    crops++;
                    sum += age;
                    if (age >= 1)
                        ripe++;
                }
        if (crops == 0)
            return new Reading(0f, "--", 0, false, false, List.of(line("no_crops")));
        float average = sum / crops;
        boolean all = ripe == crops;
        return new Reading(average, (int) (average * 100) + "%", (int) (average * 15), all, all,
            List.of(line("ripeness", (int) (average * 100)), line("ripe_count", ripe, crops)));
    }

    /** 0..1 for a crop with an {@code age} property, -1 for anything else. */
    private static float ripeness(BlockState state) {
        Block block = state.getBlock();
        if (!(block instanceof CropBlock || block instanceof StemBlock || block instanceof NetherWartBlock
            || block instanceof SweetBerryBushBlock))
            return -1;
        for (Property<?> property : state.getProperties())
            if (property instanceof IntegerProperty age && property.getName().equals("age")) {
                int max = Collections.max(age.getPossibleValues());
                // Crops that extend CropBlock may stop short of the property's top value.
                if (block instanceof CropBlock crop)
                    max = crop.getMaxAge();
                return Math.min(1f, (float) state.getValue(age) / max);
            }
        return -1;
    }
}
