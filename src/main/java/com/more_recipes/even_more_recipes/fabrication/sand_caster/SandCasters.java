package com.more_recipes.even_more_recipes.fabrication.sand_caster;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registration of the Sand Caster (Fabrication, Cast Iron tier) and its recipe type {@code sand_casting}: a heated
 * foundry flask that pours molten Cast Iron or Steel into a sand mould and breaks out cast parts (Cast Iron Gears and
 * Flanges, cogwheels, a cauldron, Steel Gears...) at 2.1x. Hooked into {@code Fabrication} with one line per method.
 */
public final class SandCasters {

    public static final WorkshopRecipeType SAND_CASTING = WorkshopRecipeType.create("sand_casting", SandCastingRecipe::new);

    public static final Machine<SandCasterBlock, SandCasterBlockEntity> SAND_CASTER = WorkshopMachines.register(
        "sand_caster",
        SandCasterBlock::new,
        (type, pos, state) -> new SandCasterBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    static {
        WorkshopMachines.armPoint("sand_caster", SAND_CASTER.block());
    }

    private SandCasters() {}

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 12 SU per RPM (its Display Source is bound in {@code FabricationDisplaySources}). */
    public static void commonSetup() {
        WorkshopMachines.stress(SAND_CASTER.block(), SandCasterBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, SAND_CASTER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SAND_CASTER.stack());
    }
}
