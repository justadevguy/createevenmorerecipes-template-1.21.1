package com.more_recipes.even_more_recipes.nature.timber;

import java.util.List;

import com.more_recipes.even_more_recipes.nature.bed.BedRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Nature stage 3: the Sawmill and Compressed Sawmill and their recipe type {@code sawmilling}. */
public final class Sawmills {

    public static final WorkshopRecipeType SAWMILLING = WorkshopRecipeType.create("sawmilling",
        params -> new BedRecipe(Sawmills.SAWMILLING, params));

    public static final Machine<SawmillBlock, SawmillBlockEntity> SAWMILL = WorkshopMachines.register("sawmill",
        props -> new SawmillBlock(props, false), (type, pos, state) -> new SawmillBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<SawmillBlock, SawmillBlockEntity> COMPRESSED_SAWMILL = WorkshopMachines.register("compressed_sawmill",
        props -> new SawmillBlock(props, true), (type, pos, state) -> new SawmillBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.TERRACOTTA_ORANGE));

    static {
        WorkshopMachines.armPoint("sawmill", SAWMILL.block());
        WorkshopMachines.armPoint("compressed_sawmill", COMPRESSED_SAWMILL.block());
    }

    private Sawmills() {}

    /** Called from {@code Nature.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 when Compressed. */
    public static void commonSetup() {
        WorkshopMachines.stress(SAWMILL.block(), SawmillBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_SAWMILL.block(), SawmillBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, SAWMILL.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_SAWMILL.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SAWMILL.stack(), COMPRESSED_SAWMILL.stack());
    }
}
