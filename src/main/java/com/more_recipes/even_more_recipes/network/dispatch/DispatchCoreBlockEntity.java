package com.more_recipes.even_more_recipes.network.dispatch;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterStock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.more_recipes.even_more_recipes.network.dispatch.DispatchPlanner.Kind;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.more_recipes.even_more_recipes.network.port.ProductionPorts;
import com.more_recipes.even_more_recipes.network.port.ProductionRecipes;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dispatch Core: keeps up to {@link DispatchGoal#MAX_GOALS} items stocked in a logistics network by driving its
 * Production Ports. Every {@link #INTERVAL} ticks the server reads the network's stock, plans with
 * {@link DispatchPlanner} and tells each port it manages how many crafts to keep stocked
 * ({@link ProductionPortBlockEntity#dispatch}). Ports no goal reaches are left alone.
 * <p>
 * Tuned like a Production Port (the item stores {@code Freq}). Use one core per network: two cores would overwrite each
 * other's demands on shared ports.
 */
public class DispatchCoreBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 100;

    /** What the last cycle found for one goal. */
    public record GoalStatus(Kind kind, int stock, int ports, ItemStack missing) {
        public static final GoalStatus NONE = new GoalStatus(Kind.SATISFIED, 0, 0, ItemStack.EMPTY);

        boolean same(GoalStatus other) {
            return kind == other.kind && stock == other.stock && ports == other.ports
                && ItemStack.matches(missing, other.missing);
        }
    }

    private UUID network;
    private final List<DispatchGoal> goals = new ArrayList<>();
    private final List<GoalStatus> statuses = new ArrayList<>();
    private int timer;

    public DispatchCoreBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            goals.add(DispatchGoal.EMPTY);
            statuses.add(GoalStatus.NONE);
        }
        // Cores placed in the same tick still plan on different ticks.
        timer = Math.floorMod(pos.hashCode(), INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public UUID network() {
        return network;
    }

    public void tune(UUID network) {
        this.network = network;
        notifyUpdate();
    }

    public List<DispatchGoal> goals() {
        return List.copyOf(goals);
    }

    public GoalStatus status(int index) {
        return statuses.get(index);
    }

    public void setGoals(List<DispatchGoal> updated) {
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            goals.set(i, i < updated.size() ? updated.get(i) : DispatchGoal.EMPTY);
            statuses.set(i, GoalStatus.NONE);
        }
        timer = Math.max(INTERVAL, interval()); // plan on the next tick
        notifyUpdate();
    }

    // --- planning ---

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++timer < interval())
            return;
        timer = 0;
        plan();
    }

    /** How many levels of sub-goals the planner follows (the Production Planner goes one deeper). */
    protected int planDepth() {
        return DispatchPlanner.MAX_DEPTH;
    }

    /** Ticks between two planning cycles. */
    protected int interval() {
        return INTERVAL;
    }

    private void plan() {
        boolean any = false;
        for (DispatchGoal goal : goals)
            any |= !goal.isEmpty();
        if (!any)
            return;

        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, true);
        Map<Item, Integer> stock = new HashMap<>();
        for (BigItemStack entry : summary.getStacks())
            stock.merge(entry.stack.getItem(), entry.count, Integer::sum);

        List<ProductionPortBlockEntity> loaded = ProductionPorts.on(network);
        Map<String, ProductionPortBlockEntity> byId = new HashMap<>();
        List<DispatchPlanner.PortInfo<Item>> views = new ArrayList<>();
        for (ProductionPortBlockEntity port : loaded) {
            PortView view = new PortView(port);
            byId.put(view.id(), port);
            views.add(view);
        }

        List<DispatchPlanner.Goal<Item>> planned = new ArrayList<>();
        for (DispatchGoal goal : goals)
            planned.add(new DispatchPlanner.Goal<>(goal.isEmpty() || goal.isFluid() ? null : goal.stack().getItem(), goal.target()));

        DispatchPlanner.Plan<Item> plan = DispatchPlanner.plan(planned, views, item -> stock.getOrDefault(item, 0), planDepth());
        for (Map.Entry<String, Integer> entry : plan.demand().entrySet())
            byId.get(entry.getKey()).dispatch(entry.getValue());

        boolean changed = false;
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            DispatchPlanner.Result<Item> result = plan.results().get(i);
            DispatchGoal goal = goals.get(i);
            GoalStatus status = goal.isEmpty() ? GoalStatus.NONE
                : goal.isFluid() ? fluidStatus(goal, summary)
                : new GoalStatus(result.kind(), result.stock(), result.ports(),
                    result.missing() == null ? ItemStack.EMPTY : new ItemStack(result.missing()));
            if (!status.same(statuses.get(i))) {
                statuses.set(i, status);
                changed = true;
            }
        }
        if (changed)
            sendData();
    }

    /** A fluid goal: buckets of its fluid in the network's canisters against the target. */
    private static GoalStatus fluidStatus(DispatchGoal goal, InventorySummary summary) {
        int buckets = CanisterStock.buckets(CanisterStock.amountOf(summary, CanisterItem.contents(goal.stack())));
        return new GoalStatus(buckets >= goal.target() ? Kind.SATISFIED : Kind.LOW, buckets, 0, ItemStack.EMPTY);
    }

    /** A Production Port as the planner sees it. */
    private static final class PortView implements DispatchPlanner.PortInfo<Item> {

        private final ProductionPortBlockEntity port;
        private final ProductionRecipes.Candidate recipe;
        private final List<DispatchPlanner.Need<Item>> needs = new ArrayList<>();

        PortView(ProductionPortBlockEntity port) {
            this.port = port;
            this.recipe = port.recipe();
            if (recipe != null)
                for (ProductionRecipes.Need need : recipe.needs()) {
                    List<Item> options = new ArrayList<>();
                    Ingredient ingredient = need.ingredient();
                    for (ItemStack stack : ingredient.getItems())
                        if (!options.contains(stack.getItem()))
                            options.add(stack.getItem());
                    needs.add(new DispatchPlanner.Need<>(options, need.count()));
                }
        }

        @Override
        public String id() {
            return port.getBlockPos().toShortString();
        }

        @Override
        public Item product() {
            return port.product().getItem();
        }

        @Override
        public int outputPerCraft() {
            int total = 0;
            if (recipe != null)
                for (ItemStack output : recipe.outputs())
                    if (ItemStack.isSameItem(output, port.product()))
                        total += output.getCount();
            return Math.max(1, total);
        }

        @Override
        public int maxCrafts() {
            return port.batches();
        }

        @Override
        public int openOrders() {
            return port.openOrders();
        }

        @Override
        public boolean usable() {
            return recipe != null && !port.product().isEmpty() && port.receiveAddress() != null;
        }

        @Override
        public List<DispatchPlanner.Need<Item>> needs() {
            return needs;
        }
    }

    // --- saving ---

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
        ListTag list = new ListTag();
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            DispatchGoal goal = goals.get(i);
            GoalStatus status = statuses.get(i);
            CompoundTag entry = new CompoundTag();
            if (!goal.isEmpty())
                entry.put("Item", goal.stack().save(registries));
            entry.putInt("Target", goal.target());
            entry.putString("Kind", status.kind().name());
            entry.putInt("Stock", status.stock());
            entry.putInt("Ports", status.ports());
            if (!status.missing().isEmpty())
                entry.put("Missing", status.missing().save(registries));
            list.add(entry);
        }
        tag.put("Goals", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        ListTag list = tag.getList("Goals", Tag.TAG_COMPOUND);
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            if (i >= list.size()) {
                goals.set(i, DispatchGoal.EMPTY);
                statuses.set(i, GoalStatus.NONE);
                continue;
            }
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = entry.contains("Item") ? ItemStack.parseOptional(registries, entry.getCompound("Item")) : ItemStack.EMPTY;
            goals.set(i, new DispatchGoal(stack, entry.getInt("Target")));
            Kind kind;
            try {
                kind = Kind.valueOf(entry.getString("Kind"));
            } catch (IllegalArgumentException e) {
                kind = Kind.SATISFIED;
            }
            statuses.set(i, new GoalStatus(kind, entry.getInt("Stock"), entry.getInt("Ports"),
                ItemStack.parseOptional(registries, entry.getCompound("Missing"))));
        }
    }

    // --- goggles ---

    /** The line a goal shows on goggles and a Display Link: "Item 12 / 64 - status". */
    public static MutableComponent statusText(GoalStatus status) {
        return switch (status.kind()) {
            case SATISFIED -> Component.translatable("createevenmorerecipes.dispatch_core.status.satisfied");
            case PRODUCING -> Component.translatable("createevenmorerecipes.dispatch_core.status.producing", status.ports());
            case MISSING -> Component.translatable("createevenmorerecipes.dispatch_core.status.missing",
                status.missing().isEmpty() ? Component.literal("?") : status.missing().getHoverName());
            case NO_PORT -> Component.translatable("createevenmorerecipes.dispatch_core.status.no_port");
            case LOW -> Component.translatable("createevenmorerecipes.dispatch_core.status.low");
        };
    }

    private static ChatFormatting colour(Kind kind) {
        return switch (kind) {
            case SATISFIED -> ChatFormatting.GREEN;
            case PRODUCING -> ChatFormatting.AQUA;
            case MISSING -> ChatFormatting.GOLD;
            case NO_PORT -> ChatFormatting.RED;
            case LOW -> ChatFormatting.GOLD;
        };
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable(getBlockState().getBlock().getDescriptionId())));
        boolean any = false;
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            DispatchGoal goal = goals.get(i);
            if (goal.isEmpty())
                continue;
            any = true;
            GoalStatus status = statuses.get(i);
            tooltip.add(Component.literal("    ").append(goal.label().withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" " + status.stock() + " / " + goal.target()).withStyle(ChatFormatting.GRAY)));
            tooltip.add(Component.literal("      ").append(statusText(status).withStyle(colour(status.kind()))));
        }
        if (!any)
            tooltip.add(Component.literal("    ").append(
                Component.translatable("createevenmorerecipes.dispatch_core.no_goals").withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
