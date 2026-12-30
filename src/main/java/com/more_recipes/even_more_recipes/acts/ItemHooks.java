package com.more_recipes.even_more_recipes.acts;

import com.more_recipes.even_more_recipes.tacz.gadgets.Gadgets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.more_recipes.even_more_recipes.dread.DreadSigils;

/** Runs the "hooks" of the item tables (tools/tables/item_hooks.py): hit, kill, held, worn, hurt, eat. */
public final class ItemHooks {
    private ItemHooks() {
    }

    public static void register() {
        if (GeneratedItemHooks.HOOKS.isEmpty())
            return;
        NeoForge.EVENT_BUS.addListener(ItemHooks::onDamage);
        NeoForge.EVENT_BUS.addListener(ItemHooks::onDeath);
        NeoForge.EVENT_BUS.addListener(ItemHooks::onUsed);
        NeoForge.EVENT_BUS.addListener(ItemHooks::onTick);
        NeoForge.EVENT_BUS.addListener(ItemHooks::onRightClick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ItemHooks::onDying);
    }

    /** The actions of this stack for an event, its attachments' too when it is a gun; empty for most items. */
    private static List<Act> of(ItemStack stack, String event) {
        if (stack.isEmpty())
            return List.of();
        List<Act> own = GeneratedItemHooks.HOOKS.getOrDefault(
            BuiltInRegistries.ITEM.getKey(stack.getItem()) + "|" + event, List.of());
        List<String> attachments = Gadgets.attachments(stack);
        String sigil = stack.get(DreadSigils.SIGIL.get());
        if (attachments.isEmpty() && sigil == null)
            return own;
        List<Act> all = new ArrayList<>(own);
        if (sigil != null)
            all.addAll(GeneratedItemHooks.HOOKS.getOrDefault("createevenmorerecipes:sigil:" + sigil + "|" + event, List.of()));
        for (String id : attachments)
            all.addAll(GeneratedItemHooks.HOOKS.getOrDefault("createevenmorerecipes:attachment:" + id + "|" + event, List.of()));
        return all;
    }

    private static void run(ItemStack stack, String event, LivingEntity self, List<LivingEntity> targets) {
        List<Act> acts = of(stack, event);
        if (!acts.isEmpty())
            Acts.run(Acts.Ctx.of(self, targets), acts);
    }

    private static void onDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || event.getNewDamage() <= 0)
            return;
        // only blows: an action's own damage has no attacker, so it cannot set another hook off
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == victim)
            return;
        var direct = event.getSource().getDirectEntity();
        boolean blow = direct == attacker;
        boolean shot = direct != null && BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace().equals("tacz");
        if (blow || shot)
            run(attacker.getMainHandItem(), "hit", attacker, List.of(victim));
        for (ItemStack worn : victim.getAllSlots())
            run(worn, "hurt", victim, List.of(attacker));
    }

    private static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        List<Act> acts = of(stack, "use");
        if (acts.isEmpty() || player.getCooldowns().isOnCooldown(stack.getItem()))
            return;
        if (player.level().isClientSide)
            return;
        Acts.run(Acts.Ctx.of(player, List.of(player)), acts);
        for (Act act : acts)
            if (act.kind().equals("cooldown"))
                player.getCooldowns().addCooldown(stack.getItem(), (int) (act.d(0) * 20));
        player.swing(event.getHand(), true);
    }

    /** "death": a charm held or worn takes the death instead; one item is used up and 1 health is left before the actions. */
    private static void onDying(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (event.isCanceled() || victim.level().isClientSide || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        for (ItemStack stack : victim.getAllSlots()) {
            List<Act> acts = of(stack, "death");
            if (acts.isEmpty())
                continue;
            stack.shrink(1);
            event.setCanceled(true);
            victim.setHealth(1);
            var killer = event.getSource().getEntity();
            Acts.run(Acts.Ctx.of(victim, killer instanceof LivingEntity living ? List.of(living) : List.of(victim)), acts);
            return;
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!victim.level().isClientSide && event.getSource().getEntity() instanceof LivingEntity killer && killer != victim)
            run(killer.getMainHandItem(), "kill", killer, List.of(victim));
    }

    private static void onUsed(LivingEntityUseItemEvent.Finish event) {
        if (!event.getEntity().level().isClientSide)
            run(event.getItem(), "eat", event.getEntity(), List.of(event.getEntity()));
    }

    private static void onTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 20 != 0 || player.isSpectator())
            return;
        run(player.getMainHandItem(), "held", player, List.of(player));
        run(player.getOffhandItem(), "held", player, List.of(player));
        for (ItemStack worn : player.getArmorSlots())
            run(worn, "worn", player, List.of(player));
    }
}
