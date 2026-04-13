package me.allync.multilobby.command;

import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.model.HubDefinition;
import me.allync.multilobby.model.MoveResult;
import me.allync.multilobby.service.HubService;
import me.allync.multilobby.service.MenuService;
import me.allync.multilobby.service.MessageService;
import me.allync.multilobby.service.SelectorService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MultiLobbyCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager configManager;
    private final MessageService messageService;
    private final HubService hubService;
    private final SelectorService selectorService;
    private final MenuService menuService;

    public MultiLobbyCommand(ConfigManager configManager, MessageService messageService, HubService hubService, SelectorService selectorService, MenuService menuService) {
        this.configManager = configManager;
        this.messageService = messageService;
        this.hubService = hubService;
        this.selectorService = selectorService;
        this.menuService = menuService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            this.messageService.sendList(sender, "commands.help");
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        return switch (subcommand) {
            case "reload" -> this.handleReload(sender);
            case "menu" -> this.handleMenu(sender, args);
            case "selector" -> this.handleSelector(sender, args);
            case "setspawn" -> this.handleSetSpawn(sender, args);
            case "move" -> this.handleMove(sender, args);
            case "status" -> this.handleStatus(sender);
            default -> {
                this.messageService.sendList(sender, "commands.help");
                yield true;
            }
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return this.filter(List.of("reload", "menu", "selector", "setspawn", "move", "status"), args[0]);
        }

        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "menu", "selector", "move" -> this.filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
                case "setspawn" -> this.filter(new ArrayList<>(this.configManager.hubs().keySet()), args[1]);
                default -> Collections.emptyList();
            };
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("move")) {
            return this.filter(new ArrayList<>(this.configManager.hubs().keySet()), args[2]);
        }

        return Collections.emptyList();
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("multilobby.reload")) {
            this.messageService.send(sender, "general.no-permission");
            return true;
        }

        this.configManager.reload();
        this.hubService.reloadState();
        this.messageService.send(sender, "commands.reloaded");
        return true;
    }

    private boolean handleMenu(CommandSender sender, String[] args) {
        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission("multilobby.menu.others")) {
                this.messageService.send(sender, "general.no-permission");
                return true;
            }

            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                this.messageService.send(sender, "general.player-not-found");
                return true;
            }

            this.menuService.openMenu(target);
            this.messageService.send(sender, "general.menu-opened-for", Map.of("player", target.getName()));
            return true;
        }

        if (!(sender instanceof Player player)) {
            this.messageService.send(sender, "general.player-only");
            return true;
        }

        if (!sender.hasPermission("multilobby.menu")) {
            this.messageService.send(sender, "general.no-permission");
            return true;
        }

        this.menuService.openMenu(player);
        return true;
    }

    private boolean handleSelector(CommandSender sender, String[] args) {
        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission("multilobby.selector.others")) {
                this.messageService.send(sender, "general.no-permission");
                return true;
            }

            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                this.messageService.send(sender, "general.player-not-found");
                return true;
            }
        } else {
            if (!(sender instanceof Player player)) {
                this.messageService.send(sender, "general.player-only");
                return true;
            }

            if (!sender.hasPermission("multilobby.selector")) {
                this.messageService.send(sender, "general.no-permission");
                return true;
            }

            target = player;
        }

        boolean success = this.selectorService.giveOrRefreshSelector(target);
        if (success) {
            this.messageService.send(sender, "general.selector-given");
        }
        return true;
    }

    private boolean handleSetSpawn(CommandSender sender, String[] args) {
        if (!sender.hasPermission("multilobby.setspawn")) {
            this.messageService.send(sender, "general.no-permission");
            return true;
        }

        if (!(sender instanceof Player player)) {
            this.messageService.send(sender, "general.player-only");
            return true;
        }

        if (args.length < 2) {
            this.messageService.sendList(sender, "commands.help");
            return true;
        }

        String hubId = args[1];
        HubDefinition hub = this.configManager.hub(hubId);
        if (hub == null) {
            this.messageService.send(sender, "general.invalid-hub", Map.of("hub", hubId));
            return true;
        }

        if (this.configManager.saveHubSpawn(hubId, player.getLocation())) {
            this.hubService.reloadState();
            this.messageService.send(sender, "commands.setspawn-saved", Map.of("hub", hub.displayName()));
        } else {
            this.messageService.send(sender, "general.spawn-not-configured", Map.of("hub", hub.displayName()));
        }
        return true;
    }

    private boolean handleMove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("multilobby.move")) {
            this.messageService.send(sender, "general.no-permission");
            return true;
        }

        if (args.length < 3) {
            this.messageService.sendList(sender, "commands.help");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            this.messageService.send(sender, "general.player-not-found");
            return true;
        }

        String hubId = args[2];
        MoveResult result = this.hubService.forceMove(target, hubId);
        if (result.type() == MoveResult.Type.INVALID_HUB) {
            this.messageService.send(sender, "general.invalid-hub", Map.of("hub", hubId));
            return true;
        }

        this.messageService.send(sender, "commands.moved-player", Map.of(
                "player", target.getName(),
                "hub", result.hub().displayName()
        ));
        return true;
    }

    private boolean handleStatus(CommandSender sender) {
        if (!sender.hasPermission("multilobby.status")) {
            this.messageService.send(sender, "general.no-permission");
            return true;
        }

        this.messageService.sendRaw(sender, "commands.status-header");
        for (HubDefinition hub : this.configManager.enabledHubs()) {
            this.messageService.sendRaw(sender, "commands.status-line", Map.of(
                    "hub", hub.displayName(),
                    "online", String.valueOf(this.hubService.playerCount(hub.id())),
                    "max", String.valueOf(hub.maxPlayers())
            ));
        }
        return true;
    }

    private List<String> filter(List<String> values, String input) {
        String lowerInput = input.toLowerCase(Locale.ROOT);
        return values.stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lowerInput))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
