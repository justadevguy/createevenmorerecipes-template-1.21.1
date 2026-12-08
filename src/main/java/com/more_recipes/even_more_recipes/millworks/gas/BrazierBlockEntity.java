package com.more_recipes.even_more_recipes.millworks.gas;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Brazier's fuel: one slot of furnace fuel (Coke burns {@value #COKE_FACTOR} times as long). Entities standing on the
 * burning bowl are set alight ({@value #IGNITE_SECONDS} s, checked every {@value #IGNITE_INTERVAL} ticks).
 */
public class BrazierBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int COKE_FACTOR = 2;
    public static final int IGNITE_INTERVAL = 20;
    public static final int IGNITE_SECONDS = 2;
    private static final TagKey<Item> COKE = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:coal_coke"));
    private static final TagKey<Item> COKE_BLOCKS = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:storage_blocks/coal_coke"));

    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isFuel(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler insertOnly = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return fuel.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            ItemStack rest = fuel.insertItem(slot, stack, simulate);
            return rest;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return fuel.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return fuel.isItemValid(slot, stack);
        }
    };
    private int burnTime;
    private boolean syncedBurning;

    public BrazierBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler fuel() {
        return fuel;
    }

    /** Automation sees a slot it can fill but not empty. */
    public IItemHandler automationHandler() {
        return insertOnly;
    }

    public static boolean isFuel(ItemStack stack) {
        return burnOf(stack) > 0;
    }

    static int burnOf(ItemStack stack) {
        if (stack.isEmpty())
            return 0;
        int burn = stack.getBurnTime(RecipeType.SMELTING);
        return stack.is(COKE) || stack.is(COKE_BLOCKS) ? burn * COKE_FACTOR : burn;
    }

    /** Nothing to do: the server tick picks fuel up on its own. Kept so the block can nudge the state at once. */
    public void wake() {
        serverTick();
    }

    public void serverTick() {
        if (level == null || level.isClientSide)
            return;
        if (burnTime > 0)
            burnTime--;
        if (burnTime <= 0) {
            ItemStack stack = fuel.getStackInSlot(0);
            if (!stack.isEmpty()) {
                int burn = burnOf(stack);
                if (burn > 0) {
                    burnTime = burn;
                    stack.shrink(1);
                    setChanged();
                }
            }
        }
        BlockState state = getBlockState();
        HeatLevel want = burnTime > 0 ? HeatLevel.KINDLED : HeatLevel.NONE;
        if (state.getBlock() instanceof BrazierBlock && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != want)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, want), 3);
        if (level.getGameTime() % 40 == Math.floorMod(worldPosition.hashCode(), 40) && (burnTime > 0 || syncedBurning))
            level.sendBlockUpdated(worldPosition, state, state, 2);
        syncedBurning = burnTime > 0;
        if (burnTime > 0 && level.getGameTime() % IGNITE_INTERVAL == Math.floorMod(worldPosition.hashCode(), IGNITE_INTERVAL))
            igniteEntities();
    }

    /** One small box over the bowl; each hit is checked with {@link SableCompat} so a Brazier on a sub-level works too. */
    private void igniteEntities() {
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        AABB box = new AABB(worldPosition).inflate(0.1, 0, 0.1).expandTowards(0, 0.4, 0);
        for (Entity entity : level.getEntities((Entity) null, box, e -> !e.fireImmune() && e.isAlive()))
            if (SableCompat.distanceSqr(level, entity.position(), centre.add(0, 0.5, 0)) < 1.6)
                entity.igniteForSeconds(IGNITE_SECONDS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Fuel", fuel.serializeNBT(registries));
        tag.putInt("BurnTime", burnTime);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuel.deserializeNBT(registries, tag.getCompound("Fuel"));
        burnTime = tag.getInt("BurnTime");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.brazier")));
        int seconds = burnTime / 20;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.brazier.burn",
            burnTime > 0 ? seconds + "s" : "-").withStyle(burnTime > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.brazier.fuel",
            fuel.getStackInSlot(0).getCount()).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
