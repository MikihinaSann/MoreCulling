package ca.fxco.moreculling.utils;

import net.minecraftforge.fml.ModList;

public class CompatUtils {
    public static final boolean IS_SODIUM_LOADED = ModList.get().isLoaded("sodium") || ModList.get().isLoaded("embeddium");
    public static final boolean IS_MODERNFIX_LOADED = ModList.get().isLoaded("modernfix");
}
