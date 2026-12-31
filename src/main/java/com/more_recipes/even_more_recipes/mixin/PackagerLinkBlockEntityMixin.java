package com.more_recipes.even_more_recipes.mixin;

import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.link.LinkExt;
import com.more_recipes.even_more_recipes.logext.link.LinkExtHolder;
import com.more_recipes.even_more_recipes.postal.link.LinkLabelHolder;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Hook of the Stock Link Logistics Extensions: the link keeps the extensions on it ({@link LinkExtHolder}), and while there
 * are any, what it offers (summary) and what it answers a request with go through {@link LinkExt}. Priority and Reserve Links
 * reuse this block entity type, so they are covered too. Vanilla+ Logistics adds the Link Tag label ({@link LinkLabelHolder}):
 * saved and synced with the link (TAIL of {@code write} / {@code read}) and shown in goggles (only while it has a label).
 */
@Mixin(PackagerLinkBlockEntity.class)
public abstract class PackagerLinkBlockEntityMixin implements LinkExtHolder, LinkLabelHolder, IHaveGoggleInformation {

    @Unique
    private @Nullable String createevenmorerecipes$label;

    @Override
    public @Nullable String postal$label() {
        return createevenmorerecipes$label;
    }

    @Override
    public void postal$setLabel(@Nullable String label) {
        createevenmorerecipes$label = label == null || label.isBlank() ? null
            : label.length() > MAX_LENGTH ? label.substring(0, MAX_LENGTH) : label;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (createevenmorerecipes$label == null)
            return false;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.postal.link_tag.goggles"))
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.literal(createevenmorerecipes$label)).withStyle(ChatFormatting.GOLD));
        return true;
    }

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeLabel(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                                                  CallbackInfo ci) {
        if (createevenmorerecipes$label != null)
            tag.putString("CemrLinkLabel", createevenmorerecipes$label);
    }

    @Inject(method = "read", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$readLabel(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                                                 CallbackInfo ci) {
        postal$setLabel(tag.contains("CemrLinkLabel") ? tag.getString("CemrLinkLabel") : null);
    }

    @Unique
    private LinkExt createevenmorerecipes$ext;

    @Override
    public LinkExt logext$linkExt() {
        if (createevenmorerecipes$ext == null)
            createevenmorerecipes$ext = new LinkExt((PackagerLinkBlockEntity) (Object) this);
        return createevenmorerecipes$ext;
    }

    @Inject(method = "fetchSummaryFromPackager", at = @At("RETURN"), cancellable = true, remap = false)
    private void createevenmorerecipes$filterSummary(@Nullable IdentifiedInventory ignoredHandler,
                                                     CallbackInfoReturnable<InventorySummary> cir) {
        if (createevenmorerecipes$ext != null && !createevenmorerecipes$ext.isEmpty())
            cir.setReturnValue(createevenmorerecipes$ext.filterSummary(cir.getReturnValue()));
    }

    @Inject(method = "processRequest", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$process(ItemStack stack, int amount, String address, int linkIndex,
                                               MutableBoolean finalLink, int orderId, @Nullable PackageOrderWithCrafts context,
                                               @Nullable IdentifiedInventory ignoredHandler,
                                               CallbackInfoReturnable<Pair<PackagerBlockEntity, PackagingRequest>> cir) {
        if (createevenmorerecipes$ext != null && !createevenmorerecipes$ext.isEmpty())
            cir.setReturnValue(createevenmorerecipes$ext.process(stack, amount, address, linkIndex, finalLink, orderId,
                context, ignoredHandler));
    }
}
