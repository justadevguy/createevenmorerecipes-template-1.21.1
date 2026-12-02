package com.more_recipes.even_more_recipes.compressed_packager;

import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create's packager, sped up by a Packager Drive facing it. Create's packager makes or opens one package per
 * {@link PackagerBlockEntity#CYCLE} (20) ticks, counting {@code animationTicks} down by one each tick. This one
 * counts down {@link PackagerDriveBlockEntity#speedMultiplier} times as fast. Without a turning drive it runs at
 * Create's speed.
 */
public class CompressedPackagerBlockEntity extends PackagerBlockEntity {

    /** Extra countdown steps owed from fractional multipliers. Runs on both sides, like the countdown itself. */
    private float extraSteps;

    public CompressedPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the packager's inventory only for its own type. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<CompressedPackagerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }

    @Override
    public void tick() {
        super.tick();
        if (animationTicks <= 1) {
            extraSteps = 0;
            return;
        }
        extraSteps += speedMultiplier() - 1;
        // Stop at 1: Create's own tick takes the last step, which finishes the package and wakes the frogports.
        while (extraSteps >= 1 && animationTicks > 1) {
            animationTicks--;
            extraSteps--;
        }
    }

    /** The fastest Packager Drive facing this packager (1 without one). */
    public float speedMultiplier() {
        float multiplier = 1;
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof PackagerDriveBlockEntity drive
                && drive.getBlockState().getValue(PackagerDriveBlock.FACING) == side.getOpposite())
                multiplier = Math.max(multiplier, drive.speedMultiplier());
        return multiplier;
    }
}
