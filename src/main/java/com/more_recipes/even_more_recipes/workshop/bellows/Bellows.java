package com.more_recipes.even_more_recipes.workshop.bellows;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registration of the Bellows (Andesite tier): leather and planks around a crank, blowing into the block in front. */
public final class Bellows {

    public static final Machine<BellowsBlock, BellowsBlockEntity> BELLOWS = WorkshopMachines.register("bellows",
        BellowsBlock::new, BellowsBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_BROWN).sound(SoundType.WOOD));

    private Bellows() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 2 SU per RPM. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BELLOWS.block().get(), () -> BellowsBlockEntity.STRESS_IMPACT);
    }

    /** A fill-only fuel tank, open on every side but the nozzle and the shaft. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BELLOWS.type().get(),
            (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(BELLOWS.stack());
    }
}
