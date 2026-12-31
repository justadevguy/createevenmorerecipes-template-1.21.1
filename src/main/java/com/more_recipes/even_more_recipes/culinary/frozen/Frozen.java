package com.more_recipes.even_more_recipes.culinary.frozen;

import java.util.ArrayList;
import java.util.List;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.larder.ChilledStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The frozen parlour (Dessert Expansion chat 3): the Gelato Freezer ({@code gelato_freezing}, Milk), the Soft Serve Machine
 * ({@code soft_serve}, Milk), the heated Cone Iron ({@code cone_baking}) and the Ice Shaver ({@code ice_shaving}). All but the Iron need a
 * Cold Plate. Foods in {@link FrozenFoods}, the effect in {@link Refreshed}. Hooked from {@code Culinary}.
 */
public final class Frozen {

    public static final WorkshopRecipeType GELATO = WorkshopRecipeType.create("gelato_freezing", GelatoRecipe::new);
    public static final WorkshopRecipeType SOFT_SERVE = WorkshopRecipeType.create("soft_serve", SoftServeRecipe::new);
    public static final WorkshopRecipeType CONE_BAKING = WorkshopRecipeType.create("cone_baking", ConeBakingRecipe::new);
    public static final WorkshopRecipeType SHAVING = WorkshopRecipeType.create("ice_shaving", IceShavingRecipe::new);

    public static final Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> GELATO_FREEZER =
        machine(Station.GELATO_FREEZER, ChilledStationBlockEntity.class, ChilledStationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> SOFT_SERVE_MACHINE =
        machine(Station.SOFT_SERVE_MACHINE, ChilledStationBlockEntity.class, ChilledStationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> CONE_IRON =
        machine(Station.CONE_IRON, HeatedStationBlockEntity.class, HeatedStationBlockEntity::new);
    public static final Machine<KitchenMachineBlock<ChilledStationBlockEntity>, ChilledStationBlockEntity> ICE_SHAVER =
        machine(Station.ICE_SHAVER, ChilledStationBlockEntity.class, ChilledStationBlockEntity::new);

    private Frozen() {}

    private interface Factory<T> {
        T create(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station);
    }

    @SuppressWarnings("unchecked")
    private static <BE extends WorkshopMachineBlockEntity<?>> Machine<KitchenMachineBlock<BE>, BE> machine(Station station,
            Class<BE> beClass, Factory<BE> factory) {
        Machine<KitchenMachineBlock<BE>, BE>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, beClass, () -> self[0].type().get()),
            (type, pos, state) -> factory.create(type, pos, state, station), WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    public static List<Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> machines() {
        return List.of(GELATO_FREEZER, SOFT_SERVE_MACHINE, CONE_IRON, ICE_SHAVER);
    }

    /** Loading the classes registers everything. */
    public static void init() {
        FrozenFoods.init();
    }

    public static void commonSetup() {
        WorkshopMachines.stress(GELATO_FREEZER.block(), Station.GELATO_FREEZER.stress, false);
        WorkshopMachines.stress(SOFT_SERVE_MACHINE.block(), Station.SOFT_SERVE_MACHINE.stress, false);
        WorkshopMachines.stress(CONE_IRON.block(), Station.CONE_IRON.stress, false);
        WorkshopMachines.stress(ICE_SHAVER.block(), Station.ICE_SHAVER.stress, false);
        for (var machine : machines())
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var machine : machines())
            WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (var machine : machines())
            items.add(machine.stack());
        items.addAll(FrozenFoods.tabItems());
        return items;
    }
}
