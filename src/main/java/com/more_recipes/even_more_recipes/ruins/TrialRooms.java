package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;

/**
 * Puts the rooms of structures_table.py's TRIAL_ROOMS into the vanilla trial chamber pools when a server starts, beside what
 * is there: no vanilla file is replaced, so other mods and data packs keep theirs.
 */
public final class TrialRooms {
    public record Room(String id, String pool, int weight) {
    }

    private TrialRooms() {
    }

    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        Registry<StructureTemplatePool> pools = event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (Room room : GeneratedTrialRooms.ROOMS) {
            StructureTemplatePool pool = pools.get(ResourceLocation.parse(room.pool()));
            if (pool != null)
                add(pool, StructurePoolElement.single(CreateEvenMoreRecipes.MODID + ":trial/" + room.id())
                    .apply(StructureTemplatePool.Projection.RIGID), room.weight());
        }
    }

    private static void add(StructureTemplatePool pool, StructurePoolElement element, int weight) {
        List<Pair<StructurePoolElement, Integer>> raw = new ArrayList<>(ObfuscationReflectionHelper
            .<List<Pair<StructurePoolElement, Integer>>, StructureTemplatePool>getPrivateValue(StructureTemplatePool.class, pool,
                "rawTemplates"));
        raw.add(Pair.of(element, weight));
        ObfuscationReflectionHelper.setPrivateValue(StructureTemplatePool.class, pool, raw, "rawTemplates");
        ObjectArrayList<StructurePoolElement> picks = ObfuscationReflectionHelper.getPrivateValue(StructureTemplatePool.class,
            pool, "templates");
        for (int i = 0; i < weight; i++)
            picks.add(element);
    }
}
