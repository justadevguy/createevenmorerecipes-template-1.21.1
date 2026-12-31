package com.more_recipes.even_more_recipes.awayfactory;

import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/**
 * The Factory Survey Tool. Click a Ledger to pick it, a dock to link or unlink it, and any other block for the two corners of the
 * factory's area; sneak-click a block to drop the first corner. Works before the clicked block opens its own screen.
 */
public class SurveyToolItem extends Item {

    private static final String SOURCE = "Source";
    private static final String LEDGER = "Ledger";
    private static final String DIMENSION = "Dim";
    private static final String CORNER = "Corner";

    public SurveyToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.displayClientMessage(use(stack, level, context.getClickedPos(), player.isShiftKeyDown()), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Component use(ItemStack stack, Level level, BlockPos pos, boolean sneaking) {
        if (level.getBlockEntity(pos) instanceof FactoryLedgerBlockEntity) {
            CompoundTag tag = new CompoundTag();
            tag.putLong(LEDGER, pos.asLong());
            tag.putString(DIMENSION, level.dimension().location().toString());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            return AwayFactory.text("tool.ledger").withStyle(ChatFormatting.AQUA);
        }
        BlockPos ledgerPos = ledger(stack, level);
        if (ledgerPos == null || !level.isLoaded(ledgerPos)
            || !(level.getBlockEntity(ledgerPos) instanceof FactoryLedgerBlockEntity ledger))
            return AwayFactory.text("tool.no_ledger").withStyle(ChatFormatting.RED);
        if (sneaking && level.getBlockEntity(pos) instanceof FactoryDockBlockEntity dock)
            return freight(stack, level, ledger, dock);
        if (level.getBlockEntity(pos) instanceof FactoryDockBlockEntity dock)
            return ledger.toggleDock(dock).copy().withStyle(ChatFormatting.YELLOW);
        BlockPos corner = corner(stack);
        if (sneaking) {
            setCorner(stack, null);
            return AwayFactory.text("tool.corner_cleared").withStyle(ChatFormatting.YELLOW);
        }
        if (corner == null) {
            setCorner(stack, pos);
            return AwayFactory.text("tool.corner").withStyle(ChatFormatting.AQUA);
        }
        Component refused = ledger.setArea(BoundingBox.fromCorners(corner, pos));
        if (refused != null)
            return refused.copy().withStyle(ChatFormatting.RED);
        setCorner(stack, null);
        return AwayFactory.text("tool.area").withStyle(ChatFormatting.GREEN);
    }

    /** Sneak-click a linked Output Dock, then another Ledger's Input Dock: what the first is paid arrives at the second. */
    private static Component freight(ItemStack stack, Level level, FactoryLedgerBlockEntity picked, FactoryDockBlockEntity dock) {
        if (dock.ledgerId() == null || dock.kind().fluid || dock.kind() == FactoryDockBlock.Kind.HARVEST)
            return AwayFactory.text("tool.freight_dock").withStyle(ChatFormatting.RED);
        if (dock.channel() != null) {
            dock.setChannel(null);
            return AwayFactory.text("tool.freight_off").withStyle(ChatFormatting.YELLOW);
        }
        CompoundTag tag = data(stack);
        if (!dock.isInput()) {
            tag.putLong(SOURCE, dock.getBlockPos().asLong());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            return AwayFactory.text("tool.freight_from").withStyle(ChatFormatting.AQUA);
        }
        BlockPos from = tag.contains(SOURCE) ? BlockPos.of(tag.getLong(SOURCE)) : null;
        if (from == null || !level.isLoaded(from) || !(level.getBlockEntity(from) instanceof FactoryDockBlockEntity source)
            || source.isInput() || source.ledgerId() == null || source.ledgerId().equals(dock.ledgerId()))
            return AwayFactory.text("tool.freight_no_source").withStyle(ChatFormatting.RED);
        UUID channel = source.channel() != null ? source.channel() : UUID.randomUUID();
        source.setChannel(channel);
        dock.setChannel(channel);
        tag.remove(SOURCE);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return AwayFactory.text("tool.freight_on").withStyle(ChatFormatting.GREEN);
    }

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    /** The picked Ledger, if it is in this dimension. */
    @Nullable
    public static BlockPos ledger(ItemStack stack, Level level) {
        CompoundTag tag = data(stack);
        return tag.contains(LEDGER) && tag.getString(DIMENSION).equals(level.dimension().location().toString())
            ? BlockPos.of(tag.getLong(LEDGER)) : null;
    }

    @Nullable
    public static BlockPos corner(ItemStack stack) {
        CompoundTag tag = data(stack);
        return tag.contains(CORNER) ? BlockPos.of(tag.getLong(CORNER)) : null;
    }

    private static void setCorner(ItemStack stack, @Nullable BlockPos pos) {
        CompoundTag tag = data(stack);
        tag.remove(CORNER);
        if (pos != null)
            tag.putLong(CORNER, pos.asLong());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
