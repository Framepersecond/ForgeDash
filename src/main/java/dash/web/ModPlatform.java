package dash.web;

import dash.FabricDash;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loader facts used by the shared M3 pages. This is the NeoForge flavour; FabricDash ships a Fabric flavour
 * with the same API so every page file stays identical between the two mods.
 */
public final class ModPlatform {

    private ModPlatform() {
    }

    /** One installed mod as the pages show it. {@code jar} may be empty for built-in mods. */
    public record ModEntry(String id, String name, String version, String authors, String description, String jar) {
    }

    public static String loaderName() {
        return "NeoForge";
    }

    /** Loader key used by the Modrinth update scan. */
    public static String loaderKey() {
        return "forge";
    }

    /** Console suggestion that reports server tick health on this loader. */
    public static String tpsCommand() {
        return "neoforge tps";
    }

    public static String productName() {
        return "ForgeDash";
    }

    /** Mod browser copy and Modrinth filters for this loader. */
    public static String browserLoaderLabel() {
        return "Forge/NeoForge";
    }

    public static String browserPlatforms() {
        return "Forge and NeoForge";
    }

    public static String browserPlaceholder() {
        return "JourneyMap, Simple Voice Chat, BlueMap…";
    }

    public static String browserFacets() {
        return "[[\"project_type:mod\"],[\"categories:neoforge\"]]";
    }

    public static String browserLoaders() {
        return "[\"neoforge\"]";
    }

    public static String minecraftVersion() {
        try {
            MinecraftServer server = FabricDash.getServer();
            return server == null ? "" : server.getServerVersion();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static List<ModEntry> mods() {
        List<ModEntry> out = new ArrayList<>();
        try {
            for (IModInfo mod : ModList.get().getMods()) {
                String authors = "";
                try {
                    authors = mod.getConfig().getConfigElement("authors").map(Object::toString).orElse("");
                } catch (Throwable ignored) {
                }
                String jar = "";
                try {
                    Path path = mod.getOwningFile().getFile().getFilePath();
                    jar = installedJar(path == null || path.getFileName() == null ? "" : path.getFileName().toString());
                } catch (Throwable ignored) {
                }
                out.add(new ModEntry(mod.getModId(), firstNonBlank(mod.getDisplayName(), mod.getModId()),
                        String.valueOf(mod.getVersion()), authors, mod.getDescription() == null ? "" : mod.getDescription().trim(), jar));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** Remote IP of a connected player ("Unknown" when the connection does not expose one). */
    public static String playerIp(net.minecraft.server.level.ServerPlayer player) {
        try {
            java.net.SocketAddress address = player.connection.getConnection().getRemoteAddress();
            return address == null ? "Unknown" : address.toString().replaceAll("^/", "").split(":")[0];
        } catch (Throwable ignored) {
            return "Unknown";
        }
    }

    /** File name when it is a jar inside the server's mods folder (the only files the panel may delete), else "". */
    private static String installedJar(String fileName) {
        if (fileName == null || !fileName.toLowerCase(java.util.Locale.ROOT).endsWith(".jar")) {
            return "";
        }
        try {
            java.io.File root = FabricDash.getServerRootDirectory();
            return root != null && new java.io.File(new java.io.File(root, "mods"), fileName).isFile() ? fileName : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : b == null ? "" : b;
    }
}
