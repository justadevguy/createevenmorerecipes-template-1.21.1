package com.more_recipes.even_more_recipes.fluids.sprayer;

import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.decor.ConcreteDecor;
import com.more_recipes.even_more_recipes.fluids.decor.FluidDecorA;
import com.more_recipes.even_more_recipes.industry.asphalt.Asphalts;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Applies Liquid Concrete ({@value #CONCRETE_COST} mB -> Poured Concrete), Bitumen ({@value #BITUMEN_COST} mB ->
 * Asphalt), Varnish ({@value #VARNISH_COST} mB -> Varnished Wood), or Liquid Fertilizer ({@value #FERTILIZER_COST} mB ->
 * 3x3 crop/sapling growth) in front of the block when powered off. Shared world-application helpers are also called
 * by {@link LiquidSprayerMovementBehaviour}.
 */
public class LiquidSprayerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final int CONCRETE_COST = 250;
    public static final int BITUMEN_COST = 250;
    public static final int VARNISH_COST = 50;
    public static final int FERTILIZER_COST = 50;

    private static final ResourceLocation LIQUID_FERTILIZER =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "liquid_fertilizer");
    private static final Set<String> VARNISH_WOODS = Set.of(FluidDecorA.WOODS);

    private final FluidTank tank;
    private final IFluidHandler fillOnly;
    private final ItemStackHandler dyeInv;
    private int cooldown;
    private boolean dirty;
    /** Agro pesticide spares bees while on (the wrench toggle on the back face). */ // X4
    private boolean beeSafe = true;

    public LiquidSprayerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, LiquidSprayerBlockEntity::isSprayable) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fillOnly = new FillOnlyTank();
        dyeInv = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof DyeItem;
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
    }

    public static boolean isSprayable(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        Fluid f = stack.getFluid();
        return isLiquidConcrete(f) || isBitumen(f) || isVarnish(f) || isFertilizer(f) || SprayerModes.of(f) != null; // X2
    }

    public static boolean isLiquidConcrete(Fluid f) {
        return f == ExpansionFluids.LIQUID_CONCRETE.source().get()
            || f == ExpansionFluids.LIQUID_CONCRETE.flowing().get();
    }

    public static boolean isBitumen(Fluid f) {
        return f == ExpansionFluids.BITUMEN.source().get() || f == ExpansionFluids.BITUMEN.flowing().get();
    }

    public static boolean isVarnish(Fluid f) {
        return f == ExpansionFluids.VARNISH.source().get() || f == ExpansionFluids.VARNISH.flowing().get();
    }

    public static boolean isFertilizer(Fluid f) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(f);
        return id.equals(LIQUID_FERTILIZER) || id.equals(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "flowing_liquid_fertilizer"));
    }

    public static int costFor(Fluid f) {
        if (isLiquidConcrete(f))
            return CONCRETE_COST;
        if (isBitumen(f))
            return BITUMEN_COST;
        if (isVarnish(f))
            return VARNISH_COST;
        if (isFertilizer(f))
            return FERTILIZER_COST;
        SprayerModes.Mode mode = SprayerModes.of(f); // X2
        return mode == null ? 0 : mode.cost();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == getBlockState().getValue(LiquidSprayerBlock.FACING) ? null : fillOnly;
    }

    public IItemHandler itemHandler() {
        return dyeInv;
    }

    public ItemStack setDye(ItemStack dye) {
        ItemStack prev = dyeInv.getStackInSlot(0).copy();
        dyeInv.setStackInSlot(0, dye);
        return prev;
    }

    public ItemStack takeDye() {
        ItemStack prev = dyeInv.getStackInSlot(0).copy();
        if (!prev.isEmpty())
            dyeInv.setStackInSlot(0, ItemStack.EMPTY);
        return prev;
    }

    public boolean isBeeSafe() { // X4
        return beeSafe;
    }

    public boolean toggleBeeSafe() { // X4
        beeSafe = !beeSafe;
        dirty = true;
        setChanged();
        return beeSafe;
    }

    public DyeColor dyeColour() {
        ItemStack s = dyeInv.getStackInSlot(0);
        return s.getItem() instanceof DyeItem dye ? dye.getDyeColor() : DyeColor.LIGHT_GRAY;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (level.hasNeighborSignal(worldPosition))
            return;
        if (++cooldown < INTERVAL)
            return;
        cooldown = 0;

        FluidStack stack = tank.getFluid();
        if (stack.isEmpty())
            return;
        int cost = costFor(stack.getFluid());
        if (cost <= 0 || stack.getAmount() < cost)
            return;

        Direction facing = getBlockState().getValue(LiquidSprayerBlock.FACING);
        BlockPos front = worldPosition.relative(facing);
        SprayerModes.beeSafe = beeSafe; // X4
        boolean applied;
        try {
            applied = applyAt(level, front, facing, stack.getFluid(), dyeColour(), false);
        } finally {
            SprayerModes.beeSafe = true; // X4
        }
        if (applied)
            tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
    }

    /**
     * Applies one spray operation in {@code level} starting at {@code target}. Used both by stationary sprayers and
     * {@link LiquidSprayerMovementBehaviour}.
     */
    public static boolean applyAt(Level level, BlockPos target, Direction facing, Fluid fluid, DyeColor concreteColour,
                                  boolean contraptionMode) {
        if (!(level instanceof ServerLevel server))
            return false;

        if (isLiquidConcrete(fluid)) {
            Block poured = ConcreteDecor.POURED.get(concreteColour).block().get();
            for (int step = 0; step < (contraptionMode ? 1 : 2); step++) {
                BlockPos p = target.relative(facing, step);
                BlockState cur = level.getBlockState(p);
                if (cur.canBeReplaced() && !cur.is(poured)) {
                    level.setBlock(p, poured.defaultBlockState(), Block.UPDATE_ALL);
                    return true;
                }
            }
            return false;
        }

        if (isBitumen(fluid)) {
            Block asphalt = Asphalts.ASPHALT.get();
            for (int step = 0; step < (contraptionMode ? 1 : 2); step++) {
                BlockPos p = target.relative(facing, step);
                BlockState cur = level.getBlockState(p);
                if (cur.is(asphalt))
                    continue;
                if (isRoadConvertible(cur) || (cur.canBeReplaced() && !level.getBlockState(p.below()).isAir())) {
                    level.setBlock(p, asphalt.defaultBlockState(), Block.UPDATE_ALL);
                    return true;
                }
            }
            return false;
        }

        if (isVarnish(fluid)) {
            for (int step = 0; step < (contraptionMode ? 1 : 2); step++) {
                BlockPos p = target.relative(facing, step);
                BlockState varnished = tryVarnishState(level.getBlockState(p));
                if (varnished != null) {
                    level.setBlock(p, varnished, Block.UPDATE_ALL);
                    return true;
                }
            }
            return false;
        }

        if (isFertilizer(fluid)) {
            boolean applied = false;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = target.offset(dx, 0, dz);
                    BlockState s = level.getBlockState(p);
                    if (s.getBlock() instanceof BonemealableBlock b && b.isValidBonemealTarget(level, p, s)) {
                        if (b.isBonemealSuccess(level, level.random, p, s))
                            b.performBonemeal(server, level.random, p, s);
                        applied = true;
                    }
                }
            }
            return applied;
        }

        SprayerModes.Mode mode = SprayerModes.of(fluid); // X2
        if (mode != null)
            return mode.apply(level, target, facing, contraptionMode);
        return false;
    }

    private static boolean isRoadConvertible(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
            || state.is(Blocks.GRAVEL) || state.is(Blocks.COBBLESTONE);
    }

    private static @Nullable BlockState tryVarnishState(BlockState state) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!"minecraft".equals(key.getNamespace()))
            return null;
        String path = key.getPath();
        String wood = null;
        for (String w : VARNISH_WOODS) {
            if (path.startsWith(w + "_")) {
                wood = w;
                break;
            }
        }
        if (wood == null)
            return null;
        if (!path.endsWith("_planks") && !path.endsWith("_stairs") && !path.endsWith("_slab"))
            return null;
        ResourceLocation targetId = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "varnished_" + path);
        Block target = BuiltInRegistries.BLOCK.getOptional(targetId).orElse(null);
        if (target == null || target == Blocks.AIR)
            return null;
        BlockState out = target.defaultBlockState();
        if (state.getBlock() instanceof StairBlock && target instanceof StairBlock) {
            out = out.setValue(StairBlock.FACING, state.getValue(StairBlock.FACING))
                .setValue(StairBlock.HALF, state.getValue(StairBlock.HALF))
                .setValue(StairBlock.SHAPE, state.getValue(StairBlock.SHAPE));
        } else if (state.getBlock() instanceof SlabBlock && target instanceof SlabBlock) {
            out = out.setValue(SlabBlock.TYPE, state.getValue(SlabBlock.TYPE));
        }
        return out;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null)
            ItemHelper.dropContents(level, worldPosition, dyeInv);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("Dye", dyeInv.serializeNBT(registries));
        tag.putBoolean("BeeSafe", beeSafe); // X4
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        dyeInv.deserializeNBT(registries, tag.getCompound("Dye"));
        beeSafe = !tag.contains("BeeSafe") || tag.getBoolean("BeeSafe"); // X4
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.fluids.sprayer.powered").withStyle(ChatFormatting.RED)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.fluids.sprayer.dye", dyeColour().getName()).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(beeSafe
            ? "createevenmorerecipes.fluids.sprayer.bee_safe" : "createevenmorerecipes.fluids.sprayer.bee_unsafe")
            .withStyle(beeSafe ? ChatFormatting.GREEN : ChatFormatting.RED))); // X4
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    private final class FillOnlyTank implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return isSprayable(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
