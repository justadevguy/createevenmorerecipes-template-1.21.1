package com.more_recipes.even_more_recipes.storagekit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Storage and display blocks, one {@code StorageKit.storage(id, StorageSpec, ...)} line each (tools/tables/storage_table.py writes them). */
public final class StorageKit {

    private static final List<BlockKit<StorageBlock, StorageBlockEntity>> SHOWING = new ArrayList<>();

    private StorageKit() {}

    public static void storage(String id, StorageSpec spec, MapColor colour) {
        storage(id, spec, colour, StorageBlock::new, StorageBlockEntity::new);
    }

    /** A storage block with its own classes (the "code" option of storage_table.py). */
    public static void storage(String id, StorageSpec spec, MapColor colour, BlockFactory factory,
                               WorkshopMachines.BlockEntityFactory<StorageBlockEntity> blockEntity) {
        List<BlockKit<StorageBlock, StorageBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> factory.create(props, spec, () -> self.get(0).type()),
                WorkshopMachines.properties(colour).strength(2.5f, 6f).noOcclusion())
            .entity(blockEntity).items(StorageBlockEntity::handler).tab());
        if (spec.places() > 0)
            SHOWING.add(self.get(0));
    }

    @FunctionalInterface
    public interface BlockFactory {
        StorageBlock create(BlockBehaviour.Properties properties, StorageSpec spec, Supplier<BlockEntityType<StorageBlockEntity>> type);
    }

    public static void init() {
        GeneratedStorage.init();
    }

    /** Those that show their items. */
    public static List<BlockKit<StorageBlock, StorageBlockEntity>> showing() {
        return Collections.unmodifiableList(SHOWING);
    }
}
