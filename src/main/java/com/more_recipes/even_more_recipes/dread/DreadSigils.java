package com.more_recipes.even_more_recipes.dread;

import java.util.Set;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.TieredItem;

/** Sigils socketed into Dreadite gear: the component, which gear takes which, and the fitting and removing. Effects are
 * the "sigils" hooks of tools/dread/sigils.py. */
public final class DreadSigils {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SIGIL = COMPONENTS.register("sigil",
        () -> DataComponentType.<String>builder().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build());

    private static final Set<String> WEAPON = Set.of("embers", "frost", "leech", "storm", "ruin");
    private static final Set<String> ARMOR = Set.of("bulwark", "vigor", "swiftness", "thorns");
    private static final Set<String> TOOL = Set.of("delving", "lantern");

    private DreadSigils() {
    }

    private static String path(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(CreateEvenMoreRecipes.MODID) ? id.getPath() : "";
    }

    /** The sigil an item stack is, or "". */
    public static String sigilOf(ItemStack stack) {
        String path = path(stack);
        if (!path.startsWith("sigil_"))
            return "";
        String name = path.substring(6);
        return WEAPON.contains(name) || ARMOR.contains(name) || TOOL.contains(name) ? name : "";
    }

    public static boolean isGear(ItemStack stack) {
        return path(stack).startsWith("dreadite_") && (stack.getItem() instanceof TieredItem || stack.getItem() instanceof ArmorItem);
    }

    public static boolean fits(ItemStack gear, String sigil) {
        if (!isGear(gear))
            return false;
        if (gear.getItem() instanceof ArmorItem)
            return ARMOR.contains(sigil);
        if (gear.getItem() instanceof SwordItem)
            return WEAPON.contains(sigil);
        if (gear.getItem() instanceof AxeItem)
            return WEAPON.contains(sigil) || TOOL.contains(sigil);
        return TOOL.contains(sigil);
    }

    public static ItemStack fitted(ItemStack gear, String sigil) {
        ItemStack out = gear.copyWithCount(1);
        out.set(SIGIL.get(), sigil);
        return out;
    }

    public static ItemStack stripped(ItemStack gear) {
        ItemStack out = gear.copyWithCount(1);
        out.remove(SIGIL.get());
        return out;
    }

    public static ItemStack item(String sigil) {
        return new ItemStack(BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "sigil_" + sigil)));
    }
}
