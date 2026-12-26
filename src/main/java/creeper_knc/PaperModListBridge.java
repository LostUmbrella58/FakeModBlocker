package creeper_knc;

import com.destroystokyo.paper.event.player.PlayerConnectionCloseEvent;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.connection.PlayerConnection;
import io.papermc.paper.connection.PlayerGameConnection;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Paper 26.4+: Paper hands every serverbound custom payload, minecraft:mod_list included, to the
 * plugin messenger - in the configuration phase too, as a {@link PlayerConfigurationConnection}.
 * So no PacketEvents is needed there. Loaded reflectively, only when that API exists.
 */
public class PaperModListBridge implements PluginMessageListener, Listener {

    private final FakeModBlocker plugin;
    private final ModBlocker parent;
    private boolean registered;

    public PaperModListBridge(FakeModBlocker plugin, ModBlocker parent) {
        this.plugin = plugin;
        this.parent = parent;
    }

    public void init() {
        if (registered) {
            return;
        }
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, ModListCodec.CHANNEL, this);
        Bukkit.getPluginManager().registerEvents(this, plugin);
        registered = true;
    }

    public void shutdown() {
        if (!registered) {
            return;
        }
        try {
            Bukkit.getMessenger().unregisterIncomingPluginChannel(plugin, ModListCodec.CHANNEL, this);
        } catch (Throwable ignored) {
        }
        HandlerList.unregisterAll(this);
        registered = false;
    }

    /** Called for configuring and joined players alike; the Player overload below is redundant. */
    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull PlayerConnection connection, byte @NotNull [] message) {
        if (!ModListCodec.CHANNEL.equals(channel)) {
            return;
        }
        UUID uuid = null;
        if (connection instanceof PlayerConfigurationConnection config) {
            PlayerProfile profile = config.getProfile();
            uuid = profile == null ? null : profile.getId();
        } else if (connection instanceof PlayerGameConnection game) {
            uuid = game.getPlayer().getUniqueId();
        }
        if (uuid != null) {
            parent.recordModList(uuid, message);
        }
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        // Already handled through the PlayerConnection overload, which Paper calls first.
    }

    /** Covers clients that drop during configuration: they never fire PlayerQuitEvent. */
    @EventHandler
    public void onConnectionClose(PlayerConnectionCloseEvent event) {
        UUID uuid = event.getPlayerUniqueId();
        if (Bukkit.getPlayer(uuid) == null) {
            parent.forgetModList(uuid);
        }
    }
}
