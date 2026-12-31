package com.more_recipes.even_more_recipes.logext.link;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Logistics Extension on a Stock Link (also this mod's Priority and Reserve Links). It registers with the link's
 * {@link LinkExt}; subclasses override the hooks they use. A packager answers through its links, so an extension also covers
 * a Compressed Packager the link sits on.
 */
public abstract class LinkExtBlockEntity extends LogExtBlockEntity implements LinkExtPart {

    protected LinkExtBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LogExtKind.LINK);
    }

    /** The Stock Link this sits on (null when it is not attached). */
    public @Nullable PackagerLinkBlockEntity link() {
        return isAttached() && target() instanceof PackagerLinkBlockEntity link ? link : null;
    }

    @Override
    protected void attach(BlockEntity newTarget) {
        if (newTarget instanceof PackagerLinkBlockEntity link)
            LinkExt.of(link).add(this);
    }

    @Override
    protected void detach(BlockEntity oldTarget) {
        if (oldTarget instanceof PackagerLinkBlockEntity link)
            LinkExt.of(link).remove(this);
    }

    /** True while this extension keeps the link shut (Link Gate). */
    public boolean closes() {
        return false;
    }

    public boolean isItemFilter() {
        return false;
    }

    public boolean filterAccepts(ItemStack stack) {
        return true;
    }

    public boolean isAddressFilter() {
        return false;
    }

    public boolean addressAllows(String address) {
        return true;
    }

    /** Items of every kind this extension keeps back from requests. */
    public int reserve() {
        return 0;
    }

    /** Items this extension still lets the link send in the current minute. */
    public int quotaLeft() {
        return Integer.MAX_VALUE;
    }

    /** The link answered a request with {@code count} of {@code stack}. */
    public void sent(ItemStack stack, int count) {}
}
