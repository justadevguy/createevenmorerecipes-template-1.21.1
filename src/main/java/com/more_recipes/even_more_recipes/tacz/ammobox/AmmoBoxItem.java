package com.more_recipes.even_more_recipes.tacz.ammobox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.nbt.AmmoBoxItemDataAccessor;
import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * A tiered ammo box. TaCZ treats any {@code IAmmoBox} item as a box, one caliber at a time: the caliber in TaCZ's own tags is the
 * active one, the others wait in our list and are swapped in when TaCZ asks whether the box fits a gun (see guide/systems/tacz.md).
 */
public class AmmoBoxItem extends Item implements AmmoBoxItemDataAccessor {

    private static final String EXTRA = "CemrCalibers";

    private final AmmoBoxSpec spec;

    public AmmoBoxItem(AmmoBoxSpec spec, Properties properties) {
        super(properties.stacksTo(1));
        this.spec = spec;
    }

    public AmmoBoxSpec spec() {
        return spec;
    }

    private record Caliber(ResourceLocation id, int count) {}

    private static List<Caliber> extras(ItemStack box) {
        List<Caliber> list = new ArrayList<>();
        ListTag tags = box.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getList(EXTRA, Tag.TAG_COMPOUND);
        for (int i = 0; i < tags.size(); i++) {
            CompoundTag tag = tags.getCompound(i);
            list.add(new Caliber(ResourceLocation.parse(tag.getString("Id")), tag.getInt("Count")));
        }
        return list;
    }

    private static void setExtras(ItemStack box, List<Caliber> list) {
        CustomData.update(DataComponents.CUSTOM_DATA, box, data -> {
            ListTag tags = new ListTag();
            for (Caliber caliber : list) {
                CompoundTag tag = new CompoundTag();
                tag.putString("Id", caliber.id().toString());
                tag.putInt("Count", caliber.count());
                tags.add(tag);
            }
            if (tags.isEmpty())
                data.remove(EXTRA);
            else
                data.put(EXTRA, tags);
        });
    }

    /** Every caliber in the box, the active one first. */
    private List<Caliber> calibers(ItemStack box) {
        List<Caliber> list = new ArrayList<>();
        ResourceLocation active = getAmmoId(box);
        if (!active.equals(DefaultAssets.EMPTY_AMMO_ID) && getAmmoCount(box) > 0)
            list.add(new Caliber(active, getAmmoCount(box)));
        list.addAll(extras(box));
        return list;
    }

    /** Stores the list; its first entry becomes the active caliber. */
    private void store(ItemStack box, List<Caliber> list) {
        Caliber first = list.isEmpty() ? new Caliber(DefaultAssets.EMPTY_AMMO_ID, 0) : list.get(0);
        setExtras(box, list.size() > 1 ? list.subList(1, list.size()) : List.of());
        AmmoBoxItemDataAccessor.super.setAmmoId(box, first.id());
        setAmmoCount(box, first.count());
    }

    /** TaCZ empties a box by clearing its ammo id: the next caliber takes its place. */
    @Override
    public void setAmmoId(ItemStack box, ResourceLocation id) {
        List<Caliber> waiting = id.equals(DefaultAssets.EMPTY_AMMO_ID) ? extras(box) : List.of();
        if (waiting.isEmpty())
            AmmoBoxItemDataAccessor.super.setAmmoId(box, id);
        else
            store(box, waiting);
    }

    private static int stackSize(ResourceLocation ammoId) {
        return TimelessAPI.getCommonAmmoIndex(ammoId).map(index -> index.getStackSize()).orElse(0);
    }

    /** Space used, in stacks. */
    public double used(ItemStack box) {
        double used = 0;
        for (Caliber caliber : calibers(box)) {
            int size = stackSize(caliber.id());
            used += size > 0 ? (double) caliber.count() / size : 0;
        }
        return used;
    }

    /** Puts up to {@code count} rounds in; returns how many fit. */
    public int insert(ItemStack box, ResourceLocation ammoId, int count, boolean simulate) {
        int size = stackSize(ammoId);
        if (size <= 0 || ammoId.equals(DefaultAssets.EMPTY_AMMO_ID))
            return 0;
        List<Caliber> list = calibers(box);
        int at = 0;
        while (at < list.size() && !list.get(at).id().equals(ammoId))
            at++;
        if (at == list.size() && list.size() >= spec.calibers())
            return 0;
        int moved = Math.min(count, (int) ((spec.stacks() - used(box)) * size + 1.0e-6));
        if (moved <= 0)
            return 0;
        if (!simulate) {
            if (at == list.size())
                list.add(new Caliber(ammoId, moved));
            else
                list.set(at, new Caliber(ammoId, list.get(at).count() + moved));
            store(box, list);
        }
        return moved;
    }

