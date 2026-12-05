package com.more_recipes.even_more_recipes.workshop.grinding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.AnvilWork;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerHead;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvilBlockEntity;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammerBlockEntity;
import com.simibubi.create.AllItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.joml.Vector3f;

/**
 * The Grinding Wheel head: a grindstone for the Trip Hammer. Forging, repair, merge and reset are off; the only work
 * is taking the non-curse enchantments off the item on the anvil (curses stay, as in a grindstone) and resetting its
 * repair cost the way a grindstone does (recomputed from the enchantments left).
 * <ul>
 * <li><b>With a Book</b> (the anvil's Books slot first, else plain Books in the hammer's supply slot): each strike
 * moves ONE enchantment (highest level first, then by id) onto a new Enchanted Book and uses 1 Book. It repeats until
 * the item has none left; if the Books run out, the next strike falls back to the no-Book work.</li>
 * <li><b>Without a Book</b>: one strike removes every non-curse enchantment and pays out their value as Create
 * Experience Nuggets (3 XP each). The value is the vanilla grindstone's: the sum of each enchantment's minimum cost
 * at its level, x, then {@code j + (j - 1) / 2} with {@code j = ceil(x / 2)} (vanilla rolls j to 2j-1 at random; this
 * is its average, rounded down, so it is deterministic). Points that don't make a whole nugget stay on the hammer.</li>
 * </ul>
 * An Enchanted Book is only ground while it holds two or more non-curse enchantments: the single-enchantment books
 * this head makes must not be ground again when they ride a belt past the hammer. Grinding is never batched.
 */
public class GrindingHead implements HammerHead {

    public static final String ID = "grinding";
    public static final int XP_PER_NUGGET = 3;

    private final AnvilWork work = new GrindWork();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public ItemStack headItem() {
        return GrindingWheels.GRINDING_WHEEL.toStack();
    }

    @Override
    public @Nullable AnvilWork find(TripHammerBlockEntity hammer, ItemStack onAnvil) {
        return isGrindable(onAnvil) ? work : null;
    }

    // ---- Enchantments -------------------------------------------------------------------------------------------

    /** A non-curse enchantment and its level. */
    public record Entry(Holder<Enchantment> enchantment, int level) {}

