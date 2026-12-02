package ubcr.distance;

import com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

final class DistanceListener implements Listener {

    private final JavaPlugin plugin;

    DistanceListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Sets the player's view and simulation distance from their client render distance. */
    static void apply(Player player) {
        int render = player.getClientViewDistance();
        // Always call the setters: the getters return the previous tick's value, and Paper ignores a no-op set.
        player.setViewDistance(DistanceRules.view(render));
        player.setSimulationDistance(DistanceRules.simulation(render));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        apply(event.getPlayer());
    }

    @EventHandler
    public void onClientOptionsChange(PlayerClientOptionsChangeEvent event) {
        // Fires before Paper stores the new render distance, so read it one tick later.
        if (event.hasViewDistanceChanged()) {
            applyNextTick(event.getPlayer());
        }
    }

    @EventHandler
    public void onChangedWorld(PlayerChangedWorldEvent event) {
        applyNextTick(event.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        applyNextTick(event.getPlayer());
    }

    private void applyNextTick(Player player) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                apply(player);
            }
        });
    }
}
