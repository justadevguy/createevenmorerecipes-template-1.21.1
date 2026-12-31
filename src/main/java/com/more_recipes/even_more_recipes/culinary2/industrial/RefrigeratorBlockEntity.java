package com.more_recipes.even_more_recipes.culinary2.industrial;

import com.more_recipes.even_more_recipes.culinary.pantry.PantryCabinetBlockEntity;
import com.more_recipes.even_more_recipes.culinary.pantry.PantryCabinetMenu;
import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Refrigerator's 27 slots. The Cold Plates beside it are looked at every {@value #SCAN_INTERVAL} ticks (never per tick, nothing else
 * ticks); while none gives CHILLED the handler refuses input. It demands cold only while it holds something, so an empty one costs the
 * plate nothing.
 */
public class RefrigeratorBlockEntity extends PantryCabinetBlockEntity implements ColdDemander {

    public static final int SLOTS = 27;
    public static final int ROWS = 3;
    /** Ticks between two looks at the Cold Plates. */
    public static final int SCAN_INTERVAL = 20;

    private ColdLevel cold = ColdLevel.NONE;

    public RefrigeratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, SLOTS);
    }

    public boolean isCold() {
        return cold.satisfies(ColdLevel.CHILLED);
    }

    @Override
    protected boolean acceptsInput() {
        return isCold();
    }

    @Override
    public ColdLevel coldDemand() {
        IItemHandler inv = handler();
        for (int i = 0; i < inv.getSlots(); i++)
            if (!inv.getStackInSlot(i).isEmpty())
                return ColdLevel.CHILLED;
        return ColdLevel.NONE;
    }

    public void serverTick() {
        if (level != null && (level.getGameTime() + worldPosition.hashCode()) % SCAN_INTERVAL == 0)
            cold = ColdLevel.around(level, worldPosition);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new PantryCabinetMenu(Industrial.REFRIGERATOR_MENU.get(), id, playerInventory, handler(), this, ROWS);
    }
}
