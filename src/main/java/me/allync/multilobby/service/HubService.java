package me.allync.multilobby.service;

import me.allync.multilobby.MultiLobbyPlugin;
import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.model.HubDefinition;
import me.allync.multilobby.model.HubSelectionDecision;
import me.allync.multilobby.model.MoveResult;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class HubService {

    private final MultiLobbyPlugin plugin;
    private final ConfigManager configManager;
    private final MessageService messageService;
    private SelectorService selectorService;
    private final Map<UUID, String> playerAssignments = new ConcurrentHashMap<>();
    private final Map<String, Set<UUID>> hubPlayers = new ConcurrentHashMap<>();
    private final AtomicInteger overflowCounter = new AtomicInteger();

    public HubService(MultiLobbyPlugin plugin, ConfigManager configManager, MessageService messageService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.messageService = messageService;
        this.reloadState();
    }

    public void setSelectorService(SelectorService selectorService) {
        this.selectorService = selectorService;
    }

    public void reloadState() {
        Set<String> validIds = new LinkedHashSet<>();
        for (HubDefinition hub : this.configManager.hubs().values()) {
            validIds.add(hub.id());
            this.hubPlayers.computeIfAbsent(hub.id(), ignored -> ConcurrentHashMap.newKeySet());
        }

        this.hubPlayers.keySet().removeIf(id -> !validIds.contains(id));
        this.playerAssignments.entrySet().removeIf(entry -> !validIds.contains(entry.getValue()));
        this.hubPlayers.values().forEach(players -> players.removeIf(uuid -> !this.playerAssignments.containsKey(uuid)));
    }

    public Collection<HubDefinition> enabledHubs() {
        return this.configManager.enabledHubs();
    }

    public HubDefinition currentHub(UUID playerId) {
        String hubId = this.playerAssignments.get(playerId);
        return hubId == null ? null : this.configManager.hub(hubId);
    }

    public String currentHubId(UUID playerId) {
        return this.playerAssignments.get(playerId);
    }

    public int playerCount(String hubId) {
        return this.hubPlayers.getOrDefault(hubId, Collections.emptySet()).size();
    }

    public boolean allHubsAtCapacity() {
        List<HubDefinition> validHubs = new ArrayList<>(this.configManager.validHubs());
        if (validHubs.isEmpty()) {
            return false;
        }

        for (HubDefinition hub : validHubs) {
            if (this.playerCount(hub.id()) < hub.maxPlayers()) {
                return false;
            }
        }

        return true;
    }

    public HubSelectionDecision selectHubForJoin() {
        List<HubDefinition> validHubs = new ArrayList<>(this.configManager.validHubs());
        if (validHubs.isEmpty()) {
            return null;
        }

        for (HubDefinition hub : validHubs) {
            if (this.playerCount(hub.id()) < hub.maxPlayers()) {
                return new HubSelectionDecision(hub, false);
            }
        }

        if (!this.configManager.allowOverflowWhenAllFull()) {
            return null;
        }

        int index = Math.floorMod(this.overflowCounter.getAndIncrement(), validHubs.size());
        return new HubSelectionDecision(validHubs.get(index), true);
    }

    public MoveResult routePlayerOnJoin(Player player) {
        HubSelectionDecision decision = this.selectHubForJoin();
        if (decision == null) {
            if (this.configManager.validHubs().isEmpty()) {
                this.messageService.send(player, "general.no-valid-hubs");
            } else {
                this.messageService.send(player, "hub.all-full-blocked");
            }
            return new MoveResult(MoveResult.Type.NO_VALID_HUBS, null, false);
        }

        MoveResult result = this.assignPlayer(player, decision.hub(), decision.overflow());
        if (result.type() == MoveResult.Type.SUCCESS && this.configManager.sendAutoJoinMessage()) {
            Map<String, String> placeholders = this.placeholders(decision.hub());
            if (decision.overflow()) {
                this.messageService.send(player, "join.assigned-overflow", placeholders);
            } else {
                this.messageService.send(player, "join.assigned-with-status", placeholders);
            }
        }
        return result;
    }

    public MoveResult movePlayer(Player player, String hubId, boolean bypassCapacity) {
        HubDefinition hub = this.configManager.hub(hubId);
        if (hub == null || !hub.enabled() || !hub.hasSpawn()) {
            return new MoveResult(MoveResult.Type.INVALID_HUB, hub, false);
        }

        HubDefinition currentHub = this.currentHub(player.getUniqueId());
        if (currentHub != null && currentHub.id().equalsIgnoreCase(hub.id())) {
            this.messageService.send(player, "hub.already-there", Map.of("hub", hub.displayName()));
            return new MoveResult(MoveResult.Type.ALREADY_ASSIGNED, hub, false);
        }

        boolean overflow = false;
        if (!bypassCapacity && this.playerCount(hub.id()) >= hub.maxPlayers()) {
            if (this.configManager.allowOverflowWhenAllFull() && this.allHubsAtCapacity()) {
                overflow = true;
            } else {
                this.messageService.send(player, "hub.full", Map.of("hub", hub.displayName()));
                return new MoveResult(MoveResult.Type.HUB_FULL, hub, false);
            }
        }

        MoveResult result = this.assignPlayer(player, hub, overflow);
        if (result.type() == MoveResult.Type.SUCCESS) {
            this.messageService.send(player, overflow ? "hub.switched-overflow" : "hub.switched", this.placeholders(hub));
        }
        return result;
    }

    public MoveResult forceMove(Player player, String hubId) {
        HubDefinition hub = this.configManager.hub(hubId);
        if (hub == null || !hub.enabled() || !hub.hasSpawn()) {
            return new MoveResult(MoveResult.Type.INVALID_HUB, hub, false);
        }

        MoveResult result = this.assignPlayer(player, hub, this.playerCount(hub.id()) >= hub.maxPlayers());
        if (result.type() == MoveResult.Type.SUCCESS) {
            this.messageService.send(player, result.overflow() ? "hub.switched-overflow" : "hub.switched", this.placeholders(hub));
        }
        return result;
    }

    public void removePlayer(UUID playerId) {
        String oldHubId = this.playerAssignments.remove(playerId);
        if (oldHubId == null) {
            return;
        }

        Set<UUID> players = this.hubPlayers.get(oldHubId);
        if (players != null) {
            players.remove(playerId);
        }
    }

    private MoveResult assignPlayer(Player player, HubDefinition hub, boolean overflow) {
        this.removePlayer(player.getUniqueId());
        this.playerAssignments.put(player.getUniqueId(), hub.id());
        this.hubPlayers.computeIfAbsent(hub.id(), ignored -> ConcurrentHashMap.newKeySet()).add(player.getUniqueId());
        this.scheduleTeleportAndSelector(player, hub);
        return new MoveResult(MoveResult.Type.SUCCESS, hub, overflow);
    }

    private void scheduleTeleportAndSelector(Player player, HubDefinition hub) {
        player.getScheduler().execute(this.plugin, () -> {
            player.teleportAsync(hub.spawn());
            if (this.selectorService != null && this.configManager.giveSelectorOnJoin()) {
                this.selectorService.giveOrRefreshSelector(player);
            }
        }, null, 1L);
    }

    private Map<String, String> placeholders(HubDefinition hub) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("hub", hub.displayName());
        placeholders.put("online", String.valueOf(this.playerCount(hub.id())));
        placeholders.put("max", String.valueOf(hub.maxPlayers()));
        return placeholders;
    }
}
