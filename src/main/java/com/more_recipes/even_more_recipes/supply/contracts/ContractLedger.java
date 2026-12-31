package com.more_recipes.even_more_recipes.supply.contracts;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Per player: reputation, the current offers and the taken contracts with their progress. */
public class ContractLedger extends SavedData {

    private static final String NAME = "createevenmorerecipes_contracts";
    /** Reputation needed for levels 1 to 5. */
    public static final int[] LEVELS = {0, 50, 150, 350, 700};
    public static final int OFFERS = 4;
    public static final int OFFER_TICKS = 20 * 60 * 10;

    public static class Account {
        public String name = "";
        public int reputation;
        public int completed;
        public final List<ResourceLocation> offers = new ArrayList<>();
        public long offersUntil;
        /** How many offers the office that drew them shows. */
        public int offerSlots;
        public final Map<UUID, ContractRef> active = new LinkedHashMap<>();

        public int level() {
            int level = 1;
            while (level < LEVELS.length && reputation >= LEVELS[level])
                level++;
            return level;
        }

        public int maxActive() {
            return level() + 1;
        }
    }

    private final Map<UUID, Account> accounts = new LinkedHashMap<>();
    private long lastExpiry = -20;

    public static ContractLedger get(MinecraftServer server) {
        ContractLedger ledger = server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(ContractLedger::new, ContractLedger::load), NAME);
        ledger.expire(server.overworld().getGameTime());
        return ledger;
    }

    /** Rush contracts past their deadline are gone. */
    private void expire(long now) {
        if (now >= lastExpiry && now - lastExpiry < 20)
            return;
        lastExpiry = now;
        for (Account account : accounts.values())
            if (account.active.values().removeIf(ref -> ref.terms().deadline() > 0 && now >= ref.terms().deadline()))
                setDirty();
    }

    /** Players who filled a contract, best first. */
    public List<Account> top(int count) {
        return accounts.values().stream().filter(a -> a.completed > 0)
            .sorted((a, b) -> Integer.compare(b.reputation, a.reputation)).limit(count).toList();
    }

    public void name(UUID player, String name) {
        Account account = account(player);
        if (!account.name.equals(name)) {
            account.name = name;
            setDirty();
        }
    }

    public Account account(UUID player) {
        return accounts.computeIfAbsent(player, id -> new Account());
    }

    /** The taken contract with this id, or null when it is finished or dropped. */
    public ContractRef find(UUID owner, UUID instance) {
        Account account = accounts.get(owner);
        return account == null ? null : account.active.get(instance);
    }

    /** New offers when the old ones ran out: distinct contracts of the player's level, by weight. */
    public void refresh(Account account, long now, RandomSource random, boolean force, int slots) {
        boolean redraw = force || now >= account.offersUntil;
        if (!redraw && slots <= account.offerSlots)
            return;
        List<Map.Entry<ResourceLocation, ContractDefs.Contract>> pool = new ArrayList<>(
            ContractDefs.contracts().entrySet().stream().filter(e -> e.getValue().level() <= account.level()
                && e.getValue().weight() > 0).toList());
        if (redraw) {
            account.offers.clear();
            account.offersUntil = now + OFFER_TICKS;
        } else
            pool.removeIf(e -> account.offers.contains(e.getKey()));
        account.offerSlots = slots;
        while (account.offers.size() < slots && !pool.isEmpty()) {
            int roll = random.nextInt(pool.stream().mapToInt(e -> e.getValue().weight()).sum());
            for (int i = 0; i < pool.size(); i++) {
                roll -= pool.get(i).getValue().weight();
                if (roll < 0) {
                    account.offers.add(pool.remove(i).getKey());
                    break;
                }
            }
        }
        setDirty();
    }

    /** Takes an offer; null when it is not offered, unknown or the player holds as many as the level allows. */
    /** @param office the tier of the office it is taken at */
    public ContractRef take(UUID owner, ResourceLocation id, long now, int office) {
        Account account = account(owner);
        ContractDefs.Contract contract = ContractDefs.contracts().get(id);
        if (contract == null || account.active.size() >= account.maxActive() + office || !account.offers.remove(id))
            return null;
        ContractRef ref = new ContractRef(owner, UUID.randomUUID(), id, contract.lines(), bonus(contract.vouchers(), office),
            contract.reputation(), false, contract.terms(contract.time() > 0 ? now + contract.time() * 20L : 0));
        account.active.put(ref.instance(), ref);
        setDirty();
        return ref;
    }

    public static int bonus(int vouchers, int office) {
        return vouchers * (100 + 15 * office) / 100;
    }

    public void update(ContractRef ref) {
        account(ref.owner()).active.put(ref.instance(), ref);
        setDirty();
    }

    public boolean drop(UUID owner, UUID instance) {
        boolean dropped = account(owner).active.remove(instance) != null;
        if (dropped)
            setDirty();
        return dropped;
    }

    /** Closes a filled contract and books its reputation; true when that raised the level. */
    public boolean complete(ContractRef ref) {
        Account account = account(ref.owner());
        int before = account.level();
        if (!account.active.containsKey(ref.instance()))
            return false;
        if (ref.terms().standing())
            account.active.put(ref.instance(), ref.restarted());
        else
            account.active.remove(ref.instance());
        account.reputation += ref.reputation();
        account.completed++;
        setDirty();
        return account.level() > before;
    }

    private static ContractLedger load(CompoundTag tag, HolderLookup.Provider registries) {
        ContractLedger ledger = new ContractLedger();
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (Tag entry : tag.getList("Accounts", Tag.TAG_COMPOUND)) {
            CompoundTag data = (CompoundTag) entry;
            Account account = ledger.account(data.getUUID("Player"));
            account.name = data.getString("Name");
            account.reputation = data.getInt("Reputation");
            account.completed = data.getInt("Completed");
            account.offersUntil = data.getLong("OffersUntil");
            account.offerSlots = data.getInt("OfferSlots");
            for (Tag offer : data.getList("Offers", Tag.TAG_STRING)) {
                ResourceLocation id = ResourceLocation.tryParse(offer.getAsString());
                if (id != null)
                    account.offers.add(id);
            }
            for (Tag taken : data.getList("Active", Tag.TAG_COMPOUND))
                ContractRef.CODEC.parse(ops, taken).result()
                    .ifPresent(ref -> account.active.put(ref.instance(), ref));
        }
        return ledger;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        ListTag list = new ListTag();
        accounts.forEach((player, account) -> {
            CompoundTag data = new CompoundTag();
            data.putUUID("Player", player);
            data.putString("Name", account.name);
            data.putInt("Reputation", account.reputation);
            data.putInt("Completed", account.completed);
            data.putLong("OffersUntil", account.offersUntil);
            data.putInt("OfferSlots", account.offerSlots);
            ListTag offers = new ListTag();
            account.offers.forEach(id -> offers.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
            data.put("Offers", offers);
            ListTag active = new ListTag();
            account.active.values().forEach(ref -> ContractRef.CODEC.encodeStart(ops, ref).result()
                .ifPresent(active::add));
            data.put("Active", active);
            list.add(data);
        });
        tag.put("Accounts", list);
        return tag;
    }
}
