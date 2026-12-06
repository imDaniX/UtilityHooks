package me.imdanix.utilityhooks.papi;

import me.clip.placeholderapi.PlaceholderAPI;
import me.imdanix.utilityhooks.Reloadable;
import me.imdanix.utilityhooks.UtilityHooksPaper;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class StoredExpansion extends ExpansionBase implements Reloadable {
    private static final Function<OfflinePlayer, String> EMPTY = _ -> null;

    private Map<String, Function<OfflinePlayer, String>> storage = new HashMap<>();

    @Override
    public void reload(UtilityHooksPaper plugin) {
        var config = plugin.getConfig().getConfigurationSection("papi.stored");
        if (config == null) return;
        Map<String, Function<OfflinePlayer, String>> storage = new HashMap<>();
        for (var key : config.getKeys(false)) {
            String value = config.getString(key, "");
            if (value.indexOf('%') != -1) {
                storage.put(key, player -> PlaceholderAPI.setPlaceholders(player, value));
            } else {
                storage.put(key, _ -> value);
            }
        }
        this.storage = storage;
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, @NotNull String params) {
        return storage.getOrDefault(params, EMPTY).apply(player);
    }

    @Override
    public @NotNull String getIdentifier() {
        return "stored";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }
}
