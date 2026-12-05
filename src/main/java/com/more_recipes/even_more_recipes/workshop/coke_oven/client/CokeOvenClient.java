package com.more_recipes.even_more_recipes.workshop.coke_oven.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.coke_oven.TreatedWood;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;
import com.simibubi.create.CreateClient;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Coke Oven line: the Treated Wood Casing's connected textures (the oven has no moving parts). */
public final class CokeOvenClient {

    private CokeOvenClient() {}

    /** Must run during client mod construction: sprite shifts exist before the atlases load. */
    public static void init() {
        CTSpriteShiftEntry casing = CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/treated_wood_casing"),
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/treated_wood_casing_connected"));
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(TreatedWood.CASING.getId(),
            model -> new CTModel(model, new SimpleCTBehaviour(casing)));
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {}

    public static void registerVisuals() {}
}
