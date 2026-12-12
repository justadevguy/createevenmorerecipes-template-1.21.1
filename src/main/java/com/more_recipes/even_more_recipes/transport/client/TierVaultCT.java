package com.more_recipes.even_more_recipes.transport.client;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/** Create's vault connected-texture behaviour with a metal's own texture sheets (medium for up to 2 wide, large beyond). */
public class TierVaultCT extends ConnectedTextureBehaviour.Base {

    private final Map<String, CTSpriteShiftEntry> medium = new HashMap<>();
    private final Map<String, CTSpriteShiftEntry> large = new HashMap<>();

    /** @param block the block id path, e.g. {@code bronze_vault}; textures {@code block/transport/<block>_<part>_<size>} */
    public TierVaultCT(String block) {
        for (String part : new String[] {"top", "front", "side", "bottom"}) {
            ResourceLocation small = id(block, part, "small");
            medium.put(part, CTSpriteShifter.getCT(AllCTTypes.RECTANGLE, small, id(block, part, "medium")));
            large.put(part, CTSpriteShifter.getCT(AllCTTypes.RECTANGLE, small, id(block, part, "large")));
        }
    }

    private static ResourceLocation id(String block, String part, String size) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/transport/%s_%s_%s".formatted(block, part, size));
    }

    @Override
    @Nullable
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
        Axis axis = ItemVaultBlock.getVaultBlockAxis(state);
        if (axis == null)
            return null;
        Map<String, CTSpriteShiftEntry> sheets = ItemVaultBlock.isLarge(state) ? large : medium;
        if (direction.getAxis() == axis)
            return sheets.get("front");
        if (direction == Direction.UP)
            return sheets.get("top");
        if (direction == Direction.DOWN)
            return sheets.get("bottom");
        return sheets.get("side");
    }

    @Override
    protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Axis axis = ItemVaultBlock.getVaultBlockAxis(state);
        boolean alongX = axis == Axis.X;
        if (face.getAxis().isVertical() && alongX)
            return super.getUpDirection(reader, pos, state, face).getClockWise();
        if (face.getAxis() == axis || face.getAxis().isVertical())
            return super.getUpDirection(reader, pos, state, face);
        return Direction.fromAxisAndDirection(axis, alongX ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE);
    }

    @Override
    protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Axis axis = ItemVaultBlock.getVaultBlockAxis(state);
        if (face.getAxis().isVertical() && axis == Axis.X)
            return super.getRightDirection(reader, pos, state, face).getClockWise();
        if (face.getAxis() == axis || face.getAxis().isVertical())
            return super.getRightDirection(reader, pos, state, face);
        return Direction.fromAxisAndDirection(Axis.Y, face.getAxisDirection());
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face) {
        return state.getBlock() == other.getBlock() && state.getValue(ItemVaultBlock.HORIZONTAL_AXIS) == other.getValue(ItemVaultBlock.HORIZONTAL_AXIS)
            && ConnectivityHandler.isConnected(reader, pos, otherPos);
    }
}
