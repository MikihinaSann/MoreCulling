package ca.fxco.moreculling.mixin.entities;

import ca.fxco.moreculling.MoreCulling;
import net.minecraft.client.model.geom.ModelPart;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Entity model culling mixin.
 * Currently disabled - requires Access Transformer for ModelPart.Polygon and ModelPart.Vertex.
 * TODO: Implement using mixin accessors when AT is available.
 */
@Mixin(ModelPart.Cube.class)
public class Cuboid_cullMixin {

    @Inject(
            method = "compile",
            at = @At("HEAD"),
            cancellable = true
    )
    public void moreculling$cullFaces(PoseStack.Pose pose, VertexConsumer vertexConsumer, int light, int overlay,
                             float red, float green, float blue, float alpha, CallbackInfo ci) {
        // Entity model culling is disabled until AT is properly set up
        // The config check is still here for when it's re-enabled
        if (!MoreCulling.CONFIG.entityModelCulling) {
            return;
        }
        // TODO: Implement culling using mixin accessors for ModelPart.Polygon/Vertex
    }
}
