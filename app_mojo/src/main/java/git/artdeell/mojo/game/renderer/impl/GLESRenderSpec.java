package git.artdeell.mojo.game.renderer.impl;

import android.content.Context;
import android.util.Log;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.RenderSpec;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.game.renderer.extra.GLESProvider;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.JREUtils;
import git.artdeell.mojo.utils.jre.GameRunner;

import java.io.File;
import java.util.Map;

import git.artdeell.mojo.R;
import git.artdeell.mojoexec.MojoExec;

/**
 * Base GLES RenderSpec. Represents a desktop OpenGL wrapper running on-top of {@link GLESProvider}
 */
public abstract class GLESRenderSpec implements RenderSpec {
    private static final int NO_OVERRIDE = -1;
    private boolean nsBypass = false;
    protected abstract int glesVersion();
    public void setupEnvironment(Context context, Map<String, String> envMap) {
        Instance instance = Instances.loadSelectedInstance();
        boolean preferAngle = instance != null ? instance.shouldUseAngle() : LauncherPreferences.PREF_USE_ANGLE;
        GLESProvider provider = GLESProvider.getGlesProvider(context, preferAngle);
        Log.i("GLESRenderSpec", "Using GLESProvider: " + provider.type());
        provider.setEnvironment(envMap);
        this.nsBypass = provider.requiresNamespace();
        if (LauncherPreferences.PREF_DUMP_SHADERS)
            envMap.put("LIBGL_VGPU_DUMP", "1");
        envMap.put("force_glsl_extensions_warn", "true");
        envMap.put("allow_higher_compat_version", "true");
        envMap.put("allow_glsl_extension_directive_midshader", "true");
        // Prevent OptiFine (and other error-reporting stuff in Minecraft) from balooning the log
        envMap.put("LIBGL_NOERROR", "1");
    }
    public boolean setupRenderer() {
        int version = glesVersion();
        if(version == NO_OVERRIDE)
            return MojoExec.prepareEgl(library(), nsBypass, false, 0);
        else
            return MojoExec.prepareEgl(library(), nsBypass, true, version);
    }

    public static class LTWRenderSpec extends GLESRenderSpec {
        public boolean compatibleDevice(Context context) {
            return JREUtils.getDetectedVersion() >= 3 && new File(Tools.NATIVE_LIB_DIR, this.library()).exists();
        }
        public String name() {
            return "OpenLTW";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_ltw;
        }
        public String tag() {
            return Renderers.LTW_RENDERER;
        }
        public String library() {
            return "libltw.so";
        }
        protected int glesVersion() {
            return NO_OVERRIDE;
        }
    }

    public static class GL4ESRenderSpec extends GLESRenderSpec {
        public boolean compatibleDevice(Context context) {
            return true;
        }
        public String name() {
            return "GL4ES";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_gles2_4;
        }
        public String tag() {
            return Renderers.GL4ES_RENDERER;
        }
        public String library() {
            return "libgl4es_114.so";
        }
        protected int glesVersion() {
            return 2;
        }
    }

    public static class MgRenderSpec extends GLESRenderSpec {
        public boolean compatibleDevice(Context context) {
            return JREUtils.getDetectedVersion() >= 3 && new File(Tools.NATIVE_LIB_DIR, this.library()).exists();
        }
        public String name() {
            return "MG-ES";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_mobileglues;
        }
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            envMap.put("MG_DIR_PATH", Tools.DIR_DATA + "/MobileGlues");
        }
        public String tag() {
            return Renderers.MOBILEGLUES_RENDERER;
        }
        public String library() {
            return "libmobileglues.so";
        }
        protected int glesVersion() {
            return 3;
        }
    }

    public static class SFPEWRenderSpec extends GLESRenderSpec {
        public boolean compatibleDevice(Context context) {
            return new File(Tools.NATIVE_LIB_DIR, this.library()).exists();
        }
        public String name() {
            return "SFPEW";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_sfpew;
        }
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            Instance instance = Instances.loadSelectedInstance();
            File gamedir = instance.getGameDirectory();
            if (!GameRunner.hasAngelica(gamedir)) {
                envMap.put("SFPEW_EGL", "libmobileglues.so");
                envMap.put("MG_DIR_PATH", Tools.DIR_DATA + "/MobileGlues");
            }
        }
        public String tag() {
            return Renderers.SFPEW_RENDERER;
        }
        public String library() {
            return "libSimpleFPEWrapper.so";
        }
        protected int glesVersion() {
            return 3;
        }
    }
}