    /** The non-curse enchantments of a stack (stored ones for a book), highest level first, then by id. */
    public static List<Entry> nonCurses(ItemStack stack) {
        List<Entry> list = new ArrayList<>();
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet())
            if (!entry.getKey().is(EnchantmentTags.CURSE))
                list.add(new Entry(entry.getKey(), entry.getIntValue()));
        list.sort(Comparator.comparingInt(Entry::level).reversed()
            .thenComparing(entry -> entry.enchantment().unwrapKey().map(key -> key.location().toString()).orElse("")));
        return list;
    }

    /** Whether the wheel has something to do with this stack. */
    public static boolean isGrindable(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        int count = nonCurses(stack).size();
        return stack.is(Items.ENCHANTED_BOOK) ? count >= 2 : count >= 1;
    }

    /** The grindstone's experience for these enchantments, deterministic (see the class comment). */
    public static int experienceFor(List<Entry> entries) {
        int total = 0;
        for (Entry entry : entries)
            total += entry.enchantment().value().getMinCost(entry.level());
        if (total <= 0)
            return 0;
        int half = (total + 1) / 2;
        return half + (half - 1) / 2;
    }

    // ---- Books --------------------------------------------------------------------------------------------------

    /**
     * The Trip Anvil under the lane being worked ({@link TripHammerBlockEntity#anvilPos()}: two blocks below, or below a
     * Parallel hammer's side lane), if it is a standalone one.
     */
    private static @Nullable TripAnvilBlockEntity anvil(TripHammerBlockEntity hammer) {
        return anvilAt(hammer, hammer.anvilPos());
    }

    private static @Nullable TripAnvilBlockEntity anvilAt(TripHammerBlockEntity hammer, net.minecraft.core.BlockPos pos) {
        return hammer.getLevel() != null && hammer.getLevel().getBlockEntity(pos) instanceof TripAnvilBlockEntity anvil ? anvil : null;
    }

    /** Plain Books the hammer can use: every lane's anvil Books slot plus plain Books in the supply slot. */
    public static int booksAvailable(TripHammerBlockEntity hammer) {
        int count = 0;
        for (int lane = 0; lane < hammer.laneCount(); lane++) {
            TripAnvilBlockEntity anvil = anvilAt(hammer, hammer.anvilPos(lane));
            if (anvil != null)
                count += anvil.books().getStackInSlot(0).getCount();
        }
        ItemStack supply = hammer.supply();
        if (TripAnvilBlockEntity.isBook(supply))
            count += supply.getCount();
        return count;
    }

    /** Takes one Book (the anvil's slot first, then the supply slot); false if there is none. */
    private static boolean takeBook(TripHammerBlockEntity hammer) {
        TripAnvilBlockEntity anvil = anvil(hammer);
        if (anvil != null) {
            ItemStackHandler books = anvil.books();
            if (!books.extractItem(0, 1, false).isEmpty())
                return true;
        }
        if (TripAnvilBlockEntity.isBook(hammer.supply()))
            return !hammer.takeSupply(1).isEmpty();
        return false;
    }

    // ---- The work -----------------------------------------------------------------------------------------------

    private static final class GrindWork implements AnvilWork {
        @Override
        public Kind kind() {
            return Kind.GRIND;
        }

        @Override
        public int strikes() {
            return 1;
        }

        @Override
        public int inputCount() {
            return 1;
        }

        @Override
        public List<ItemStack> apply(TripHammerBlockEntity hammer, ItemStack taken, int runs) {
            ItemStack item = taken.copy();
            List<Entry> entries = nonCurses(item);
            if (entries.isEmpty())
                return List.of(item);
            List<ItemStack> out = new ArrayList<>();
            if (takeBook(hammer)) {
                Entry top = entries.get(0);
                removeEnchantments(item, List.of(top));
                out.add(finish(item));
                ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(top.enchantment(), top.level()));
                out.add(book);
                if (hammer.getLevel() instanceof ServerLevel server)
                    FanAdvancements.awardNear(server, Vec3.atCenterOf(hammer.getBlockPos()), "workshop/disenchant");
                return out;
            }
            int xp = hammer.storedXp() + experienceFor(entries);
            removeEnchantments(item, entries);
            out.add(finish(item));
            int nuggets = xp / XP_PER_NUGGET;
            hammer.setStoredXp(xp % XP_PER_NUGGET);
            while (nuggets > 0) {
                int count = Math.min(nuggets, 64);
                out.add(new ItemStack(AllItems.EXP_NUGGET.get(), count));
                nuggets -= count;
            }
            return out;
        }
    }

    private static void removeEnchantments(ItemStack item, List<Entry> remove) {
        EnchantmentHelper.updateEnchantments(item, mutable -> mutable.removeIf(holder ->
            remove.stream().anyMatch(entry -> entry.enchantment().equals(holder))));
    }

    /** A grindstone's finish: an emptied Enchanted Book becomes a Book, and the repair cost is recomputed. */
    private static ItemStack finish(ItemStack item) {
        ItemEnchantments left = EnchantmentHelper.getEnchantmentsForCrafting(item);
        if (item.is(Items.ENCHANTED_BOOK) && left.isEmpty())
            item = item.transmuteCopy(Items.BOOK, item.getCount());
        int cost = 0;
        for (int i = 0; i < left.size(); i++)
            cost = AnvilMenu.calculateIncreasedRepairCost(cost);
        item.set(DataComponents.REPAIR_COST, cost);
        return item;
    }

    // ---- Effects and goggles ------------------------------------------------------------------------------------

    @Override
    public boolean strikeEffects(ServerLevel level, Vec3 at, ItemStack struck, boolean oiled) {
        level.playSound(null, net.minecraft.core.BlockPos.containing(at), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS,
            .45f, 1.0f + level.random.nextFloat() * .3f + (oiled ? .2f : 0));
        level.sendParticles(new DustParticleOptions(new Vector3f(1f, .62f, .18f), .9f), at.x, at.y, at.z, 12, .16, .04, .16, .02);
        level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 3, .12, .02, .12, .04);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 4, .15, .03, .15, .3);
        if (!struck.isEmpty())
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, struck.copyWithCount(1)), at.x, at.y, at.z, 3, .1, .05, .1, .06);
        if (oiled)
            level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 2, .1, .02, .1, .01);
        return true;
    }

    @Override
    public void addGoggleInfo(TripHammerBlockEntity hammer, List<Component> lines) {
        String key = "createevenmorerecipes.grinding.";
        lines.add(indent(Component.translatable(key + "head"), ChatFormatting.GOLD));
        int books = booksAvailable(hammer);
        lines.add(indent(books > 0 ? Component.translatable(key + "books", books) : Component.translatable(key + "no_books"),
            books > 0 ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
        lines.add(indent(Component.translatable(key + "xp", hammer.storedXp(), XP_PER_NUGGET), ChatFormatting.GRAY));
    }

    private static Component indent(Component text, ChatFormatting style) {
        return Component.literal("    ").append(text.copy().withStyle(style));
    }
}
