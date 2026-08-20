package ca.fxco.moreculling.mixin.entities;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.client.renderer.RenderType;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.map.MapOpacity;
import ca.fxco.moreculling.api.renderers.ExtendedBlockModelRenderer;
import ca.fxco.moreculling.api.renderers.ExtendedItemRenderer;
import ca.fxco.moreculling.utils.CullingUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalInt;

import static ca.fxco.moreculling.utils.CullingUtils.shouldShowMapFace;

@Mixin(value = ItemFrameRenderer.class, priority = 1200)
public abstract class ItemFrameRenderer_cullMixin<T extends ItemFrame> extends EntityRenderer<T> {

    @Unique
    private static final Direction[] MAP_RENDER_SIDES = new Direction[]{
            Direction.DOWN, Direction.UP, Direction.WEST, Direction.EAST
    };

    @Shadow
    @Final
    protected net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher;
    @Shadow
    @Final
    private BlockRenderDispatcher blockRenderManager;
    @Shadow
    @Final
    private ItemRenderer itemRenderer;
    @Shadow
    protected abstract ModelResourceLocation getModelId(T entity, ItemStack stack);
    @Shadow
    protected abstract int getLight(T itemFrame, int glowLight, int regularLight);

    protected ItemFrameRenderer_cullMixin(EntityRendererProvider.Context ctx) {
        super(ctx);
    }


    @Inject(
            method = "render(Lnet/minecraft/world/entity/decoration/ItemFrame;" +
                    "FFLcom/mojang/blaze3d/vertex/PoseStack;" +
                    "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;" +
                            "render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;" +
                            "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void moreculling$optimizedRender(T itemFrameEntity, float f, float g, PoseStack matrixStack,
                                             MultiBufferSource vertexConsumerProvider, int i, CallbackInfo ci) {
        if (!MoreCulling.CONFIG.useCustomItemFrameRenderer) {
            return;
        }
        ci.cancel();
        matrixStack.pushPose();
        Direction direction = itemFrameEntity.getDirection();
        Vec3 vec3d = this.getRenderOffset(itemFrameEntity, g);
        matrixStack.translate(-vec3d.x, -vec3d.y, -vec3d.z);
        double d = 0.46875;
        matrixStack.translate(
                (double) direction.getStepX() * d,
                (double) direction.getStepY() * d,
                (double) direction.getStepZ() * d
        );
        matrixStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(itemFrameEntity.getXRot()));
        matrixStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0f - itemFrameEntity.getYRot()));
        boolean isInvisible = itemFrameEntity.isInvisible();
        ItemStack itemStack = itemFrameEntity.getItem();
        boolean skipFrontRender = false;
        if (!itemStack.isEmpty()) {
            matrixStack.pushPose();
            OptionalInt optionalInt = itemFrameEntity.getFramedMapId();
            if (optionalInt.isPresent()) {
                int mapId = optionalInt.getAsInt();
                MapItemSavedData mapState = MapItem.getSavedData(mapId, ((ItemFrame)itemFrameEntity).level());
                if (mapState != null) { // Map is present
                    if (shouldShowMapFace(direction, ((net.minecraft.world.entity.Entity)itemFrameEntity).getPosition(1.0f), this.dispatcher.camera.getPosition())) {
                        skipFrontRender = !((MapOpacity) mapState).hasTransparency();
                        double di;
                        double offsetZFighting = isInvisible ? 0.5 :
                                skipFrontRender ?
                                        ((di = this.dispatcher.distanceToSqr(itemFrameEntity) / 5000) > 6 ?
                                                Math.max(0.4452 - di, 0.4) : 0.4452) :
                                        0.4375;
                        matrixStack.translate(0.0, 0.0, offsetZFighting);
                        int j = itemFrameEntity.getRotation() % 4 * 2;
                        matrixStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) j * 360.0f / 8.0f));
                        matrixStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0f));
                        float h = 0.0078125f;
                        matrixStack.scale(h, h, h);
                        matrixStack.translate(-64.0, -64.0, 0.0);
                        matrixStack.translate(0.0, 0.0, -1.0);
                        Minecraft.getInstance().gameRenderer.getMapRenderer().render(
                                matrixStack,
                                vertexConsumerProvider,
                                mapId,
                                mapState,
                                true,
                                this.getLight(
                                        itemFrameEntity,
                                        LightTexture.FULL_SKY | 0xD2,
                                        i
                                )
                        );
                    }
                }
            } else {
                matrixStack.translate(0.0, 0.0, isInvisible ? 0.5 : 0.4375);
                matrixStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(
                        (float) itemFrameEntity.getRotation() * 360.0f / 8.0f)
                );
                int l = this.getLight(itemFrameEntity, LightTexture.FULL_BRIGHT, i);
                matrixStack.scale(0.5f, 0.5f, 0.5f);
                // Use extended item renderer here
                ((ExtendedItemRenderer) this.itemRenderer).renderItemFrameItem(
                        itemStack,
                        matrixStack,
                        vertexConsumerProvider,
                        l,
                        itemFrameEntity,
                        this.dispatcher.camera
                );
            }
            matrixStack.popPose();
        }
        if (!isInvisible) { // Render Item Frame block model
            ModelManager bakedModelManager = this.blockRenderManager.getBlockModelShaper().getModelManager();
            ModelResourceLocation modelIdentifier = this.getModelId(itemFrameEntity, itemStack);
            matrixStack.translate(-0.5, -0.5, -0.5);
            if (CullingUtils.shouldCullBack(itemFrameEntity)) {
                if (skipFrontRender) {
                    ((ExtendedBlockModelRenderer) this.blockRenderManager.getModelRenderer()).renderModelForFaces(
                            matrixStack.last(),
                            vertexConsumerProvider.getBuffer(RenderType.entitySolid(new ResourceLocation("minecraft", "textures/entity/item_frame.png"))),
                            null,
                            bakedModelManager.getModel(modelIdentifier),
                            1.0f,
                            1.0f,
                            1.0f,
                            i,
                            0,
                            MAP_RENDER_SIDES
                    );
                } else {
                    ((ExtendedBlockModelRenderer) this.blockRenderManager.getModelRenderer()).renderModelWithoutFace(
                            matrixStack.last(),
                            vertexConsumerProvider.getBuffer(RenderType.entitySolid(new ResourceLocation("minecraft", "textures/entity/item_frame.png"))),
                            null,
                            bakedModelManager.getModel(modelIdentifier),
                            1.0f,
                            1.0f,
                            1.0f,
                            i,
                            0,
                            Direction.SOUTH
                    );
                }
            } else {
                if (skipFrontRender) {
                    ((ExtendedBlockModelRenderer) this.blockRenderManager.getModelRenderer()).renderModelWithoutFace(
                            matrixStack.last(),
                            vertexConsumerProvider.getBuffer(RenderType.entitySolid(new ResourceLocation("minecraft", "textures/entity/item_frame.png"))),
                            null,
                            bakedModelManager.getModel(modelIdentifier),
                            1.0f,
                            1.0f,
                            1.0f,
                            i,
                            0,
                            Direction.NORTH
                    );
                } else {
                    this.blockRenderManager.getModelRenderer().renderModel(
                            matrixStack.last(),
                            vertexConsumerProvider.getBuffer(RenderType.entitySolid(new ResourceLocation("minecraft", "textures/entity/item_frame.png"))),
                            null,
                            bakedModelManager.getModel(modelIdentifier),
                            1.0f,
                            1.0f,
                            1.0f,
                            i,
                            0
                    );
                }
            }
        }
        matrixStack.popPose();
    }
}
