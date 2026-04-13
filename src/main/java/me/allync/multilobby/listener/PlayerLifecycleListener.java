package me.allync.multilobby.listener;

import me.allync.multilobby.MultiLobbyPlugin;
import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.model.HubDefinition;
import me.allync.multilobby.service.HubService;
import me.allync.multilobby.service.SelectorService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class PlayerLifecycleListener implements Listener {

    private final MultiLobbyPlugin plugin;
    private final ConfigManager configManager;
    private final HubService hubService;
    private final SelectorService selectorService;

    public PlayerLifecycleListener(MultiLobbyPlugin plugin, ConfigManager configManager, HubService hubService, SelectorService selectorService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.hubService = hubService;
        this.selectorService = selectorService;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        player.getScheduler().runDelayed(this.plugin, task -> {
            if (!player.isOnline()) {
                return;
            }

            if (this.configManager.clearInventoryOnJoin()) {
                player.getInventory().clear();
            }

            if (this.configManager.clearArmorOnJoin()) {
                player.getInventory().setArmorContents(null);
            }

            if (this.configManager.assignOnJoin()) {
                this.hubService.routePlayerOnJoin(player);
            } else if (this.configManager.giveSelectorOnJoin()) {
                this.selectorService.giveOrRefreshSelector(player);
            }
        }, null, this.configManager.joinSetupDelayTicks());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.hubService.removePlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        HubDefinition hub = this.hubService.currentHub(event.getPlayer().getUniqueId());
        if (hub != null && hub.hasSpawn()) {
            event.setRespawnLocation(hub.spawn());
        }
    }
}
