package com.more_recipes.even_more_recipes.revolution.steel;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Continuous Caster BE: casts 90 mB molten Bronze/Cast Iron/Steel into 1 ingot/sheet/rod (mode 0/1/2).
 * Strict 1:1 conservation (zero free metal). Coolant tank (1000 mB) doubles casting speed.
 */
public class ContinuousCasterBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 12.0;
    public static final int MOLTEN_MB_PER_PART = 90;

    private final SmartFluidTank moltenTank = new SmartFluidTank(4000, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return resolveMetal(stack) != null;
        }
    };
    private final SmartFluidTank coolantTank = new SmartFluidTank(1000, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(IndustryFluids.COOLANT.source().get());
        }
    };
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? moltenTank.getFluid() : coolantTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? 4000 : 1000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? moltenTank.isFluidValid(stack) : coolantTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (coolantTank.isFluidValid(resource)) {
                return coolantTank.fill(resource, action);
            }
            return moltenTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };
    private final ItemStackHandler output = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };

    private ScrollValueBehaviour mode;
    private float progress;

    public ContinuousCasterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        mode = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.continuous_caster.mode"),
            this,
            new CenteredSideValueBoxTransform((state, dir) -> dir.getAxis().isHorizontal())
        );
        mode.between(0, 2);
        mode.value = 0;
        behaviours.add(mode);
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return fluidHandler;
    }

    public IItemHandler getItemHandler(Direction side) {
        return output;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1f || isOverStressed() || moltenTank.getFluidAmount() < MOLTEN_MB_PER_PART) {
            progress = 0;
            return;
        }
        String metal = resolveMetal(moltenTank.getFluid());
        if (metal == null) {
            progress = 0;
            return;
        }
        boolean cooled = coolantTank.getFluidAmount() >= 10;
        progress += (speed / 16f) * (cooled ? 2.0f : 1.0f);
        if (progress >= 20f) {
            ItemStack result = resolveOutput(metal, mode != null ? mode.getValue() : 0);
            if (result.isEmpty() || !ItemHandlerHelper.insertItemStacked(output, result.copy(), true).isEmpty()) {
                return;
            }
            progress = 0;
            moltenTank.drain(MOLTEN_MB_PER_PART, IFluidHandler.FluidAction.EXECUTE);
            if (cooled) {
                coolantTank.drain(10, IFluidHandler.FluidAction.EXECUTE);
            }
            ItemHandlerHelper.insertItemStacked(output, result.copy(), false);
        }
    }

    private static String resolveMetal(FluidStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        if (path.contains("molten_cast_iron")) return "cast_iron";
        if (path.contains("molten_steel")) return "steel";
        if (path.contains("molten_bronze")) return "bronze";
        if (path.contains("molten_iron")) return "iron";
        return null;
    }

    private static ItemStack resolveOutput(String metal, int modeVal) {
        if (metal.equals("iron") && modeVal == 0) {
            return new ItemStack(Items.IRON_INGOT);
        }
        String suffix = switch (modeVal) {
            case 1 -> "_sheet";
            case 2 -> "_rod";
            default -> "_ingot";
        };
        if (metal.equals("iron") && modeVal == 1) {
            Item sheet = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "iron_sheet"));
            return sheet != Items.AIR ? new ItemStack(sheet) : ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", metal + suffix));
        return item != Items.AIR ? new ItemStack(item) : ItemStack.EMPTY;
    }

    public void extractToPlayer(Player player) {
        for (int i = 0; i < output.getSlots(); i++) {
            ItemStack extracted = output.extractItem(i, 64, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                return;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Molten", moltenTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Coolant", coolantTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Output", output.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Molten")) moltenTank.readFromNBT(registries, tag.getCompound("Molten"));
        if (tag.contains("Coolant")) coolantTank.readFromNBT(registries, tag.getCompound("Coolant"));
        if (tag.contains("Output")) output.deserializeNBT(registries, tag.getCompound("Output"));
        progress = tag.getFloat("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Molten: " + moltenTank.getFluidAmount() + " / 4000 mB").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("  Coolant: " + coolantTank.getFluidAmount() + " / 1000 mB").withStyle(ChatFormatting.AQUA));
        return true;
    }
}
