package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.api.SteamConsumers;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Steam Hammer's block entity. Geometry (H is the block in front of the hammer, {@link SteamConsumerBlock#outward}):
 * the head hangs in H; a Depot, Belt or Trip Anvil two blocks below H is struck there, otherwise the items lying in the
 * block below H (on the ground, on a Cast Iron Anvil, on a Basin...). Create's Mechanical Press has the same layout.
 * <p>
 * Every {@code interval} ticks the head lands (at the middle of the stroke) and works a whole stack
 * ({@link SteamHammerWork}); the Compressed one works {@value #COMPRESSED_BUDGET} stacks per stroke. The interval comes
 * from the steam power ({@code max(4, 80 / power)}; Compressed {@code max(2, 40 / power)} and only from power
 * {@value #COMPRESSED_MIN_POWER}); no power means idle. On a moving belt a stroke catches whatever is on the segment at
 * that moment, so a Depot or Trip Anvil is the reliable surface.
 */
public class SteamHammerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, SteamConsumerInfo {

    /** Ticks between strokes: {@code max(MIN, NUMERATOR / power)}. */
    public static final int INTERVAL_NUMERATOR = 80;
    public static final int MIN_INTERVAL = 4;
    public static final int COMPRESSED_INTERVAL_NUMERATOR = 40;
    public static final int COMPRESSED_MIN_INTERVAL = 2;
    public static final float COMPRESSED_MIN_POWER = 6f;
    /** Stacks worked per stroke. */
    public static final int NORMAL_BUDGET = 1;
    public static final int COMPRESSED_BUDGET = 2;
    /** How far the head drops, in blocks, over items on the ground / on a belt or Depot. */
    public static final float DROP_WORLD = 1.25f;
    public static final float DROP_BELT = 1.5f;
    /** Ticks a stack nothing takes is skipped before looking again. */
    private static final int NO_WORK_MEMORY = 20;

    // Assigned after super(): Create's constructor runs addBehaviours first.
    private final boolean compressed;
    private float power;
    private int interval;
    /** Client: whether a belt or Depot lies below (how far the head drops). */
    private boolean beltBelow;
    private ItemStack noWorkFor = ItemStack.EMPTY;
    private long noWorkUntil;

    public SteamHammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public boolean isCompressed() {
        return compressed;
    }

    /** The block the head hangs in. */
    public BlockPos headPos() {
        return worldPosition.relative(SteamConsumerBlock.outward(getBlockState()));
    }

    @Override
    public float steamPower() {
        return power;
    }

    @Override
    public int output() {
        return interval > 0 ? 1200 / interval : 0;
    }

    @Override
    public boolean isHammer() {
        return true;
    }

    public int interval() {
        return interval;
    }

    // ---- Stroke -----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        long time = level.getGameTime();
        if (level.isClientSide) {
            if (time % 20 == 0)
                beltBelow = BlockEntityBehaviour.get(level, headPos().below(2), TransportedItemStackHandlerBehaviour.TYPE) != null;
            return;
        }
        if ((time + worldPosition.hashCode()) % 10 == 0)
            refreshPower();
        if (interval > 0 && time % interval == interval / 2)
            strike(time);
    }

    private void refreshPower() {
        float now = SteamConsumers.boilerPower(level, worldPosition, getBlockState());
        if (compressed && now < COMPRESSED_MIN_POWER)
            now = 0;
        int next = now <= 0 ? 0 : compressed
            ? Math.max(COMPRESSED_MIN_INTERVAL, Math.round(COMPRESSED_INTERVAL_NUMERATOR / now))
            : Math.max(MIN_INTERVAL, Math.round(INTERVAL_NUMERATOR / now));
        if (next != interval || Math.abs(now - power) > 0.01f) {
            interval = next;
            power = now;
            sendData();
        }
    }

    private void strike(long time) {
        BlockPos head = headPos();
        int[] budget = {compressed ? COMPRESSED_BUDGET : NORMAL_BUDGET};
        boolean[] worked = {false};
        Vec3 at = Vec3.atCenterOf(head.below());

        TransportedItemStackHandlerBehaviour belt =
            BlockEntityBehaviour.get(level, head.below(2), TransportedItemStackHandlerBehaviour.TYPE);
        if (belt != null) {
            belt.handleProcessingOnAllItems(transported -> {
                if (budget[0] <= 0 || transported.stack.isEmpty() || skip(transported.stack, time))
                    return TransportedResult.doNothing();
                SteamHammerWork.Result result = SteamHammerWork.work(level, transported.stack);
                if (result == null) {
                    remember(transported.stack, time);
                    return TransportedResult.doNothing();
                }
                budget[0]--;
                worked[0] = true;
                transported.clearFanProcessingData();
                List<TransportedItemStack> outputs = new ArrayList<>();
                for (ItemStack made : result.outputs()) {
                    TransportedItemStack copy = transported.copy();
                    copy.stack = made;
                    outputs.add(copy);
                }
                if (result.leftover().isEmpty())
                    return outputs.isEmpty() ? TransportedResult.removeItem() : TransportedResult.convertTo(outputs);
                TransportedItemStack left = transported.copy();
                left.stack = result.leftover();
                return outputs.isEmpty() ? TransportedResult.convertTo(left)
                    : TransportedResult.convertToAndLeaveHeld(outputs, left);
            });
            at = Vec3.atCenterOf(head.below(2)).add(0, .5, 0);
        } else {
            for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(head.below()).deflate(.125))) {
                if (budget[0] <= 0)
                    break;
                if (!entity.isAlive() || !entity.onGround() || skip(entity.getItem(), time))
                    continue;
                SteamHammerWork.Result result = SteamHammerWork.work(level, entity.getItem());
                if (result == null) {
                    remember(entity.getItem(), time);
                    continue;
                }
                budget[0]--;
                worked[0] = true;
                if (result.leftover().isEmpty())
                    entity.discard();
                else
                    entity.setItem(result.leftover());
                for (ItemStack made : result.outputs()) {
                    ItemEntity out = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), made);
                    out.setDefaultPickUpDelay();
                    out.setDeltaMovement(VecHelper.offsetRandomly(Vec3.ZERO, level.random, .05f));
                    level.addFreshEntity(out);
                }
                at = entity.position();
            }
        }
        if (worked[0] && level instanceof ServerLevel server) {
            server.playSound(null, head, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, .5f, .9f + level.random.nextFloat() * .2f);
            server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6, .15, .05, .15, .3);
            server.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 2, .1, .02, .1, .01);
        }
    }

    private boolean skip(ItemStack stack, long time) {
        return time < noWorkUntil && ItemStack.isSameItemSameComponents(stack, noWorkFor);
    }

    private void remember(ItemStack stack, long time) {
        noWorkFor = stack.copyWithCount(1);
        noWorkUntil = time + NO_WORK_MEMORY;
    }

    // ---- Animation (client) -----------------------------------------------------------------------------------

    /** Head drop in blocks at {@code partialTick}: 0 at rest, the full drop at the middle of the stroke (the press's curve). */
    public float headDrop(float partialTick) {
        if (interval <= 0 || level == null)
            return 0;
        float t = ((level.getGameTime() % interval) + partialTick) / interval;
        float offset = t < 2 / 3f ? (float) Mth.clamp(Math.pow(t * 2, 3), 0, 1) : Mth.clamp((1 - t) * 3, 0, 1);
        return offset * (beltBelow ? DROP_BELT : DROP_WORLD);
    }

    // ---- Persistence ------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Power", power);
        compound.putInt("Interval", interval);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        power = compound.getFloat("Power");
        interval = compound.getInt("Interval");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.steam_hammer.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "power",
            Component.literal(VerticalBoilerBlockEntity.trim(power)).withStyle(ChatFormatting.AQUA))).withStyle(ChatFormatting.GRAY));
        if (interval > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "strokes",
                Component.literal(String.valueOf(output())).withStyle(ChatFormatting.AQUA))).withStyle(ChatFormatting.GRAY));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(compressed ? key + "needs_power" : key + "idle"))
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
