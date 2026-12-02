package ubcr;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import ubcr.distance.DistanceModule;
import ubcr.module.Module;
import ubcr.module.ModuleContext;

public final class UBCRPlugin extends JavaPlugin {

    /**
     * Every module of the plugin. To add a feature, add one line here (and its defaults to config.yml).
     * Modules are enabled in this order and disabled in reverse order.
     */
    private final List<Module> modules = List.of(
        new DistanceModule()
    );

    private final List<Active> active = new ArrayList<>();

    private record Active(Module module, ModuleContext context) {
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadConfig();
        addMissingDefaults();

        for (Module module : modules) {
            String path = "modules." + module.id() + ".enabled";
            if (!getConfig().getBoolean(path, false)) {
                getLogger().info("[" + module.id() + "] disabled in config.yml");
                continue;
            }
            ModuleContext context = new ModuleContext(this, module.id());
            try {
                module.enable(context);
                active.add(new Active(module, context));
                context.info("enabled");
            } catch (RuntimeException | LinkageError e) {
                getLogger().severe("[" + module.id() + "] failed to enable, skipping it: " + e);
                e.printStackTrace();
                context.close();
            }
        }
    }

    @Override
    public void onDisable() {
        for (int i = active.size() - 1; i >= 0; i--) {
            Active entry = active.get(i);
            try {
                entry.module().disable();
            } catch (RuntimeException e) {
                getLogger().severe("[" + entry.module().id() + "] failed to disable cleanly: " + e);
            } finally {
                entry.context().close();
            }
        }
        active.clear();
    }

    /**
     * Copies keys that exist in the bundled config.yml but not in the server's config.yml.
     * Values the user already set are never changed. The file is only rewritten when something was missing.
     */
    private void addMissingDefaults() {
        YamlConfiguration defaults = new YamlConfiguration();
        try (Reader reader = getTextResource("config.yml")) {
            if (reader == null) {
                return;
            }
            defaults.load(reader);
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException e) {
            getLogger().warning("Could not read the bundled config.yml defaults: " + e);
            return;
        }

        FileConfiguration config = getConfig();
        boolean changed = false;
        for (String key : defaults.getKeys(true)) {
            if (config.contains(key, true)) {
                continue;
            }
            if (defaults.isConfigurationSection(key)) {
                config.createSection(key);
            } else {
                config.set(key, defaults.get(key));
            }
            config.setComments(key, defaults.getComments(key));
            config.setInlineComments(key, defaults.getInlineComments(key));
            changed = true;
        }
        if (changed) {
            saveConfig();
        }
    }
}
