package me.allync.multilobby.listener;

import me.allync.multilobby.gui.HubMenuHolder;
import me.allync.multilobby.model.MoveResult;
import me.allync.multilobby.service.HubService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class MenuListener implements Listener {

    private final HubService hubService;

    public MenuListener(HubService hubService) {
        this.hubService = hubService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof HubMenuHolder holder)) {
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        String hubId = holder.getHubId(event.getRawSlot());
        if (hubId == null) {
            return;
        }

        MoveResult result = this.hubService.movePlayer(player, hubId, false);
        if (result.type() == MoveResult.Type.SUCCESS || result.type() == MoveResult.Type.ALREADY_ASSIGNED) {
            player.closeInventory();
        }
    }
}
