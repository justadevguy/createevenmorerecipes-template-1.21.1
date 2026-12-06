package com.more_recipes.even_more_recipes.infrastructure.storage.client;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage;
import com.simibubi.create.CreateClient;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/** Client side of the Storage stage: the Silo's connected side texture (rings and rivets join across the multiblock). */
public final class StorageClient {

    private StorageClient() {}

    /** Must run during client mod construction: sprite shifts exist before the atlases load. */
    public static void init() {
        CTSpriteShiftEntry side = CTSpriteShifter.getCT(AllCTTypes.RECTANGLE,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/infrastructure/steel_silo_side"),
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/infrastructure/steel_silo_side_connected"));
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(InfraStorage.STEEL_SILO.getId(),
            model -> new CTModel(model, new SiloCTBehaviour(side)));
    }

    /** Side faces use the connected sheet; blocks join only inside the same silo (not across two touching silos). */
    private static final class SiloCTBehaviour extends ConnectedTextureBehaviour.Base {
        private final CTSpriteShiftEntry side;

        SiloCTBehaviour(CTSpriteShiftEntry side) {
            this.side = side;
        }

        @Override
        @Nullable
        public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
            return direction.getAxis().isHorizontal() ? side : null;
        }

        @Override
        public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos,
                                  BlockPos otherPos, Direction face) {
            return other.getBlock() == state.getBlock() && ConnectivityHandler.isConnected(reader, pos, otherPos);
        }
    }
}
