package com.more_recipes.even_more_recipes.millworks.water.fountain;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Diving Bell. Every {@link #INTERVAL} ticks, while supplied with air, it fills the air supply of every player
 * within {@link #RADIUS} blocks. Air comes from a moving Encased Fan within {@link #FAN_REACH} blocks pointing at the bell,
 * a working Bellows facing it, or a backtank in its slot (1 air per pulse, spent only when a player is in reach).
 */
public class DivingBellBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    public static final int RADIUS = 3;
    public static final int FAN_REACH = 3;

    public enum Supply { NONE, FAN, BELLOWS, BACKTANK }

    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isBacktank(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private Supply supply = Supply.NONE;
    private int timer;

    public DivingBellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public ItemStackHandler items() {
        return items;
    }

    public static boolean isBacktank(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return path.equals("create:copper_backtank") || path.equals("create:netherite_backtank");
    }

    /** Fan or Bellows air (free), or NONE. */
    private Supply freeSupply() {
        for (Direction d : Direction.values()) {
            for (int k = 1; k <= FAN_REACH; k++) {
                BlockPos p = worldPosition.relative(d, k);
                BlockEntity be = level.getBlockEntity(p);
                if (be instanceof EncasedFanBlockEntity fan) {
                    BlockState s = fan.getBlockState();
                    if (s.hasProperty(BlockStateProperties.FACING) && s.getValue(BlockStateProperties.FACING) == d.getOpposite()
                        && fan.getSpeed() != 0)
                        return Supply.FAN;
                    break;
                }
                if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty())
                    break;
            }
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof BellowsBlockEntity bellows
                && bellows.facing() == d.getOpposite() && bellows.strength() > 0)
                return Supply.BELLOWS;
        }
        return Supply.NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || ++timer < INTERVAL)
            return;
        timer = 0;
        Supply now = freeSupply();
        ItemStack tank = items.getStackInSlot(0);
        boolean backtank = now == Supply.NONE && BacktankUtil.hasAirRemaining(tank);
        if (backtank)
            now = Supply.BACKTANK;
        if (now != supply) {
            supply = now;
            sendData();
        }
        if (now == Supply.NONE)
            return;

        Vec3 centre = Vec3.atCenterOf(worldPosition);
        boolean any = false;
        for (Player player : FountainSable.entitiesIn(server, worldPosition, new AABB(worldPosition).inflate(RADIUS), Player.class)) {
            if (player.isSpectator()
                || SableCompat.distanceSqr(server, centre, player.getEyePosition()) > RADIUS * RADIUS)
                continue;
            any = true;
            player.setAirSupply(player.getMaxAirSupply());
            server.sendParticles(ParticleTypes.BUBBLE, player.getX(), player.getEyeY(), player.getZ(), 4, .2, .1, .2, .05);
        }
        if (any && backtank)
            BacktankUtil.consumeAir(null, tank, 1);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Supply", supply.ordinal());
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        items.deserializeNBT(registries, tag.getCompound("Items"));
        supply = Supply.values()[Math.max(0, Math.min(tag.getInt("Supply"), Supply.values().length - 1))];
        super.read(tag, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component line = supply == Supply.NONE
            ? Component.translatable("createevenmorerecipes.millworks.diving_bell.no_air").withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.millworks.diving_bell." + supply.name().toLowerCase(java.util.Locale.ROOT))
                .withStyle(ChatFormatting.GREEN);
        tooltip.add(Component.literal("    ").append(line));
        ItemStack tank = items.getStackInSlot(0);
        if (!tank.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.diving_bell.backtank",
                BacktankUtil.getAir(tank), BacktankUtil.maxAir(tank)).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
