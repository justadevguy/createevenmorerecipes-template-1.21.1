package com.more_recipes.even_more_recipes.multiblocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.util.OutputOnlyItemHandler;
import com.simibubi.create.content.logistics.BigItemStack;
import com.more_recipes.even_more_recipes.supply.FluidStock;

/**
 * Passive hatch block entity (zero ticker!). Simply remembers its linked controller position and
 * forwards item/fluid capabilities and redstone signals directly to the controller.
 */
public class MultiblockHatchBlockEntity extends BlockEntity
        implements HeatDemander, ColdDemander, IHaveGoggleInformation {

    public final HatchRole role;
    private @Nullable BlockPos controllerPos;
    private int redstoneSignal;
    private @Nullable BlockPos linkTarget;

    /** Supply hatches: the logistics network they order from and the address the packages are sent to. */
    private @Nullable UUID network;
    private String address = "";
    private FactorySupply.Status status = FactorySupply.Status.IDLE;
    private String detail = "";
    /** Ordered but not yet arrived (not saved: after a reload the hatch may order once more). */
    private final Map<Item, Integer> pendingItems = new HashMap<>();
    private final Map<FluidStack, Integer> pendingFluids = new HashMap<>();
    private int pendingAge;

    /** Dispatch Hatch: the packed package, waiting to be taken. */
    public final ItemStackHandler box = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler boxView = new OutputOnlyItemHandler(box);

    public MultiblockHatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, HatchRole role) {
        super(type, pos, state);
        this.role = role;
    }

    public void setController(@Nullable BlockPos pos) {
        this.controllerPos = pos;
        setChanged();
    }

    public @Nullable BlockPos controllerPos() {
        return controllerPos;
    }

    public HatchTier tier() {
        if (getBlockState().hasProperty(MultiblockHatchBlock.TIER))
            return getBlockState().getValue(MultiblockHatchBlock.TIER);
        return HatchTier.CAST_IRON;
    }

    public @Nullable MultiblockControllerBlockEntity controller() {
        if (level == null || controllerPos == null || !level.isLoaded(controllerPos))
            return null;
        if (level.getBlockEntity(controllerPos) instanceof MultiblockControllerBlockEntity c)
            return c;
        return null;
    }

    public void notifyControllerDirty() {
        MultiblockControllerBlockEntity c = controller();
        if (c != null)
            c.requestScan();
    }

    public void updateRedstoneSignal(int signal) {
        if (this.redstoneSignal == signal)
            return;
        this.redstoneSignal = signal;
        setChanged();
        MultiblockControllerBlockEntity c = controller();
        if (c != null)
            c.onRedstoneChanged(signal);
    }

    public int redstoneSignal() {
        return redstoneSignal;
    }

    /**
     * Heat Input Hatch only: tells a Heat Exchanger whose Heat Pipe chain ends under this hatch what the structure needs,
     * the same way a heated machine does (the exchanger only serves a {@link HeatDemander} above the chain).
     */
    @Override
    public HeatCondition heatDemand() {
        if (role != HatchRole.HEAT_INPUT)
            return HeatCondition.NONE;
        MultiblockControllerBlockEntity c = controller();
        return c == null ? HeatCondition.NONE : c.heatDemand();
    }

    /** Heat Input Hatch only: a Cold Plate beside it serves the structure's cold (the Cryo Forge), so the plate drains only while it works. */
    @Override
    public ColdLevel coldDemand() {
        if (role != HatchRole.HEAT_INPUT)
            return ColdLevel.NONE;
        MultiblockControllerBlockEntity c = controller();
        return c == null ? ColdLevel.NONE : c.coldDemand();
    }

    /** Link Bus only: the Link Bus whose structure receives this structure's outputs. */
    public @Nullable BlockPos linkTarget() {
        return linkTarget;
    }

    public void setLinkTarget(@Nullable BlockPos target) {
        this.linkTarget = target;
        setChanged();
    }

    public @Nullable UUID network() {
        return network;
    }

    public void setNetwork(UUID id) {
        network = id;
        sync();
    }

    public String address() {
        return address;
    }

    public void setAddress(String value) {
        address = value;
        sync();
    }

    public FactorySupply.Status status() {
        return status;
    }

    void setStatus(FactorySupply.Status next, String what) {
        if (next == status && what.equals(detail))
            return;
        status = next;
        detail = what;
        sync();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    void addPending(BigItemStack ordered) {
        if (FluidStock.is(ordered.stack))
            pendingFluids.merge(FluidStock.fluid(ordered.stack), ordered.count, Integer::sum);
        else
            pendingItems.merge(ordered.stack.getItem(), ordered.count, Integer::sum);
        pendingAge = 0;
    }

    int pendingItems(Ingredient ingredient) {
        return pendingItems.entrySet().stream().filter(e -> ingredient.test(new ItemStack(e.getKey())))
            .mapToInt(Map.Entry::getValue).sum();
    }

    long pendingFluid(SizedFluidIngredient ingredient) {
        return pendingFluids.entrySet().stream().filter(e -> ingredient.ingredient().test(e.getKey()))
            .mapToLong(Map.Entry::getValue).sum();
    }

    int pendingLubricant() {
        return pendingFluids.entrySet().stream()
            .filter(e -> Lubricant.FLUIDS.stream().anyMatch(l -> e.getKey().is(l.fluid().get())))
            .mapToInt(Map.Entry::getValue).sum();
    }

    boolean hasPending() {
        return !pendingItems.isEmpty() || !pendingFluids.isEmpty();
    }

    /** Called every ordering round; forgets orders that never arrived. */
    void agePending(int seconds) {
        if (!hasPending())
            return;
        pendingAge += seconds;
        if (pendingAge >= FactorySupply.PENDING_TIMEOUT) {
            pendingItems.clear();
            pendingFluids.clear();
        }
    }

    private void arrived(Item item, int count) {
        if (count <= 0)
            return;
        pendingAge = 0;
        pendingItems.computeIfPresent(item, (k, left) -> left > count ? left - count : null);
    }

    private void arrived(FluidStack fluid, int amount) {
        if (amount <= 0)
            return;
        pendingAge = 0;
        pendingFluids.keySet().stream().filter(k -> FluidStack.isSameFluid(k, fluid)).findFirst().ifPresent(
            key -> pendingFluids.computeIfPresent(key, (k, left) -> left > amount ? left - amount : null));
    }

    /** Counts what is put in, so an arrival covers an order. */
    private IItemHandler counted(IItemHandler inner) {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return inner.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return inner.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                Item item = stack.getItem();
                int before = stack.getCount();
                ItemStack rest = inner.insertItem(slot, stack, simulate);
                if (!simulate)
                    arrived(item, before - rest.getCount());
                return rest;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return inner.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return inner.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return inner.isItemValid(slot, stack);
            }
        };
    }

    private IFluidHandler counted(IFluidHandler inner) {
        return new IFluidHandler() {
            @Override
            public int getTanks() {
                return inner.getTanks();
            }

            @Override
            public FluidStack getFluidInTank(int tank) {
                return inner.getFluidInTank(tank);
            }

            @Override
            public int getTankCapacity(int tank) {
                return inner.getTankCapacity(tank);
            }

            @Override
            public boolean isFluidValid(int tank, FluidStack stack) {
                return inner.isFluidValid(tank, stack);
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                int filled = inner.fill(resource, action);
                if (action.execute())
                    arrived(resource, filled);
                return filled;
            }

            @Override
            public FluidStack drain(FluidStack resource, FluidAction action) {
                return inner.drain(resource, action);
            }

            @Override
            public FluidStack drain(int maxDrain, FluidAction action) {
                return inner.drain(maxDrain, action);
            }
        };
    }

    public @Nullable IItemHandler itemCapability() {
        if (!role.acceptsItems())
            return null;
        if (role == HatchRole.DISPATCH)
            return boxView;
        MultiblockControllerBlockEntity c = controller();
        if (c == null || !c.isFormed())
            return null;
        return switch (role) {
            case ITEM_INPUT -> c.itemInputHandler();
            case CATALYST -> c.catalystHandler();
            case ASH_TRAP -> c.ashHandler();
            case SUPPLY -> counted(c.itemInputHandler());
            case MAINTENANCE_BIN -> counted(c.catalystHandler());
            default -> c.itemOutputHandler();
        };
    }

    public @Nullable IFluidHandler fluidCapability() {
        if (!role.acceptsFluids())
            return null;
        MultiblockControllerBlockEntity c = controller();
        if (c == null || !c.isFormed())
            return null;
        return switch (role) {
            case FLUID_INPUT -> c.fluidInputHandler();
            case FLUID_OUTPUT -> c.fluidOutputHandler();
            case MAINTENANCE -> c.maintenanceFluidHandler();
            case ECONOMIZER -> c.wasteHandler();
            case FLUID_SUPPLY -> counted(c.fluidInputHandler());
            case MAINTENANCE_BIN -> counted(c.maintenanceFluidHandler());
            default -> null;
        };
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (controllerPos != null)
            tag.put("Controller", NbtUtils.writeBlockPos(controllerPos));
        tag.putInt("Redstone", redstoneSignal);
        if (network != null)
            tag.putUUID("Freq", network);
        tag.putString("Address", address);
        tag.putInt("Status", status.ordinal());
        tag.putString("Detail", detail);
        if (role == HatchRole.DISPATCH)
            tag.put("Box", box.serializeNBT(registries));
        if (linkTarget != null)
            tag.put("LinkTarget", NbtUtils.writeBlockPos(linkTarget));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        controllerPos = NbtUtils.readBlockPos(tag, "Controller").orElse(null);
        redstoneSignal = tag.getInt("Redstone");
        linkTarget = NbtUtils.readBlockPos(tag, "LinkTarget").orElse(null);
        network = tag.hasUUID("Freq") ? tag.getUUID("Freq") : null;
        address = tag.getString("Address");
        status = FactorySupply.Status.values()[Math.floorMod(tag.getInt("Status"), FactorySupply.Status.values().length)];
        detail = tag.getString("Detail");
        if (tag.contains("Box"))
            box.deserializeNBT(registries, tag.getCompound("Box"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The one-line state of a supply or dispatch hatch (goggles, chat, Factory Floor Board). */
    public Component statusLine() {
        String key = "createevenmorerecipes.gm.supply.status." + status.name().toLowerCase(java.util.Locale.ROOT);
        return Component.translatable(key, detail);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (!role.automated())
            return false;
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (role.networked())
            tooltip.add(Component.literal("    ").append(Component.translatable(network == null
                ? "createevenmorerecipes.gm.supply.untuned" : "createevenmorerecipes.gm.supply.tuned")
                .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.gm.supply.address",
            address.isBlank() ? "-" : address).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(statusLine().copy().withStyle(
            status == FactorySupply.Status.MISSING ? ChatFormatting.RED : ChatFormatting.AQUA)));
        return true;
    }
}
