package com.more_recipes.even_more_recipes.hardware.structural;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Structural &amp; building hardware: rod trusses, riveted catwalks, grated walkways, pipe clamps,
 * shaft collars, nail-extended scaffolding, and block fastening.
 */
public final class HardwareStructural {

    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();

    public static final DeferredBlock<TrussBlock> IRON_ROD_TRUSS = reg("iron_rod_truss", TrussBlock::new, metal(4.0f));
    public static final DeferredBlock<TrussBlock> BRONZE_ROD_TRUSS = reg("bronze_rod_truss", TrussBlock::new, metal(4.5f));
    public static final DeferredBlock<TrussBlock> STEEL_ROD_TRUSS = reg("steel_rod_truss", TrussBlock::new, metal(5.5f));
    public static final DeferredBlock<TrussBlock> TITANIUM_ROD_TRUSS = reg("titanium_rod_truss", TrussBlock::new, metal(6.5f));

    public static final DeferredBlock<CatwalkBlock> IRON_CATWALK = reg("iron_catwalk", CatwalkBlock::new, metal(3.5f));
    public static final DeferredBlock<CatwalkBlock> BRONZE_CATWALK = reg("bronze_catwalk", CatwalkBlock::new, metal(4.0f));
    public static final DeferredBlock<CatwalkBlock> STEEL_CATWALK = reg("steel_catwalk", CatwalkBlock::new, metal(5.0f));
    public static final DeferredBlock<CatwalkBlock> TITANIUM_CATWALK = reg("titanium_catwalk", CatwalkBlock::new, metal(6.0f));

    public static final DeferredBlock<GrateWalkwayBlock> IRON_GRATE_WALKWAY = reg("iron_grate_walkway", GrateWalkwayBlock::new, metal(3.5f));
    public static final DeferredBlock<GrateWalkwayBlock> BRONZE_GRATE_WALKWAY = reg("bronze_grate_walkway", GrateWalkwayBlock::new, metal(4.0f));
    public static final DeferredBlock<GrateWalkwayBlock> STEEL_GRATE_WALKWAY = reg("steel_grate_walkway", GrateWalkwayBlock::new, metal(5.0f));
    public static final DeferredBlock<GrateWalkwayBlock> TITANIUM_GRATE_WALKWAY = reg("titanium_grate_walkway", GrateWalkwayBlock::new, metal(6.0f));

    public static final DeferredBlock<CollarBlock> PIPE_CLAMP = reg("pipe_clamp", CollarBlock::new, metal(3.0f));
    public static final DeferredBlock<CollarBlock> SHAFT_COLLAR = reg("shaft_collar", CollarBlock::new, metal(3.0f));

    private HardwareStructural() {}

    private static BlockBehaviour.Properties metal(float strength) {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(strength, strength + 2.0f)
            .sound(SoundType.METAL)
            .noOcclusion()
            .requiresCorrectToolForDrops();
    }

    private static <T extends Block> DeferredBlock<T> reg(String id, Function<BlockBehaviour.Properties, T> factory,
            BlockBehaviour.Properties props) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new BlockItem(block.get(), p));
        BLOCKS.add(block);
        return block;
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(HardwareStructural::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(HardwareStructural::onBreakBlock);
        NeoForge.EVENT_BUS.addListener(HardwareStructural::onExplosionDetonate);
    }

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> list = new ArrayList<>(BLOCKS.size());
        for (DeferredBlock<? extends Block> b : BLOCKS) {
            list.add(new ItemStack(b.get()));
        }
        return list;
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide) {
            return;
        }
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        // Nail-extended scaffolding: right-click Scaffolding with Iron Nails to extend horizontally
        if (state.getBlock() instanceof ScaffoldingBlock && held.is(TripHammers.IRON_NAILS.get())) {
            Direction dir = player.getDirection();
            BlockPos target = pos.relative(dir);
            if (level.getBlockState(target).canBeReplaced() && (player.isCreative() || consumeItem(player, Items.SCAFFOLDING))) {
                if (!player.isCreative()) {
                    held.shrink(1);
                }
                level.setBlockAndUpdate(target, Blocks.SCAFFOLDING.defaultBlockState());
                level.playSound(null, target, SoundEvents.SCAFFOLDING_PLACE, SoundSource.BLOCKS, 1.0f, 1.1f);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }
        }

        // Sneak + right-click with Bronze Rivets or Steel Bolts to fasten a solid non-BE block
        if (player.isShiftKeyDown() && (held.is(TripHammers.BRONZE_RIVETS.get()) || held.is(Hardware.STEEL_BOLTS.get()))) {
            if (!state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0 && state.isSolidRender(level, pos)) {
                FastenedBlocksData data = FastenedBlocksData.get((ServerLevel) level);
                if (data.fasten(pos)) {
                    if (!player.isCreative()) {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.6f);
                    player.displayClientMessage(Component.translatable("createevenmorerecipes.hardware.fastened"), true);
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                }
            }
        }
    }

    private static void onBreakBlock(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        FastenedBlocksData data = FastenedBlocksData.get(level);
        if (!data.isFastened(pos)) {
            return;
        }
        Player player = event.getPlayer();
        if (player != null && !player.isCreative() && !player.isShiftKeyDown()) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.hardware.fastened_break"), true);
            return;
        }
        data.unfasten(pos);
    }

    private static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        FastenedBlocksData data = FastenedBlocksData.get(level);
        event.getAffectedBlocks().removeIf(data::isFastened);
    }

    private static boolean consumeItem(Player player, net.minecraft.world.item.Item item) {
        for (ItemStack s : player.getInventory().items) {
            if (s.is(item)) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }
}
