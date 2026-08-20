package ca.fxco.moreculling.utils;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.mixin.accessors.BlockModelShaperAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.resources.model.BakedModel;

import java.util.Map;

import static ca.fxco.moreculling.MoreCulling.blockRenderManager;
import static ca.fxco.moreculling.utils.CompatUtils.IS_MODERNFIX_LOADED;

public class CacheUtils {

    /**
     * Resets all cache used for MoreCulling
     */
    public static void resetAllCache() {
        // Not really needed as ModernFix automatically caches and releases models, which is good enough.
        if (IS_MODERNFIX_LOADED) {
            return;
        }
        // Reset all model translucency cache

        Map<BlockState, BakedModel> map = ((BlockModelShaperAccessor) blockRenderManager.getBlockModelShaper()).getModels();
        for (Map.Entry<BlockState, BakedModel> entry : map.entrySet()) {
            if (!entry.getKey().canOcclude()) {
                ((BakedOpacity) entry.getValue()).resetTranslucencyCache(entry.getKey());
            }
        }
        //TODO: Reset quad cache
        MoreCulling.LOGGER.info(map.values().size() + " cache(s) where cleared!");
    }
}
