package dev.uniqol.neoforge;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class PortableStations {
    private PortableStations() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!UniqolConfig.PORTABLE_WORKBENCH_ENABLED.get()
                || !event.getItemStack().is(ModItems.PORTABLE_WORKBENCH.get())
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, opener) -> new CraftingMenu(containerId, inventory,
                        ContainerLevelAccess.NULL),
                Component.translatable("container.crafting")));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}