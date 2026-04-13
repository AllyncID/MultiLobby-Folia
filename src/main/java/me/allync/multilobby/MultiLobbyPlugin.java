package me.allync.multilobby;

import me.allync.multilobby.command.MultiLobbyCommand;
import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.listener.MenuListener;
import me.allync.multilobby.listener.PlayerLifecycleListener;
import me.allync.multilobby.listener.SelectorListener;
import me.allync.multilobby.service.HubService;
import me.allync.multilobby.service.MenuService;
import me.allync.multilobby.service.MessageService;
import me.allync.multilobby.service.SelectorService;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class MultiLobbyPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        ConfigManager configManager = new ConfigManager(this);
        configManager.load();

        MessageService messageService = new MessageService(configManager);
        HubService hubService = new HubService(this, configManager, messageService);
        SelectorService selectorService = new SelectorService(this, configManager, messageService);
        MenuService menuService = new MenuService(this, configManager, hubService);

        selectorService.setHubService(hubService);
        hubService.setSelectorService(selectorService);

        this.getServer().getPluginManager().registerEvents(new PlayerLifecycleListener(this, configManager, hubService, selectorService), this);
        this.getServer().getPluginManager().registerEvents(new SelectorListener(configManager, selectorService, menuService), this);
        this.getServer().getPluginManager().registerEvents(new MenuListener(hubService), this);

        MultiLobbyCommand command = new MultiLobbyCommand(configManager, messageService, hubService, selectorService, menuService);
        PluginCommand pluginCommand = this.getCommand("multilobby");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }
    }
}
