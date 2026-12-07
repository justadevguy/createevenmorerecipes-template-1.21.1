package com.more_recipes.even_more_recipes.lubrication.ponder.scenes;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubricated;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Helpers shared by the Lubrication scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (its world is client-side), so oilers never oil anything by themselves: a scene writes the
 * lubrication into the machine by hand, which is what the goggles and the oil drips read.
 */
final class LubricationSceneKit {

    /** Far enough that a scene's lubrication never runs out (the Ponder world's game time is small). */
    private static final long FOREVER = Long.MAX_VALUE / 4;

    private LubricationSceneKit() {}

    /** Lubricates the machine at {@code pos} with {@code lubricant}, or removes its lubrication when null. */
    static void lubricate(CreateSceneBuilder scene, BlockPos pos, @Nullable Lubricant lubricant) {
        scene.world().modifyBlockEntity(pos, KineticBlockEntity.class,
            be -> ((Lubricated) (Object) be).createevenmorerecipes$setLubrication(lubricant, lubricant == null ? 0 : FOREVER));
    }

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().setFluid(FluidStack.EMPTY);
            if (!fluid.isEmpty())
                be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE);
        });
    }

    /** {@code amount} mB of a lubricant fluid. */
    static FluidStack oil(Lubricant lubricant, int amount) {
        return new FluidStack(lubricant.fluid().get(), amount);
    }

    static FluidStack spentOil(int amount) {
        return new FluidStack(LubricationFluids.SPENT_OIL.source().get(), amount);
    }

    /** Makes a Deployer hold {@code item} and work in Use mode (the sync tag's own keys). */
    static void deployerHolds(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos deployer, Item item) {
        scene.world().modifyBlockEntityNBT(util.select().position(deployer), DeployerBlockEntity.class, nbt -> {
                CompoundTag held = new CompoundTag();
                held.putString("id", BuiltInRegistries.ITEM.getKey(item).toString());
                held.putInt("count", 1);
                nbt.put("HeldItem", held);
                nbt.putString("Mode", "USE");
        });
    }
}
