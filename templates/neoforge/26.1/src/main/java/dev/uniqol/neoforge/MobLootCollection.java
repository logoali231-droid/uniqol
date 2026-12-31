package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class MobLootCollection {
    private static final Map<UUID, GlobalPos> CONTAINER_TARGETS = new HashMap<>();

    private MobLootCollection() {
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (!UniqolConfig.HUNTER_POUCH_ENABLED.get()
                || event.getEntity() instanceof Player
                || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ItemStack pouch = pouchHeldBy(player);
        if (pouch.isEmpty() || event.getDrops().isEmpty()
                || !FeaturePolicy.shouldCollectMobDrops(
                        FeatureConfig.defaults().isEnabled(Feature.EARLY_AUTOMATION),
                        true, true, true)) {
            return;
        }

        for (ItemEntity drop : event.getDrops()) {
            ItemStack remaining = drop.getItem().copy();
            if (!isAllowed(remaining)) {
                continue;
            }
            player.getInventory().add(remaining);
            if (!remaining.isEmpty()) {
                insertIntoLinkedContainer(player, remaining);
            }
            if (remaining.isEmpty()) {
                drop.discard();
            } else {
                drop.setItem(remaining);
            }
        }
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!UniqolConfig.HUNTER_POUCH_ENABLED.get()
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Player player = event.getEntity();
        BlockPos pos = event.getPos().immutable();
        if (!player.isShiftKeyDown() || pouchHeldBy(player).isEmpty()
                || itemHandlerAt(level, pos) == null
                || !player.mayBuild() || !level.mayInteract(player, pos)) {
            return;
        }

        CONTAINER_TARGETS.put(player.getUUID(), GlobalPos.of(level.dimension(), pos));
        player.sendSystemMessage(Component.translatable("message.uniqol.pouch_linked"));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CONTAINER_TARGETS.remove(event.getEntity().getUUID());
        FieldGuide.clearPlayer(event.getEntity().getUUID());
        CropPreferences.clear(event.getEntity().getUUID());
        SurvivalHelpers.clearPlayer(event.getEntity().getUUID());
    }

    private static ItemStack pouchHeldBy(Player player) {
        if (player.getMainHandItem().is(ModItems.HUNTER_POUCH.get())) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().is(ModItems.HUNTER_POUCH.get())) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    private static boolean isAllowed(ItemStack stack) {
        return UniqolConfig.POUCH_FILTER.get().isEmpty()
                || CompatFilters.matchesItem(UniqolConfig.POUCH_FILTER.get(), stack);
    }

    private static void insertIntoLinkedContainer(ServerPlayer player, ItemStack remaining) {
        GlobalPos target = CONTAINER_TARGETS.get(player.getUUID());
        ServerLevel level = (ServerLevel) player.level();
        if (target == null || !target.dimension().equals(level.dimension())
                || !level.hasChunkAt(target.pos()) || !player.mayBuild()
                || !level.mayInteract(player, target.pos())) {
            return;
        }

        double x = target.pos().getX() + 0.5;
        double y = target.pos().getY() + 0.5;
        double z = target.pos().getZ() + 0.5;
        int range = UniqolConfig.LINKED_CONTAINER_RANGE.get();
        if (player.distanceToSqr(x, y, z) > (double) range * range) {
            return;
        }

        ResourceHandler<ItemResource> handler = itemHandlerAt(level, target.pos());
        if (handler == null) {
            return;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(ItemResource.of(remaining), remaining.getCount(), transaction);
            if (inserted > 0) {
                transaction.commit();
                remaining.shrink(inserted);
            }
        }
    }

    private static ResourceHandler<ItemResource> itemHandlerAt(ServerLevel level, BlockPos pos) {
        return level.getCapability(Capabilities.Item.BLOCK, pos, null);
    }
}