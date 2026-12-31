package com.more_recipes.even_more_recipes.fluids.scale;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import java.util.function.Supplier;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Oil Expansion chat 10: the Control Room. */
public final class RefineryControl {

    public static final Supplier<DisplaySource> DISPLAY = DisplayKit.source("control_room", ControlRoomBlockEntity.class,
        DisplayKit.mode("status", ControlRoomBlockEntity::statusLines));

    public static final BlockKit<ControlRoomBlock, ControlRoomBlockEntity> CONTROL_ROOM =
        BlockKit.block("control_room", p -> new ControlRoomBlock(p, () -> RefineryControl.CONTROL_ROOM.type()),
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f).sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .entity(ControlRoomBlockEntity::new).display(DISPLAY);

    private RefineryControl() {}

    public static void init() {}
}
