package com.more_recipes.even_more_recipes.pyro.upgrades;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.pyro.demolition.PyroDemolition;
import com.more_recipes.even_more_recipes.pyro.fireworks.PyroFireworks;
import com.more_recipes.even_more_recipes.pyro.fireworks.RocketRollerBlockEntity;
import com.more_recipes.even_more_recipes.pyro.fireworks.StarRollerBlockEntity;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Compressed twins of the four Pyro Workshop machines (like {@code trades/tiers/TradeTiers}). The engine and burner twins are
 * the same classes with a {@code compressed} flag ({@code PyroEngines}, {@code PyroHeat}).
 */
public final class PyroTwins {

    public record Twin(String id, String part, double stress, Machine<?, ?> machine) {}

    public static final List<Twin> TWINS = new ArrayList<>();

    static {
        add("fuel_briquette_press", "flywheel", Pyro.PRESS_STRESS, Pyro.PressBE::new);
        add("star_roller", "drum", PyroFireworks.ROLLER_STRESS, StarRollerBlockEntity::new);
        add("rocket_roller", "drum", PyroFireworks.ROLLER_STRESS, RocketRollerBlockEntity::new);
        add("dynamite_roller", "drum", PyroDemolition.ROLLER_STRESS, PyroDemolition.RollerBE::new);
    }

    private PyroTwins() {}

    private static <BE extends TradeBlockEntity> void add(String base, String part, double stress, BlockEntityFactory<BE> blockEntity) {
        String id = "compressed_" + base;
        Machine<TradeBlock, BE> machine = WorkshopMachines.registerTwin(CompressionTier.COMPRESSED, id,
            p -> new TradeBlock(p, () -> twinType(id)), blockEntity, WorkshopMachines.properties(MapColor.COLOR_BROWN));
        WorkshopMachines.armPoint(id, machine.block());
        TWINS.add(new Twin(id, part, stress, machine));
    }

    @SuppressWarnings("unchecked")
    private static BlockEntityType<? extends TradeBlockEntity> twinType(String id) {
        for (Twin twin : TWINS)
            if (twin.id().equals(id))
                return (BlockEntityType<? extends TradeBlockEntity>) twin.machine().type().get();
        throw new IllegalStateException("unregistered pyro twin " + id);
    }

    public static void init() {}

    public static void commonSetup() {
        for (Twin twin : TWINS) {
            WorkshopMachines.stressTwin(twin.machine().block(), twin.stress(), CompressionTier.COMPRESSED);
            DisplaySource.BY_BLOCK.add(twin.machine().block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Twin twin : TWINS)
            WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType) twin.machine().type().get());
    }

    public static List<ItemStack> tabItems() {
        return TWINS.stream().map(t -> t.machine().stack()).toList();
    }
}
