package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Waypoint Post. A terminal that does not stop trolleys: it takes in only a trolley whose Route Card names it as the next
 * stop (every other trolley passes through, {@link #passThrough}) and at once sends that trolley on toward the stop after
 * it, never back the way it came. When the line cannot move the trolley yet it waits here and retries every
 * {@value LoadingStationBlockEntity#RETRY} ticks.
 */
public class WaypointPostBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private ItemStack held = ItemStack.EMPTY;
    private Direction cameFrom;
    private int cooldown;
    /** A wait condition on the post's stop (a minimum, in game time); the other conditions do not apply to a post. */
    private long waitUntil;
    private long passed;
    private int clientHolds;

    public WaypointPostBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStack heldTrolley() {
        return held;
    }

    public long passed() {
        return passed;
    }

    @Override
    protected boolean isTerminal() {
        return true;
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        return stack.getItem() instanceof TrolleyItem && held.isEmpty() && !isReserved() && routeCheck(stack) > 0 ? 1 : 0;
    }

    /** A trolley sent on from the post never turns round (the planner would otherwise allow every side at its source). */
    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        if (from == null && cameFrom != null)
            return 0b111111 & ~(1 << cameFrom.get3DDataValue());
        return super.exitMask(stack, from);
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        if (!held.isEmpty() || !(item.stack.getItem() instanceof TrolleyItem) || item.route.length == 0) {
            dropFlight(item);
            return;
        }
        cameFrom = Direction.from3DDataValue(item.route[item.route.length - 1]).getOpposite();
        held = item.stack.copy();
        RouteData.Stop reached = Routes.arrived(held, worldPosition);
        waitUntil = reached != null && reached.cond() == StopConditions.WAIT ? level.getGameTime() + reached.seconds() * 20L : 0;
        passed++;
        landed();
        if (!sendOn()) {
            cooldown = LoadingStationBlockEntity.RETRY;
            sendData();
        }
        setChanged();
    }

    private boolean sendOn() {
        if (level.getGameTime() < waitUntil)
            return false;
        if (!launchTrolley(held, destination -> true))
            return false;
        held = ItemStack.EMPTY;
        sendData();
        return true;
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (held.isEmpty() || --cooldown > 0)
            return;
        cooldown = LoadingStationBlockEntity.RETRY;
        if (sendOn())
            setChanged();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !held.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, held);
            held = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Passed", passed);
        if (waitUntil > 0)
            tag.putLong("WaitUntil", waitUntil);
        if (!held.isEmpty())
            tag.put("Held", held.save(registries));
        if (clientPacket)
            tag.putInt("Holds", held.isEmpty() ? 0 : 1);
        if (cameFrom != null)
            tag.putByte("From", (byte) cameFrom.get3DDataValue());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        passed = tag.getLong("Passed");
        waitUntil = tag.getLong("WaitUntil");
        held = tag.contains("Held") ? ItemStack.parseOptional(registries, tag.getCompound("Held")) : ItemStack.EMPTY;
        clientHolds = tag.getInt("Holds");
        cameFrom = tag.contains("From") ? Direction.from3DDataValue(tag.getByte("From")) : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.waypoint.passed", passed))
            .withStyle(ChatFormatting.GRAY));
        if (clientHolds > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.waypoint.waiting"))
                .withStyle(ChatFormatting.GOLD));
        return true;
    }
}
