package com.more_recipes.even_more_recipes.pyro;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The fuel, burn time and effects of a Fire Pit, Bonfire or Fireplace ({@link OpenFireBlock.Kind} sets the numbers). One fuel slot;
 * a burning fire spends {@code kind.burnRate} fuel ticks per tick, less under a {@link FlueDraft}, and reports the ticks it spent to an
 * Ash Pan below ({@link AshSource}). Every {@value #EFFECT_INTERVAL} ticks, only while lit, players within the kind's radius get
 * {@link Warmth} (a Bonfire also Regeneration), and a Fire Pit or Bonfire sets entities standing in it alight. A fire in the rain
 * under open sky goes out (checked every 20 ticks). Nothing scans while the fire is out.
 */
public class OpenFireBlockEntity extends BlockEntity implements AshSource, IHaveGoggleInformation {

    public static final int EFFECT_INTERVAL = 40;
    private static final int RAIN_INTERVAL = 20;

    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return OpenFireBlock.isFuel(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler insertOnly = new InsertOnlyItemHandler(fuel);
    private final FlueDraft.Burner flue = new FlueDraft.Burner();
    private int burnTime;
    private int burned;
    /** The fuel burning now: its ash and soot rates count, not those of what waits in the slot. */
    private ItemStack burning = ItemStack.EMPTY;

    public OpenFireBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler fuel() {
        return fuel;
    }

    /** Hoppers, funnels and arms may fill the slot, never empty it. */
    public IItemHandler automation() {
        return insertOnly;
    }

    public int burnTime() {
        return burnTime;
    }

    /** True when the fire has something to burn: a running fuel or a fuel in the slot. */
    public boolean hasFuel() {
        return burnTime > 0 || !fuel.getStackInSlot(0).isEmpty();
    }

    /** Comparator signal: 0 empty, 1 burning the last fuel, up to 15 for a full stack. */
    public int comparator() {
        int count = fuel.getStackInSlot(0).getCount();
        if (count > 0)
            return Math.min(15, 2 + count * 13 / 64);
        return burnTime > 0 ? 1 : 0;
    }

    @Override
    public int takeBurnedTicks() {
        int ticks = burned;
        burned = 0;
        return ticks;
    }

    private OpenFireBlock.Kind kind() {
        return getBlockState().getBlock() instanceof OpenFireBlock block ? block.kind() : OpenFireBlock.Kind.FIRE_PIT;
    }

    private void extinguish(BlockState state) {
        level.setBlock(worldPosition, state.setValue(BlockStateProperties.LIT, false), 3);
        level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1f);
    }

    public void serverTick() {
        BlockState state = getBlockState();
        if (!state.getValue(BlockStateProperties.LIT))
            return;
        OpenFireBlock.Kind kind = kind();
        long phase = level.getGameTime() + Math.floorMod(worldPosition.hashCode(), 40);
        if (kind.rainSensitive() && phase % RAIN_INTERVAL == 0 && level.isRainingAt(worldPosition.above())) {
            extinguish(state);
            return;
        }
        if (burnTime <= 0) {
            ItemStack stack = fuel.getStackInSlot(0);
            int burn = stack.isEmpty() ? 0 : PyroFuels.burnTime(stack);
            if (burn <= 0) {
                extinguish(state);
                return;
            }
            burnTime = burn;
            burning = stack.copyWithCount(1);
            fuel.setStackInSlot(0, stack.copyWithCount(stack.getCount() - 1));
            setChanged();
        }
        int spent = flue.step(level, worldPosition, kind.burnRate());
        burnTime -= spent;
        burned += spent;
        if (phase % EFFECT_INTERVAL == 0) {
            effects(kind);
            level.sendBlockUpdated(worldPosition, state, state, 2); // the goggles read the burn time
        }
    }

    private void effects(OpenFireBlock.Kind kind) {
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        double radius = kind.radius();
        double limit = radius * radius;
        for (Player player : level.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(radius))) {
            if (SableCompat.distanceSqr(level, player.position(), centre) > limit)
                continue;
            Warmth.give(player);
            if (kind.regeneration())
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        }
        if (kind.burnsEntities()) {
            AABB box = new AABB(worldPosition).inflate(0.1, 0, 0.1).expandTowards(0, 0.4, 0);
            for (Entity entity : level.getEntities((Entity) null, box, e -> !e.fireImmune() && e.isAlive()))
                if (SableCompat.distanceSqr(level, entity.position(), centre.add(0, 0.5, 0)) < 1.6)
                    entity.igniteForSeconds(2);
        }
    }

    @Override
    public float ashRate() {
        return burning.isEmpty() ? PyroFuels.DEFAULT_ASH : PyroFuels.ashRate(burning);
    }

    @Override
    public float sootRate() {
        return burning.isEmpty() ? PyroFuels.DEFAULT_SOOT : PyroFuels.sootRate(burning);
    }

    public void sync() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Fuel", fuel.serializeNBT(registries));
        tag.putInt("BurnTime", burnTime);
        tag.putInt("Burned", burned);
        if (!burning.isEmpty())
            tag.put("Burning", burning.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuel.deserializeNBT(registries, tag.getCompound("Fuel"));
        burnTime = tag.getInt("BurnTime");
        burned = tag.getInt("Burned");
        burning = tag.contains("Burning") ? ItemStack.parseOptional(registries, tag.getCompound("Burning")) : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        OpenFireBlock.Kind kind = kind();
        PyroGoggles.title(tooltip, kind.id());
        boolean lit = getBlockState().getValue(BlockStateProperties.LIT);
        PyroGoggles.value(tooltip, lit ? "burning" : "out", lit ? PyroGoggles.seconds(burnTime) : "", lit ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY);
        PyroGoggles.value(tooltip, "fuel", fuel.getStackInSlot(0).getCount(), ChatFormatting.GRAY);
        PyroGoggles.value(tooltip, "radius", (int) kind.radius(), ChatFormatting.YELLOW);
        int pipes = level == null ? 0 : FlueDraft.segments(level, worldPosition);
        PyroGoggles.value(tooltip, "flue", pipes + " (-" + pipes * FlueDraft.SAVE_PERCENT + "%)", ChatFormatting.AQUA);
        return true;
    }
}
