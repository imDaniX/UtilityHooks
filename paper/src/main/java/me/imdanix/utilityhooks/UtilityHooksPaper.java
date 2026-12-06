package me.imdanix.utilityhooks;

import me.imdanix.utilityhooks.papi.StoredExpansion;
import me.imdanix.utilityhooks.papi.cache.CacheExpansion;
import me.imdanix.utilityhooks.papi.format.LegacyFormatExpansion;
import me.imdanix.utilityhooks.papi.format.MiniMessageEscapeExpansion;
import me.imdanix.utilityhooks.papi.format.MiniMessageFormatExpansion;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class UtilityHooksPaper extends JavaPlugin {
    private final List<Hookable> hookables = new ArrayList<>();
    private final List<Reloadable> reloadables = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        PluginManager pluginManager = getServer().getPluginManager();
        List<Hookable> toHook = new ArrayList<>();
        if (pluginManager.isPluginEnabled("PlaceholderAPI")) {
            getLogger().fine("PlaceholderAPI found. Registering expansions.");
            toHook.addAll(Arrays.asList(
                    new CacheExpansion(),
                    new LegacyFormatExpansion(),
                    new MiniMessageFormatExpansion(),
                    new MiniMessageEscapeExpansion(),
                    new StoredExpansion()
            ));
        }

        for (var hookable : toHook) {
            if (hookable.hook()) {
                hookables.add(hookable);
                if (hookable instanceof Reloadable reloadable) {
                    reloadables.add(reloadable);
                    reloadable.reload(this);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        var iterator = hookables.iterator();
        while (iterator.hasNext()) {
            iterator.next().unhook();
            iterator.remove();
        }
    }

    @Override
    public boolean onCommand(
            @NonNull CommandSender sender,
            @NonNull Command command,
            @NonNull String label,
            String[] args
    ) {
        if (args.length == 1 && args[0].equals("reload")) {
            reloadConfig();
            for (Reloadable reloadable : reloadables) {
                reloadable.reload(this);
            }
        }
        return true;
    }
}
