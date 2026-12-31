package dev.uniqol.neoforge;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class OreMinerWhistleItem extends Item {
    public OreMinerWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (!(context.getLevel() instanceof ServerLevel level) || player == null) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSpectator()) {
            return InteractionResult.FAIL;
        }
        if (player.isCrouching()) {
            return recallMiner(level, player);
        }
        return spawnMiner(level, player, context.getClickedPos().above());
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Player player = event.getEntity();
        if (!player.getItemInHand(event.getHand()).is(ModItems.ORE_MINER_WHISTLE.get())) {
            return;
        }
        InteractionResult result = player.isCrouching()
                ? recallMiner(level, player)
                : spawnMiner(level, player, player.blockPosition().relative(player.getDirection()));
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    private static InteractionResult spawnMiner(ServerLevel level, Player player, BlockPos spawnPos) {
        if (!UniqolConfig.ORE_MINER_ENABLED.get()
                || !player.mayBuild() || !level.mayInteract(player, spawnPos)
                || !level.hasChunkAt(spawnPos) || !level.getBlockState(spawnPos).isAir()
                || !level.getBlockState(spawnPos.above()).isAir()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.ore_miner_blocked"));
            return InteractionResult.FAIL;
        }
        if (!level.getEntitiesOfClass(OreMinerEntity.class, player.getBoundingBox().inflate(64.0D),
                miner -> miner.isOwnedBy(player.getUUID())).isEmpty()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.ore_miner_already_active"));
            return InteractionResult.FAIL;
        }

        int pickaxeSlot = findPickaxeSlot(player);
        if (pickaxeSlot < 0) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.ore_miner_needs_pickaxe"));
            return InteractionResult.FAIL;
        }

        OreMinerEntity miner = ModEntities.ORE_MINER.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (miner == null) {
            return InteractionResult.FAIL;
        }
        miner.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        if (!level.noCollision(miner)) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.ore_miner_blocked"));
            return InteractionResult.FAIL;
        }

        ItemStack pickaxe = player.getAbilities().instabuild
                ? player.getInventory().getItem(pickaxeSlot).copy()
                : player.getInventory().removeItem(pickaxeSlot, 1);
        miner.setOwner(player.getUUID());
        miner.setDeploymentAnchor(spawnPos);
        miner.setItemSlot(EquipmentSlot.MAINHAND, pickaxe);
        miner.setPersistenceRequired();
        if (!level.addFreshEntity(miner)) {
            if (!player.getAbilities().instabuild) {
                returnPickaxe(player, pickaxe);
            }
            return InteractionResult.FAIL;
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                "message.uniqol.ore_miner_spawned"));
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult recallMiner(ServerLevel level, Player player) {
        OreMinerEntity miner = level.getEntitiesOfClass(OreMinerEntity.class,
                        player.getBoundingBox().inflate(64.0D), candidate -> candidate.isOwnedBy(player.getUUID()))
                .stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (miner == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.ore_miner_none_nearby"));
            return InteractionResult.FAIL;
        }
        ItemStack pickaxe = miner.takePickaxe();
        miner.discard();
        if (!player.getAbilities().instabuild) {
            returnPickaxe(player, pickaxe);
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                "message.uniqol.ore_miner_recalled"));
        return InteractionResult.SUCCESS;
    }

    private static int findPickaxeSlot(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(ItemTags.PICKAXES)) {
                return slot;
            }
        }
        return -1;
    }

    private static void returnPickaxe(Player player, ItemStack pickaxe) {
        if (pickaxe.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(pickaxe)) {
            player.drop(pickaxe, false);
        }
    }
}