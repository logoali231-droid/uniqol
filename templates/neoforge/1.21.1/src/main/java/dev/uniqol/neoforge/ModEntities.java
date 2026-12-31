package dev.uniqol.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, NeoForgeUniqol.MOD_ID);
    public static final Supplier<EntityType<OreMinerEntity>> ORE_MINER = ENTITY_TYPES.register("ore_miner",
            () -> EntityType.Builder.<OreMinerEntity>of(OreMinerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).updateInterval(3)
                    .build(ResourceLocation.fromNamespaceAndPath(NeoForgeUniqol.MOD_ID, "ore_miner").toString()));

    private ModEntities() {
    }
}