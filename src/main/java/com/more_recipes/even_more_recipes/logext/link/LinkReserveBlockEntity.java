package com.more_recipes.even_more_recipes.logext.link;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Link Reserve: the Stock Link keeps this many items of every kind (set on the plate, 1 to 64 x 8 = 8 to 512, default 64)
 * unrequestable: the packager's stock is offered and sent minus the reserve. With several Link Reserves the biggest counts.
 */
public class LinkReserveBlockEntity extends LinkExtBlockEntity {

    public static final int STEP = 8;
    public static final int MAX_STEPS = 64;
    public static final int DEFAULT_STEPS = 8;

    private ScrollValueBehaviour amount;

    public LinkReserveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        amount = new ScrollValueBehaviour(Component.translatable(KEY + "reserve.label"), this, new VaultFilterBlockEntity.PlateSlot()) {
            { value = DEFAULT_STEPS; }
        };
        amount.between(1, MAX_STEPS);
        amount.withFormatter(v -> String.valueOf(v * STEP));
        behaviours.add(amount);
    }

    @Override
    public int reserve() {
        return (amount == null ? DEFAULT_STEPS : amount.getValue()) * STEP;
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "reserve.readout", reserve()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "reserve.goggles", reserve()), ChatFormatting.GOLD));
    }
}
