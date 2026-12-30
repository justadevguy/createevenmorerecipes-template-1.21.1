package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Curses taken at a Dread Altar, and what a player has proven against them (and the Omen) for the next Dread Vault.
 * Saved on the player, so death loses both. */
public final class DreadPacts {
    public static final String[] NAMES = {"frailty", "wrath", "famine", "lead"};
    /** Dread mobs that must fall before a pact or an Omen level counts at a vault. */
    private static final int PROOF = 6;
    private static final double SHARE_RANGE = 24;

    private DreadPacts() {
    }

    private static CompoundTag data(Player player) {
        return player.getData(Dread.PACTS);
    }

    public static boolean has(Player player, int pact) {
        return player.hasData(Dread.PACTS) && (data(player).getInt("mask") & 1 << pact) != 0;
    }

    static boolean take(Player player, int pact) {
        CompoundTag data = data(player).copy();
        if ((data.getInt("mask") & 1 << pact) != 0)
            return false;
        data.putInt("mask", data.getInt("mask") | 1 << pact);
        data.putInt("kills", 0);
        player.setData(Dread.PACTS, data);
        return true;
    }

    static void clear(Player player) {
        CompoundTag data = data(player).copy();
        data.remove("mask");
        data.remove("kills");
        player.setData(Dread.PACTS, data);
        apply(player);
    }

    static Component describe(Player player) {
        MutableComponent list = Component.empty();
        for (int i = 0; i < NAMES.length; i++)
            if (has(player, i))
                list.append(Component.translatable("createevenmorerecipes.dread.pact." + NAMES[i])).append(" ");
        if (list.getSiblings().isEmpty())
            return Component.translatable("createevenmorerecipes.dread.pact.none");
        return Component.translatable("createevenmorerecipes.dread.pact.held", list);
    }

    /** The curses that last: called every 10 ticks. */
    static void apply(Player player) {
        modifier(player, Attributes.MAX_HEALTH, "pact_frailty", -0.3, has(player, 0));
        modifier(player, Attributes.MOVEMENT_SPEED, "pact_lead", -0.15, has(player, 3));
        if (has(player, 2))
            player.causeFoodExhaustion(0.4F);
        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
    }

    private static void modifier(Player player, Holder<Attribute> attribute, String name, double amount, boolean on) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null)
            return;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name);
        if (on)
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else
            instance.removeModifier(id);
    }

    /** A Dread mob of that Omen level fell: everyone near with a pact or a level to prove gets the kill. */
    static void onDreadKill(ServerLevel level, Vec3 at, int omen) {
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || SableCompat.distanceSqr(level, player.position(), at) > SHARE_RANGE * SHARE_RANGE)
                continue;
            CompoundTag data = data(player).copy();
            if (data.getInt("mask") != 0)
                data.putInt("kills", data.getInt("kills") + 1);
            if (omen > data.getInt("level")) {
                data.putInt("level", omen);
                data.putInt("level_kills", 0);
            }
            if (omen > 0 && omen >= data.getInt("level"))
                data.putInt("level_kills", data.getInt("level_kills") + 1);
            player.setData(Dread.PACTS, data);
        }
    }

    public static int bonusRolls(Player player) {
        if (!player.hasData(Dread.PACTS))
            return 0;
        CompoundTag data = data(player);
        int rolls = data.getInt("kills") >= PROOF ? Integer.bitCount(data.getInt("mask")) : 0;
        return rolls + (data.getInt("level_kills") >= PROOF ? data.getInt("level") : 0);
    }

    /** Pays the bonus of an opened Dread Vault: one roll of dread/pact_bonus for each pact and Omen level proven. */
    static void pay(ServerLevel level, BlockPos pos, Player player) {
        int rolls = bonusRolls(player);
        if (rolls == 0)
            return;
        LootTable table = level.getServer().reloadableRegistries().getLootTable(Dread.loot("pact_bonus"));
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.THIS_ENTITY, player).create(LootContextParamSets.CHEST);
        for (int i = 0; i < rolls; i++)
            for (ItemStack stack : table.getRandomItems(params))
                if (!player.addItem(stack))
                    player.drop(stack, false);
        player.removeData(Dread.PACTS);
        apply(player);
    }
}
