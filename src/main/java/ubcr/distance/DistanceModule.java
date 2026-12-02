package ubcr.distance;

import org.bukkit.entity.Player;
import ubcr.module.Module;
import ubcr.module.ModuleContext;

/**
 * Per-player view and simulation distance, taken from each player's own client render distance.
 * Without this module Paper loads the full server view distance around every player.
 */
public final class DistanceModule implements Module {

    @Override
    public String id() {
        return "distance";
    }

    @Override
    public void enable(ModuleContext context) {
        context.registerListener(new DistanceListener(context.plugin()));
        // Players who are already online (module enabled after startup, or /reload).
        for (Player player : context.plugin().getServer().getOnlinePlayers()) {
            DistanceListener.apply(player);
        }
    }

    @Override
    public void disable() {
        // Nothing to undo: the listener is unregistered by the plugin, and Paper keeps each player's last values.
    }
}
