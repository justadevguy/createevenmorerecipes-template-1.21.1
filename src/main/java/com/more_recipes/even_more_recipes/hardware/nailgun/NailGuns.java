package com.more_recipes.even_more_recipes.hardware.nailgun;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Nail Gun, Rivet Gun and Bolt Driver: hand tools that glue blocks together with Create's Super Glue, paid in
 * fasteners. Geometry and payment live here; {@link NailGunItem} is the item and the client outline is in
 * {@code client/NailGunClient}. See {@code guide/systems/hardware.md}.
 */
public final class NailGuns {

    /** Block counts paid for but not yet glued (a Steel Bolt pays 4 blocks, a Rivet 2). */
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FASTENER_CREDIT =
        COMPONENTS.registerComponentType("fastener_credit", b -> b
            .persistent(Codec.intRange(0, 64))
            .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredItem<NailGunItem> NAIL_GUN = CreateEvenMoreRecipes.ITEMS.registerItem(
        "nail_gun", p -> new NailGunItem(p, GunType.NAIL), new Item.Properties().stacksTo(1));
    public static final DeferredItem<NailGunItem> RIVET_GUN = CreateEvenMoreRecipes.ITEMS.registerItem(
        "rivet_gun", p -> new NailGunItem(p, GunType.RIVET), new Item.Properties().stacksTo(1));
    public static final DeferredItem<NailGunItem> BOLT_DRIVER = CreateEvenMoreRecipes.ITEMS.registerItem(
        "bolt_driver", p -> new NailGunItem(p, GunType.BOLT), new Item.Properties().stacksTo(1));

    /** The three guns. */
    public enum GunType {
        NAIL(4, 0), RIVET(8, 0), BOLT(6, 8);

        public final int cooldown;
        /** Reach in blocks when it differs from the normal one (0 = normal). */
        public final int reach;

        GunType(int cooldown, int reach) {
            this.cooldown = cooldown;
            this.reach = reach;
        }
    }

    /** Blocks in the Bolt Driver's line. */
    public static final int BOLT_LINE = 5;

    private NailGuns() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> list = new ArrayList<>();
        list.add(new ItemStack(NAIL_GUN.get()));
        list.add(new ItemStack(RIVET_GUN.get()));
        list.add(new ItemStack(BOLT_DRIVER.get()));
        return list;
    }

    // ---- geometry ----

    /** The glue box a click on {@code pos}'s {@code face} makes (before the air check). */
    public static AABB glueBox(GunType type, BlockPos pos, Direction face) {
        Direction back = face.getOpposite();
        BlockPos min = pos;
        BlockPos max = pos;
        List<BlockPos> corners = new ArrayList<>();
        switch (type) {
            case NAIL -> {
                corners.add(pos);
                corners.add(pos.relative(back));
            }
            case RIVET -> {
                Direction u = face.getAxis() == Direction.Axis.Y ? Direction.EAST : Direction.UP;
                Direction v = face.getAxis() == Direction.Axis.Y ? Direction.SOUTH
                    : (face.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST);
                for (int su = -1; su <= 1; su += 2) {
                    for (int sv = -1; sv <= 1; sv += 2) {
                        BlockPos c = pos.relative(u, su).relative(v, sv);
                        corners.add(c);
                        corners.add(c.relative(back));
                    }
                }
            }
            case BOLT -> {
                corners.add(pos);
                corners.add(pos.relative(back, BOLT_LINE - 1));
            }
        }
        for (BlockPos c : corners) {
            min = new BlockPos(Math.min(min.getX(), c.getX()), Math.min(min.getY(), c.getY()), Math.min(min.getZ(), c.getZ()));
            max = new BlockPos(Math.max(max.getX(), c.getX()), Math.max(max.getY(), c.getY()), Math.max(max.getZ(), c.getZ()));
        }
        return SuperGlueEntity.span(min, max);
    }

