package git.artdeell.mojo.game.renderer.impl;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.RenderSpec;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.game.renderer.extra.GLESProvider;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.utils.JREUtils;
import git.artdeell.mojoexec.MojoExec;

import java.io.File;
import java.util.Map;

/**
 * MobileGL on its own
 */
public abstract class MobileGLRenderSpec implements RenderSpec {
    private static final String TAG = "MobileGLRenderSpec";
    private static final String MOBILEGL = "libMobileGL.so";

    protected abstract String backendType();

    public boolean compatibleDevice(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && JREUtils.getDetectedVersion() >= 3
                && new File(Tools.NATIVE_LIB_DIR, MOBILEGL).exists();
    }

    public String library() {
        return MOBILEGL;
    }

    public void setupEnvironment(Context context, Map<String, String> envMap) {
        envMap.put("MOBILEGL_BACKEND_TYPE", backendType());
        envMap.put("POJAVEXEC_EGL", MOBILEGL);
        envMap.put("LIBGL_ES", "3");
        if (LauncherPreferences.PREF_DUMP_SHADERS) envMap.put("LIBGL_VGPU_DUMP", "1");
        envMap.put("force_glsl_extensions_warn", "true");
        envMap.put("allow_higher_compat_version", "true");
        envMap.put("allow_glsl_extension_directive_midshader", "true");
        envMap.put("LIBGL_NOERROR", "1");
    }

    public boolean setupRenderer() {
        return MojoExec.prepareEgl(library(), false, true, 3);
    }

    public static class DirectGLES extends MobileGLRenderSpec {
        protected String backendType() {
            return "DirectGLES";
        }
        public String name() {
            return "MobileGL-ES";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_mobilegl_gles_plain;
        }
        public String tag() {
            return Renderers.MOBILEGL_GLES_PLAIN_RENDERER;
        }
        @Override
        public void setupEnvironment(Context context, Map<String, String> envMap) {
            super.setupEnvironment(context, envMap);
            Instance instance = Instances.loadSelectedInstance();
            boolean preferAngle = instance != null ? instance.shouldUseAngle() : LauncherPreferences.PREF_USE_ANGLE;
            if (preferAngle && preloadAngle(context)) envMap.put("MOBILEGL_ESPRYT_USE_ANGLE", "1");
        }

        // MobileGL opens ANGLE by file name, so the libraries have to be loaded from their full paths first
        private static boolean preloadAngle(Context context) {
            GLESProvider provider = GLESProvider.getGlesProvider(context, true);
            if (provider.egl() == null) return false;
            try {
                System.load(provider.glesPath());
                System.load(provider.eglPath());
                return true;
            } catch (UnsatisfiedLinkError e) {
                Log.w(TAG, "Failed to load " + provider.type() + ", using the native driver", e);
                return false;
            }
        }
    }

    public static class DirectVulkan extends MobileGLRenderSpec {
        protected String backendType() {
            return "DirectVulkan";
        }
        public String name() {
            return "MobileGL-VK";
        }
        public int displayName() {
            return R.string.mcl_setting_renderer_mobilegl_vk_plain;
        }
        public String tag() {
            return Renderers.MOBILEGL_VK_PLAIN_RENDERER;
        }
    }
}
