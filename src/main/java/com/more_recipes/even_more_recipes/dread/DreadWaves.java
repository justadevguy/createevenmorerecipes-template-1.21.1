package com.more_recipes.even_more_recipes.dread;

import java.util.Optional;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.entity.EquipmentTable;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.storage.loot.LootTable;
import java.util.Arrays;
import java.util.stream.Collectors;
import net.minecraft.world.entity.EquipmentSlot;

/** How much harder a Dread fight is than the ominous one it replaces. */
public final class DreadWaves {

    private DreadWaves() {}

    /** Armor for everyone, plus a weapon where the replaced spawner already handed one out. */
    private static EquipmentTable gear(SpawnData data) {
        String old = data.getEquipment().map(table -> table.lootTable().location().getPath()).orElse("");
        String name = old.endsWith("melee") ? "equipment_melee" : old.endsWith("ranged") ? "equipment_ranged" : "equipment";
        return new EquipmentTable(Dread.loot(name), Arrays.stream(EquipmentSlot.values())
            .collect(Collectors.toMap(slot -> slot, slot -> 0.0F)));
    }

    /** Half again as many mobs plus two, one more at a time, better geared, purple hazards and the Dread reward. */
    public static TrialSpawnerConfig harden(TrialSpawnerConfig base) {
        SimpleWeightedRandomList.Builder<SpawnData> mobs = SimpleWeightedRandomList.builder();
        for (WeightedEntry.Wrapper<SpawnData> entry : base.spawnPotentialsDefinition().unwrap()) {
            SpawnData data = entry.data();
            mobs.add(new SpawnData(data.getEntityToSpawn().copy(), data.getCustomSpawnRules(), Optional.of(gear(data))),
                entry.getWeight().asInt());
        }
        return new TrialSpawnerConfig(base.spawnRange(), base.totalMobs() * 1.5F + 2, base.simultaneousMobs() + 1,
            base.totalMobsAddedPerPlayer() + 1, base.simultaneousMobsAddedPerPlayer(), base.ticksBetweenSpawn(), mobs.build(),
            SimpleWeightedRandomList.<ResourceKey<LootTable>>builder().add(Dread.loot("spawner_reward")).build(),
            Dread.loot("hazards"));
    }
}
