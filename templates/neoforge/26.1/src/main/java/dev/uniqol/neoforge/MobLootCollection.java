package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class MobLootCollection {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();

    private MobLootCollection() {
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player
                || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        boolean pouchHeld = player.getMainHandItem().is(ModItems.HUNTER_POUCH.get())
                || player.getOffhandItem().is(ModItems.HUNTER_POUCH.get());
        if (!FeaturePolicy.shouldCollectMobDrops(CONFIG.isEnabled(Feature.EARLY_AUTOMATION),
                true, pouchHeld, !event.getDrops().isEmpty())) {
            return;
        }

        for (ItemEntity drop : event.getDrops()) {
            ItemStack remaining = drop.getItem().copy();
            player.getInventory().add(remaining);
            if (remaining.isEmpty()) {
                drop.discard();
            } else {
                drop.setItem(remaining);
            }
        }
    }
}