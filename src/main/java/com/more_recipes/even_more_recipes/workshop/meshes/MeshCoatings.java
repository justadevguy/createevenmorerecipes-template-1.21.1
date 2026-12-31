package com.more_recipes.even_more_recipes.workshop.meshes;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.sifter.SiftingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Mesh coatings, one at a time: {@code waxed} (half of all wear is skipped) and {@code gilded} (non-metal chances
 * x{@value #GILDED_LUCK}; metal is never boosted, so the sifting nugget cap holds).
 */
public final class MeshCoatings {

    public static final String WAXED = "waxed", GILDED = "gilded";
    public static final float WAX_SKIP = 0.5f, GILDED_LUCK = 1.25f;

    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> COATING =
        COMPONENTS.registerComponentType("mesh_coating",
            b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Tempered in the Mesh Loom beside a Blaze Burner: {@value #TEMPER_FACTOR}x durability, once. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TEMPERED =
        COMPONENTS.registerComponentType("mesh_tempered",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final float TEMPER_FACTOR = 1.5f;

    private MeshCoatings() {}

    public static boolean isTempered(ItemStack mesh) {
        return Boolean.TRUE.equals(mesh.get(TEMPERED.get()));
    }

    public static void temper(ItemStack mesh) {
        mesh.set(TEMPERED.get(), true);
        mesh.set(DataComponents.MAX_DAMAGE, (int) (mesh.getMaxDamage() * TEMPER_FACTOR));
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    public static boolean has(ItemStack mesh, String coating) {
        return coating.equals(mesh.get(COATING.get()));
    }

    /** One use of the mesh in place (a waxed one skips half of them). True if it broke (the stack is then empty). */
    public static boolean wear(ItemStack mesh, ServerLevel level) {
        if (has(mesh, WAXED) && level.random.nextFloat() < WAX_SKIP)
            return false;
        boolean[] broke = {false};
        mesh.hurtAndBreak(1, level, null, item -> broke[0] = true);
        return broke[0];
    }

    /** The recipe's item results with the non-metal chances below 1 raised for a gilded mesh. */
    public static List<ProcessingOutput> gild(List<ProcessingOutput> outputs) {
        List<ProcessingOutput> gilded = new ArrayList<>(outputs.size());
        for (ProcessingOutput output : outputs) {
            float chance = output.getChance();
            gilded.add(chance >= 1 || WorkshopMachineBlockEntity.isMetal(output.getStack()) ? output
                : new ProcessingOutput(output.getStack(), Math.min(1, chance * GILDED_LUCK)));
        }
        return gilded;
    }

    /** The tag results of one sifting run (each rolled, then resolved to one item of its tag). */
    public static List<ItemStack> rollTags(SiftingRecipe recipe, RandomSource random) {
        List<ItemStack> results = new ArrayList<>();
        for (var tagResult : recipe.tagResults()) {
            if (tagResult.chance() < 1 && random.nextFloat() >= tagResult.chance())
                continue;
            SiftingRecipe.resolveTag(tagResult.tag()).ifPresent(item -> results.add(new ItemStack(item, tagResult.count())));
        }
        return results;
    }
}
