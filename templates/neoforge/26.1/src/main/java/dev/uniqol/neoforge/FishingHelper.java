package dev.uniqol.neoforge;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class FishingHelper {
    private static final EntityDataAccessor<Boolean> DATA_BITING = findBitingData();
    private static final Set<UUID> ALERTED_PLAYERS = new HashSet<>();

    private FishingHelper() {
    }

    public static void onItemFished(ItemFishedEvent event) {
        Player player = event.getEntity();
        if (!UniqolConfig.FISHING_HELPER_ENABLED.get()
                || !player.getMainHandItem().is(ModItems.FISHING_HELPER.get())
                && !player.getOffhandItem().is(ModItems.FISHING_HELPER.get())) {
            return;
        }

        int catches = event.getDrops().stream().mapToInt(ItemStack::getCount).sum();
        if (catches > 0) {
            player.sendSystemMessage(Component.translatable("message.uniqol.fishing_catch", catches));
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!UniqolConfig.FISHING_HELPER_ENABLED.get()) {
            ALERTED_PLAYERS.remove(player.getUUID());
            return;
        }
        FishingHook hook = player.fishing;
        if (hook == null || DATA_BITING == null || !hasHelper(player)) {
            ALERTED_PLAYERS.remove(player.getUUID());
            return;
        }

        boolean biting = hook.getEntityData().get(DATA_BITING);
        if (biting && ALERTED_PLAYERS.add(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("message.uniqol.fishing_bite"));
        } else if (!biting) {
            ALERTED_PLAYERS.remove(player.getUUID());
        }
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ALERTED_PLAYERS.remove(event.getEntity().getUUID());
    }

    private static boolean hasHelper(Player player) {
        return UniqolConfig.FISHING_HELPER_ENABLED.get()
                && (player.getMainHandItem().is(ModItems.FISHING_HELPER.get())
                || player.getOffhandItem().is(ModItems.FISHING_HELPER.get()));
    }

    @SuppressWarnings("unchecked")
    private static EntityDataAccessor<Boolean> findBitingData() {
        try {
            Field field = FishingHook.class.getDeclaredField("DATA_BITING");
            field.setAccessible(true);
            return (EntityDataAccessor<Boolean>) field.get(null);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }
}