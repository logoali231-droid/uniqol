package dev.uniqol.neoforge;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES =
            DeferredRegister.createEntities(NeoForgeUniqol.MOD_ID);
    public static final DeferredHolder<EntityType<?>, EntityType<OreMinerEntity>> ORE_MINER =
            ENTITY_TYPES.registerEntityType("ore_miner", OreMinerEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.6F, 1.95F).clientTrackingRange(8).updateInterval(3));

    private ModEntities() {
    }
}