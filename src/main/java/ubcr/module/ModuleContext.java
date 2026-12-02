package ubcr.module;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * What a module gets from the plugin: its own config section, a log prefix, and tracked registration of
 * listeners and commands. One context exists per enabled module.
 */
public final class ModuleContext {

    private final JavaPlugin plugin;
    private final String id;
    private final String prefix;
    private final List<Listener> listeners = new ArrayList<>();

    public ModuleContext(JavaPlugin plugin, String id) {
        this.plugin = plugin;
        this.id = id;
        this.prefix = "[" + id + "] ";
    }

    public JavaPlugin plugin() {
        return plugin;
    }

    /** This module's config section ({@code modules.<id>}). Never null; empty if the section is missing. */
    public ConfigurationSection config() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("modules." + id);
        return section != null ? section : plugin.getConfig().createSection("modules." + id);
    }

    public void info(String message) {
        plugin.getLogger().info(prefix + message);
    }

    public void warn(String message) {
        plugin.getLogger().warning(prefix + message);
    }

    /** Registers a listener for this module. It is unregistered when the module is disabled. */
    public void registerListener(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        listeners.add(listener);
    }

    /**
     * Registers Brigadier commands for this module through {@link LifecycleEvents#COMMANDS}.
     * No plugin.yml entry is needed. Only enabled modules call this, so a disabled module registers nothing.
     * Call it from {@link Module#enable(ModuleContext)}.
     */
    public void registerCommands(Consumer<Commands> registration) {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
            event -> registration.accept(event.registrar()));
    }

    /** Unregisters everything this module registered. Called by the plugin after {@link Module#disable()}. */
    public void close() {
        for (Listener listener : listeners) {
            HandlerList.unregisterAll(listener);
        }
        listeners.clear();
    }
}
