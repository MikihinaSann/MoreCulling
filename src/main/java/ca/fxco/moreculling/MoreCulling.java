package ca.fxco.moreculling;

import ca.fxco.moreculling.config.ConfigUpdater;
import ca.fxco.moreculling.config.EmbeddiumOptionIntegration;
import ca.fxco.moreculling.config.ModMenuConfig;
import ca.fxco.moreculling.config.MoreCullingConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("moreculling")
public class MoreCulling {

    public static int CURRENT_VERSION = 1;

    public static ModelManager bakedModelManager = null;
    public static BlockRenderDispatcher blockRenderManager = null;

    public static final String MOD_ID = "moreculling";
    public static final TagKey<Block> DONT_CULL = TagKey.create(BuiltInRegistries.BLOCK.key(), new ResourceLocation(MOD_ID, "dont_cull"));

    public static Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static MoreCullingConfig CONFIG = new MoreCullingConfig();

    public MoreCulling() {
        init();
        // Register config screen via FMLJavaModLoadingContext (Forge 1.20.1 way)
        ModContainer container = FMLJavaModLoadingContext.get().getActiveContainer();
        container.registerExtensionPoint(ConfigScreenFactory.class,
                () -> new ConfigScreenFactory(ModMenuConfig::createConfigScreen));
        // Register Embeddium options page via event bus (works with Sodium Options API)
        if (ModList.get().isLoaded("embeddium")) {
            EmbeddiumOptionIntegration.init();
        }
    }

    public static void init() {
        AutoConfig.register(MoreCullingConfig.class, (conf, clazz) -> new Toml4jConfigSerializer<>(conf, clazz) {
            public MoreCullingConfig deserialize() {
                try {
                    return super.deserialize();
                } catch(Exception e) {
                    return this.createDefault();
                }
            }
        });
        CONFIG = AutoConfig.getConfigHolder(MoreCullingConfig.class).getConfig();
        ConfigUpdater.updateConfig(CONFIG);
        MoreCulling.CONFIG.modCompatibility.defaultReturnValue(MoreCulling.CONFIG.useOnModdedBlocksByDefault);
    }

    public void saveConfig() {
        AutoConfig.getConfigHolder(MoreCullingConfig.class).save();
    }
}
