package com.more_recipes.even_more_recipes.logistics2.locker;

import java.util.UUID;

import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Parcel Locker's owner and address. The address is always the owner's current name: Create's port screen and
 * packet still write {@code addressFilter}, but {@link #filterChanged} puts the name back and
 * {@link #getFilterString} (the one every Create check reads) ignores the field. A locker nobody owns (placed by a
 * dispenser or a command) is claimed by the first player who uses it and receives nothing until then.
 */
public class ParcelLockerBlockEntity extends CompressedFrogportBlockEntity {

    private UUID owner;
    private String ownerName = "";

    public ParcelLockerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerLockerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<ParcelLockerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler);
    }

    public UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    /** The address packages must carry to arrive here. */
    @Override
    public String getFilterString() {
        return acceptsPackages && !ownerName.isEmpty() ? ownerName : null;
    }

    public void claim(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().getName();
        addressFilter = ownerName;
        filterChanged();
        notifyUpdate();
    }

    /** Whether this player may open and break it: the owner, an operator or a creative player. */
    public boolean mayUse(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2) || player.getAbilities().instabuild;
    }

    @Override
    public void filterChanged() {
        addressFilter = ownerName;
        super.filterChanged();
    }

    @Override
    public ItemInteractionResult use(Player player) {
        if (player == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (owner == null) {
            if (!level.isClientSide && !(player instanceof net.neoforged.neoforge.common.util.FakePlayer))
                claim(player);
        } else if (!mayUse(player)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable("message.createevenmorerecipes.parcel_locker.not_yours", ownerName)
                    .withStyle(ChatFormatting.RED), true);
            return ItemInteractionResult.SUCCESS;
        }
        return super.use(player);
    }

    /** Follows the owner's name when they change it (checked while they are online). */
    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level.isClientSide || owner == null)
            return;
        Player online = level.getPlayerByUUID(owner);
        if (online != null && !online.getGameProfile().getName().equals(ownerName)) {
            ownerName = online.getGameProfile().getName();
            addressFilter = ownerName;
            filterChanged();
            notifyUpdate();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (owner != null)
            tag.putUUID("Owner", owner);
        tag.putString("OwnerName", ownerName);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
    }
}
