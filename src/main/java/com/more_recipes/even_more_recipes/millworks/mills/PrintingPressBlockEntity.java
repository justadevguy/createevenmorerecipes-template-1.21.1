package com.more_recipes.even_more_recipes.millworks.mills;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Printing Press: copies written books, filled maps and banner patterns. Slots: a template (never used up), blanks,
 * ink and nine outputs. One copy takes {@value #TIME} ticks at 16 RPM (scaled by the speed, nothing below
 * {@value #MIN_RPM} RPM) and uses one blank and one ink sac. Hoppers and funnels put blanks and ink in from the sides,
 * the template from above, and take copies from every side.
 */
public class PrintingPressBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final int TIME = 40;
    public static final int MIN_RPM = 8;
    public static final int OUTPUT_SLOTS = 9;

    public static final TagKey<Item> BANNER_PATTERNS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath("c", "banner_patterns"));

    /** What the template is a copy of. */
    public enum Kind { BOOK, MAP, PATTERN }

    public static final int TEMPLATE = 0, BLANK = 1, INK = 2;

    public final ItemStackHandler template = new Handler(1, 1);
    public final ItemStackHandler blank = new Handler(1, 64);
    public final ItemStackHandler ink = new Handler(1, 64);
    public final ItemStackHandler outputs = new Handler(OUTPUT_SLOTS, 64);
    private final IItemHandler topHandler = new TopItems();
    private final IItemHandler sideHandler = new SideItems();

    private float progress;
    /** Whether a copy is being printed (synced: drives the platen). */
    private boolean working;
    private boolean clientWorking;

    public PrintingPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private class Handler extends ItemStackHandler {
        private final int limit;

        Handler(int slots, int limit) {
            super(slots);
            this.limit = limit;
        }

        @Override
        public int getSlotLimit(int slot) {
            return limit;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    }

    // ---- What the slots take ------------------------------------------------------------------------------------

    /** The kind of copy this template makes, or null if it is not a template. */
    public static @Nullable Kind kindOf(ItemStack stack) {
        if (stack.is(Items.WRITTEN_BOOK))
            return Kind.BOOK;
        if (stack.is(Items.FILLED_MAP))
            return Kind.MAP;
        if (isBannerPattern(stack))
            return Kind.PATTERN;
        return null;
    }

    /** Items in {@code #c:banner_patterns}, or, as the tag may be missing, every {@code *_banner_pattern}. */
    public static boolean isBannerPattern(ItemStack stack) {
        if (stack.is(BANNER_PATTERNS))
            return true;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("minecraft") && id.getPath().endsWith("_banner_pattern");
    }

    public static boolean isBlank(ItemStack stack) {
        return stack.is(Items.BOOK) || stack.is(Items.WRITABLE_BOOK) || stack.is(Items.MAP) || stack.is(Items.PAPER);
    }

    public static boolean isInk(ItemStack stack) {
        return stack.is(Items.INK_SAC) || stack.is(Items.GLOW_INK_SAC);
    }

    /** The slot group ({@link #TEMPLATE}, {@link #BLANK} or {@link #INK}) a stack goes into when put in by hand, or -1. */
    public static int slotFor(ItemStack stack) {
        if (kindOf(stack) != null)
            return TEMPLATE;
        if (isInk(stack))
            return INK;
        if (isBlank(stack))
            return BLANK;
        return -1;
    }

    public ItemStackHandler inventory(int group) {
        return group == TEMPLATE ? template : group == BLANK ? blank : ink;
    }

    private static boolean blankFits(Kind kind, ItemStack blank) {
        return switch (kind) {
            case BOOK -> blank.is(Items.BOOK) || blank.is(Items.WRITABLE_BOOK);
            case MAP -> blank.is(Items.MAP);
            case PATTERN -> blank.is(Items.PAPER);
        };
    }

    /** One copy of the template, or empty if it can't be copied (a copy of a copy, or a tattered book). */
    private static ItemStack copyOf(Kind kind, ItemStack template) {
        ItemStack copy = template.copyWithCount(1);
        if (kind == Kind.BOOK) {
            WrittenBookContent content = copy.get(DataComponents.WRITTEN_BOOK_CONTENT);
            if (content == null)
                return ItemStack.EMPTY;
            WrittenBookContent next = content.tryCraftCopy();
            if (next == null)
                return ItemStack.EMPTY;
            copy.set(DataComponents.WRITTEN_BOOK_CONTENT, next);
        }
        return copy;
    }

    // ---- Item handlers ------------------------------------------------------------------------------------------

    public IItemHandler itemHandler(@Nullable Direction side) {
        return side == Direction.UP ? topHandler : sideHandler;
    }

    /** From above: the template slot (insert only). */
    private class TopItems implements IItemHandler {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return template.getStackInSlot(0); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return kindOf(stack) == null ? stack : template.insertItem(0, stack, simulate);
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return 1; }
        public boolean isItemValid(int slot, ItemStack stack) { return kindOf(stack) != null; }
    }

    /** From the sides and below: blanks and ink in (slots 0 and 1), copies out (slots 2 to 10). */
    private class SideItems implements IItemHandler {
        public int getSlots() { return 2 + OUTPUT_SLOTS; }
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? blank.getStackInSlot(0) : slot == 1 ? ink.getStackInSlot(0) : outputs.getStackInSlot(slot - 2);
        }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == 0 && isBlank(stack))
                return blank.insertItem(0, stack, simulate);
            if (slot == 1 && isInk(stack))
                return ink.insertItem(0, stack, simulate);
            return stack;
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < 2 ? ItemStack.EMPTY : outputs.extractItem(slot - 2, amount, simulate);
        }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 ? isBlank(stack) : slot == 1 && isInk(stack);
        }
    }

    // ---- Printing -----------------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
        super.addBehaviours(behaviours);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        float speed = Math.abs(getSpeed());
        ItemStack copy = speed >= MIN_RPM ? nextCopy() : ItemStack.EMPTY;
        if (copy.isEmpty()) {
            progress = 0;
            setWorking(false);
            return;
        }
        setWorking(true);
        progress += speed / 16f;
        if (progress < TIME)
            return;
        progress = 0;
        blank.extractItem(0, 1, false);
        ink.extractItem(0, 1, false);
        ItemHandlerHelper.insertItemStacked(outputs, copy, false);
        setChanged();
    }

    /** The copy the next print would make, or empty if something is missing or there is no room for it. */
    private ItemStack nextCopy() {
        ItemStack tpl = template.getStackInSlot(0);
        Kind kind = kindOf(tpl);
        if (kind == null || !blankFits(kind, blank.getStackInSlot(0)) || !isInk(ink.getStackInSlot(0)))
            return ItemStack.EMPTY;
        ItemStack copy = copyOf(kind, tpl);
        if (copy.isEmpty() || !ItemHandlerHelper.insertItemStacked(outputs, copy.copy(), true).isEmpty())
            return ItemStack.EMPTY;
        return copy;
    }

    private void setWorking(boolean value) {
        if (working == value)
            return;
        working = value;
        sendData();
    }

    public boolean isWorking() {
        return level != null && level.isClientSide ? clientWorking : working;
    }

    /** How far the platen is pressed down, 0 (up) to 1, for the renderer and visual. */
    public float platenPress() {
        if (!isWorking() || level == null)
            return 0;
        float time = AnimationTickHolder.getRenderTime(level);
        float phase = time * Math.abs(getSpeed()) / 16f / TIME * (float) (Math.PI * 2);
        return 0.5f - 0.5f * (float) Math.cos(phase);
    }

    // ---- Plumbing -----------------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, template);
        ItemHelper.dropContents(level, worldPosition, blank);
        ItemHelper.dropContents(level, worldPosition, ink);
        ItemHelper.dropContents(level, worldPosition, outputs);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Template", template.serializeNBT(registries));
        compound.put("Blank", blank.serializeNBT(registries));
        compound.put("Ink", ink.serializeNBT(registries));
        compound.put("Outputs", outputs.serializeNBT(registries));
        compound.putFloat("Progress", progress);
        compound.putBoolean("Working", working);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        template.deserializeNBT(registries, compound.getCompound("Template"));
        blank.deserializeNBT(registries, compound.getCompound("Blank"));
        ink.deserializeNBT(registries, compound.getCompound("Ink"));
        outputs.deserializeNBT(registries, compound.getCompound("Outputs"));
        progress = compound.getFloat("Progress");
        working = compound.getBoolean("Working");
        clientWorking = working;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ItemStack tpl = template.getStackInSlot(0);
        Component status;
        if (tpl.isEmpty())
            status = Component.translatable("createevenmorerecipes.millworks.printing_press.no_template").withStyle(ChatFormatting.GRAY);
        else if (kindOf(tpl) == null)
            status = Component.translatable("createevenmorerecipes.millworks.printing_press.bad_template").withStyle(ChatFormatting.RED);
        else if (Math.abs(getSpeed()) < MIN_RPM)
            status = Component.translatable("createevenmorerecipes.millworks.printing_press.too_slow", MIN_RPM).withStyle(ChatFormatting.GOLD);
        else if (isWorking())
            status = Component.translatable("createevenmorerecipes.millworks.printing_press.printing", (int) (progress * 100 / TIME))
                .withStyle(ChatFormatting.GREEN);
        else
            status = Component.translatable("createevenmorerecipes.millworks.printing_press.waiting").withStyle(ChatFormatting.GOLD);
        tooltip.add(Component.literal("    ").append(status));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.printing_press.stock",
            blank.getStackInSlot(0).getCount(), ink.getStackInSlot(0).getCount())).withStyle(ChatFormatting.DARK_GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
