package git.artdeell.mojo.game.renderer.impl;

import android.content.Context;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.utils.JREUtils;
import git.artdeell.mojo.utils.jre.GameRunner;

import java.io.File;
import java.util.Map;

/**
 * MobileGlues RenderSpecs: MobileGlues itself, and SFPEW running on top of it
 */
public class MGRenderSpec extends GLESRenderSpec {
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
