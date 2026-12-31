package git.artdeell.mojo.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import git.artdeell.mojo.R;
import git.artdeell.mojo.utils.plugins.LibraryPlugin;

/**
 * Scans the mods folder of an instance and reports mods that are known to crash or misbehave on Android.
 * Mods are matched by their mod id from the descriptor inside the jar, with the jar file name as a fallback.
 */
public final class ModChecker {
    public static final String FFMPEG_DOWNLOAD_URL = "https://github.com/MojoLauncher/FFmpegPlugin/releases";

    private static final Pattern TOML_MOD_ID = Pattern.compile("modId\\s*=\\s*\"([^\"]+)\"");
    private static final String PHYSX_LIBRARY = "de/fabmax/physxjni/linux/libPhysXJniBindings_64.so";

    private static final String PREFS_NAME = "mod_check";
    private static final String KEY_HIDE_SODIUM_NOTICE = "hide_sodium_notice";
    private static final String KEY_HIDE_VULKAN_NOTICE = "hide_vulkan_notice";
    /** Vulkan API 1.2 encoded the way PackageManager.hasSystemFeature expects it */
    private static final int VULKAN_1_2 = 0x402000;

    private ModChecker() {}

    /** True when the user chose "Don't show again" for the given notice key */
    public static boolean isNoticeHidden(@NonNull Context context, @NonNull String key) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(key, false);
    }

    public static void hideNotice(@NonNull Context context, @NonNull String key) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(key, true).apply();
    }

    /** Key of the notice that the dialog can hide with "Don't show again", for the Sodium/Embeddium warning */
    public static final String NOTICE_SODIUM = KEY_HIDE_SODIUM_NOTICE;
    /** Key of the VulkanMod notice shown on devices with Vulkan 1.2 or newer */
    public static final String NOTICE_VULKAN = KEY_HIDE_VULKAN_NOTICE;

    private static boolean supportsVulkan12(@NonNull Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, VULKAN_1_2);
    }

    public static final class Result {
        /** Localized, human readable warnings, one per detected mod */
        public final List<String> messages = new ArrayList<>();
        /** True when VulkanMod is installed */
        public boolean vulkanModFound;
        /** Set to a NOTICE_* key when the message added for that notice can be hidden with "Don't show again" */
        public String dismissibleNotice;
        /** True when Replay Mod is installed but the FFmpeg plugin is not */
        public boolean ffmpegMissing;
        /** True when a warning other than the FFmpeg one was found */
        public boolean hasOtherWarnings;
        /** Jars that caused a warning and can be moved out of the mods folder */
        public final List<File> unsupportedJars = new ArrayList<>();

        public boolean isEmpty() {
            return messages.isEmpty();
        }
    }

    /**
     * Checks all jars in the mods folder of the given game directory. Blocking: call it off the UI thread.
     */
    @NonNull
    public static Result check(@NonNull Context context, @NonNull File gameDir) {
        Result result = new Result();
        File[] jars = new File(gameDir, "mods").listFiles(
                file -> file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".jar"));
        if (jars == null) return result;

        List<File> replayJars = new ArrayList<>();
        for (File jar : jars) {
            String modId = readModId(jar);
            String fileName = jar.getName().toLowerCase(Locale.ROOT);
            String displayName = jar.getName();

            if (isOneOf(modId, "vulkanmod") || fileName.contains("vulkan")) {
                result.vulkanModFound = true;
                if (supportsVulkan12(context)) {
                    // VulkanMod runs on Vulkan 1.2+, so this is only a notice and the jar is kept
                    if (!isNoticeHidden(context, NOTICE_VULKAN)) {
                        result.messages.add(context.getString(R.string.vk_mod_message));
                        result.dismissibleNotice = NOTICE_VULKAN;
                    }
                } else {
                    result.messages.add(context.getString(R.string.vk_mod_message));
                    result.unsupportedJars.add(jar);
                }
            } else if (isOneOf(modId, "replaymod", "reforgedplay") || containsAny(fileName,
                    "replaymod", "replay-mod", "replay_mod", "reforgedplay")) {
                replayJars.add(jar);
            } else if (isOneOf(modId, "mcef")) {
                result.messages.add(context.getString(R.string.mod_check_mcef, displayName));
                result.unsupportedJars.add(jar);
            } else if (isOneOf(modId, "valkyrienskies")) {
                result.messages.add(context.getString(R.string.mod_check_valkyrien_skies, displayName));
                result.unsupportedJars.add(jar);
            } else if (isOneOf(modId, "imblocker", "ingameime")) {
                result.messages.add(context.getString(R.string.mod_check_imblocker, displayName));
                result.unsupportedJars.add(jar);
            } else if (isOneOf(modId, "borderlesswindow")) {
                result.messages.add(context.getString(R.string.mod_check_borderlesswindow, displayName));
                result.unsupportedJars.add(jar);
            } else if (isOneOf(modId, "sodium", "embeddium")) {
                if (!isNoticeHidden(context, NOTICE_SODIUM)) {
                    result.messages.add(context.getString(R.string.mod_check_sodium_or_embeddium, displayName));
                    result.dismissibleNotice = NOTICE_SODIUM;
                }
            } else if (isOneOf(modId, "physicsmod")) {
                String arch = readElfArch(jar, PHYSX_LIBRARY);
                if (arch.isEmpty() || (!isX86Device() && arch.contains("x86"))) {
                    result.messages.add(context.getString(R.string.mod_check_physics, displayName));
                    result.unsupportedJars.add(jar);
                }
            }
        }

        // Every message at this point is a warning other than the FFmpeg one
        result.hasOtherWarnings = !result.messages.isEmpty();
        if (!replayJars.isEmpty()) {
            result.ffmpegMissing = LibraryPlugin.discoverPlugin(context, LibraryPlugin.ID_FFMPEG_PLUGIN) == null;
            if (result.ffmpegMissing) {
                result.messages.add(context.getString(R.string.replaymod_ffmpeg_message));
                result.unsupportedJars.addAll(replayJars);
            }
        }
        return result;
    }

    private static boolean isX86Device() {
        for (String abi : Build.SUPPORTED_ABIS) {
            if (abi.startsWith("x86")) return true;
        }
        return false;
    }

    /**
     * Reads the CPU architecture from the ELF header of a library inside the jar.
     * @return "x86", "x86_64", "AArch64", or an empty string if the entry is missing or not a known ELF file
     */
    private static String readElfArch(File jar, String entryName) {
        try (ZipFile zip = new ZipFile(jar)) {
            ZipEntry entry = zip.getEntry(entryName);
            if (entry == null || entry.isDirectory()) return "";
            byte[] header = new byte[20];
            try (InputStream in = zip.getInputStream(entry)) {
                int filled = 0, read;
                while (filled < header.length && (read = in.read(header, filled, header.length - filled)) != -1) {
                    filled += read;
                }
                if (filled < header.length) return "";
            }
            if (header[0] != 0x7F || header[1] != 'E' || header[2] != 'L' || header[3] != 'F') return "";
            boolean bigEndian = header[5] == 2;
            int machine = bigEndian
                    ? ((header[18] & 0xFF) << 8) | (header[19] & 0xFF)
                    : ((header[19] & 0xFF) << 8) | (header[18] & 0xFF);
            switch (machine) {
                case 0x03: return "x86";
                case 0x3E: return "x86_64";
                case 0xB7: return "AArch64";
                default: return "";
            }
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }

    private static boolean isOneOf(String value, String... candidates) {
        if (value == null) return false;
        for (String candidate : candidates) {
            if (value.equals(candidate)) return true;
        }
        return false;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) return true;
        }
        return false;
    }

    /**
     * Reads the mod id from fabric.mod.json, quilt.mod.json, mods.toml / neoforge.mods.toml or mcmod.info.
     * @return the lowercase mod id, or null if the jar has no readable descriptor
     */
    private static String readModId(File jar) {
        try (ZipFile zip = new ZipFile(jar)) {
            String fabric = readEntry(zip, "fabric.mod.json");
            if (fabric != null) {
                return lower(jsonString(new JsonParser().parse(fabric).getAsJsonObject(), "id"));
            }

            String quilt = readEntry(zip, "quilt.mod.json");
            if (quilt != null) {
                JsonObject loader = new JsonParser().parse(quilt).getAsJsonObject().getAsJsonObject("quilt_loader");
                return lower(loader == null ? null : jsonString(loader, "id"));
            }

            for (String tomlName : new String[]{"META-INF/neoforge.mods.toml", "META-INF/mods.toml"}) {
                String toml = readEntry(zip, tomlName);
                if (toml != null) {
                    Matcher matcher = TOML_MOD_ID.matcher(toml);
                    return matcher.find() ? lower(matcher.group(1)) : null;
                }
            }

            String legacy = readEntry(zip, "mcmod.info");
            if (legacy != null) {
                JsonElement root = new JsonParser().parse(legacy);
                if (root.isJsonArray()) {
                    JsonArray array = root.getAsJsonArray();
                    if (array.size() > 0 && array.get(0).isJsonObject()) {
                        return lower(jsonString(array.get(0).getAsJsonObject(), "modid"));
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            // Unreadable or malformed jar: fall back to the file name check
        }
        return null;
    }

    private static String readEntry(ZipFile zip, String name) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null) return null;
        try (InputStream in = zip.getInputStream(entry)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String jsonString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
    }

    private static String lower(String value) {
        return value == null ? null : value.toLowerCase(Locale.ROOT);
    }
}