    /** Makes the given caliber the active one; false if the box holds none of it. */
    private boolean select(ItemStack box, ResourceLocation ammoId) {
        List<Caliber> list = calibers(box);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(ammoId)) {
                if (i > 0) {
                    Collections.swap(list, 0, i);
                    store(box, list);
                }
                return true;
            }
        }
        return false;
    }

    public boolean holds(ItemStack box, ResourceLocation ammoId) {
        return calibers(box).stream().anyMatch(caliber -> caliber.id().equals(ammoId));
    }

    /** The kinds of ammo in the box, the active one first. */
    public List<ResourceLocation> ammoIds(ItemStack box) {
        return calibers(box).stream().map(Caliber::id).toList();
    }

    @Override
    public boolean isAmmoBoxOfGun(ItemStack gun, ItemStack box) {
        if (IGun.getIGunOrNull(gun) == null)
            return false;
        // The picked round first, then the one already in the gun, then whatever else fits.
        List<ResourceLocation> fit = ammoIds(box).stream().filter(id -> SpecialAmmo.fits(gun, id)).toList();
        if (fit.isEmpty())
            return false;
        ResourceLocation pick = SpecialAmmo.selected(gun);
        if (pick == null || !fit.contains(pick))
            pick = fit.contains(SpecialAmmo.loaded(gun)) ? SpecialAmmo.loaded(gun) : fit.get(0);
        return select(box, pick);
    }

    /**
     * TaCZ's unload code computes its own capacity from this level: 0 lets it return rounds up to 3 stacks. A box of several
     * calibers shares its space, which that formula cannot see, so it takes none back that way (-1: capacity 0).
     */
    @Override
    public int getAmmoLevel(ItemStack box) {
        return spec.calibers() > 1 ? -1 : 0;
    }

    /** Right-click a slot with the box on the cursor: take its ammo in, or put a stack into an empty slot. */
    @Override
    public boolean overrideStackedOnOther(ItemStack box, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY)
            return false;
        ItemStack there = slot.getItem();
        if (there.isEmpty()) {
            ResourceLocation id = getAmmoId(box);
            int count = Math.min(getAmmoCount(box), stackSize(id));
            if (count <= 0)
                return false;
            ItemStack rest = slot.safeInsert(AmmoItemBuilder.create().setId(id).setCount(count).build());
            take(box, count - rest.getCount());
            player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 1);
            return true;
        }
        IAmmo ammo = IAmmo.getIAmmoOrNull(there);
        if (ammo == null)
            return false;
        int fits = insert(box, ammo.getAmmoId(there), there.getCount(), true);
        if (fits > 0) {
            ItemStack taken = slot.safeTake(there.getCount(), fits, player);
            insert(box, ammo.getAmmoId(taken), taken.getCount(), false);
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 1);
        }
        return true;
    }

    private void take(ItemStack box, int count) {
        int left = getAmmoCount(box) - count;
        setAmmoCount(box, left);
        if (left <= 0)
            setAmmoId(box, DefaultAssets.EMPTY_AMMO_ID);
    }

    /** Using a box of several calibers cycles which one a right-click takes out first. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        List<Caliber> list = calibers(box);
        if (list.size() < 2)
            return InteractionResultHolder.pass(box);
        if (!level.isClientSide) {
            Collections.rotate(list, -1);
            store(box, list);
            player.displayClientMessage(line(list.get(0)), true);
        }
        return InteractionResultHolder.sidedSuccess(box, level.isClientSide);
    }

    private static Component line(Caliber caliber) {
        return AmmoItemBuilder.create().setId(caliber.id()).build().getHoverName().copy().append(" x " + caliber.count());
    }

    @Override
    public boolean isBarVisible(ItemStack box) {
        return !calibers(box).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack box) {
        return (int) Math.min(13, 1 + 12 * used(box) / spec.stacks());
    }

    @Override
    public int getBarColor(ItemStack box) {
        return 0x55C24A;
    }

    @Override
    public void appendHoverText(ItemStack box, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (Caliber caliber : calibers(box))
            tooltip.add(line(caliber).copy().withStyle(ChatFormatting.GOLD));
    }
}
