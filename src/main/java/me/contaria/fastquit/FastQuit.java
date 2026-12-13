package me.contaria.fastquit;

import com.mojang.logging.LogUtils;
import me.contaria.fastquit.mixin.LevelStorageSessionAccessor;
import me.contaria.fastquit.mixin.MinecraftAccessor;
import me.contaria.fastquit.mixin.MinecraftServerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Mod(value = FastQuit.MOD_ID, dist = Dist.CLIENT)
public final class FastQuit {

    public static final String MOD_ID = "fastquit";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String LOG_PREFIX = "[FastQuit] ";

    /**
     * Synchronized {@link Map} containing all currently saving {@link IntegratedServer}s,
     * mapped to {@link WorldInfo} with timing and deletion metadata.
     */
    public static final Map<IntegratedServer, WorldInfo> savingWorlds = Collections.synchronizedMap(new HashMap<>());

    /**
     * Stores {@link LevelStorageSource.LevelStorageAccess} instances used by FastQuit so they are
     * only closed when no other process is using them.
     */
    public static final List<LevelStorageSource.LevelStorageAccess> occupiedSessions = Collections.synchronizedList(new ArrayList<>());

    public FastQuit(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, FastQuitConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        log("Initialized (NeoForge)");
    }

    public static boolean hasWorldPlaytime() {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded("worldplaytime");
    }

    public static void log(String msg) {
        LOGGER.info(LOG_PREFIX + msg);
    }

    public static void warn(String msg) {
        LOGGER.warn(LOG_PREFIX + msg);
    }

    public static void error(String msg, Throwable throwable) {
        LOGGER.error(LOG_PREFIX + msg, throwable);
    }

    /**
     * Waits for all {@link IntegratedServer}s to finish saving, called when Minecraft is closed.
     */
    public static void exit() {
        try {
            log("Exiting FastQuit.");
            wait(savingWorlds.keySet());
        } catch (Throwable throwable) {
            error("Something went horribly wrong when exiting FastQuit!", throwable);
            savingWorlds.forEach((server, info) -> {
                try {
                    server.getRunningThread().join();
                } catch (Throwable throwable2) {
                    error("Failed to wait for \"" + server.getWorldData().getLevelName() + "\"", throwable2);
                }
            });
        }
    }

    public static void wait(IntegratedServer server) {
        wait(Collections.singleton(server), null);
    }

    public static void wait(IntegratedServer server, @Nullable CallbackInfo cancellable) {
        wait(Collections.singleton(server), cancellable);
    }

    public static void wait(Collection<IntegratedServer> servers) {
        wait(servers, null);
    }

    /**
     * Waits for all {@link IntegratedServer}s in the given {@link Collection} to finish saving
     * while rendering a {@link WaitingScreen}. If a {@link CallbackInfo} is provided, waiting can be cancelled.
     */
    public static void wait(Collection<IntegratedServer> servers, @Nullable CallbackInfo cancellable) {
        if (servers == null || servers.isEmpty()) {
            return;
        }

        Minecraft client = Minecraft.getInstance();

        if (!client.isSameThread()) {
            if (servers.stream().anyMatch(server -> Thread.currentThread() == server.getRunningThread())) {
                throw new IllegalStateException("Tried to call FastQuit.wait(...) from one of the servers it's supposed to wait for.");
            }

            client.submit(() -> wait(servers)).join();
            return;
        }

        Screen oldScreen = client.gui.screen();

        Component stillSaving = TextHelper.translatable("fastquit.screen.waiting", String.join("\" & \"", servers.stream().map(server -> server.getWorldData().getLevelName()).toList()));
        log(stillSaving.getString());

        servers.forEach(server -> server.getRunningThread().setPriority(Thread.NORM_PRIORITY));

        try {
            client.gui.setScreen(new WaitingScreen(stillSaving, cancellable));

            while (servers.stream().anyMatch(server -> !server.isShutdown())) {
                if (cancellable != null && cancellable.isCancelled()) {
                    int bgPriority = FastQuitConfig.backgroundPriority();
                    if (bgPriority != 0) {
                        servers.forEach(server -> server.getRunningThread().setPriority(bgPriority));
                    }
                    log("Cancelled waiting for currently saving worlds.");
                    break;
                }
                ((MinecraftAccessor) client).fastquit$runTick(false);
            }
        } finally {
            client.setScreenAndShow(oldScreen);
        }
    }

    public static Optional<IntegratedServer> getSavingWorld(Path path) {
        return savingWorlds.keySet().stream().filter(server -> ((LevelStorageSessionAccessor) ((MinecraftServerAccessor) server).fastquit$getStorageSource()).fastquit$getLevelDirectory().path().equals(path)).findFirst();
    }

    public static Optional<IntegratedServer> getSavingWorld(LevelStorageSource.LevelStorageAccess session) {
        return savingWorlds.keySet().stream().filter(server -> ((MinecraftServerAccessor) server).fastquit$getStorageSource() == session).findFirst();
    }

    public static Optional<LevelStorageSource.LevelStorageAccess> getSession(Path path) {
        return getSavingWorld(path).flatMap(server -> {
            LevelStorageSource.LevelStorageAccess session;
            synchronized (session = ((MinecraftServerAccessor) server).fastquit$getStorageSource()) {
                if (((LevelStorageSessionAccessor) session).fastquit$getLock().isValid()) {
                    occupiedSessions.add(session);
                    return Optional.of(session);
                }
            }
            return Optional.empty();
        });
    }
}
