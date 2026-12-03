package ubcr;

import com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

final class DistanceListener implements Listener {

    private static final int MIN_DISTANCE = 2;
    private static final int MAX_DISTANCE = 32;

    private final UBCRPlugin plugin;

    DistanceListener(UBCRPlugin plugin) {
        this.plugin = plugin;
    }

    static void apply(Player player) {
        int distance = Math.clamp(player.getClientViewDistance(), MIN_DISTANCE, MAX_DISTANCE);
        player.setViewDistance(distance);
        player.setSimulationDistance(distance);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        apply(event.getPlayer());
    }

    @EventHandler
    public void onClientOptionsChange(PlayerClientOptionsChangeEvent event) {
        // The event fires before Paper stores the new render distance, so read it one tick later.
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
