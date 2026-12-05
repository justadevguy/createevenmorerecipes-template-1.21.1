package com.more_recipes.even_more_recipes.workshop.honey;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The Apiary Frame of a beehive: a data attachment on the hive's block entity (present = framed, saved with it).
 * <ul>
 * <li>An empty Apiary Frame used on a hive slots in ({@link ApiaryFrameItem}); an empty hand and sneaking takes it out
 * again ({@link #onRightClickBlock}).</li>
 * <li>Harvesting a framed hive in any vanilla way (shears, glass bottle, dispensers: all end in
 * {@code BeehiveBlock.resetHoneyLevel}, hooked by {@code BeehiveBlockMixin}) turns the frame into a Full Apiary
 * Frame, which pops out of the hive ({@link #onHarvest}). The Honey Extractor harvests without that hook and keeps
 * the Full Frame itself.</li>
 * <li>Breaking the hive drops the frame ({@link ApiaryFrameLootModifier}).</li>
 * </ul>
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class ApiaryFrames {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    /** Present on a hive's block entity while it holds a frame. */
    public static final Supplier<AttachmentType<Boolean>> FRAMED = ATTACHMENTS.register("apiary_frame",
        () -> AttachmentType.builder(() -> true).serialize(Codec.BOOL).build());

    private ApiaryFrames() {}

    /** Called once from {@code HoneyExtractors.register}. */
    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
    }

    public static boolean hasFrame(BeehiveBlockEntity hive) {
        return hive.hasData(FRAMED.get());
    }

    public static void setFrame(BeehiveBlockEntity hive, boolean framed) {
        if (framed == hasFrame(hive))
            return;
        if (framed)
            hive.setData(FRAMED.get(), true);
        else
            hive.removeData(FRAMED.get());
        hive.setChanged();
    }

    /** From {@code BeehiveBlockMixin}: a hive was just harvested, so its frame comes out full. */
    public static void onHarvest(Level level, BlockPos pos) {
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof BeehiveBlockEntity hive) || !hasFrame(hive))
            return;
        setFrame(hive, false);
        Block.popResource(level, pos.above(), new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get()));
    }

    /** Sneak + empty hands on a framed hive takes the (empty) frame back out. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()
            || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())
            return;
        Level level = event.getLevel();
        if (level.isClientSide || !(level.getBlockEntity(event.getPos()) instanceof BeehiveBlockEntity hive) || !hasFrame(hive))
            return;
        setFrame(hive, false);
        player.getInventory().placeItemBackInInventory(new ItemStack(HoneyExtractors.APIARY_FRAME.get()));
        level.playSound(null, event.getPos(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.BLOCKS, 1, 1);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.honey.frame_removed"), true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
