package dev.uniqol.neoforge;

import dev.uniqol.core.FeaturePolicy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = NeoForgeUniqol.MOD_ID, value = Dist.CLIENT)
public final class ClientControlEvents {
    private static boolean autoShieldActive;
    private static boolean useKeyWasDown;

    private ClientControlEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null || minecraft.screen != null) {
            releaseAutoShield(minecraft);
            return;
        }

        Entity target = minecraft.hitResult instanceof EntityHitResult hit ? hit.getEntity() : null;
        boolean hostileTarget = target instanceof Enemy && target.isAlive();
        boolean targetInReach = target != null && player.distanceToSqr(target) <= 9.0;
        if (FeaturePolicy.shouldAutoAttack(UniqolConfig.AUTO_ATTACK.get(),
                ClientKeyMappings.AUTO_ATTACK.isDown() && !player.isSpectator(), hostileTarget,
                targetInReach, player.getAttackStrengthScale(0.0F) >= 1.0F)) {
            minecraft.gameMode.attack(player, target);
        }

        boolean hasShield = player.getMainHandItem().is(Items.SHIELD) || player.getOffhandItem().is(Items.SHIELD);
        boolean incomingThreat = UniqolConfig.AUTO_SHIELD.get()
                && ClientKeyMappings.AUTO_SHIELD.isDown() && hostileTarget && targetInReach;
        boolean alreadyUsingShield = !autoShieldActive && player.isUsingItem()
                && player.getUseItem().is(Items.SHIELD);
        boolean usingOtherItem = player.isUsingItem() && !player.getUseItem().is(Items.SHIELD);
        boolean shieldAssist = autoShieldActive
                ? incomingThreat && hasShield && !usingOtherItem
                : FeaturePolicy.shouldRaiseShield(incomingThreat, hasShield, hostileTarget,
                        alreadyUsingShield, usingOtherItem);
        if (shieldAssist) {
            if (!autoShieldActive) {
                useKeyWasDown = minecraft.options.keyUse.isDown();
                autoShieldActive = true;
            }
            if (!useKeyWasDown) {
                minecraft.options.keyUse.setDown(true);
            }
        } else {
            releaseAutoShield(minecraft);
        }
    }

    private static void releaseAutoShield(Minecraft minecraft) {
        if (autoShieldActive && !useKeyWasDown) {
            minecraft.options.keyUse.setDown(false);
        }
        autoShieldActive = false;
        useKeyWasDown = false;
    }
}