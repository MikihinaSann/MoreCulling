package ca.fxco.moreculling.mixin.models.cullshape;

import ca.fxco.moreculling.api.model.ExtendedUnbakedModel;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;

@Mixin(ModelManager.class)
public class ModelManager_cullShapeMixin {

    @ModifyArg(
            method = {"method_45898"},
            at = @At(
                    value = "INVOKE",
                    target = "com/mojang/datafixers/util/Pair.of(Ljava/lang/Object;" +
                            "Ljava/lang/Object;)Lcom/mojang/datafixers/util/Pair;",
                    remap = false
            ),
            index = 1)
    private static Object moreculling$enableModelShape(Object originalModel,
                                                       @Local(argsOnly = true)
                                                       Map.Entry<ResourceLocation, Resource> entry) {
        BlockModel model = (BlockModel) originalModel;

        if (entry.getValue().toString().startsWith("file/") && entry.getKey().getPath().contains("block/")) {
            ((ExtendedUnbakedModel) model).setUseModelShape(true);
        }

        return model;
    }
}
