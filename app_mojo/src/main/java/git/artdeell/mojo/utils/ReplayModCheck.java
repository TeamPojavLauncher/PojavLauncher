package git.artdeell.mojo.utils;

import android.content.Context;

import androidx.annotation.NonNull;

import java.io.File;
import java.util.Locale;

import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.utils.plugins.LibraryPlugin;

/** Replay Mod needs the FFmpeg plugin to render videos, this finds instances lacking it */
public final class ReplayModCheck {
    public static final String FFMPEG_DOWNLOAD_URL = "https://github.com/MojoLauncher/FFmpegPlugin/releases";

    private ReplayModCheck() {}

    public static boolean isFfmpegMissing(@NonNull Context context, @NonNull Instance instance) {
        return hasReplayMod(new File(instance.getGameDirectory(), "mods"))
                && LibraryPlugin.discoverPlugin(context, LibraryPlugin.ID_FFMPEG_PLUGIN) == null;
    }

    /** Detection is by jar name only. Disabled mods don't end in .jar, so they are skipped */
    private static boolean hasReplayMod(File modsDirectory) {
        String[] names = modsDirectory.list();
        if (names == null) return false;
        for (String fileName : names) {
            String name = fileName.toLowerCase(Locale.ROOT);
            if (!name.endsWith(".jar")) continue;
            // ReForgedPlay is the Forge port of Replay Mod
            if (name.contains("replaymod") || name.contains("replay-mod")
                    || name.contains("replay_mod") || name.contains("reforgedplay")) return true;
        }
        return false;
    }
}
