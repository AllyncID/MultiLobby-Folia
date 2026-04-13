package me.allync.multilobby.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class TextUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private TextUtil() {
    }

    public static Component parse(String input) {
        return MINI_MESSAGE.deserialize(input == null ? "" : input);
    }

    public static List<Component> parseList(List<String> lines, Map<String, String> placeholders) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyList();
        }

        List<Component> components = new ArrayList<>(lines.size());
        for (String line : lines) {
            components.add(parse(replace(line, placeholders)));
        }
        return components;
    }

    public static String replace(String input, Map<String, String> placeholders) {
        if (input == null || placeholders == null || placeholders.isEmpty()) {
            return input == null ? "" : input;
        }

        String replaced = input;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            replaced = replaced.replace("<" + entry.getKey() + ">", entry.getValue());
        }
        return replaced;
    }
}
