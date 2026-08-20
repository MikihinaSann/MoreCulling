package ca.fxco.moreculling.mixin.models.cullshape;

import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.api.model.CullShapeElement;
import ca.fxco.moreculling.api.model.ExtendedUnbakedModel;
import ca.fxco.moreculling.utils.ShapeUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.core.Direction;
import com.mojang.math.OctahedralGroup;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Mixin(BlockModel.class)
public abstract class BlockModel_cullShapeMixin implements ExtendedUnbakedModel {

    @Shadow
    @Nullable
    protected BlockModel parent;

    @Shadow
    public abstract List<BlockElement> getGuiEventListeners();

    @Shadow
    public String id;
    @Unique
    @Nullable
    private List<CullShapeElement> cullShapeGuiEventListeners = null;

    @Unique
    private boolean useModelShape = false;

    @Override
    public void setCullShapeElements(@Nullable List<CullShapeElement> cullShapeGuiEventListeners) {
        this.cullShapeGuiEventListeners = cullShapeGuiEventListeners;
    }

    @Override
    public @Nullable List<CullShapeElement> getCullShapeElements(ResourceLocation id) {
        if (this.cullShapeGuiEventListeners == null) {
            return this.parent != null ? ((ExtendedUnbakedModel) this.parent).getCullShapeElements(id) : null;
        }
        return cullShapeGuiEventListeners;
    }

    @Override
    public void setUseModelShape(boolean useModelShape) {
        this.useModelShape = useModelShape;
    }

    @Override
    public boolean getUseModelShape(ResourceLocation id) {
        return this.useModelShape;
    }

    @Override
    public BlockElementFace modifyElementFace(BlockElementFace elementFace) {
        return elementFace;
    }

    @WrapOperation(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/gson/GsonBuilder;create()Lcom/google/gson/Gson;"
            )
    )
    private static Gson registerCustomTypeAdapter(GsonBuilder instance, Operation<Gson> original) {
        return original.call(instance.registerTypeAdapter(CullShapeElement.class, new CullShapeElement.Deserializer()));
    }

    @WrapOperation(
            method = "bake(Lnet/minecraft/client/renderer/model/ModelBaker;" +
                    "Lnet/minecraft/client/resources/model/BlockModel;Ljava/util/function/Function;" +
                    "Lnet/minecraft/client/resources/model/ModelBakery;Lnet/minecraft/resources/ResourceLocation;Z)" +
                    "Lnet/minecraft/client/resources/model/BakedModel;",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object overrideFaceData(Map<Direction, BlockElementFace> map, Object direction, Operation<BlockElementFace> original) {
        return modifyElementFace(original.call(map, direction));
    }

    @Inject(
            method = "bake(Lnet/minecraft/client/renderer/model/ModelBaker;" +
                    "Lnet/minecraft/client/resources/model/BlockModel;Ljava/util/function/Function;" +
                    "Lnet/minecraft/client/resources/model/ModelBakery;Lnet/minecraft/resources/ResourceLocation;Z)" +
                    "Lnet/minecraft/client/resources/model/BakedModel;",
            at = @At(
                    value = "RETURN"
            )
    )
    private void onBake(ModelBaker baker, BlockModel parent, Function<ResourceLocation, TextureAtlasSprite> textureGetter,
                        ModelBakery settings, ResourceLocation id, boolean hasDepth,
                        CallbackInfoReturnable<BakedModel> cir) {
        BakedModel bakedModel = cir.getReturnValue();
        if (bakedModel == null) {
            return;
        }
        BakedOpacity bakedOpacity = (BakedOpacity) bakedModel;
        if (!bakedOpacity.canSetCullingShape()) {
            return;
        }
        if (getUseModelShape(id)) {
            List<BlockElement> modelGuiEventListenerList = this.getGuiEventListeners();
            if (modelGuiEventListenerList != null && !modelGuiEventListenerList.isEmpty()) {
                VoxelShape voxelShape = Shapes.empty();
                for (BlockElement e : modelGuiEventListenerList) {
                    if ((e.rotation == null || e.rotation.angle() == 0)
                            && e.from.x() <= e.to.x()
                            && e.from.y() <= e.to.y()
                            && e.from.z() <= e.to.z()) {
                        VoxelShape shape = Block.box(e.from.x(), e.from.y(), e.from.z(), e.to.x(), e.to.y(), e.to.z());
                        voxelShape = ShapeUtils.orUnoptimized(voxelShape, shape);
                    }
                }

                if (false) { // TODO: Fix settings.getRotation()
                    OctahedralGroup group = ShapeUtils.MATRIX_TO_OCTAHEDRAL
                            .get(new org.joml.Matrix4f());
                    if (group != null) {
                        voxelShape = ShapeUtils.rotate(voxelShape, group);
                    } else {
                        return;
                    }
                }
                bakedOpacity.setCullingShape(voxelShape);
                return;
            }
        } else {
            List<CullShapeElement> cullShapeGuiEventListenerList = getCullShapeElements(id);
            if (cullShapeGuiEventListenerList != null && !cullShapeGuiEventListenerList.isEmpty()) {
                VoxelShape voxelShape = Shapes.empty();
                for (CullShapeElement e : cullShapeGuiEventListenerList) {
                    VoxelShape shape = Block.box(e.from.x(), e.from.y(), e.from.z(), e.to.x(), e.to.y(), e.to.z());
                    voxelShape = ShapeUtils.orUnoptimized(voxelShape, shape);
                }
                bakedOpacity.setCullingShape(voxelShape);
                return;
            }
        }
        bakedOpacity.setCullingShape(null);
    }
}
