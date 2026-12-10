package com.more_recipes.even_more_recipes.nature.bed;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Nature stage 2: the Mushroom Cellar and the Kelp Tank (and their Compressed versions) with their recipe types
 * {@code cellar_growing} and {@code tank_growing} ({@link BedRecipe}). Built on the Workshop machine base.
 */
public final class GrowingBeds {

    public static final WorkshopRecipeType CELLAR_GROWING = WorkshopRecipeType.create("cellar_growing",
        params -> new BedRecipe(GrowingBeds.CELLAR_GROWING, params));
    public static final WorkshopRecipeType TANK_GROWING = WorkshopRecipeType.create("tank_growing",
        params -> new BedRecipe(GrowingBeds.TANK_GROWING, params));

    public static final Machine<GrowingBedBlock, GrowingBedBlockEntity> CELLAR = bed("mushroom_cellar", false, false, MapColor.COLOR_BROWN);
    public static final Machine<GrowingBedBlock, GrowingBedBlockEntity> COMPRESSED_CELLAR = bed("compressed_mushroom_cellar", true, false, MapColor.TERRACOTTA_BROWN);
    public static final Machine<GrowingBedBlock, GrowingBedBlockEntity> TANK = bed("kelp_tank", false, true, MapColor.WARPED_NYLIUM);
    public static final Machine<GrowingBedBlock, GrowingBedBlockEntity> COMPRESSED_TANK = bed("compressed_kelp_tank", true, true, MapColor.COLOR_CYAN);

    static {
        WorkshopMachines.armPoint("mushroom_cellar", CELLAR.block());
        WorkshopMachines.armPoint("compressed_mushroom_cellar", COMPRESSED_CELLAR.block());
        WorkshopMachines.armPoint("kelp_tank", TANK.block());
        WorkshopMachines.armPoint("compressed_kelp_tank", COMPRESSED_TANK.block());
    }

    private GrowingBeds() {}

    private static Machine<GrowingBedBlock, GrowingBedBlockEntity> bed(String id, boolean compressed, boolean tank, MapColor colour) {
        Machine<GrowingBedBlock, GrowingBedBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(id,
            props -> new GrowingBedBlock(props, compressed, () -> self[0].type().get()),
            (type, pos, state) -> new GrowingBedBlockEntity(type, pos, state, compressed,
                tank ? TANK_GROWING : CELLAR_GROWING, tank),
            WorkshopMachines.properties(colour));
        return self[0];
    }

    /** Called from {@code Nature.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 when Compressed. */
    public static void commonSetup() {
        WorkshopMachines.stress(CELLAR.block(), GrowingBedBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_CELLAR.block(), GrowingBedBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(TANK.block(), GrowingBedBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_TANK.block(), GrowingBedBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<GrowingBedBlock, GrowingBedBlockEntity> machine : all())
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    public static List<Machine<GrowingBedBlock, GrowingBedBlockEntity>> all() {
        return List.of(CELLAR, COMPRESSED_CELLAR, TANK, COMPRESSED_TANK);
    }

    public static List<ItemStack> tabItems() {
        return all().stream().map(Machine::stack).toList();
    }
}
