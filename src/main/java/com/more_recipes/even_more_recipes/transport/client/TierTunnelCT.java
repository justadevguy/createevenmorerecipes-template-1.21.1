package com.more_recipes.even_more_recipes.transport.client;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelCTBehaviour;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/** Create's Brass Tunnel connected-texture behaviour (joined top when tunnels connect sideways) with a metal's own sheet. */
public class TierTunnelCT extends BrassTunnelCTBehaviour {

    private final CTSpriteShiftEntry top;

    /** @param block the block id path, e.g. {@code bronze_tunnel}; textures {@code block/transport/<block>_top[_connected]} */
    public TierTunnelCT(String block) {
        ResourceLocation base = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/transport/" + block + "_top");
        ResourceLocation connected = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/transport/" + block + "_top_connected");
        top = CTSpriteShifter.getCT(AllCTTypes.VERTICAL, base, connected);
    }

    @Override
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
        return direction == Direction.UP ? top : null;
    }
}
