package com.more_recipes.even_more_recipes.workshop.sensor;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.more_recipes.even_more_recipes.industry5.RotorHost;
import com.more_recipes.even_more_recipes.skywar.SkyWar;

/** What a table sensor ({@code tools/tables/sensors_table.py}) reads from the block in front of it or its surroundings, as 0 to 15. */
public enum SensorReading {

    /** The redstone signal coming out of the block in front. */
    SIGNAL {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.getSignal(at, towards);
        }
    },
    /** How full its fluid tanks are; at least 1 when there is any fluid. */
    FLUID {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            IFluidHandler tanks = level.getCapability(Capabilities.FluidHandler.BLOCK, at, towards.getOpposite());
            if (tanks == null)
                return 0;
            long amount = 0;
            long capacity = 0;
            for (int i = 0; i < tanks.getTanks(); i++) {
                amount += tanks.getFluidInTank(i).getAmount();
                capacity += tanks.getTankCapacity(i);
            }
            return scale(amount, capacity);
        }
    },
    /** How full its inventory is; at least 1 when there is any item. */
    ITEMS {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, at, towards.getOpposite());
            return items == null ? 0 : ItemHandlerHelper.calcRedstoneFromInventory(items);
        }
    },
    /** Its speed: 15 at 256 RPM. */
    SPEED {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.getBlockEntity(at) instanceof KineticBlockEntity be ? scale((long) Math.abs(be.getSpeed()), 256) : 0;
        }
    },
    /** How much of its network's stress capacity is used; 15 when overstressed. */
    STRESS {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            if (!(level.getBlockEntity(at) instanceof KineticBlockEntity be) || !be.hasNetwork())
                return 0;
            if (be.isOverStressed())
                return 15;
            KineticNetwork network = be.getOrCreateNetwork();
            return scale((long) network.calculateStress(), (long) network.calculateCapacity());
        }
    },
    /** A burner: 5 heated, 10 superheated, 15 Ultra-heated. */
    HEAT {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            AutoclaveHeat heat = AutoclaveHeat.of(level.getBlockState(at));
            return heat.ultra() ? 15 : heat.satisfies(HeatCondition.SUPERHEATED) ? 10 : heat.satisfies(HeatCondition.HEATED) ? 5 : 0;
        }
    },
    /** A Cold Plate: 4 chilled, 8 frozen, 12 cryogenic, 15 absolute. */
    COLD {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return Math.min(15, ColdLevel.of(level.getBlockState(at)).ordinal() * 4);
        }
    },
    /** 15 while the Workshop machine in front runs. */
    RUNNING {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.getBlockEntity(at) instanceof WorkshopMachineBlockEntity<?> be && be.state() == WorkshopMachineBlockEntity.State.RUNNING
                ? 15 : 0;
        }
    },
    /** The light in front of it. */
    LIGHT {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.getMaxLocalRawBrightness(at);
        }
    },
    /** Players within the range. */
    PLAYERS {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return count(level, self, range, Player.class, player -> !player.isSpectator());
        }
    },
    /** Hostile mobs within the range. */
    MONSTERS {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return count(level, self, range, Mob.class, mob -> mob instanceof Enemy);
        }
    },
    /** Flyers within the range. */
    FLYERS {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return count(level, self, range, Mob.class, mob -> mob.getType().is(SkyWar.FLYERS) && mob instanceof Enemy);
        }
    },
    /** Items lying on the ground within the range. */
    DROPPED_ITEMS {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return count(level, self, range, ItemEntity.class, item -> true);
        }
    },
    /** The time of day in sixteenths: 0 at sunrise, 4 at noon, 8 at sunset, 12 at midnight (24000 ticks a day). */
    TIME {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return (int) (level.getDayTime() % 24000 * 16 / 24000);
        }
    },
    /** 7 in rain, 15 in a thunderstorm. */
    YIELD {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.getBlockEntity(at) instanceof SifterBlockEntity sifter ? Math.min(15, sifter.nuggetsPerMinute()) : 0;
        }
    },
    /** The strongest Bad, Raid or Trial Omen of a player in range: 3 a level. */
    OMEN {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            int strongest = 0;
            for (Player player : OmenReadout.players(level, self, range))
                strongest = Math.max(strongest, OmenReadout.level(player));
            return Math.min(15, strongest * 3);
        }
    },
    /** While a raid runs here: 1 before the first wave, then 2 a wave. */
    RAID {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            Raid raid = OmenReadout.raid(level, self);
            return raid == null ? 0 : Math.min(15, 1 + raid.getGroupsSpawned() * 2);
        }
    },
    VIBRATION {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.getBlockEntity(at) instanceof RotorHost host && host.takesRotor() ? host.rotor().vibration() : 0;
        }
    },
    WEATHER {
        @Override
        int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
            return level.isThundering() ? 15 : level.isRaining() ? 7 : 0;
        }
    };

    /** {@code at} is the block in front, {@code towards} the direction the sensor looks in, {@code range} in blocks. */
    /** For the wall panels of {@code measuring/kit}. */
    public final int value(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range) {
        return read(level, self, at, towards, range);
    }

    abstract int read(ServerLevel level, BlockPos self, BlockPos at, Direction towards, int range);

    private static int scale(long value, long most) {
        return value <= 0 || most <= 0 ? 0 : (int) Math.min(15, 1 + value * 14 / most);
    }

    private static <T extends Entity> int count(ServerLevel level, BlockPos self, int range, Class<T> type, Predicate<T> wanted) {
        Vec3 centre = SableCompat.toGlobal(level, self, Vec3.atCenterOf(self));
        return Math.min(15, level.getEntitiesOfClass(type, AABB.ofSize(centre, 1, 1, 1).inflate(range), wanted).size());
    }
}
