package com.frank1o3.heliumredux.config;

import com.frank1o3.franklylib.config.ConfigEntry;
import com.frank1o3.franklylib.config.FranklyConfigHolder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class ServerConfig {
    private static final Path PATH =
            FabricLoader.getInstance().getConfigDir().resolve("heliumredux-server.json");
    private static volatile FranklyConfigHolder<ServerConfig> holder;

    @ConfigEntry(comment = "Log server tick diagnostics every 30 seconds")
    public boolean tickDiagnostics = true;

    @ConfigEntry(comment = "Skip push/collision checks for marker armor stands")
    public boolean markerArmorStandPushCulling = true;


    public ServerConfig() {
    }

    public static void initialize() {
        holder();
    }

    public static ServerConfig get() {
        return holder().get();
    }

    public static void save() {
        holder().save();
    }

    public static synchronized void close() {
        FranklyConfigHolder<ServerConfig> current = holder;
        if (current != null) {
            current.flushAndClose();
            holder = null;
        }
    }

    private static FranklyConfigHolder<ServerConfig> holder() {
        FranklyConfigHolder<ServerConfig> current = holder;
        if (current == null) {
            synchronized (ServerConfig.class) {
                current = holder;
                if (current == null) {
                    current = FranklyConfigHolder.builder(ServerConfig.class, ServerConfig::new)
                            .path(PATH)
                            .autosaveTicks(0)
                            .staleCheckTicks(0)
                            .build();
                    holder = current;
                }
            }
        }
        return current;
    }
}
