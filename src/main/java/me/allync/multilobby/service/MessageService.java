package me.allync.multilobby.service;

import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class MessageService {

    private final ConfigManager configManager;

    public MessageService(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public void send(CommandSender sender, String path) {
        this.send(sender, path, Collections.emptyMap());
    }

    public void send(CommandSender sender, String path, Map<String, String> placeholders) {
        sender.sendMessage(this.prefixed(path, placeholders));
    }

    public void sendRaw(CommandSender sender, String path) {
        this.sendRaw(sender, path, Collections.emptyMap());
    }

    public void sendRaw(CommandSender sender, String path, Map<String, String> placeholders) {
        sender.sendMessage(this.component(path, placeholders));
    }

    public void sendList(CommandSender sender, String path) {
        this.sendList(sender, path, Collections.emptyMap());
    }

    public void sendList(CommandSender sender, String path, Map<String, String> placeholders) {
        for (String line : this.configManager.messages().getStringList(path)) {
            sender.sendMessage(TextUtil.parse(TextUtil.replace(line, placeholders)));
        }
    }

    public Component component(String path, Map<String, String> placeholders) {
        String raw = this.configManager.messages().getString(path, "");
        return TextUtil.parse(TextUtil.replace(raw, placeholders));
    }

    public Component prefixed(String path, Map<String, String> placeholders) {
        String prefix = this.configManager.messages().getString("prefix", "");
        String raw = this.configManager.messages().getString(path, "");
        return TextUtil.parse(TextUtil.replace(prefix + raw, placeholders));
    }

    public List<Component> components(List<String> lines, Map<String, String> placeholders) {
        return TextUtil.parseList(lines, placeholders);
    }
}
