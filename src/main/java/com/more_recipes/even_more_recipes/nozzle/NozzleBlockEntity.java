package com.more_recipes.even_more_recipes.nozzle;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Core of the Extension / Pressurized Nozzle. The server keeps the feeds (air currents ending on it) in memory only;
 * the best one decides the "active state" (speed, direction, range, carried type, boost, hop), which is synced to the
 * client. Six {@link NozzleOutlet}s blow like Encased Fans.
 */
public class NozzleBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private static final int POKE_RANGE = 20;

    // server only
    private final EnumMap<Direction, NozzleFeed> feeds = new EnumMap<>(Direction.class);
    private final EnumMap<Direction, Long> feedTimes = new EnumMap<>(Direction.class);

    // active state (computed on the server, synced to the client)
    private float speed;
    private boolean pushing = true;
    private float range;
    private int hop;
    private int boost = 1;
    private int fedMask;
    @Nullable
    private FanProcessingType carriedType;

    private final EnumMap<Direction, NozzleOutlet> outlets = new EnumMap<>(Direction.class);
    private final boolean[] ticking = new boolean[6];
    private final boolean[] rebuildFlag = new boolean[6];
    private final int[] searchCooldown = new int[6];
    private int rebuildCooldown;
    private boolean wasActive;

    public NozzleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (Direction side : Direction.values())
            outlets.put(side, new NozzleOutlet(this, side));
        setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public NozzleTier tier() {
        return getBlockState().getBlock() instanceof NozzleBlock block ? block.tier : NozzleTier.EXTENSION;
    }

    private boolean isServerSide() {
        return level != null && (!level.isClientSide || isVirtual());
    }

    // ---- Feeds --------------------------------------------------------------------------------------------------

    /** Server: a current ends on this nozzle (called on every rebuild of that current). */
    public void offerFeed(NozzleFeed feed) {
        if (level == null || level.isClientSide || feed.hop() > tier().hopLimit)
            return;
        feeds.put(feed.side(), feed);
        feedTimes.put(feed.side(), level.getGameTime());
        recompute();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        long expiry = 2L * AllConfigs.server().kinetics.fanBlockCheckRate.get() + 20;
        long now = level.getGameTime();
        boolean dropped = false;
        for (Iterator<Map.Entry<Direction, NozzleFeed>> it = feeds.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Direction, NozzleFeed> entry = it.next();
            // Read the key before it.remove(): the iterator invalidates the entry, and getKey() would then throw.
            Direction side = entry.getKey();
            NozzleFeed feed = entry.getValue();
            Long time = feedTimes.get(side);
            if (feed.source().isSourceRemoved() || feed.source().getSpeed() == 0 || time == null
                || now - time > expiry) {
                it.remove();
                feedTimes.remove(side);
                dropped = true;
            }
        }
        if (dropped)
            recompute();
    }

    /** Server: pick the best feed and update the active state; syncs and rebuilds when something changed. */
    private void recompute() {
        NozzleTier tier = tier();
        NozzleFeed best = null;
        for (NozzleFeed feed : feeds.values())
            if (best == null || feed.outletRange(tier) > best.outletRange(tier)
                || (feed.outletRange(tier) == best.outletRange(tier) && feed.speed() > best.speed()))
                best = feed;
        // Fed sides get no outlet: the best feed's side and every side a fan blows into. A weaker feed from another
        // nozzle's outlet leaves the side open: two nozzles blowing at each other would otherwise shut each other's
        // vent, drop the feed, reopen and flicker forever.
        int mask = 0;
        for (NozzleFeed feed : feeds.values())
            if (feed == best || !(feed.source() instanceof NozzleOutlet))
                mask |= 1 << feed.side().ordinal();
        float newSpeed = best == null ? 0 : best.speed();
        boolean newPushing = best == null || best.pushing();
        float newRange = best == null ? 0 : best.outletRange(tier);
        int newHop = best == null ? 0 : best.hop();
        int newBoost = best == null ? 1 : best.boost();
        FanProcessingType newType = best == null ? null : best.type();

        boolean changed = newSpeed != speed || newPushing != pushing || newRange != range || newHop != hop
            || newBoost != boost || mask != fedMask || newType != carriedType;
        speed = newSpeed;
        pushing = newPushing;
        range = newRange;
        hop = newHop;
        boost = newBoost;
        fedMask = mask;
        carriedType = newType;
        if (!changed)
            return;
        flagAll();
        sendData();
        if (level instanceof ServerLevel serverLevel) {
            boolean active = speed > 0;
            if (active && !wasActive)
                FanAdvancements.awardNear(serverLevel, Vec3.atCenterOf(worldPosition), "fan/nozzle");
            if (active && hop >= 3)
                FanAdvancements.awardNear(serverLevel, Vec3.atCenterOf(worldPosition), "fan/nozzle_chain");
            wasActive = active;
        }
    }

    private void flagAll() {
        for (int i = 0; i < 6; i++)
            rebuildFlag[i] = true;
    }

    /** Flags one outlet for a rebuild on the next tick (the Placement poke, and chained nozzles). */
    public void flagRebuild(Direction side) {
        rebuildFlag[side.ordinal()] = true;
    }

    // ---- API ----------------------------------------------------------------------------------------------------

    private boolean isFedSide(Direction side) {
        return (fedMask & (1 << side.ordinal())) != 0;
    }

    /** The outlet on this side, or null if that side has none right now. */
    @Nullable
    public NozzleOutlet outlet(Direction side) {
        return isOutletActive(side) ? outlets.get(side) : null;
    }

    /** True if the outlet on this side should blow: fed, not powered, vent open, not a fed side. */
    public boolean isOutletActive(Direction side) {
        BlockState state = getBlockState();
        return speed > 0 && state.getBlock() instanceof NozzleBlock && !state.getValue(NozzleBlock.POWERED)
            && NozzleBlock.isVentOpen(state, side) && !isFedSide(side);
    }

    /** Speed of every outlet (always positive; 0 when idle). */
    public float outletSpeed() {
        return speed;
    }

    /** True while the active feed pushes; false makes the outlets pull (suction hub). */
    public boolean outletsPushing() {
        return pushing;
    }

    /** Range of every outlet (from the active feed and the tier). */
    public float outletRange() {
        return range;
    }

    /** The processing type the active feed carries in, or null. */
    @Nullable
    public FanProcessingType carriedType() {
        return carriedType;
    }

    /** The root fan's Fan Extension multiplier (1 when none). */
    public int boost() {
        return boost;
    }

    /** Hop count through the active feed (1 when fed straight from a fan; 0 when idle). */
    public int hop() {
        return hop;
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        boolean server = isServerSide();
        if (server && rebuildCooldown-- <= 0) {
            rebuildCooldown = AllConfigs.server().kinetics.fanBlockCheckRate.get();
            for (Direction side : Direction.values())
                if (ticking[side.ordinal()])
                    rebuildFlag[side.ordinal()] = true;
        }
        for (Direction side : Direction.values()) {
            int i = side.ordinal();
            NozzleOutlet outlet = outlets.get(side);
            boolean active = isOutletActive(side);
            if (active != ticking[i] || rebuildFlag[i]) {
                rebuildFlag[i] = false;
                if (active || ticking[i]) {
                    // an inactive rebuild clears the segments and bounds, once
                    outlet.current.rebuild();
                    if (active && !ticking[i])
                        searchCooldown[i] = 0;
                }
                ticking[i] = active;
            }
            if (!active)
                continue;
            if (searchCooldown[i]-- <= 0) {
                searchCooldown[i] = 5;
                outlet.current.findEntities();
            }
            outlet.current.tick();
        }
    }

    // ---- Placement poke -----------------------------------------------------------------------------------------

    @Override
    public void initialize() {
        super.initialize();
        if (level == null || level.isClientSide)
            return;
        for (Direction dir : Direction.values()) {
            for (int i = 1; i <= POKE_RANGE; i++) {
                BlockPos pos = worldPosition.relative(dir, i);
                if (!level.isLoaded(pos))
                    break;
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof EncasedFanBlockEntity fan) {
                    if (fan.getAirflowOriginSide() == dir.getOpposite())
                        fan.blockInFrontChanged();
                    break;
                }
                if (be instanceof NozzleBlockEntity other) {
                    other.flagRebuild(dir.getOpposite());
                    break;
                }
                if (level.getBlockState(pos).isCollisionShapeFullBlock(level, pos))
                    break;
            }
        }
    }

    // ---- Sync ---------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        tag.putFloat("Speed", speed);
        tag.putBoolean("Pushing", pushing);
        tag.putFloat("Range", range);
        tag.putInt("Hop", hop);
        tag.putInt("Boost", boost);
        tag.putInt("Fed", fedMask);
        if (carriedType != null) {
            ResourceLocation id = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(carriedType);
            if (id != null)
                tag.putString("Type", id.toString());
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        float oldSpeed = speed, oldRange = range;
        boolean oldPushing = pushing;
        int oldHop = hop, oldBoost = boost, oldFed = fedMask;
        FanProcessingType oldType = carriedType;
        speed = tag.getFloat("Speed");
        pushing = !tag.contains("Pushing") || tag.getBoolean("Pushing");
        range = tag.getFloat("Range");
        hop = tag.getInt("Hop");
        boost = Math.max(1, tag.getInt("Boost"));
        fedMask = tag.getInt("Fed");
        carriedType = null;
        if (tag.contains("Type")) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("Type"));
            if (id != null)
                carriedType = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.get(id);
        }
        if (oldSpeed != speed || oldRange != range || oldPushing != pushing || oldHop != hop || oldBoost != boost
            || oldFed != fedMask || oldType != carriedType)
            flagAll();
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = NozzleText.KEY + "goggle.";
        boolean powered = getBlockState().getValue(NozzleBlock.POWERED);
        Component status;
        ChatFormatting style;
        if (speed <= 0) {
            status = Component.translatable(key + "idle");
            style = ChatFormatting.GRAY;
        } else if (powered) {
            status = Component.translatable(key + "powered");
            style = ChatFormatting.RED;
        } else if (!pushing) {
            status = Component.translatable(key + "suction");
            style = ChatFormatting.AQUA;
        } else {
            status = Component.translatable(key + "blowing");
            style = ChatFormatting.GREEN;
        }
        tooltip.add(line(getBlockState().getBlock().getName(), ChatFormatting.WHITE));
        tooltip.add(line(status, style));
        if (speed > 0) {
            if (pushing)
                tooltip.add(line(Component.translatable(key + "type", NozzleText.typeName(carriedType)),
                    ChatFormatting.GOLD));
            tooltip.add(line(Component.translatable(key + "range", String.format("%.1f", range)), ChatFormatting.AQUA));
            tooltip.add(line(Component.translatable(key + "speed", Math.round(speed)), ChatFormatting.AQUA));
            if (boost > 1)
                tooltip.add(line(Component.translatable(key + "boost", boost), ChatFormatting.GOLD));
        }
        int open = 0;
        for (Direction side : Direction.values())
            if (NozzleBlock.isVentOpen(getBlockState(), side) && !isFedSide(side))
                open++;
        tooltip.add(line(Component.translatable(key + "vents", open), ChatFormatting.GRAY));
        if (hop > 0)
            tooltip.add(line(Component.translatable(key + "hop", hop, tier().hopLimit), ChatFormatting.GRAY));
        return true;
    }

    private static Component line(Component text, ChatFormatting style) {
        return Component.literal("    ").append(text.copy().withStyle(style));
    }
}
