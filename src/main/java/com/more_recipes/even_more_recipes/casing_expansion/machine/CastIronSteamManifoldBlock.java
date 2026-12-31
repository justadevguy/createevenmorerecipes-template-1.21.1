package com.more_recipes.even_more_recipes.casing_expansion.machine;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Cast Iron Steam Manifold: receives fluid/steam on any face and distributes it evenly to up to 4 adjacent
 * fluid-accepting machines on a slow cooldown tick, reducing pipe clutter around Foundry setups.
 */
public class CastIronSteamManifoldBlock extends Block implements IBE<CastIronSteamManifoldBlock.BE> {

    public CastIronSteamManifoldBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.CAST_IRON_STEAM_MANIFOLD_BE.get();
    }

    public static class BE extends SmartBlockEntity implements IHaveGoggleInformation {

        private final FluidTank tank = new FluidTank(4000) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        private int cooldown;

        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.tank);
        }

        @Override
        public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

        @Override
        public void tick() {
            super.tick();
            if (level == null || level.isClientSide || tank.isEmpty())
                return;
            if (cooldown-- > 0)
                return;
            cooldown = 4;
            int perFace = Math.min(250, tank.getFluidAmount() / 4);
            if (perFace <= 0)
                perFace = Math.min(250, tank.getFluidAmount());
            int sent = 0;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(dir), dir.getOpposite());
                if (target == null)
                    continue;
                FluidStack offered = tank.getFluid().copyWithAmount(Math.min(perFace, tank.getFluidAmount()));
                int filled = target.fill(offered, IFluidHandler.FluidAction.EXECUTE);
                if (filled > 0) {
                    tank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                    if (++sent >= 4 || tank.isEmpty())
                        break;
                }
            }
        }

        @Override
        protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.write(tag, registries, clientPacket);
            tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        }

        @Override
        protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            super.read(tag, registries, clientPacket);
            tank.readFromNBT(registries, tag.getCompound("Tank"));
        }

        @Override
        public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.cast_iron_steam_manifold.fluid",
                tank.getFluidAmount(), tank.getCapacity()).withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
            return true;
        }
    }
}
