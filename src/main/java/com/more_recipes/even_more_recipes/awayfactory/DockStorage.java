package com.more_recipes.even_more_recipes.awayfactory;

import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** The storage a dock stands on: every block it is made of (a whole vault, both halves of a chest) and its item handler. */
public final class DockStorage {

    /** Plain storage a dock may stand on; machines, postboxes and packagers are left out because they move items on their own. */
    public static final TagKey<Block> DOCKABLE = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dockable_storage"));

    public static final TagKey<Item> RENEWABLES = ItemTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "away_renewables"));

    /** A fluid tank of Create's or ours; never the creative one. */
    @Nullable
    public static IFluidHandler tank(Level level, BlockPos storage, Direction side) {
        if (!(level.getBlockEntity(storage) instanceof FluidTankBlockEntity tank) || tank instanceof CreativeFluidTankBlockEntity)
            return null;
        return level.getCapability(Capabilities.FluidHandler.BLOCK, storage, side);
    }

    public static Map<Object, Long> count(IFluidHandler handler) {
        Map<Object, Long> found = new HashMap<>();
        for (int i = 0; i < handler.getTanks(); i++) {
            FluidStack fluid = handler.getFluidInTank(i);
            if (!fluid.isEmpty() && fluid.isComponentsPatchEmpty())
                found.merge(fluid.getFluid(), (long) fluid.getAmount(), Long::sum);
        }
        return found;
    }

    @Nullable
    public static IItemHandler handler(Level level, BlockPos storage, Direction side) {
        if (!level.getBlockState(storage).is(DOCKABLE))
            return null;
        return level.getCapability(Capabilities.ItemHandler.BLOCK, storage, side);
    }

    /** Every block of the storage at {@code pos}. */
    public static Set<BlockPos> blocks(Level level, BlockPos pos) {
        Set<BlockPos> blocks = new HashSet<>();
        blocks.add(pos.immutable());
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            blocks.add(pos.relative(ChestBlock.getConnectedDirection(state)));
        } else if (level.getBlockEntity(pos) instanceof FluidTankBlockEntity part) {
            FluidTankBlockEntity tank = part.getControllerBE();
            if (tank != null) {
                BlockPos from = tank.getBlockPos();
                int width = tank.getWidth() - 1;
                for (BlockPos each : BlockPos.betweenClosed(from, from.offset(width, tank.getHeight() - 1, width)))
                    blocks.add(each.immutable());
            }
        } else if (level.getBlockEntity(pos) instanceof ItemVaultBlockEntity part) {
            ItemVaultBlockEntity vault = part.getControllerBE();
            if (vault != null) {
                boolean alongZ = vault.getMainConnectionAxis() == Direction.Axis.Z;
                int width = vault.getWidth() - 1;
                int length = vault.getHeight() - 1;
                BlockPos from = vault.getBlockPos();
                for (BlockPos each : BlockPos.betweenClosed(from,
                        from.offset(alongZ ? width : length, width, alongZ ? length : width)))
                    blocks.add(each.immutable());
            }
        }
        return blocks;
    }

    /** Another dock on the same storage, or null. One storage has one dock, so it can never be paid or measured twice. */
    @Nullable
    public static BlockPos otherDock(Level level, Set<BlockPos> storage, BlockPos dock) {
        for (BlockPos block : storage)
            for (Direction side : Direction.values()) {
                BlockPos at = block.relative(side);
                if (at.equals(dock) || storage.contains(at) || !level.isLoaded(at))
                    continue;
                BlockState state = level.getBlockState(at);
                if (state.getBlock() instanceof FactoryDockBlock && state.getValue(FactoryDockBlock.FACING) == side.getOpposite()
                    && level.getBlockEntity(at) instanceof FactoryDockBlockEntity other && other.ledgerId() != null)
                    return at;
            }
        return null;
    }

    /** Plain stacks per item. A stack with data of its own (a name, enchantments, a package) is never counted, taken or paid. */
    public static Map<Object, Long> count(IItemHandler handler) {
        Map<Object, Long> counts = new HashMap<>();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && stack.isComponentsPatchEmpty())
                counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
        }
        return counts;
    }

    private DockStorage() {}
}
