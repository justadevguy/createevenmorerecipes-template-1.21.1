package com.more_recipes.even_more_recipes.frontier.horse_gin;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.frontier.FrontierAdvancements;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Horse Gin's generator. A harnessed animal (held by UUID) is steered every {@value #STEER_INTERVAL} ticks around
 * a circle of radius {@code 3} blocks around the gin; the gin turns only while the animal is within
 * {@code 1.5} blocks of that circle and actually moving, and keeps turning for {@value #GRACE} ticks after it stops (so a
 * path hiccup doesn't make the network stutter).
 * <p>
 * Capacity (SU per RPM) by the animal's size class (bounding box width x width x height, as the Treadwheel): small
 * under 0.2 gives 16, medium under 1.1 gives 64, large gives 128; wolves, cats and ocelots always count as small. The
 * harness slot multiplies it (Saddle and Leather Horse Armor x1.25, Iron and Golden x1.5, Diamond x2); Golden Horse
 * Armor also raises the speed from {@value #RPM} to {@value #GOLD_RPM} RPM.
 * <p>
 * The animal's vanilla leash is dropped on harnessing (a Lead can't hang on a non-fence block), the gin remembers the
 * Lead and gives it back on release, and the renderer draws a rope from the gin's top to the animal. The animal is
 * confined by {@code Mob#restrictTo}; it is released (Lead dropped) when it dies, is leashed or ridden, strays more
 * than {@value #RELEASE_RANGE} blocks, or has been missing for {@value #LOST_TICKS} ticks.
 */
public class HorseGinBlockEntity extends GeneratingKineticBlockEntity {

    public static final int RPM = 8;
    /** The Supercompressed Horse Gin: RPM bonus (Compressed +8) and capacity multiplier (Compressed 2.5). */
    public static final int SUPER_RPM_BONUS = 12;
    public static final float SUPER_CAPACITY_MULT = 5f;
    public static final int GOLD_RPM = 12;
    /** SU per RPM by size class 1 to 3 (index 0 unused). */
    public static final int[] CAPACITY = {0, 16, 64, 128};
    public static final double RADIUS = 3.0;
    /** How far from the circle the animal may be and still count. */
    public static final double CIRCLE_TOLERANCE = 1.5;
    public static final int STEER_INTERVAL = 5;
    public static final int GRACE = 20;
    public static final double RELEASE_RANGE = 8.0;
    public static final int LOST_TICKS = 600;
    /** Ground covered per steer interval to count as moving, in blocks. */
    private static final double MIN_MOVE = 0.25;
    /** How far ahead of the animal (radians around the circle) its walking target is. */
    private static final double AHEAD = 0.6;

    /** A harness slot item's effect: capacity multiplier and generated RPM. */
    public record Harness(float multiplier, int rpm) {}

    private @Nullable UUID mob;
    /** The animal's entity id, for the renderer (-1: none). */
    private int mobId = -1;
    private @Nullable ResourceLocation mobType;
    /** Size class 1 to 3 of the harnessed animal (0 when none). */
    private int size;
    private ItemStack harness = ItemStack.EMPTY;
    /** The gin is turning (the animal is walking its circle). */
    private boolean walking;
    private int idle = GRACE;
    private int lost;
    private int clock;
    private double lastX, lastZ;
    private boolean hasLast;
    private boolean removing;

    private final FrontierTier tier;
    private final CompressionTier compressionTier;

    public HorseGinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FrontierTier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.compressionTier = WorkshopMachines.tierOf(tier.isCompressed(), state);
    }

    // ---- Harness items and animals ----------------------------------------------------------------------------------

    public static @Nullable Harness harnessOf(ItemStack stack) {
        if (stack.is(Items.SADDLE) || stack.is(Items.LEATHER_HORSE_ARMOR))
            return new Harness(1.25f, RPM);
        if (stack.is(Items.IRON_HORSE_ARMOR))
            return new Harness(1.5f, RPM);
        if (stack.is(Items.GOLDEN_HORSE_ARMOR))
            return new Harness(1.5f, GOLD_RPM);
        if (stack.is(Items.DIAMOND_HORSE_ARMOR))
            return new Harness(2f, RPM);
        return null;
    }

    /** Adult, living, land-walking, non-hostile animals that nobody rides or has told to sit. */
    public static boolean canHarness(Animal animal) {
        return animal.isAlive() && !animal.isBaby() && !(animal instanceof Enemy) && !animal.isNoAi()
            && !animal.isPassenger() && !animal.isVehicle() && animal.getNavigation() instanceof GroundPathNavigation
            && !(animal instanceof TamableAnimal tame && tame.isOrderedToSit());
    }

    /** Size class: bounding box width squared times height; wolves, cats and ocelots are always small. */
    public static int sizeClass(Mob mob) {
        if (mob instanceof Wolf || mob instanceof Cat || mob instanceof Ocelot)
            return 1;
        float volume = mob.getBbWidth() * mob.getBbWidth() * mob.getBbHeight();
        return volume < 0.2f ? 1 : volume < 1.1f ? 2 : 3;
    }

    private Harness currentHarness() {
        Harness h = harnessOf(harness);
        return h == null ? new Harness(1f, RPM) : h;
    }

    public boolean hasMob() {
        return mob != null;
    }

    public int mobId() {
        return mobId;
    }

    public boolean isWalking() {
        return walking;
    }

    // ---- Kinetics ---------------------------------------------------------------------------------------------------

    @Override
    public float getGeneratedSpeed() {
        if (!walking)
            return 0;
        int bonus = switch (tier) {
            case BASE -> 0;
            case CALLOY -> 4;
            case COMPRESSED -> compressionTier == CompressionTier.SUPER ? SUPER_RPM_BONUS : 8;
        };
        return currentHarness().rpm() + bonus;
    }

    /** SU per RPM: the size class's capacity times the harness multiplier and tier multiplier. */
    @Override
    public float calculateAddedStressCapacity() {
        float tierMult = switch (tier) {
            case BASE -> 1f;
            case CALLOY -> 1.5f;
            case COMPRESSED -> compressionTier == CompressionTier.SUPER ? SUPER_CAPACITY_MULT : 2.5f;
        };
        float capacity = walking ? CAPACITY[Mth.clamp(size, 1, 3)] * currentHarness().multiplier() * tierMult : 0;
        lastCapacityProvided = capacity;
        return capacity;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(5, 2, 5);
    }

    // ---- Harnessing -------------------------------------------------------------------------------------------------

    /** Server: the player's led animal moves from the player's leash to the gin. */
    void harness(Animal animal) {
        mob = animal.getUUID();
        mobId = animal.getId();
        mobType = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType());
        size = sizeClass(animal);
        idle = GRACE;
        lost = 0;
        hasLast = false;
        animal.dropLeash(true, false);
        animal.getNavigation().stop();
        setChanged();
        sendData();
        FrontierAdvancements.HORSE_GIN.get().triggerNear(level, worldPosition);
        if (harness.is(Items.DIAMOND_HORSE_ARMOR))
            FrontierAdvancements.DIAMOND_GIN.get().triggerNear(level, worldPosition);
    }

    /** Server: a harness item from the player's hand goes into the slot (the old one goes back to the player). */
    void swapHarness(Player player, ItemStack held) {
        if (ItemStack.isSameItem(harness, held))
            return;
        ItemStack old = harness;
        harness = held.copyWithCount(1);
        if (!player.getAbilities().instabuild)
            held.shrink(1);
        if (!old.isEmpty())
            player.getInventory().placeItemBackInInventory(old);
        harnessChanged();
    }

    /** Server: sneak + empty hand. The animal goes first (its Lead comes back), then the harness item. */
    void takeBack(Player player) {
        if (mob != null) {
            releaseMob(false, true);
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.LEAD));
        } else if (!harness.isEmpty()) {
            ItemStack old = harness;
            harness = ItemStack.EMPTY;
            player.getInventory().placeItemBackInInventory(old);
            harnessChanged();
        }
    }

    private void harnessChanged() {
        if (walking)
            updateGeneratedRotation();
        setChanged();
        sendData();
        if (mob != null && harness.is(Items.DIAMOND_HORSE_ARMOR))
            FrontierAdvancements.DIAMOND_GIN.get().triggerNear(level, worldPosition);
    }

    /** Frees the animal: it may roam again, and (when {@code dropLead}) a Lead drops on top of the gin. */
    private void releaseMob(boolean dropLead, boolean updateRotation) {
        if (level instanceof ServerLevel server && mob != null && server.getEntity(mob) instanceof Mob animal) {
            animal.clearRestriction();
            animal.getNavigation().stop();
        }
        mob = null;
        mobId = -1;
        mobType = null;
        size = 0;
        hasLast = false;
        idle = GRACE;
        boolean wasWalking = walking;
        walking = false;
        if (dropLead && level != null)
            Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + 1, worldPosition.getZ() + .5,
                new ItemStack(Items.LEAD));
        if (updateRotation && wasWalking)
            updateGeneratedRotation();
        setChanged();
        sendData();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level == null || level.isClientSide || removing)
            return;
        removing = true;
        if (mob != null)
            releaseMob(true, false);
        if (!harness.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, harness);
        harness = ItemStack.EMPTY;
    }

    // ---- Steering ---------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || mob == null)
            return;
        if (++clock < STEER_INTERVAL)
            return;
        clock = 0;
        steer(server);
    }

    private void steer(ServerLevel server) {
        Entity entity = server.getEntity(mob);
        if (entity == null) {
            // Unloaded, or gone: wait a while, then let it go.
            lost += STEER_INTERVAL;
            if (lost >= LOST_TICKS)
                releaseMob(true, true);
            else
                setWalking(false);
            return;
        }
        lost = 0;
        if (!(entity instanceof Animal animal) || !animal.isAlive() || animal.isLeashed() || animal.isPassenger()
            || animal.isVehicle() || animal.isNoAi()) {
            releaseMob(true, true);
            return;
        }

        Vec3 center = Vec3.atCenterOf(worldPosition);
        if (SableCompat.distanceSqr(server, center, animal.position()) > RELEASE_RANGE * RELEASE_RANGE) {
            releaseMob(true, true);
            return;
        }
        // Positions in the gin's own frame (the plot when it sits on a Sable sub-level).
        Vec3 rel = SableCompat.toFrameOf(server, worldPosition, animal.position());
        if (Math.abs(rel.y - worldPosition.getY()) > 4) {
            releaseMob(true, true);
            return;
        }
        double dx = rel.x - center.x, dz = rel.z - center.z;
        double radius = Math.hypot(dx, dz);

        boolean moved = hasLast && Math.hypot(animal.getX() - lastX, animal.getZ() - lastZ) >= MIN_MOVE;
        lastX = animal.getX();
        lastZ = animal.getZ();
        hasLast = true;
        if (moved && Math.abs(radius - RADIUS) <= CIRCLE_TOLERANCE)
            idle = 0;
        else
            idle = Math.min(GRACE, idle + STEER_INTERVAL);

        // Walk on: a point a little further around the circle (the shaft turns toward decreasing angle).
        double angle = radius < 0.4 ? 0 : Math.atan2(dz, dx) - AHEAD;
        double tx = center.x + RADIUS * Math.cos(angle);
        double tz = center.z + RADIUS * Math.sin(angle);
        int ty = floorY(server, Mth.floor(tx), Mth.floor(tz));
        // Back into world space (a translation is enough: the animal can't follow a rotating plot anyway).
        Vec3 shift = animal.position().subtract(rel);
        animal.restrictTo(BlockPos.containing(center.x + shift.x, ty, center.z + shift.z), 7);
        animal.getNavigation().moveTo(tx + shift.x, ty + shift.y, tz + shift.z, 1.0);

        boolean changed = false;
        int newSize = sizeClass(animal);
        if (newSize != size) {
            size = newSize;
            changed = true;
        }
        if (animal.getId() != mobId) {
            mobId = animal.getId();
            changed = true;
        }
        boolean active = idle < GRACE;
        if (active != walking) {
            walking = active;
            updateGeneratedRotation();
        } else if (changed && walking) {
            updateGeneratedRotation();
        } else if (changed) {
            sendData();
        }
    }

    private void setWalking(boolean value) {
        if (walking != value) {
            walking = value;
            updateGeneratedRotation();
        }
    }

    /** The y a mob can stand at around the circle point: the highest block with a floor below it near the gin's level. */
    private int floorY(ServerLevel server, int x, int z) {
        for (int y = worldPosition.getY() + 1; y >= worldPosition.getY() - 2; y--) {
            BlockPos p = new BlockPos(x, y, z);
            if (server.getBlockState(p).getCollisionShape(server, p).isEmpty()
                && !server.getBlockState(p.below()).getCollisionShape(server, p.below()).isEmpty())
                return y;
        }
        return worldPosition.getY();
    }

    // ---- Save, sync, goggles ----------------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (mob != null) {
            compound.putUUID("Mob", mob);
            compound.putInt("MobId", mobId);
            compound.putInt("Size", size);
            if (mobType != null)
                compound.putString("MobType", mobType.toString());
        }
        if (!harness.isEmpty())
            compound.put("Harness", harness.save(registries));
        if (clientPacket)
            compound.putBoolean("Walking", walking);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        mob = compound.hasUUID("Mob") ? compound.getUUID("Mob") : null;
        mobId = mob == null ? -1 : compound.getInt("MobId");
        size = mob == null ? 0 : compound.getInt("Size");
        mobType = mob != null && compound.contains("MobType") ? ResourceLocation.tryParse(compound.getString("MobType")) : null;
        harness = compound.contains("Harness") ? ItemStack.parseOptional(registries, compound.getCompound("Harness")) : ItemStack.EMPTY;
        if (clientPacket)
            walking = compound.getBoolean("Walking");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        Component animal;
        if (mob == null || mobType == null) {
            animal = Component.translatable("createevenmorerecipes.horse_gin.nobody").withStyle(ChatFormatting.DARK_GRAY);
        } else {
            Component name = BuiltInRegistries.ENTITY_TYPE.getOptional(mobType).map(EntityType::getDescription)
                .orElse(Component.literal(mobType.toString()));
            animal = Component.empty().append(name).append(" (")
                .append(Component.translatable("createevenmorerecipes.horse_gin.size." + Mth.clamp(size, 1, 3))).append(")")
                .withStyle(ChatFormatting.AQUA);
        }
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.horse_gin.animal", animal))
            .withStyle(ChatFormatting.GRAY));

        Component harnessText;
        Harness h = harnessOf(harness);
        if (h == null) {
            harnessText = Component.translatable("createevenmorerecipes.horse_gin.no_harness").withStyle(ChatFormatting.DARK_GRAY);
        } else {
            harnessText = Component.empty().append(harness.getHoverName())
                .append(" (+" + Math.round((h.multiplier() - 1) * 100) + "%" + (h.rpm() != RPM ? ", " + h.rpm() + " RPM" : "") + ")")
                .withStyle(ChatFormatting.AQUA);
        }
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.horse_gin.harness", harnessText))
            .withStyle(ChatFormatting.GRAY));
        if (mob != null) {
            tooltip.add(Component.literal("    ").append(Component.translatable(
                walking ? "createevenmorerecipes.horse_gin.walking" : "createevenmorerecipes.horse_gin.idle"))
                .withStyle(walking ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
