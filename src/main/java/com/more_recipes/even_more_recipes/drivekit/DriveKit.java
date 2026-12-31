package com.more_recipes.even_more_recipes.drivekit;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import net.minecraft.world.level.material.MapColor;

/** Shaft drives made from drives_table.py. */
public final class DriveKit {

    private static final List<BlockKit<DriveBlock, DriveBlockEntity>> DRIVES = new ArrayList<>();

    private DriveKit() {}

    public static void drive(String id, DriveSpec spec, MapColor colour) {
        List<BlockKit<DriveBlock, DriveBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new DriveBlock(props, spec, () -> self.get(0).type()),
            WorkshopMachines.properties(colour).strength(2f, 6f).noOcclusion()).entity(DriveBlockEntity::new).stress(0).tab());
        DRIVES.add(self.get(0));
    }

    public static List<BlockKit<DriveBlock, DriveBlockEntity>> all() {
        return DRIVES;
    }

    public static void init() {
        GeneratedDrives.init();
    }
}
