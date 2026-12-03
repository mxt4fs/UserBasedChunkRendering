package ubcr;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class UBCRPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new DistanceListener(this), this);
        for (Player player : getServer().getOnlinePlayers()) {
            DistanceListener.apply(player);
        }
    }
}
