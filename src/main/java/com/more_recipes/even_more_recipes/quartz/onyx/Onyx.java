package com.more_recipes.even_more_recipes.quartz.onyx;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Quartz stage Q12, Onyx: Sound Dampener (client side, blocks sounds near it to 10%), Onyx Ward (no natural hostile
 * spawns within 16 blocks) and the Null Field Generator (explosions within 24 blocks break nothing). Guide:
 * {@code guide/systems/quartz.md}.
 */
public final class Onyx {

    /** Loaded Sound Dampeners (logical client only). */
    public static final PosRegistry DAMPENERS = new PosRegistry();
    /** Loaded Onyx Wards (server only). */
    public static final PosRegistry WARDS = new PosRegistry();
    /** Null Field Generators that are turning fast enough (server only). */
    public static final PosRegistry NULL_FIELDS = new PosRegistry();

    public static final Machine<MarkerBlock, MarkerBlockEntity> SOUND_DAMPENER = WorkshopMachines.register("sound_dampener",
        props -> new MarkerBlock(props, () -> Onyx.SOUND_DAMPENER.type().get()),
        (type, pos, state) -> new MarkerBlockEntity(type, pos, state, DAMPENERS, true),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.5f, 3f).sound(SoundType.WOOL));

    public static final Machine<MarkerBlock, MarkerBlockEntity> ONYX_WARD = WorkshopMachines.register("onyx_ward",
        props -> new MarkerBlock(props, () -> Onyx.ONYX_WARD.type().get()),
        (type, pos, state) -> new MarkerBlockEntity(type, pos, state, WARDS, false),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3f, 6f).sound(SoundType.POLISHED_DEEPSLATE));

    public static final Machine<NullFieldGeneratorBlock, NullFieldGeneratorBlockEntity> NULL_FIELD_GENERATOR =
        WorkshopMachines.register("null_field_generator", NullFieldGeneratorBlock::new, NullFieldGeneratorBlockEntity::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.5f, 6f).sound(SoundType.NETHERITE_BLOCK)
                .noOcclusion());

    private Onyx() {}

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 32 SU per RPM for the Null Field Generator. */
    public static void commonSetup() {
        WorkshopMachines.stress(NULL_FIELD_GENERATOR.block(), NullFieldGeneratorBlockEntity.STRESS_IMPACT, false);
    }

    public static List<ItemStack> tabItems() {
        return List.of(SOUND_DAMPENER.stack(), ONYX_WARD.stack(), NULL_FIELD_GENERATOR.stack());
    }
}
