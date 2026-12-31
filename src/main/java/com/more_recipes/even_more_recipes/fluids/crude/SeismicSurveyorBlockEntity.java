package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids3.earth.EarthDeposit;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthDeposits;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Seismic Surveyor. Holds up to {@value #MAX_CHARGES} Seismic Charges; a start consumes one, thumps for
 * {@value #DELAY} ticks, then reads the 5x5 chunks centred on its own (without loading or changing them) and caches the
 * result: a size class per chunk (0 none, 1 small, 2 medium, 3 large, 4 huge) plus a sour flag, and the exact numbers of its
 * own chunk.
 */
public class SeismicSurveyorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final String KEY = "createevenmorerecipes.fluids.surveyor.";
    public static final int DELAY = 100;
    public static final int MAX_CHARGES = 16;
    public static final int RADIUS = 2;
    public static final int CHAT_RANGE = 16;
    private static final String[] SYMBOLS = {"·", "s", "m", "L", "H"};

    private int charges;
    private int countdown = -1;
    private boolean report;
    private int[] sizes = new int[25];
    private long sourMask;
    /** Oil Works: bit per grid cell, set when the chunk has a gas pocket / a heavy deposit. */
    private long gasMask;
    private long heavyMask;
    private long ownGas;
    private boolean ownHeavy;
    private int ownCapacity;
    private long ownRemaining;
    private float ownRichness;
    private boolean ownSour;
    /** Fluid Expansion III: per grid cell, the aquifer kind + 1 (0 none) and the geothermal field kind (0 none). */
    private int[] aquifers = new int[25];
    private int[] fields = new int[25];
    private long ownAquiferMb;
    private float ownAquiferRichness;
    private final IItemHandler items = new ChargeHandler();

    public SeismicSurveyorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IItemHandler itemHandler() {
        return items;
    }

    public int charges() {
        return charges;
    }

    public boolean scanning() {
        return countdown >= 0;
    }

    public boolean hasReport() {
        return report;
    }

    /** Puts one charge into the buffer. False when full. */
    public boolean insertCharge() {
        if (charges >= MAX_CHARGES)
            return false;
        charges++;
        setChanged();
        return true;
    }

    /** Starts a scan with a buffered charge. False while scanning or without a charge. */
    public boolean start() {
        if (level == null || level.isClientSide || countdown >= 0 || charges <= 0)
            return false;
        charges--;
        countdown = DELAY;
        thump();
        setChanged();
        sendData();
        return true;
    }

    private void thump() {
        if (!(level instanceof ServerLevel server))
            return;
        server.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.8f, 0.5f);
        server.sendParticles(ParticleTypes.POOF, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5,
            12, 0.4, 0.1, 0.4, 0.02);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || countdown < 0)
            return;
        if (countdown % 20 == 0 && countdown != DELAY)
            thump();
        if (--countdown >= 0)
            return;
        countdown = -1;
        scan(server);
        setChanged();
        sendData();
    }

    private void scan(ServerLevel server) {
        ChunkPos centre = new ChunkPos(worldPosition);
        sizes = new int[25];
        sourMask = 0;
        gasMask = 0;
        heavyMask = 0;
        aquifers = new int[25];
        fields = new int[25];
        for (int dz = -RADIUS; dz <= RADIUS; dz++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                OilDeposit deposit = OilDeposits.peek(server, new ChunkPos(centre.x + dx, centre.z + dz));
                int index = (dz + RADIUS) * 5 + dx + RADIUS;
                sizes[index] = deposit.sizeClass();
                if (deposit.exists() && deposit.sour())
                    sourMask |= 1L << index;
                if (deposit.hasGas())
                    gasMask |= 1L << index;
                if (deposit.exists() && deposit.heavy())
                    heavyMask |= 1L << index;
                EarthDeposit earth = EarthDeposits.peek(server, new ChunkPos(centre.x + dx, centre.z + dz));
                aquifers[index] = earth.hasAquifer() ? earth.aquifer() + 1 : 0;
                fields[index] = earth.geo();
                if (dx == 0 && dz == 0) {
                    ownAquiferMb = earth.hasAquifer() ? EarthDeposits.waterNow(earth, server.getGameTime()) : 0;
                    ownAquiferRichness = earth.richness();
                    ownGas = deposit.gasMb();
                    ownHeavy = deposit.heavy();
                    ownCapacity = deposit.capacityBuckets();
                    ownRemaining = deposit.remainingMb();
                    ownRichness = deposit.richness();
                    ownSour = deposit.sour();
                }
            }
        }
        report = true;
        server.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1f, 1.2f);
        List<Component> lines = reportLines();
        for (ServerPlayer player : server.players()) {
            if (com.more_recipes.even_more_recipes.compat.sable.SableCompat.distanceSqr(server, player.position(),
                worldPosition.getCenter()) <= CHAT_RANGE * CHAT_RANGE)
                lines.forEach(player::sendSystemMessage);
        }
    }

    // ---- Report text ------------------------------------------------------------------------------------------------

    /**
     * The grid cell of one chunk: a size symbol, a star for sour oil, then {@code h} for a heavy deposit and {@code g} for a
     * gas pocket (a gas-only chunk shows {@code ·} and {@code g}).
     */
    private MutableComponent cell(int index) {
        long bit = 1L << index;
        boolean sour = (sourMask & bit) != 0;
        int size = sizes[index];
        MutableComponent text = Component.literal(SYMBOLS[size] + (size > 0 && sour ? "*" : " "));
        ChatFormatting colour = size == 0 ? ChatFormatting.DARK_GRAY : sour ? ChatFormatting.GOLD : ChatFormatting.GREEN;
        if (index == 12)
            colour = size == 0 ? ChatFormatting.AQUA : colour;
        text.withStyle(colour);
        text.append(Component.literal((heavyMask & bit) != 0 ? "h" : " ").withStyle(ChatFormatting.DARK_PURPLE));
        text.append(Component.literal((gasMask & bit) != 0 ? "g" : " ").withStyle(ChatFormatting.YELLOW));
        return text;
    }

    /** The five rows of the grid, north first. */
    public List<MutableComponent> gridRows() {
        List<MutableComponent> rows = new ArrayList<>();
        for (int row = 0; row < 5; row++) {
            MutableComponent line = Component.empty();
            for (int col = 0; col < 5; col++)
                line.append(cell(row * 5 + col)).append(" ");
            rows.add(line);
        }
        return rows;
    }

    /**
     * Fluid Expansion III: the five rows of the water and heat grid, north first. A cell is the aquifer's letter (f fresh,
     * h hard, w warm, b brine, s sulfur, c carbonic, · none) and a geothermal mark (T liquid field, S steam, X sour steam).
     */
    public List<MutableComponent> earthRows() {
        List<MutableComponent> rows = new ArrayList<>();
        for (int row = 0; row < 5; row++) {
            MutableComponent line = Component.empty();
            for (int col = 0; col < 5; col++) {
                int index = row * 5 + col;
                int a = aquifers[index];
                char letter = a == 0 ? '·' : EarthDeposit.AquiferType.byOrdinal(a - 1).letter;
                line.append(Component.literal(String.valueOf(letter)).withStyle(a == 0 ? ChatFormatting.DARK_GRAY : ChatFormatting.AQUA));
                int f = fields[index];
                line.append(Component.literal(f == 0 ? " " : f == 1 ? "T" : f == 2 ? "S" : "X")
                    .withStyle(f == 3 ? ChatFormatting.DARK_RED : ChatFormatting.GOLD)).append(" ");
            }
            rows.add(line);
        }
        return rows;
    }

    /** The own-chunk water and heat lines. */
    public List<MutableComponent> earthOwnLines() {
        List<MutableComponent> lines = new ArrayList<>();
        int a = aquifers[12];
        if (a > 0)
            lines.add(Component.translatable(KEY + "own_aquifer", Component.translatable(
                "createevenmorerecipes.fluids3.well.type." + EarthDeposit.AquiferType.byOrdinal(a - 1).name().toLowerCase(java.util.Locale.ROOT)),
                ownAquiferMb / 1000, String.format(java.util.Locale.ROOT, "%.2f", ownAquiferRichness)).withStyle(ChatFormatting.AQUA));
        int f = fields[12];
        if (f > 0)
            lines.add(Component.translatable("createevenmorerecipes.fluids3.well.field."
                + EarthDeposit.GeoKind.byOrdinal(f).name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.GOLD));
        return lines;
    }

    /** The own-chunk lines: exact numbers, or a note that nothing is below. */
    public List<MutableComponent> ownLines() {
        List<MutableComponent> lines = new ArrayList<>();
        if (ownCapacity <= 0) {
            lines.add(Component.translatable(KEY + "own_none").withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable(KEY + "own", ownCapacity, ownRemaining)
                .withStyle(ChatFormatting.WHITE));
            lines.add(Component.translatable(KEY + (ownSour ? "own_sour" : "own_sweet"),
                String.format(java.util.Locale.ROOT, "%.2f", ownRichness)).withStyle(ownSour ? ChatFormatting.GOLD : ChatFormatting.GREEN));
            if (ownHeavy)
                lines.add(Component.translatable(KEY + "own_heavy").withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (ownGas > 0)
            lines.add(Component.translatable(KEY + (ownSour ? "own_gas_sour" : "own_gas"),
                ownGas / 1000).withStyle(ChatFormatting.YELLOW));
        return lines;
    }

    /** Chat report: title, grid, own chunk, legend. */
    public List<Component> reportLines() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "title").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        lines.addAll(gridRows());
        lines.addAll(ownLines());
        lines.add(Component.translatable(KEY + "water_title").withStyle(ChatFormatting.AQUA));
        lines.addAll(earthRows());
        lines.addAll(earthOwnLines());
        lines.add(Component.translatable(KEY + "water_legend").withStyle(ChatFormatting.DARK_GRAY));
        lines.add(Component.translatable(KEY + "legend").withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (countdown >= 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "scanning", countdown / 20 + 1)
                .withStyle(ChatFormatting.GOLD)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "charges", charges, MAX_CHARGES)
                .withStyle(ChatFormatting.GRAY)));
        if (!report) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "no_report").withStyle(ChatFormatting.DARK_GRAY)));
            return true;
        }
        for (MutableComponent row : gridRows())
            tooltip.add(Component.literal("      ").append(row));
        for (MutableComponent line : ownLines())
            tooltip.add(Component.literal("    ").append(line));
        for (MutableComponent row : earthRows())
            tooltip.add(Component.literal("      ").append(row));
        for (MutableComponent line : earthOwnLines())
            tooltip.add(Component.literal("    ").append(line));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "legend").withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }

    // ---- Saving -------------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Charges", charges);
        tag.putInt("Countdown", countdown);
        tag.putBoolean("Report", report);
        tag.putIntArray("Sizes", sizes);
        tag.putLong("Sour", sourMask);
        tag.putLong("GasMask", gasMask);
        tag.putLong("HeavyMask", heavyMask);
        tag.putLong("OwnGas", ownGas);
        tag.putBoolean("OwnHeavy", ownHeavy);
        tag.putInt("OwnCapacity", ownCapacity);
        tag.putLong("OwnRemaining", ownRemaining);
        tag.putFloat("OwnRichness", ownRichness);
        tag.putBoolean("OwnSour", ownSour);
        tag.putIntArray("Aquifers", aquifers);
        tag.putIntArray("Fields", fields);
        tag.putLong("OwnAquiferMb", ownAquiferMb);
        tag.putFloat("OwnAquiferRichness", ownAquiferRichness);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        charges = tag.getInt("Charges");
        countdown = tag.contains("Countdown") ? tag.getInt("Countdown") : -1;
        report = tag.getBoolean("Report");
        int[] read = tag.getIntArray("Sizes");
        sizes = read.length == 25 ? read : new int[25];
        sourMask = tag.getLong("Sour");
        gasMask = tag.getLong("GasMask");
        heavyMask = tag.getLong("HeavyMask");
        ownGas = tag.getLong("OwnGas");
        ownHeavy = tag.getBoolean("OwnHeavy");
        ownCapacity = tag.getInt("OwnCapacity");
        ownRemaining = tag.getLong("OwnRemaining");
        ownRichness = tag.getFloat("OwnRichness");
        ownSour = tag.getBoolean("OwnSour");
        int[] aq = tag.getIntArray("Aquifers");
        aquifers = aq.length == 25 ? aq : new int[25];
        int[] fi = tag.getIntArray("Fields");
        fields = fi.length == 25 ? fi : new int[25];
        ownAquiferMb = tag.getLong("OwnAquiferMb");
        ownAquiferRichness = tag.getFloat("OwnAquiferRichness");
    }

    /** Accepts Seismic Charges only (pipes, hoppers, arms); nothing comes out. */
    private final class ChargeHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return charges <= 0 ? ItemStack.EMPTY : new ItemStack(CrudeWorks.SEISMIC_CHARGE.get(), charges);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!stack.is(CrudeWorks.SEISMIC_CHARGE.get()))
                return stack;
            int room = MAX_CHARGES - charges;
            int moved = Math.min(room, stack.getCount());
            if (moved <= 0)
                return stack;
            if (!simulate) {
                charges += moved;
                setChanged();
            }
            return stack.copyWithCount(stack.getCount() - moved);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return MAX_CHARGES;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(CrudeWorks.SEISMIC_CHARGE.get());
        }
    }

    @Nullable
    public static SeismicSurveyorBlockEntity at(net.minecraft.world.level.Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SeismicSurveyorBlockEntity be ? be : null;
    }
}
