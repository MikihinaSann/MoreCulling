package ca.fxco.moreculling.config;

import ca.fxco.moreculling.MoreCulling;
import org.embeddedt.embeddium.api.OptionGUIConstructionEvent;

/**
 * Registers MoreCulling option pages into the Embeddium/Sodium options screen
 * via Embeddium's own event bus. This is the correct approach for Forge 1.20.1
 * that works with Sodium Options API's tabbed layout.
 *
 * <p>This class directly imports Embeddium API classes and must only be loaded
 * when Embeddium is present.</p>
 */
public final class EmbeddiumOptionIntegration {

    private static boolean initialized;

    private EmbeddiumOptionIntegration() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        OptionGUIConstructionEvent.BUS.addListener(EmbeddiumOptionIntegration::onGuiConstruction);
    }

    private static void onGuiConstruction(OptionGUIConstructionEvent event) {
        if (MoreCulling.CONFIG.enableSodiumMenu) {
            event.getPages().add(SodiumOptionPage.moreCullingPage());
        }
    }
}
