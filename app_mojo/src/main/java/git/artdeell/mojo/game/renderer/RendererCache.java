package git.artdeell.mojo.game.renderer;

import static git.artdeell.mojo.game.renderer.def.Renderers.FREEDRENO_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.GL4ES_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.LEGACYZINK_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.LTW_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.MESA_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.MESA_RENDERER_EXT;
import static git.artdeell.mojo.game.renderer.def.Renderers.MOBILEGL_GLES_PLAIN_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.MOBILEGL_GLES_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.MOBILEGL_VK_PLAIN_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.MOBILEGL_VK_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.MOBILEGLUES_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.SFPEW_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.NGGL4ES_RENDERER;
import static git.artdeell.mojo.game.renderer.def.Renderers.ZINK_RENDERER;

import android.content.Context;

import git.artdeell.mojo.game.renderer.impl.PluginRenderSpec;
import git.artdeell.mojo.game.renderer.impl.PluginV2RenderSpec;
import git.artdeell.mojo.utils.plugins.PluginManager;
import git.artdeell.mojo.utils.plugins.RendererPlugin;
import git.artdeell.mojo.utils.plugins.RendererV2Plugin;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Compatible renderers cache. Used for the UI renderer list
 */
public class RendererCache {
    private static RendererCache sCompatibleRenderers;

    public final List<String> rendererIds;
    public final String[] rendererDisplayNames;

    public RendererCache(List<String> rendererIds, String[] rendererDisplayNames) {
        this.rendererIds = rendererIds;
        this.rendererDisplayNames = rendererDisplayNames;
    }

    /**
     * Return a list of renderers compatible with the current device
     * Don't forget to clean the cache when the list isn't needed anymore
     *
     * @param context application context
     * @return RenderersList containing all compatible renderers
     */
    public static RendererCache getCompatibleRenderers(Context context) {
        if (sCompatibleRenderers != null) return sCompatibleRenderers;
        // This is the list that controls em all!
        String[] renderers = {
                GL4ES_RENDERER, NGGL4ES_RENDERER, MOBILEGLUES_RENDERER, SFPEW_RENDERER, ZINK_RENDERER, LTW_RENDERER, MOBILEGL_GLES_PLAIN_RENDERER, MOBILEGL_VK_PLAIN_RENDERER, MOBILEGL_GLES_RENDERER, MOBILEGL_VK_RENDERER, FREEDRENO_RENDERER, MESA_RENDERER, MESA_RENDERER_EXT, LEGACYZINK_RENDERER
        };
        ArrayList<String> rendererIds = new ArrayList<>(renderers.length);
        ArrayList<String> rendererNames = new ArrayList<>(rendererIds);
        Set<String> seenIds = new LinkedHashSet<>();
        Set<String> seenNames = new LinkedHashSet<>();
        for (String renderer : renderers) {
            RenderSpec r = GameRenderer.getKnownRenderer(renderer, context);
            assert r != null;
            if (!r.compatibleDevice(context)) continue;
            if (seenIds.add(renderer) && seenNames.add(r.getDisplayName(context))) {
                rendererIds.add(renderer);
                rendererNames.add(r.getDisplayName(context));
            }
        }
        for (RendererPlugin plugin : PluginManager.getRendererPlugins(context)) {
            RenderSpec r = new PluginRenderSpec(plugin.packageName);
            if (!r.compatibleDevice(context)) continue;
            String tag = r.tag();
            String name = r.getDisplayName(context);
            if (seenIds.add(tag) && seenNames.add(name)) {
                rendererIds.add(tag);
                rendererNames.add(name);
            }
        }
        for (RendererV2Plugin plugin : PluginManager.getRendererV2Plugins(context)) {
            RenderSpec r = new PluginV2RenderSpec(plugin.packageName);
            if (!r.compatibleDevice(context)) continue;
            String tag = r.tag();
            String name = r.getDisplayName(context);
            if (seenIds.add(tag) && seenNames.add(name)) {
                rendererIds.add(tag);
                rendererNames.add(name);
            }
        }
        rendererIds.trimToSize();
        rendererNames.trimToSize();
        return (sCompatibleRenderers = new RendererCache(rendererIds, rendererNames.toArray(new String[0])));
    }

    /**
     * Destroy compatible renderers cache
     */
    public static void releaseRendererCache() {
        sCompatibleRenderers.rendererIds.clear();
        sCompatibleRenderers = null;
    }
}
