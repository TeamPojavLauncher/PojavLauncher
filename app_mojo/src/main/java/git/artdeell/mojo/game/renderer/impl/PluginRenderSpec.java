package git.artdeell.mojo.game.renderer.impl;

import android.content.Context;
import android.util.Log;

import git.artdeell.mojo.R;
import git.artdeell.mojo.game.renderer.RenderSpec;
import git.artdeell.mojo.utils.JREUtils;
import git.artdeell.mojo.utils.plugins.PluginManager;
import git.artdeell.mojo.utils.plugins.RendererPlugin;

import java.io.File;
import java.util.Locale;
import java.util.Map;

import git.artdeell.mojoexec.MojoExec;

/**
 * Renderer backed by an installed ZalithLauncher/FCL renderer plugin.
 */
public class PluginRenderSpec implements RenderSpec {
    private final String packageName;
    private RendererPlugin plugin;

    public PluginRenderSpec(String packageName) {
        this.packageName = packageName;
    }

    private RendererPlugin resolve(Context context) {
        if (plugin == null) plugin = PluginManager.findRendererPlugin(context, packageName);
        return plugin;
    }

    public boolean compatibleDevice(Context context) {
        RendererPlugin resolved = resolve(context);
        if (resolved == null || resolved.resolveEglPath() == null) return false;
        String glPath = resolved.resolveGlPath();
        if (glPath == null || !new File(glPath).exists()) return false;
        return resolved.usesSystemEgl() || new File(resolved.resolveEglPath()).exists();
    }

    /**
     * V1 plugins like Krypton Wrapper pair their own GL library with the system EGL, then LWJGL
     * has to load the GL functions from that library and not from the EGL one.
     */
    @Override
    public String openGlLibrary() {
        if (plugin != null) {
            String glPath = plugin.resolveGlPath();
            if (glPath != null && !glPath.equals(plugin.resolveEglPath())) return glPath;
        }
        return RenderSpec.super.openGlLibrary();
    }

    public String name() {
        return plugin != null ? plugin.rendererId : packageName;
    }

    public int displayName() {
        return R.string.mcl_setting_renderer_plugin;
    }

    public String getDisplayName(Context context) {
        RendererPlugin resolved = resolve(context);
        return resolved != null ? resolved.displayName : packageName;
    }

    public String tag() {
        return PluginManager.RENDERER_TAG_PREFIX + packageName;
    }

    public String library() {
        return plugin != null ? plugin.resolveEglPath() : null;
    }

    public String librarySearchPath() {
        return plugin != null ? plugin.nativeLibraryDir : null;
    }

    public void setupEnvironment(Context context, Map<String, String> envMap) {
        RendererPlugin resolved = resolve(context);
        if (resolved == null) return;
        // POJAV_RENDERER is a PojavLauncher marker; Sodium refuses to start when
        // it is present, so drop it before merging plugin env.
        for (Map.Entry<String, String> e : resolved.env.entrySet()) {
            if ("POJAV_RENDERER".equals(e.getKey())) continue;
            envMap.put(e.getKey(), e.getValue());
        }
        // LIBGL_GLES is left alone: it names the GLES driver under a wrapper, not the wrapper itself
        if (!resolved.usesSystemEgl() && !envMap.containsKey("LIBGL_EGL")) {
            envMap.put("LIBGL_EGL", resolved.resolveEglPath());
        }
    }

    public boolean setupRenderer() {
        if (plugin == null) return false;
        for (String library : plugin.dlopen) {
            if (library == null) continue;
            String path = plugin.resolveLibrary(library);
            if (path == null) continue;
            try {
                System.load(path);
            } catch (Throwable t) {
                Log.w("PluginRenderSpec", "Failed to preload plugin library " + library, t);
            }
        }
        String eglPath = plugin.resolveEglPath();
        if (eglPath == null) return false;
        boolean useGles = usesGles(plugin);
        return MojoExec.prepareEgl(eglPath, !plugin.usesSystemEgl(), useGles,
                useGles ? glesVersion(plugin) : 0);
    }

    /** Mesa based plugins give desktop OpenGL contexts, the others are wrappers over OpenGL ES */
    private static boolean usesGles(RendererPlugin plugin) {
        String id = plugin.rendererId.toLowerCase(Locale.ROOT);
        String gl = new File(plugin.glLibrary).getName().toLowerCase(Locale.ROOT);
        return !(id.contains("zink") || id.contains("mesa") || id.contains("virgl")
                || id.contains("freedreno") || id.contains("panfrost") || id.contains("desktop")
                || gl.startsWith("libosmesa") || gl.equals("libgl.so") || gl.equals("libglxshim.so"));
    }

    private static int glesVersion(RendererPlugin plugin) {
        String version = plugin.env.get("LIBGL_ES");
        if (version != null && version.startsWith("2")) return 2;
        return JREUtils.getDetectedVersion() >= 3 ? 3 : 2;
    }
}
