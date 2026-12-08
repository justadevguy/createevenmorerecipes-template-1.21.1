package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Feeding Trough. 9 slots that only take breeding food (the `feeding_trough_food` item tag, see {@link AnimalFood}). Every {@value #INTERVAL} ticks, adult
 * animals within {@value #RANGE} blocks that are not in love and can fall in love, and whose food is in the trough, are put
 * in love (one item each) while fewer than the cap (scroll value 2 to 32, default 12) animals of their type stand within
 * {@value #COUNT_RANGE} blocks. One box query around the trough's global position (so it works on a Sable sub-level).
 */
public class FeedingTroughBlockEntity extends SmartBlockEntity implements MenuProvider {

    public static final int SLOTS = 9;
    public static final int INTERVAL = 100;
    public static final int RANGE = 5, COUNT_RANGE = 8;
    public static final int MIN_CAP = 2, MAX_CAP = 32, DEFAULT_CAP = 12;

    private final SimpleContainer container = new SimpleContainer(SLOTS) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return level != null && AnimalFood.isFood(level, stack);
        }
    };
    private ScrollValueBehaviour cap;

    public FeedingTroughBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        container.addListener(c -> setChanged());
    }

    public Container container() {
        return container;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        cap = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.millworks.feeding_trough.cap"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP)) {
            { value = DEFAULT_CAP; }
        };
        cap.between(MIN_CAP, MAX_CAP);
        behaviours.add(cap);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), INTERVAL) != 0
            || container.isEmpty())
            return;
        Vec3 centre = InstrumentSable.global(level, worldPosition);
        AABB box = new AABB(centre, centre).inflate(COUNT_RANGE);
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, box);
        if (animals.isEmpty())
            return;
        Map<EntityType<?>, Integer> counts = new HashMap<>();
        for (Animal animal : animals)
            counts.merge(animal.getType(), 1, Integer::sum);
        double rangeSqr = (double) RANGE * RANGE;
        for (Animal animal : animals) {
            if (animal.getAge() != 0 || animal.isInLove() || !animal.canFallInLove()
                || animal.position().distanceToSqr(centre) > rangeSqr
                || counts.getOrDefault(animal.getType(), 0) >= cap.getValue())
                continue;
            for (int slot = 0; slot < SLOTS; slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.isEmpty() || !animal.isFood(stack))
                    continue;
                stack.shrink(1);
                container.setItem(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
                animal.setInLove(null);
                break;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Items", container.createTag(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        container.fromTag(tag.getList("Items", 10), registries);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new FoodMenu(id, inventory, container);
    }

    /** A one-row chest whose slots only take breeding food (the client shows the vanilla one; the server decides). */
    private static final class FoodMenu extends ChestMenu {
        FoodMenu(int id, Inventory inventory, Container container) {
            super(MenuType.GENERIC_9x1, id, inventory, container, 1);
            for (int i = 0; i < SLOTS; i++) {
                Slot old = slots.get(i);
                Slot slot = new Slot(container, i, old.x, old.y) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return container.canPlaceItem(getContainerSlot(), stack);
                    }
                };
                slot.index = i;
                slots.set(i, slot);
            }
        }
    }
}
