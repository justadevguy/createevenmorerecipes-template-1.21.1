package com.more_recipes.even_more_recipes.oilworks.offshore;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.OilWorksConfig;
import com.more_recipes.even_more_recipes.oilworks.sources.OilSources;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Wellhead on an Offshore Platform. It is <b>formed</b> when it stands on the middle of a 3x3 of Platform Decks at or
 * above sea level and a continuous column of Platform Risers runs from any of the 9 decks down to a solid block, with at
 * least {@value #MIN_WATER} risers in water. Checked once a second (and by {@link #recheck()}). While formed it pumps at
 * {@code x2} and drains the chunk of the riser column's bottom block (a deck over a chunk border can put the well in another
 * chunk than the wellhead). Without an {@link OilBoomBlock} within {@value #BOOM_RADIUS} blocks a pumping well blows out
 * with a configurable chance ({@link OilWorksConfig#OFFSHORE_BLOWOUT_PERCENT} per minute) and spills an Oil Slick.
 */
public class OffshoreWellheadBlockEntity extends WellheadBlockEntity {

    public static final int MIN_WATER = 3;
    public static final int BOOM_RADIUS = 4;
    public static final double RATE_MULTIPLIER = 2.0;
    public static final String PLATFORM = "createevenmorerecipes.oilworks.offshore.";

    /** Why a platform is not formed (index into the lang keys {@code ...offshore.reason.<n>}); 0 means formed. */
    public static final int FORMED = 0, NO_DECK = 1, LOW_DECK = 2, NO_RISER = 3, NO_SEABED = 4, SHALLOW = 5;

    private int reason = NO_DECK;
    private int waterDepth;
    private BlockPos riserBottom;

    public OffshoreWellheadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean formed() {
        return reason == FORMED;
    }

    public int reason() {
        return reason;
    }

    public int waterDepth() {
        return waterDepth;
    }

    /** The lowest riser of the column the well drains through, or null. */
    public BlockPos riserBottom() {
        return riserBottom;
    }

    @Override
    public boolean canPump() {
        return formed();
    }

    @Override
    public double rateMultiplier() {
        return RATE_MULTIPLIER;
    }

    @Override
    public ChunkPos depositChunk() {
        return formed() && riserBottom != null ? new ChunkPos(riserBottom) : super.depositChunk();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % 20 != 0)
            return;
        recheck();
        if (formed() && status() == Status.PUMPING) {
            double perSecond = OilWorksConfig.blowoutPercent() / 100.0 / 60.0;
            if (perSecond > 0 && server.random.nextDouble() < perSecond && !boomNearby())
                blowout();
        }
    }

    // ---- Forming ----------------------------------------------------------------------------------------------------

    /** Re-reads the platform. Syncs when the result changed. */
    public void recheck() {
        if (level == null)
            return;
        int oldReason = reason;
        BlockPos oldBottom = riserBottom;
        riserBottom = null;
        waterDepth = 0;
        reason = scan();
        if (reason != oldReason || !java.util.Objects.equals(oldBottom, riserBottom)) {
            setChanged();
            if (!level.isClientSide)
                sendData();
        }
    }

    private int scan() {
        BlockPos deck = worldPosition.below();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!(level.getBlockState(deck.offset(dx, 0, dz)).getBlock() instanceof PlatformDeckBlock))
                    return NO_DECK;
            }
        }
        if (deck.getY() < level.getSeaLevel())
            return LOW_DECK;
        // The middle column first, then the other eight.
        int best = NO_RISER;
        for (int i = 0; i < 9; i++) {
            int index = i == 0 ? 4 : i <= 4 ? i - 1 : i;
            int result = scanColumn(deck.offset(index / 3 - 1, -1, index % 3 - 1));
            if (result == FORMED)
                return FORMED;
            best = Math.max(best, result);
        }
        return best;
    }

    private int scanColumn(BlockPos top) {
        if (!(level.getBlockState(top).getBlock() instanceof PlatformRiserBlock))
            return NO_RISER;
        int water = 0;
        BlockPos pos = top;
        BlockState state = level.getBlockState(pos);
        for (int i = 0; i < 320 && state.getBlock() instanceof PlatformRiserBlock; i++) {
            if (state.getFluidState().is(FluidTags.WATER))
                water++;
            pos = pos.below();
            state = level.getBlockState(pos);
        }
        if (!state.isFaceSturdy(level, pos, Direction.UP) || !state.getFluidState().isEmpty())
            return NO_SEABED;
        if (water < MIN_WATER)
            return SHALLOW;
        riserBottom = pos.above();
        waterDepth = water;
        return FORMED;
    }

    // ---- Blowout ----------------------------------------------------------------------------------------------------

    /** True if an Oil Boom floats within {@value #BOOM_RADIUS} blocks (horizontally) of the platform, near the surface. */
    public boolean boomNearby() {
        BlockPos deck = worldPosition.below();
        int sea = level.getSeaLevel();
        for (int dx = -BOOM_RADIUS; dx <= BOOM_RADIUS; dx++) {
            for (int dz = -BOOM_RADIUS; dz <= BOOM_RADIUS; dz++) {
                for (int y = Math.min(deck.getY(), sea) - 4; y <= Math.max(deck.getY(), sea) + 1; y++) {
                    if (level.getBlockState(new BlockPos(deck.getX() + dx, y, deck.getZ() + dz)).getBlock() instanceof OilBoomBlock)
                        return true;
                }
            }
        }
        return false;
    }

    /** Spills an Oil Slick source on the nearest water surface and warns players nearby. Returns true if one was placed. */
    public boolean blowout() {
        if (!(level instanceof ServerLevel server))
            return false;
        BlockPos spill = nearestSurface();
        if (spill == null)
            return false;
        BlockState slick = ExpansionFluids.OIL_SLICK.block().get().defaultBlockState();
        server.setBlockAndUpdate(spill, slick);
        server.scheduleTick(spill, slick.getFluidState().getType(), 0);
        Component warning = Component.translatable(PLATFORM + "blowout", spill.getX(), spill.getY(), spill.getZ()).withStyle(ChatFormatting.RED);
        for (ServerPlayer player : server.players()) {
            if (SableCompat.distanceSqr(server, player.position(), worldPosition.getCenter()) <= 64 * 64)
                player.sendSystemMessage(warning);
        }
        return true;
    }

    /** The air block over the closest water surface within 8 blocks, or null. */
    private BlockPos nearestSurface() {
        BlockPos deck = worldPosition.below();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1)
                    continue;
                double distance = dx * dx + dz * dz;
                if (distance >= bestDistance)
                    continue;
                for (int y = deck.getY(); y >= deck.getY() - 12; y--) {
                    BlockPos water = new BlockPos(deck.getX() + dx, y, deck.getZ() + dz);
                    if (level.getFluidState(water).is(FluidTags.WATER) && level.getFluidState(water).isSource()
                        && level.getBlockState(water.above()).isAir()) {
                        best = water.above();
                        bestDistance = distance;
                        break;
                    }
                }
            }
        }
        return best;
    }

    // ---- Goggles / saving -------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (formed()) {
            tooltip.add(Component.literal("    ").append(Component.translatable(PLATFORM + "formed", waterDepth).withStyle(ChatFormatting.AQUA)));
            if (level != null && !boomNearby() && OilWorksConfig.blowoutPercent() > 0)
                tooltip.add(Component.literal("    ").append(Component.translatable(PLATFORM + "no_boom").withStyle(ChatFormatting.GOLD)));
        } else {
            tooltip.add(Component.literal("    ").append(Component.translatable(PLATFORM + "unformed").withStyle(ChatFormatting.RED)));
            tooltip.add(Component.literal("    ").append(Component.translatable(PLATFORM + "reason." + reason).withStyle(ChatFormatting.GRAY)));
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Reason", reason);
        tag.putInt("WaterDepth", waterDepth);
        if (riserBottom != null)
            tag.putLong("RiserBottom", riserBottom.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        reason = tag.contains("Reason") ? tag.getInt("Reason") : NO_DECK;
        waterDepth = tag.getInt("WaterDepth");
        riserBottom = tag.contains("RiserBottom") ? BlockPos.of(tag.getLong("RiserBottom")) : null;
    }
}
