package ca.fxco.moreculling.mixin.models.cullshape;

import ca.fxco.moreculling.api.model.ExtendedUnbakedModel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.ElementsModel;
import net.minecraftforge.client.model.IModelBuilder;
import net.minecraftforge.client.model.geometry.BlockGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.Function;

@Mixin(value = ElementsModel.class, remap = false)
public class ElementsModel_cullShapeMixin {

    @WrapOperation(
            method = "addQuads(Lnet/minecraftforge/client/model/geometry/IGeometryBakingContext;" +
                    "Lnet/minecraftforge/client/model/IModelBuilder;Lnet/minecraft/client/resources/model/ModelBaker;" +
                    "Ljava/util/function/Function;Lnet/minecraft/client/resources/model/ModelState;" +
                    "Lnet/minecraft/resources/ResourceLocation;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;",
                    remap = false
            ),
            remap = false
    )
    private Object moreculling$overrideFaceData(Map<Direction, BlockElementFace> map, Object direction,
                                                Operation<BlockElementFace> original,
                                                @Local(argsOnly = true) IGeometryBakingContext context) {
        BlockElementFace face = original.call(map, direction);
        if (context instanceof BlockGeometryBakingContext blockContext) {
            return ((ExtendedUnbakedModel) blockContext.owner).modifyElementFace(face);
        }
        return face;
    }
}
