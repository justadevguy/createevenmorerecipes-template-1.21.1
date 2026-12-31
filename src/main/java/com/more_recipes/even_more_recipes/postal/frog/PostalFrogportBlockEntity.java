package com.more_recipes.even_more_recipes.postal.frog;

import java.util.List;

import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Create's frogport for the Postal frogport family; goggles show its reach and throw speed (with a Frog Pond). */
public class PostalFrogportBlockEntity extends CompressedFrogportBlockEntity implements IHaveGoggleInformation {

    public PostalFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.postal.frogport.reach",
            FrogSpeed.reach(this))).withStyle(ChatFormatting.GRAY));
        float speed = FrogSpeed.multiplier(this);
        boolean pond = this instanceof PondAware aware && aware.createevenmorerecipes$nearPond();
        tooltip.add(Component.literal("    ").append(Component.translatable(pond ? "createevenmorerecipes.postal.frogport.speed_pond"
            : "createevenmorerecipes.postal.frogport.speed", String.format("%.1f", speed))).withStyle(pond ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        return true;
    }

    /** Create registers the frogport's inventory only for its own type. */
    public static void registerPostalCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends PostalFrogportBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler);
    }
}
