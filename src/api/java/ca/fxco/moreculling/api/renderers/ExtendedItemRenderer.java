package ca.fxco.moreculling.api.renderers;

import net.minecraft.client.Camera;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * This interface allows you to call the MoreCulling methods used for item rendering.
 * This gives you access to the custom MoreCulling rendering methods, in order to allow everyone to benefit from the
 * performance boost that MoreCulling can offer.<br/>
 * Use these methods over ones provided in {@link net.minecraft.client.renderer.entity.ItemRenderer}
 *
 * @since 0.8.0
 */

public interface ExtendedItemRenderer {

    /**
     * This will render a baked item model without a specific face. (Item Frame)
     * This can be used to skip the face of an item that cannot be seen
     *
     * @since 0.8.0
     */
    void renderModelListsWithoutFace(BakedModel model, ItemStack stack, int light, int overlay,
                                         PoseStack matrices, VertexConsumer vertices,
                                         @Nullable Direction withoutFace);

    /**
     * This will render a single face of a baked item model. (Item Frame)
     * This is used for LOD rendering at far distances.
     *
     * @since 0.8.0
     */
    void renderModelListsForFace(BakedModel model, ItemStack stack, int light, int overlay, PoseStack matrices,
                                     VertexConsumer vertices, Direction face);

    /**
     * This will render 3 sides of a baked item model. (Item Frame)
     * This is part of the 3-face rendering technique.
     *
     * @since 0.8.0
     */
    void renderModelListsOnly3Faces(BakedModel model, ItemStack stack, int light, int overlay,
                                        PoseStack matrices, VertexConsumer vertices,
                                        Direction faceX, Direction faceY, Direction faceZ);

    /**
     * This will render an item as if it was in an item frame like MoreCulling, it will automatically include all of
     * MoreCulling's optimizations.
     *
     * @since 0.20.0
     */
    void renderItemFrameItem(ItemStack stack, PoseStack matrices, MultiBufferSource vertexConsumers, int light,
                             ItemFrame frame, Camera camera);
}