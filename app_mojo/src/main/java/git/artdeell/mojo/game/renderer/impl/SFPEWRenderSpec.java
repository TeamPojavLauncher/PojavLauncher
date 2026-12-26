package git.artdeell.mojo.game.renderer.impl;

import android.content.Context;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.game.renderer.RenderSpec;
import git.artdeell.mojo.game.renderer.def.Renderers;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.utils.jre.GameRunner;
import git.artdeell.mojoexec.MojoExec;

import java.io.File;
import java.util.Map;

/**
 * SFPEW running on top of another renderer (MobileGlues or MobileGL)
 */
public class SFPEWRenderSpec implements RenderSpec {
    private static final String SFPEW = "libSimpleFPEWrapper.so";

    private final RenderSpec backend;
    private final String name;
    private final int displayName;
    private final String tag;

    private SFPEWRenderSpec(RenderSpec backend, String name, int displayName, String tag) {
        this.backend = backend;
        this.name = name;
        this.displayName = displayName;
        this.tag = tag;
    }

    public static SFPEWRenderSpec overMobileGlues() {
        return new SFPEWRenderSpec(new MGRenderSpec(), "SFPEW",
                R.string.mcl_setting_renderer_sfpew, Renderers.SFPEW_RENDERER);
    }

    public static SFPEWRenderSpec overMobileGLES() {
        return new SFPEWRenderSpec(new MobileGLRenderSpec.DirectGLES(), "SFPEW/MobileGL-ES",
                R.string.mcl_setting_renderer_mobilegl_gles, Renderers.MOBILEGL_GLES_RENDERER);
    }

    public static SFPEWRenderSpec overMobileGLVulkan() {
        return new SFPEWRenderSpec(new MobileGLRenderSpec.DirectVulkan(), "SFPEW/MobileGL-VK",
                R.string.mcl_setting_renderer_mobilegl_vk, Renderers.MOBILEGL_VK_RENDERER);
    }

    // Angelica is an FPE emulator itself, so SFPEW must stay out of its way
    private boolean useSfpew() {
        Instance instance = Instances.loadSelectedInstance();
        return instance == null || !GameRunner.hasAngelica(instance.getGameDirectory());
    }

    public boolean compatibleDevice(Context context) {
        return backend.compatibleDevice(context) && new File(Tools.NATIVE_LIB_DIR, SFPEW).exists();
    }
    public String name() {
        return name;
    }
    public int displayName() {
        return displayName;
    }
    public String tag() {
        return tag;
    }
    public String library() {
        return useSfpew() ? SFPEW : backend.library();
    }
    public void setupEnvironment(Context context, Map<String, String> envMap) {
        backend.setupEnvironment(context, envMap);
        if (useSfpew()) envMap.put("SFPEW_EGL", backend.library());
    }
    public boolean setupRenderer() {
        if (!useSfpew()) return backend.setupRenderer();
        return MojoExec.prepareEgl(SFPEW, false, true, 3);
    }
}
