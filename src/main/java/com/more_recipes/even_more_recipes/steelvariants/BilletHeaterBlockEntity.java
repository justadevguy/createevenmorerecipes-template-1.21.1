package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Smelts magnetic items where they lie on the belt or depot, one per cycle of {@code 1280 / RPM} ticks (never under 5),
 * at {@value #MIN_RPM} RPM or more. Uses the furnace's own recipes (blasting first), so it never yields more than a furnace.
 */
public class BilletHeaterBlockEntity extends KineticBlockEntity {

    public static final double STRESS = 16;
    public static final int MIN_RPM = 64;

    private int progress;
    /** The last item looked up and its result, so a held stack does not search the recipes every tick. */
    private Item cachedInput;
    private ItemStack cachedResult = ItemStack.EMPTY;

    public BilletHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new BeltProcessingBehaviour(this)
            .whenItemEnters((item, handler) -> {
                if (result(item.stack).isEmpty())
                    return ProcessingResult.PASS;
                progress = 0;
                return ProcessingResult.HOLD;
            })
            .whileItemHeld(this::heat));
    }

    /** What the stack's item smelts into, or empty (also when stopped, too slow or on the client). */
    private ItemStack result(ItemStack stack) {
        if (level == null || level.isClientSide || isOverStressed() || Math.abs(getSpeed()) < MIN_RPM || !MagneticItems.is(stack))
            return ItemStack.EMPTY;
        if (stack.getItem() != cachedInput) {
            cachedInput = stack.getItem();
            SingleRecipeInput input = new SingleRecipeInput(stack);
            cachedResult = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, input, level).map(RecipeHolder::value)
                .map(r -> r.getResultItem(level.registryAccess()))
                .or(() -> level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(r -> r.value().getResultItem(level.registryAccess())))
                .orElse(ItemStack.EMPTY);
        }
        return cachedResult;
    }

    private ProcessingResult heat(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler) {
        ItemStack result = result(item.stack);
        if (result.isEmpty())
            return ProcessingResult.PASS;
        if (++progress < Math.max(5, (int) (1280 / Math.abs(getSpeed()))))
            return ProcessingResult.HOLD;
        progress = 0;
        TransportedItemStack done = item.copy();
        done.stack = result.copy();
        done.locked = true;
        TransportedItemStack left = item.copy();
        left.stack.shrink(1);
        handler.handleProcessingOnItem(item, left.stack.isEmpty() ? TransportedResult.convertTo(done)
            : TransportedResult.convertToAndLeaveHeld(List.of(done), left));
        if (level instanceof ServerLevel server) {
            Vec3 at = SableCompat.toGlobal(server, worldPosition, Vec3.atLowerCornerWithOffset(worldPosition, .5, -.9, .5));
            server.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 6, .2, .05, .2, .01);
        }
        return ProcessingResult.HOLD;
    }
}
