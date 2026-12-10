package com.more_recipes.even_more_recipes.drivetrain;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.drivetrain.stage1.DrivetrainStage1;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Drivetrain & Gearing update: new shafts and cogwheels across every progression tier.
 * Each stage lives in its own sub-package with its own holder and hooks in one line here.
 */
public final class Drivetrain {

    private Drivetrain() {}

    public static void init() {
        DrivetrainStage1.init();
    }

    public static void register(IEventBus modEventBus) {
        // Stage-specific DeferredRegisters or event listeners hook here if needed.
    }

    public static void commonSetup() {
        DrivetrainStage1.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Stage capability hooks go here.
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        DrivetrainStage1.tabItems(items);
        return items;
    }
}
