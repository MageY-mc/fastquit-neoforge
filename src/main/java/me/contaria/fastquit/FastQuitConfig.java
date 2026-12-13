package me.contaria.fastquit;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class FastQuitConfig {

    private static final List<String> CONFLICTING_MOD_IDS = List.of("quilt_biome", "fastback", "ixeris");

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue RENDER_SAVING_SCREEN;
    public static final ModConfigSpec.BooleanValue SHOW_TOASTS;
    public static final ModConfigSpec.EnumValue<ShowSavingTime> SHOW_SAVING_TIME;
    public static final ModConfigSpec.IntValue BACKGROUND_PRIORITY;
    public static final ModConfigSpec.BooleanValue ALLOW_MULTIPLE_SERVERS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("general");
        RENDER_SAVING_SCREEN = builder
                .comment("Determines whether the \"Saving world\" screen gets rendered while clearing client chunks.")
                .translation("fastquit.configuration.renderSavingScreen")
                .define("renderSavingScreen", false);
        SHOW_TOASTS = builder
                .comment("Determines whether a toast gets shown when a world finishes saving in the background.")
                .translation("fastquit.configuration.showToasts")
                .define("showToasts", true);
        SHOW_SAVING_TIME = builder
                .comment("Determines whether the saving duration is shown on toasts and in the world selection list.")
                .translation("fastquit.configuration.showSavingTime")
                .defineEnum("showSavingTime", ShowSavingTime.TRUE);
        builder.pop();

        builder.push("performance");
        BACKGROUND_PRIORITY = builder
                .comment("Thread priority (0-10) for integrated servers saving in the background. Set to 0 to leave priority unchanged.")
                .translation("fastquit.configuration.backgroundPriority")
                .defineInRange("backgroundPriority", 2, 0, Thread.MAX_PRIORITY);
        builder.pop();

        builder.push("compat");
        ALLOW_MULTIPLE_SERVERS = builder
                .comment("Allows joining a new world while a previous world is still saving in the background.")
                .translation("fastquit.configuration.allowMultipleServers")
                .define("allowMultipleServers", true);
        builder.pop();

        SPEC = builder.build();
    }

    private FastQuitConfig() {
    }

    public static boolean renderSavingScreen() {
        return SPEC.isLoaded() ? RENDER_SAVING_SCREEN.get() : false;
    }

    public static boolean showToasts() {
        return SPEC.isLoaded() ? SHOW_TOASTS.get() : true;
    }

    public static ShowSavingTime showSavingTime() {
        return SPEC.isLoaded() ? SHOW_SAVING_TIME.get() : ShowSavingTime.TRUE;
    }

    public static int backgroundPriority() {
        return SPEC.isLoaded() ? BACKGROUND_PRIORITY.get() : 2;
    }

    public static boolean allowMultipleServers() {
        ModList modList = ModList.get();
        if (modList != null) {
            for (String modId : CONFLICTING_MOD_IDS) {
                if (modList.isLoaded(modId)) {
                    return false;
                }
            }
        }
        return SPEC.isLoaded() ? ALLOW_MULTIPLE_SERVERS.get() : true;
    }

    public enum ShowSavingTime {
        FALSE,
        TOAST_ONLY,
        TRUE
    }
}
