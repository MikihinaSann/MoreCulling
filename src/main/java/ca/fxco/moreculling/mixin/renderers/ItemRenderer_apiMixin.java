package ca.fxco.moreculling.mixin.renderers;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.Camera;

import ca.fxco.moreculling.api.renderers.ExtendedItemRenderer;
import ca.fxco.moreculling.states.ItemRendererStates;
import ca.fxco.moreculling.utils.DirectionUtils;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ItemRenderer.class)
public abstract class ItemRenderer_apiMixin implements ExtendedItemRenderer {

    @Shadow protected abstract void renderModelLists(BakedModel model, ItemStack stack, int light,
                                                         int overlay, PoseStack matrices, VertexConsumer vertices);

    @Shadow public abstract void renderStatic(ItemStack stack, ItemDisplayContext transformationType, int light,
                                            int overlay, PoseStack matrices, MultiBufferSource vertexConsumers,
                                            @Nullable Level level, int seed);

    @Override
    public void renderModelListsWithoutFace(BakedModel model, ItemStack stack, int light, int overlay,
                                                PoseStack matrices, VertexConsumer vertices,
                                                @Nullable Direction withoutFace) {
        ItemRendererStates.DIRECTIONS = DirectionUtils.getAllDirectionsExcluding(withoutFace);
        this.renderModelLists(model, stack, light, overlay, matrices, vertices);
        ItemRendererStates.DIRECTIONS = null;
    }

    @Override
    public void renderModelListsOnly3Faces(BakedModel model, ItemStack stack, int light, int overlay,
                                               PoseStack matrices, VertexConsumer vertices,
                                               Direction faceX, Direction faceY, Direction faceZ) {
        ItemRendererStates.DIRECTIONS = new Direction[] { faceX, faceY, faceZ };
        this.renderModelLists(model, stack, light, overlay, matrices, vertices);
        ItemRendererStates.DIRECTIONS = null;
    }

    @Override
    public void renderModelListsForFace(BakedModel model, ItemStack stack, int light, int overlay,
                                            PoseStack matrices, VertexConsumer vertices,
                                            Direction face) {
        ItemRendererStates.DIRECTIONS = new Direction[] { face };
        this.renderModelLists(model, stack, light, overlay, matrices, vertices);
        ItemRendererStates.DIRECTIONS = null;
    }

    @Override
    public void renderItemFrameItem(ItemStack stack, PoseStack matrices, MultiBufferSource vertexConsumers,
                                    int light, ItemFrame frame, Camera camera) {
        ItemRendererStates.ITEM_FRAME = frame;
        ItemRendererStates.CAMERA = camera;
        this.renderStatic(stack, ItemDisplayContext.FIXED, light, 0, matrices,
                vertexConsumers, frame.getCommandSenderWorld(), frame.getId());
        ItemRendererStates.ITEM_FRAME = null;
        ItemRendererStates.CAMERA = null;
    }
}