    /** Non-air blocks inside a glue box. */
    public static int countSolid(Level level, AABB box) {
        int n = 0;
        BlockPos min = BlockPos.containing(box.minX + 0.01, box.minY + 0.01, box.minZ + 0.01);
        BlockPos max = BlockPos.containing(box.maxX - 0.01, box.maxY - 0.01, box.maxZ - 0.01);
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            if (!level.getBlockState(p).isAir()) {
                n++;
            }
        }
        return n;
    }

    /** True when one existing glue box already holds the whole of {@code box}. */
    public static boolean covered(Level level, AABB box) {
        for (SuperGlueEntity e : level.getEntitiesOfClass(SuperGlueEntity.class, box.inflate(16))) {
            AABB g = e.getBoundingBox().inflate(1.0E-4);
            if (g.contains(box.minX, box.minY, box.minZ) && g.contains(box.maxX, box.maxY, box.maxZ)) {
                return true;
            }
        }
        return false;
    }

    // ---- use ----

    /** Result of a click, for tests. */
    public enum Result { PLACED, REMOVED, NOTHING, NO_AMMO, COVERED }

    /** Server side: a click on {@code pos}'s {@code face}. Sneaking removes glue instead. */
    public static Result fire(GunType type, Player player, ItemStack gun, BlockPos pos, Direction face) {
        Level level = player.level();
        if (level.isClientSide || !level.mayInteract(player, pos)) {
            return Result.NOTHING;
        }
        if (player.isShiftKeyDown()) {
            return remove(player, pos);
        }
        AABB box = glueBox(type, pos, face);
        int blocks = countSolid(level, box);
        if (blocks < 2) {
            return Result.NOTHING;
        }
        if (covered(level, box)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.nail_gun.covered"), true);
            return Result.COVERED;
        }
        if (!player.isCreative() && !pay(player, gun, blocks)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.nail_gun.no_ammo", blocks), true);
            return Result.NO_AMMO;
        }
        SuperGlueEntity glue = new SuperGlueEntity(level, box);
        level.addFreshEntity(glue);
        glue.playPlaceSound();
        glue.spawnParticles();
        player.getCooldowns().addCooldown(gun.getItem(), type.cooldown);
        return Result.PLACED;
    }

    /** Removes every glue entity containing {@code pos}; refunds 1 Iron Nail per 4 glued blocks. */
    private static Result remove(Player player, BlockPos pos) {
        Level level = player.level();
        int blocks = 0;
        boolean any = false;
        for (SuperGlueEntity e : level.getEntitiesOfClass(SuperGlueEntity.class, new AABB(pos).inflate(16))) {
            if (!e.contains(pos)) {
                continue;
            }
            blocks += countSolid(level, e.getBoundingBox());
            e.spawnParticles();
            e.discard();
            any = true;
        }
        if (!any) {
            return Result.NOTHING;
        }
        AllSoundEvents.SLIME_ADDED.playOnServer(level, pos, 0.5F, 0.5F);
        int refund = blocks / 4;
        if (refund > 0 && !player.isCreative()) {
            ItemStack nails = new ItemStack(TripHammers.IRON_NAILS.get(), refund);
            if (!player.getInventory().add(nails)) {
                player.drop(nails, false);
            }
        }
        return Result.REMOVED;
    }

    private static final int[] PAYS = {4, 2, 1};

    private static List<Item> fasteners() {
        return List.of(Hardware.STEEL_BOLTS.get(), TripHammers.BRONZE_RIVETS.get(), TripHammers.IRON_NAILS.get());
    }

    /** Takes fasteners (bolts first) for {@code blocks} blocks, using stored credit first. False if short. */
    public static boolean pay(Player player, ItemStack gun, int blocks) {
        int credit = gun.getOrDefault(FASTENER_CREDIT.get(), 0);
        int needed = blocks - credit;
        int[] take = new int[3];
        List<Item> items = fasteners();
        for (int i = 0; i < 3 && needed > 0; i++) {
            int have = count(player, items.get(i));
            int use = Math.min(have, (needed + PAYS[i] - 1) / PAYS[i]);
            take[i] = use;
            needed -= use * PAYS[i];
        }
        if (needed > 0) {
            return false;
        }
        int gained = 0;
        for (int i = 0; i < 3; i++) {
            if (take[i] > 0) {
                remove(player, items.get(i), take[i]);
                gained += take[i] * PAYS[i];
            }
        }
        int left = credit + gained - blocks;
        if (left > 0) {
            gun.set(FASTENER_CREDIT.get(), left);
        } else {
            gun.remove(FASTENER_CREDIT.get());
        }
        return true;
    }

    /**
     * Pays {@code blocks} blocks of glue from an item handler (the Fastener Deployer on a contraption) with the fastener that
     * wastes least: nails and rivets that fit exactly first (nails before rivets), a bolt only as a last resort. There is no
     * leftover credit: a contraption's actor data does not outlive its assembly. False (nothing taken) when the handler is short.
     */
    public static boolean payExact(net.neoforged.neoforge.items.IItemHandler inv, int blocks) {
        List<Item> items = fasteners();
        int best = -1;
        int bestWaste = Integer.MAX_VALUE;
        int bestCount = 0;
        for (int i = 2; i >= 0; i--) {                     // nails, rivets, bolts: cheapest first on a tie
            int need = (blocks + PAYS[i] - 1) / PAYS[i];
            int have = 0;
            for (int slot = 0; slot < inv.getSlots(); slot++)
                if (inv.getStackInSlot(slot).is(items.get(i)))
                    have += inv.getStackInSlot(slot).getCount();
            int waste = need * PAYS[i] - blocks;
            if (have >= need && waste < bestWaste) {
                best = i;
                bestWaste = waste;
                bestCount = need;
            }
        }
        if (best < 0)
            return false;
        Item item = items.get(best);
        return com.simibubi.create.foundation.item.ItemHelper.extract(inv, stack -> stack.is(item), bestCount, false).getCount() == bestCount;
    }

    /**
     * Tops the gun's credit up to the 64 maximum from a block's inventory (the Bits & Bobs Parts Hopper and Parts Cabinet):
     * bolts first, whole fasteners only. Returns the credit gained.
     */
    public static int refill(net.neoforged.neoforge.items.IItemHandler source, ItemStack gun) {
        int credit = gun.getOrDefault(FASTENER_CREDIT.get(), 0);
        int gained = 0;
        List<Item> items = fasteners();
        for (int i = 0; i < 3; i++) {
            for (int slot = 0; slot < source.getSlots(); slot++) {
                ItemStack in = source.getStackInSlot(slot);
                int room = (64 - credit - gained) / PAYS[i];
                if (room <= 0 || !in.is(items.get(i))) {
                    continue;
                }
                gained += source.extractItem(slot, Math.min(room, in.getCount()), false).getCount() * PAYS[i];
            }
        }
        if (gained > 0) {
            gun.set(FASTENER_CREDIT.get(), credit + gained);
        }
        return gained;
    }

    private static int count(Player player, Item item) {
        int n = 0;
        for (ItemStack s : player.getInventory().items) {
            if (s.is(item)) {
                n += s.getCount();
            }
        }
        return n + com.more_recipes.even_more_recipes.hardware.tools.HardwareSatchelItem.countInSatchels(player, item);
    }

    private static void remove(Player player, Item item, int amount) {
        for (ItemStack s : player.getInventory().items) {
            if (amount <= 0) {
                return;
            }
            if (s.is(item)) {
                int t = Math.min(amount, s.getCount());
                s.shrink(t);
                amount -= t;
            }
        }
        if (amount > 0) {
            com.more_recipes.even_more_recipes.hardware.tools.HardwareSatchelItem.removeFromSatchels(player, item, amount);
        }
    }
}
