# Server Block List Protocol (`lethe:server_block_list`)

Lethe Client supports a clientbound plugin channel that lets participating servers disable specific client mods or individual mod options while a player is connected. Block lists are cleared automatically on disconnect.

## Platform Guides

- [Fabric Server Implementation](./FABRIC.md)
- [Paper Server Implementation](./PAPER.md)

## Channel & Wire Format

- **Channel ID:** `lethe:server_block_list`
- **Direction:** Clientbound (Play phase)
- **Codec:** VarInt-prefixed list (up to `128` entries) of VarInt byte-length-prefixed UTF-8 strings (up to `64` UTF-8 bytes per entry)

## ID Format

Entries match a mod's registered `id`, or `<modId>.<optionKey>` for granular option locks:

| Entry | Effect |
| :--- | :--- |
| `zoom` | Disables the entire `Zoom` mod |
| `zoom.scrollZoom` | Disables scroll-to-zoom while keeping `Zoom` active |
| `zoom.smoothCamera` | Disables cinematic camera while zooming |
| `overlays` | Disables `Overlays` |
| `overlays.clearWater` | Disables the water overlay toggle |

> Exact IDs depend on the mods registered in `ModManager`.

## Velocity Forwarding & Proxy Notes

If players connect through **Velocity**, backend servers cannot assume custom plugin messages reach the client unless the proxy registers and forwards `lethe:server_block_list`.

### Minimal Velocity Example (Java)

```java
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class LetheVelocityListener {
    public static final ChannelIdentifier LETHE_BLOCK_LIST =
            MinecraftChannelIdentifier.create("lethe", "server_block_list");

    private static final int MAX_ENTRIES = 128;
    private static final int MAX_STRING_BYTES = 64;

    private final ProxyServer server;
    private final List<String> blockedIds = List.of(
            "zoom.smoothCamera",
            "overlays.clearWater"
    );

    public LetheVelocityListener(ProxyServer server) {
        this.server = server;
        server.getChannelRegistrar().register(LETHE_BLOCK_LIST);
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();
        player.sendPluginMessage(LETHE_BLOCK_LIST, encodeBlockList(blockedIds));
    }

    private static byte[] encodeBlockList(List<String> ids) {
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

        return out.toByteArray();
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

### Proxy Checklist

- Register `lethe:server_block_list` in the proxy's channel registrar before sending or forwarding.
- If you send per-gamemode lists from backend Paper/Fabric servers instead of the proxy, re-send on server switch (`ServerConnectedEvent` / join) so players don't carry a previous lobby's restrictions.
- **Anti-cheat:** Client-side enforcement is a UX/fair-play contract, not a replacement for server-side validation.