# Paper Server Implementation (`lethe:server_block_list`)

Back to [Server Protocol Overview](./Server.md).

## Wire Compatibility

`ByteBufCodecs.list(128)` expects a **VarInt** count followed by each UTF-8 string prefixed with a **VarInt** byte length (not `DataOutputStream#writeUTF`).

## Example

```java
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class LetheBlockListPlugin extends JavaPlugin implements Listener {
    private static final String CHANNEL = "lethe:server_block_list";
    private static final int MAX_ENTRIES = 128;
    private static final int MAX_STRING_BYTES = 64;

    private final List<String> blockedIds = List.of(
            "zoom.smoothCamera",
            "overlays.clearWater"
    );

    @Override
    public void onEnable() {
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        getServer().getScheduler().runTaskLater(this, () -> sendBlockList(player, blockedIds), 20L);
    }

    public void sendBlockList(Player player, List<String> ids) {
        if (!player.isOnline()) return;
        if (!player.getListeningPluginChannels().contains(CHANNEL)) return;

        List<String> clamped = ids.size() > MAX_ENTRIES ? ids.subList(0, MAX_ENTRIES) : ids;
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            writeVarInt(out, clamped.size());
            for (String id : clamped) {
                byte[] utf8 = id.getBytes(StandardCharsets.UTF_8);
                if (utf8.length > MAX_STRING_BYTES) {
                    throw new IllegalArgumentException("Blocked ID exceeds 64 UTF-8 bytes: " + id);
                }
                writeVarInt(out, utf8.length);
                out.write(utf8);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed encoding lethe:server_block_list payload", e);
        }

        player.sendPluginMessage(this, CHANNEL, out.toByteArray());
    }

    private static void writeVarInt(ByteArrayOutputStream out, int value) {
        while ((value & -128) != 0) {
            out.write((value & 127) | 128);
            value >>>= 7;
        }
        out.write(value);
    }
}
```

## Notes

- Checking `player.getListeningPluginChannels().contains(CHANNEL)` after a short delay avoids racing with the client's `minecraft:register` announcement on join.
- Disconnect cleanup is handled client-side in `BlockListPayload`.