package com.more_recipes.even_more_recipes.extension;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The kinetic half of an {@link ExtensionBlock}. The RPM sets the stage (below 128 / 128 to 255 / 256 and up), the stage
 * sets the boost and the stress per RPM; the Thermal tier multiplies the boost by {@value #THERMAL_BOOST} and the stress by
 * {@value #THERMAL_STRESS}.
 *
 * <ul>
 * <li><b>Fan Extensions</b> (subclass {@code FanExtensionBlockEntity}): the boost is {@code FanBoost}'s processing
 * multiplier (2 / 4 / 6).</li>
 * <li><b>Every other host</b> (a heater's boost is its fuel economy instead of a speed, see {@link #effect()}): every {@value MachineBuffs#EXTENSION_REFRESH_TICKS} ticks (and on a speed change or a
 * neighbour change) the extension offers its factor (1.5 / 2 / 3) to the host's {@code BuffState}; it multiplies with the
 * Maintenance speed channels inside the host's speed cap. No per-tick scan: the host is looked up only on a refresh.</li>
 * </ul>
 */
public class ExtensionBlockEntity extends KineticBlockEntity {

    /** Boost per stage (index 1 to 3): below 128 RPM, 128 to 255 RPM, 256 RPM and up. */
    public static final float[] BOOST = {1f, 1.5f, 2f, 3f};
    /** Stress per RPM per stage (the Fan Extension's 2 / 4 / 6). */
    public static final float[] STRESS = {0f, 2f, 4f, 6f};
    public static final int MAX_STAGE = 3;
    public static final float THERMAL_BOOST = 1.5f;
    public static final float THERMAL_STRESS = 2f;
    /** A Carbon Steel Saw Blade fitted to a Saw and Drill Extension (Industry IV): boost and stress both x1.25. */
    public static final float BLADE_BOOST = 1.25f;
    public static final float BLADE_STRESS = 1.25f;

    /** The host this extension offered to at the last refresh (server), to withdraw the offer when it leaves. */
    private @Nullable BlockPos offeredTo;
    private int lastSignal;
    /**
     * The highest stage the Extension Clutches touching this block allow (3 = no clutch, 0 = disengaged). Read from the
     * six neighbours on every refresh, never per tick; synced for the goggles.
     */
    private int clutchCap = MAX_STAGE;
    private boolean awardedHooked;
    private boolean awardedFull;
    /** A Carbon Steel Saw Blade is fitted (only ever true on a Saw and Drill Extension). */
    private boolean blade;

    public ExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 1 below 128 RPM, 2 from 128, 3 from 256. */
    public static int stageFor(float rpm) {
        float speed = Math.abs(rpm);
        return speed >= 256 ? 3 : speed >= 128 ? 2 : 1;
    }

    public ExtensionKind kind() {
        return getBlockState().getBlock() instanceof ExtensionBlock block ? block.kind() : ExtensionKind.FAN;
    }

    public boolean isThermal() {
        return getBlockState().getBlock() instanceof ExtensionBlock block && block.thermal();
    }

    public float boostScale() {
        return (isThermal() ? THERMAL_BOOST : 1) * (blade ? BLADE_BOOST : 1);
    }

    public float stressScale() {
        return (isThermal() ? THERMAL_STRESS : 1) * (blade ? BLADE_STRESS : 1);
    }

    public boolean hasBlade() {
        return blade;
    }

    /** True while a blade can still be fitted: a Saw and Drill Extension without one. */
    public boolean canFitBlade() {
        return kind() == ExtensionKind.CUTTER && !blade;
    }

    /** Server: fits or takes out the blade and re-reads the stress and the offer to the host. */
    public void setBlade(boolean fitted) {
        if (blade == fitted)
            return;
        blade = fitted;
        setChanged();
        if (level != null && !level.isClientSide) {
            restress();
            refreshHost();
            sendData();
        }
    }

    /** Broken or picked up: the fitted blade drops. */
    @Override
    public void destroy() {
        super.destroy();
        if (blade && level != null && !level.isClientSide)
            net.minecraft.world.level.block.Block.popResource(level, worldPosition,
                new net.minecraft.world.item.ItemStack(com.more_recipes.even_more_recipes.industry4.Industry4.CARBON_STEEL_SAW_BLADE.get()));
    }

    public Direction facing() {
        return getBlockState().getValue(ExtensionBlock.FACING);
    }

    /** The stage at {@code rpm}, held down by the Extension Clutches touching this block (0 = disengaged). */
    public int stageAt(float rpm) {
        return Math.min(stageFor(rpm), clutchCap);
    }

    /** The current stage (1 when stopped or overstressed: {@link #getSpeed()} is 0 then; 0 when a clutch disengages it). */
    public int stage() {
        return stageAt(getSpeed());
    }

    public int clutchCap() {
        return clutchCap;
    }

    /** The boost on a non-fan host right now: 1 when stopped, overstressed, disengaged or not attached. */
    public float boost() {
        float speed = getSpeed();
        int stage = stageAt(speed);
        return speed == 0 || stage == 0 ? 1 : BOOST[stage] * boostScale();
    }

    /**
     * What the extension does to its host right now, as a multiplier: the speed factor for most hosts, the fuel economy of
     * a heater (Burner Bellows Extension). 1 when stopped. For goggles and the Display Source.
     */
    public float effect() {
        float boost = boost();
        return kind() == ExtensionKind.BELLOWS ? MachineBuffs.burnShare(boost) : boost;
    }

    /** The host this extension is bolted to (both sides), or null. */
    public @Nullable BlockEntity host() {
        return level == null ? null : kind().hostAt(level, worldPosition, facing());
    }

    public boolean isAttached() {
        return host() != null;
    }

    // ---- Stress ---------------------------------------------------------------------------------------------------

    /** Stress per RPM. Create multiplies this by the current RPM to get the total SU used. */
    @Override
    public float calculateStressApplied() {
        float impact = stressPerRpm();
        this.lastStressApplied = impact;
        return impact;
    }

    /** What the stage costs per RPM right now (a Compressed Extension multiplies it by its hosts). */
    protected float stressPerRpm() {
        return STRESS[stageAt(getTheoreticalSpeed())] * stressScale();
    }

    /** Create reads a block's stress-per-RPM only when it joins a network: tell it whenever the stress changes. */
    protected void restress() {
        if (hasNetwork() && stressPerRpm() != lastStressApplied)
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        if (level == null || level.isClientSide)
            return;
        restress();
        refreshHost();
    }

    /** Server: tell comparators when the signal changed (a speed change, a host placed or removed). */
    private void updateSignal() {
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    // ---- Offering the boost to the host ---------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide
            && Math.floorMod(level.getGameTime() + worldPosition.hashCode(), MachineBuffs.EXTENSION_REFRESH_TICKS) == 0)
            refreshHost();
    }

    /** Server: offer the boost to the host now (or withdraw it). Fan Extensions are read by {@code FanBoost} instead. */
    public void refreshHost() {
        if (level == null || level.isClientSide)
            return;
        updateClutch();
        updateSignal();
        if (usesFanBoost()) {
            milestones(host() != null ? 1 : 0);
            return;
        }
        offerToHosts();
    }

    /** Server: the lowest stage cap among the Extension Clutches touching this block (their STAGE), 3 with none. */
    private void updateClutch() {
        int cap = MAX_STAGE;
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = worldPosition.relative(direction);
            if (!level.isLoaded(neighbour))
                continue;
            BlockState state = level.getBlockState(neighbour);
            if (state.getBlock() instanceof ExtensionClutchBlock)
                cap = Math.min(cap, state.getValue(ExtensionClutchBlock.STAGE));
        }
        if (cap != clutchCap) {
            clutchCap = cap;
            restress();
            sendData();
        }
    }

    /** Server: offers the boost to the one host (or withdraws it). A Compressed Extension offers to several. */
    protected void offerToHosts() {
        BlockEntity host = host();
        BlockPos hostPos = host == null ? null : host.getBlockPos();
        if (offeredTo != null && !offeredTo.equals(hostPos)) {
            MachineBuffs.releaseExtension(level.getBlockEntity(offeredTo), worldPosition);
            offeredTo = null;
        }
        if (host != null) {
            MachineBuffs.offerExtension(host, worldPosition, boost());
            offeredTo = hostPos;
        }
        milestones(host == null ? 0 : 1);
    }

    /** Server: the advancements of the Extensions tree, awarded once per load to the players nearby. */
    protected void milestones(int hosts) {
        if (hosts <= 0 || getSpeed() == 0 || stage() == 0 || !(level instanceof ServerLevel server))
            return;
        if (!awardedHooked) {
            awardedHooked = true;
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "extensions/hooked_up");
        }
        if (!awardedFull && stage() == MAX_STAGE) {
            awardedFull = true;
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "extensions/full_throttle");
        }
    }

    /** True for the Fan Extensions: their boost goes through {@code FanBoost}, not the host's speed factor. */
    protected boolean usesFanBoost() {
        return kind() == ExtensionKind.FAN;
    }

    /** Broken or picked up (not a chunk unload): withdraw the offer so the host does not keep the boost. */
    @Override
    public void remove() {
        if (level != null && !level.isClientSide)
            withdrawOffers();
        super.remove();
    }

    protected void withdrawOffers() {
        if (offeredTo != null)
            MachineBuffs.releaseExtension(level.getBlockEntity(offeredTo), worldPosition);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("ClutchCap", clutchCap);
        if (blade)
            tag.putBoolean("Blade", true);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        clutchCap = tag.contains("ClutchCap") ? tag.getInt("ClutchCap") : MAX_STAGE;
        blade = tag.getBoolean("Blade");
    }

    /** Comparator and Display Source: 0 when stopped or unattached, else 5 / 10 / 15 by stage. */
    public int signal() {
        return getSpeed() == 0 || !isAttached() ? 0 : stage() * 5;
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        BlockEntity host = host();
        if (host == null) {
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.not_attached",
                Component.translatable("tooltip.createevenmorerecipes.extension.host." + kind().key()))
                .withStyle(ChatFormatting.GOLD)).forGoggles(tooltip);
            return true;
        }
        addAttachedTooltip(tooltip, host);
        if (clutchCap < MAX_STAGE)
            CreateLang.builder().add(Component.translatable(clutchCap == 0
                ? "tooltip.createevenmorerecipes.extension.clutch_off" : "tooltip.createevenmorerecipes.extension.clutch",
                clutchCap, MAX_STAGE).withStyle(ChatFormatting.RED)).forGoggles(tooltip);
        return true;
    }

    /** The lines shown while attached. Fan Extensions override this with their fan speed-up lines. */
    protected void addAttachedTooltip(List<Component> tooltip, BlockEntity host) {
        if (kind() == ExtensionKind.BELLOWS) {
            // A heater's fuel lasts longer; its heat level is never touched, so it is not a speed.
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.burn",
                host.getBlockState().getBlock().getName(), Lubrications.formatFactor(effect()))
                .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.heat")
                .withStyle(ChatFormatting.DARK_GRAY)).forGoggles(tooltip);
            return;
        }
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.speedup",
            host.getBlockState().getBlock().getName(), Lubrications.formatFactor(boost()))
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        if (blade)
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.blade")
                .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        if (kind() == ExtensionKind.CRUSHER)
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.chance",
                Lubrications.formatFactor(Math.min(MachineBuffs.CHANCE_CAP, MachineBuffs.chanceShare(boost()))))
                .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.cap")
            .withStyle(ChatFormatting.DARK_GRAY)).forGoggles(tooltip);
    }
}
