package dev.uniqol.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = NeoForgeUniqol.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientKeyMappings {
    public static final KeyMapping AUTO_ATTACK = new KeyMapping(
            "key.uniqol.auto_attack", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.misc");
    public static final KeyMapping AUTO_SHIELD = new KeyMapping(
            "key.uniqol.auto_shield", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.misc");

    private ClientKeyMappings() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(AUTO_ATTACK);
        event.register(AUTO_SHIELD);
    }
}