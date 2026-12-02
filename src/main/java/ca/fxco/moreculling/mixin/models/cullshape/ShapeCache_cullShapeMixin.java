package ca.fxco.moreculling.mixin.models.cullshape;
import net.minecraft.world.level.block.state.BlockBehaviour;

import ca.fxco.moreculling.api.model.BakedOpacity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static ca.fxco.moreculling.MoreCulling.blockRenderManager;

@Mixin(targets = "net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase$Cache")
public class ShapeCache_cullShapeMixin {

    @WrapOperation(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;canOcclude()Z"
            )
    )
    private boolean shouldDoShapeCache(BlockState state, Operation<Boolean> original) {
        if (blockRenderManager != null) {
            BakedModel model = blockRenderManager.getBlockModel(state);
            if (model != null && ((BakedOpacity) model).getCullingShape(state) != null) {
                return true;
            }
        }
        return original.call(state);
    }

    @WrapOperation(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;getOcclusionShape(Lnet/minecraft/world/level/block/state/BlockState;" +
                            "Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)" +
                            "Lnet/minecraft/world/phys/shapes/VoxelShape;"
            )
    )
    private VoxelShape customCullingShape(Block instance, BlockState state, BlockGetter blockGetter, BlockPos blockPos, Operation<VoxelShape> original) {
        if (blockRenderManager != null) {
            BakedModel model = blockRenderManager.getBlockModel(state);
            if (model != null) {
                VoxelShape voxelShape = ((BakedOpacity) model).getCullingShape(state);
                if (voxelShape != null) {
                    return voxelShape;
                }
            }
        }
        return original.call(instance, state, blockGetter, blockPos);
    }
}
