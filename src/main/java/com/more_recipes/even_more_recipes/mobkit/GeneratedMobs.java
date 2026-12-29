package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.acts.Act;
import java.util.List;
import net.minecraft.world.BossEvent;

/** Written by tools/tables/gen_enemies.py from enemies_table.py; do not edit. */
public final class GeneratedMobs {
    public static final List<MobSpec> MOBS = List.of(
        new MobSpec("legion_grenadier", "pillager", 0x3B3F46, 0xE08A1E, 28.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:fire_charge", null,
            List.of(MobSpec.p("mortar", 2.5D, 9, 90))),
        new MobSpec("legion_marksman", "pillager", 0x3B3F46, 0xD03028, 22.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:spyglass", null,
            List.of(MobSpec.p("beam", 32, 14, 100))),
        new MobSpec("legion_hookman", "vindicator", 0x3B3F46, 0x8A8F99, 36.0, 4.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:iron_hoe", null,
            List.of(MobSpec.p("hook", 16, 100))),
        new MobSpec("war_hound", "wolf", 0x2C2C30, 0xB02822, 14.0, 0.0, 0.36, 4.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("leap", 50))),
        new MobSpec("standard_bearer", "vindicator", 0x8C2420, 0xD8B040, 44.0, 6.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:red_banner", null,
            List.of(MobSpec.p("buff", 12, "minecraft:strength", 0), MobSpec.p("buff", 12, "minecraft:resistance", 0), MobSpec.p("buff", 12, "minecraft:speed", 0))),
        new MobSpec("sentry_turret", "turret", 0x5A5E66, 0xE03020, 50.0, 8.0, 0.0, 0.0, 1.0, 1.0, 0, "", null,
            List.of(MobSpec.p("turret", 20, 5, 12), MobSpec.p("front_armor", 0.3D, 2.0D), MobSpec.p("death_blast", 1.5D))),
        new MobSpec("siege_walker", "walker", 0x40444C, 0xFFA020, 300.0, 10.0, 0.22, 12.0, 1.0, 1.0, 40, "", BossEvent.BossBarColor.YELLOW,
            List.of(MobSpec.p("front_armor", 0.35D, 1.5D), MobSpec.p("slam", 5, 10, 120), MobSpec.p("mortar", 3.5D, 12, 100), MobSpec.p("below", 0.5D, "summon", "createevenmorerecipes:legion_grenadier", 2, 400), MobSpec.p("enrage", 0.25D), MobSpec.p("death_blast", 3))),
        new MobSpec("legion_warlord", "vindicator", 0x1C1C20, 0xD8B040, 350.0, 12.0, 0.0, 9.0, 0.9, 1.4, 40, "minecraft:netherite_axe", BossEvent.BossBarColor.RED,
            List.of(MobSpec.p("slam", 5, 9, 140), MobSpec.p("rally", 0.66D), MobSpec.p("below", 0.66D, "summon", "createevenmorerecipes:war_hound", 3, 300), MobSpec.p("below", 0.66D, "mortar", 3, 10, 120), MobSpec.p("below", 0.33D, "leap", 60), MobSpec.p("below", 0.33D, "hook", 16, 90), MobSpec.p("enrage", 0.33D))),
        new MobSpec("copper_sentry", "vindicator", 0xC06C4A, 0x4AA58C, 34.0, 8.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:iron_axe", null,
            List.of(MobSpec.p("shield"), MobSpec.p("resist", "projectile", 0.4D))),
        new MobSpec("rust_crawler", "spider", 0x8A4A28, 0x3B6B5A, 18.0, 4.0, 0.0, 3.0, 0.0, 0.8, 0, "", null,
            List.of(MobSpec.p("on_hit", "minecraft:weakness", 5, 0), MobSpec.p("death_blast", 1.0D))),
        new MobSpec("gale_shade", "stray", 0x9FC4D0, 0x35506A, 24.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:bow", null,
            List.of(MobSpec.p("arrows", "minecraft:levitation"), MobSpec.p("blink", 140))),
        new MobSpec("overseer", "vindicator", 0x2F5D50, 0xE0884E, 320.0, 10.0, 0.0, 9.0, 0.9, 1.5, 40, "minecraft:netherite_axe", BossEvent.BossBarColor.GREEN,
            List.of(MobSpec.p("slam", 5, 9, 130), MobSpec.p("pull", 12, 160), MobSpec.p("below", 0.66D, "summon", "createevenmorerecipes:rust_crawler", 3, 300), MobSpec.p("below", 0.66D, "lob", "cloud:minecraft:poison", 2.5D, 110), MobSpec.p("below", 0.33D, "leap", 70), MobSpec.p("below", 0.33D, "summon", "createevenmorerecipes:copper_sentry", 2, 500), MobSpec.p("enrage", 0.25D), MobSpec.p("death_blast", 2))),
        new MobSpec("rime_husk", "husk", 0xBFE6F2, 0x4A6E8A, 28.0, 4.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("chill", 3), MobSpec.p("on_hit", "minecraft:slowness", 3, 0))),
        new MobSpec("icebound_sentry", "vindicator", 0x8FB8D0, 0x2C4A66, 34.0, 8.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:iron_axe", null,
            List.of(MobSpec.p("shield"), MobSpec.p("chill", 3), MobSpec.p("resist", "projectile", 0.4D))),
        new MobSpec("frost_weaver", "spider", 0xD8F2FA, 0x5A86A8, 22.0, 2.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("web", 12, 140), MobSpec.p("chill", 2))),
        new MobSpec("sleet_breeze", "breeze", 0xE4F6FC, 0x6A9CC4, 30.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("chill", 4))),
        new MobSpec("rimewarden", "vindicator", 0x1F4A66, 0xAEE6F8, 360.0, 10.0, 0.0, 9.0, 0.9, 1.6, 40, "minecraft:diamond_axe", BossEvent.BossBarColor.BLUE,
            List.of(MobSpec.p("chill", 3), MobSpec.p("slam", 5, 8, 130), MobSpec.p("nova", 14, 8, 280), MobSpec.p("below", 0.66D, "summon", "createevenmorerecipes:rime_husk", 3, 320), MobSpec.p("below", 0.66D, "mortar", 2.5D, 7, 100), MobSpec.p("below", 0.33D, "leap", 70), MobSpec.p("below", 0.33D, "summon", "createevenmorerecipes:icebound_sentry", 2, 500), MobSpec.p("enrage", 0.25D), MobSpec.p("death_blast", 2))),
        new MobSpec("hoarfrost_engine", "walker", 0x2A3C52, 0x9FF0FF, 420.0, 12.0, 0.2, 11.0, 1.0, 1.0, 40, "", BossEvent.BossBarColor.WHITE,
            List.of(MobSpec.p("front_armor", 0.45D, 1.5D), MobSpec.p("chill", 4), MobSpec.p("slam", 5, 10, 130), MobSpec.p("beam", 32, 12, 120), MobSpec.p("below", 0.66D, "turret", 24, 6, 14), MobSpec.p("below", 0.66D, "mortar", 3, 9, 110), MobSpec.p("below", 0.33D, "nova", 14, 9, 260), MobSpec.p("below", 0.33D, "summon", "createevenmorerecipes:icebound_sentry", 2, 500), MobSpec.p("enrage", 0.25D), MobSpec.p("death_blast", 3))),
        new MobSpec("hex_acolyte", "caster", 0x2A1640, 0x8FE060, 26.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("attack", new AttackSpec("target", 2.5D, 1.25D, 2.0D, 60.0D, 5, 6.0D, 30, 120, 18.0D, 0.0D, true, "minecraft:entity.evoker.prepare_attack", "minecraft:entity.evoker.cast_spell", "minecraft:witch", List.of(Act.a("damage", 6.0D, "magic"), Act.a("effect", "minecraft:weakness", 6, 0), Act.a("effect", "minecraft:slowness", 4, 1), Act.a("cloud", "minecraft:poison", 2.5D, 4)))))),
        new MobSpec("dug_up_soldier", "skeleton", 0x6E6252, 0x3B3F46, 18.0, 4.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:iron_sword", null,
            List.of(MobSpec.p("resist", "projectile", 0.6D))),
        new MobSpec("bone_binder", "caster", 0x2A1640, 0xD8D0B8, 30.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("summon", "createevenmorerecipes:dug_up_soldier", 2, 300))),
        new MobSpec("lantern_keeper", "caster", 0x2A1640, 0x60E8E0, 28.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("buff", 10, "minecraft:resistance", 0), MobSpec.p("buff", 10, "minecraft:regeneration", 0), MobSpec.p("death_spawn", "minecraft:vex", 3))),
        new MobSpec("relic_delver", "pillager", 0x2A1640, 0xC08A40, 26.0, 2.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:brush", null,
            List.of(MobSpec.p("lob", "blast", 1.6D, 70))),
        new MobSpec("mirror_illusionist", "illusioner", 0x2A1640, 0xD070E0, 36.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:bow", null,
            List.of(MobSpec.p("blink", 160), MobSpec.p("on_hit", "minecraft:nausea", 5, 0))),
        new MobSpec("court_guard", "vindicator", 0x2A1640, 0xB0B8C0, 40.0, 8.0, 0.0, 0.0, 0.0, 1.0, 0, "minecraft:iron_sword", null,
            List.of(MobSpec.p("shield"), MobSpec.p("bodyguard", 14))),
        new MobSpec("relic_beast", "ravager", 0x3A3036, 0xB08040, 140.0, 10.0, 0.0, 0.0, 0.0, 1.0, 0, "", null,
            List.of(MobSpec.p("front_armor", 0.5D, 1.3D), MobSpec.p("slam", 4, 8, 160))),
        new MobSpec("court_magister", "caster", 0x180830, 0xF0C040, 260.0, 8.0, 0.0, 0.0, 0.8, 1.3, 40, "", BossEvent.BossBarColor.PURPLE,
            List.of(MobSpec.p("warded", "createevenmorerecipes:lantern_keeper", 20, 0.15D), MobSpec.p("blink", 200), MobSpec.p("attack", new AttackSpec("target", 3.0D, 1.5D, 2.0D, 60.0D, 5, 6.0D, 30, 100, 24.0D, 0.0D, true, "minecraft:entity.evoker.prepare_attack", "minecraft:entity.evoker.cast_spell", "minecraft:witch", List.of(Act.a("damage", 8.0D, "magic"), Act.a("effect", "minecraft:weakness", 6, 0), Act.a("effect", "minecraft:slowness", 4, 1)))), MobSpec.p("phase", 0.66D, "createevenmorerecipes.phase.court_magister.0"), MobSpec.p("below", 0.66D, "summon", "createevenmorerecipes:lantern_keeper", 2, 600), MobSpec.p("phase", 0.33D, "createevenmorerecipes.phase.court_magister.1"), MobSpec.p("below", 0.33D, "attack", new AttackSpec("rain", 2.0D, 1.0D, 2.0D, 60.0D, 6, 7.0D, 30, 160, 28.0D, 0.0D, true, "minecraft:entity.evoker.prepare_summon", "minecraft:entity.generic.explode", "minecraft:witch", List.of(Act.a("damage", 8.0D, "magic"), Act.a("effect", "minecraft:wither", 4, 0)))), MobSpec.p("below", 0.33D, "attack", new AttackSpec("ring", 9.0D, 4.0D, 2.0D, 60.0D, 5, 6.0D, 40, 180, 9.0D, 0.0D, true, "minecraft:entity.evoker.prepare_wololo", "minecraft:entity.evoker_fangs.attack", "minecraft:soul_fire_flame", List.of(Act.a("damage", 9.0D, "magic"), Act.a("knock", "away", 1.0D)))))),
        new MobSpec("court_herald", "vindicator", 0x501828, 0xF0C040, 180.0, 8.0, 0.0, 0.0, 0.7, 1.2, 40, "minecraft:iron_axe", BossEvent.BossBarColor.WHITE,
            List.of(MobSpec.p("buff", 14, "minecraft:speed", 0), MobSpec.p("buff", 14, "minecraft:resistance", 0), MobSpec.p("rally", 0.5D), MobSpec.p("attack", new AttackSpec("cone", 8.0D, 4.0D, 2.0D, 70.0D, 5, 6.0D, 24, 120, 8.0D, 0.0D, true, "minecraft:item.goat_horn.sound.0", "minecraft:entity.evoker_fangs.attack", "minecraft:witch", List.of(Act.a("damage", 8.0D, "magic"), Act.a("knock", "away", 1.2D), Act.a("effect", "minecraft:weakness", 5, 0)))), MobSpec.p("phase", 0.5D, "createevenmorerecipes.phase.court_herald.0"), MobSpec.p("below", 0.5D, "summon", "createevenmorerecipes:court_guard", 2, 500), MobSpec.p("below", 0.5D, "enrage", 0.5D))),
        new MobSpec("arch_evoker", "caster", 0x200818, 0xFF6030, 420.0, 10.0, 0.0, 0.0, 0.9, 1.45, 40, "", BossEvent.BossBarColor.RED,
            List.of(MobSpec.p("blink", 160), MobSpec.p("attack", new AttackSpec("target", 3.0D, 1.5D, 2.0D, 60.0D, 5, 6.0D, 30, 100, 24.0D, 0.0D, true, "minecraft:entity.evoker.prepare_attack", "minecraft:entity.evoker.cast_spell", "minecraft:witch", List.of(Act.a("damage", 9.0D, "magic"), Act.a("effect", "minecraft:weakness", 6, 0), Act.a("effect", "minecraft:slowness", 4, 1)))), MobSpec.p("attack", new AttackSpec("line", 16.0D, 8.0D, 2.0D, 60.0D, 5, 6.0D, 30, 160, 16.0D, 0.0D, true, "minecraft:entity.evoker.prepare_attack", "minecraft:entity.evoker_fangs.attack", "minecraft:crit", List.of(Act.a("damage", 10.0D, "magic"), Act.a("knock", "up", 0.7D)))), MobSpec.p("phase", 0.66D, "createevenmorerecipes.phase.arch_evoker.0"), MobSpec.p("below", 0.66D, "summon", "createevenmorerecipes:court_guard", 2, 500), MobSpec.p("below", 0.66D, "attack", new AttackSpec("ring", 10.0D, 4.0D, 2.0D, 60.0D, 5, 6.0D, 40, 200, 10.0D, 0.0D, true, "minecraft:entity.evoker.prepare_wololo", "minecraft:entity.evoker_fangs.attack", "minecraft:soul_fire_flame", List.of(Act.a("damage", 10.0D, "magic"), Act.a("knock", "away", 1.0D)))), MobSpec.p("phase", 0.33D, "createevenmorerecipes.phase.arch_evoker.1"), MobSpec.p("below", 0.33D, "summon", "minecraft:vex", 3, 400), MobSpec.p("below", 0.33D, "enrage", 0.33D), MobSpec.p("below", 0.33D, "attack", new AttackSpec("rain", 2.0D, 1.0D, 2.0D, 60.0D, 8, 9.0D, 30, 140, 32.0D, 0.0D, true, "minecraft:entity.evoker.prepare_summon", "minecraft:entity.generic.explode", "minecraft:witch", List.of(Act.a("damage", 9.0D, "magic"), Act.a("effect", "minecraft:wither", 4, 1)))))));

    private GeneratedMobs() {
    }
}
