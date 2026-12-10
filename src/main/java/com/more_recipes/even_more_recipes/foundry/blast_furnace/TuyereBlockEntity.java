package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenBoostTarget;
import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Tuyere: the air inlet of a Blast Furnace. A Bellows blowing into it ({@link BellowsTarget}) or a Hot Blast Stove
 * ({@link HotBlastTarget}) only leaves its strength and the game time here; the furnace controller sums what its
 * formed Tuyeres received in the last {@link Temperature#AIR_TIMEOUT} ticks when it updates its temperature.
 */
public class TuyereBlockEntity extends BlastFurnacePartBlockEntity
    implements BellowsTarget, HotBlastTarget, OxygenBoostTarget, IHaveGoggleInformation {

    private long bellowsTime = Long.MIN_VALUE / 2;
    private float bellowsStrength;
    private long blastTime = Long.MIN_VALUE / 2;
    private float blastStrength;
    private BlastGrade blastGrade = BlastGrade.WARM;
    private long oxygenTime = Long.MIN_VALUE / 2;
    private int oxygenTempBoost;
    private float oxygenSpeedBonus;

    public TuyereBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Several Bellows may blow into one Tuyere in the same tick: their strengths add up to at most 1. */
    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        long time = level.getGameTime();
        float add = Math.max(0, Math.min(1, strength));
        bellowsStrength = time == bellowsTime ? Math.min(1, bellowsStrength + add) : add;
        bellowsTime = time;
    }

    @Override
    public void onHotBlast(float strength, BlastGrade grade) {
        if (level == null)
            return;
        long time = level.getGameTime();
        float add = Math.max(0, Math.min(1, strength));
        if (time == blastTime) {
            blastStrength = Math.min(1, blastStrength + add);
            if (grade.atLeast(blastGrade))
                blastGrade = grade;
        } else {
            blastStrength = add;
            blastGrade = grade;
        }
        blastTime = time;
    }

    @Override
    public void onOxygenBoost(int tempBoost, float speedBonus) {
        if (level == null)
            return;
        long time = level.getGameTime();
        if (time == oxygenTime) {
            oxygenTempBoost = Math.max(oxygenTempBoost, tempBoost);
            oxygenSpeedBonus = Math.max(oxygenSpeedBonus, speedBonus);
        } else {
            oxygenTempBoost = tempBoost;
            oxygenSpeedBonus = speedBonus;
        }
        oxygenTime = time;
    }

    public int oxygenTempBoost(long now) {
        return now - oxygenTime <= Temperature.AIR_TIMEOUT ? oxygenTempBoost : 0;
    }

    public float oxygenSpeedBonus(long now) {
        return now - oxygenTime <= Temperature.AIR_TIMEOUT ? oxygenSpeedBonus : 0f;
    }

    @Override
    public boolean needsOxygen() {
        BlastFurnaceBlockEntity furnace = controller();
        return furnace != null && furnace.isBurning();
    }

    /** The Bellows strength it got, 0 if none arrived within {@link Temperature#AIR_TIMEOUT} ticks of {@code now}. */
    public float bellows(long now) {
        return now - bellowsTime <= Temperature.AIR_TIMEOUT ? bellowsStrength : 0;
    }

    /** The hot blast strength it got, 0 if none arrived within {@link Temperature#AIR_TIMEOUT} ticks of {@code now}. */
    public float blast(long now) {
        return now - blastTime <= Temperature.AIR_TIMEOUT ? blastStrength : 0;
    }

    public BlastGrade blastGrade() {
        return blastGrade;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.foundry.blast_furnace.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        BlastFurnaceBlockEntity furnace = controller();
        if (furnace == null) {
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "part_unformed")).withStyle(ChatFormatting.RED));
            return true;
        }
        return furnace.addToGoggleTooltip(tooltip, isPlayerSneaking);
    }
}
