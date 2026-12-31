package dev.uniqol.neoforge;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = NeoForgeUniqol.MOD_ID, value = Dist.CLIENT)
public final class OreMinerRenderer {
    private OreMinerRenderer() {
    }

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        EntityRendererProvider rendererProvider = ZombieRenderer::new;
        event.registerEntityRenderer(ModEntities.ORE_MINER.get(), rendererProvider);
    }
}