package ca.fxco.moreculling.mixin.models;

import ca.fxco.moreculling.api.model.BakedOpacity;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BakedModelWrapper.class)
public class BakedModelWrapper_compatMixin implements BakedOpacity {

    @Final
    @Shadow(remap = false)
    protected BakedModel originalModel;

    @Override
    public void resetTranslucencyCache(BlockState state) {
        ((BakedOpacity) originalModel).resetTranslucencyCache(state);
    }

    @Override
    public @Nullable VoxelShape getCullingShape(BlockState state) {
        return ((BakedOpacity) originalModel).getCullingShape(state);
    }

    @Override
    public void setCullingShape(VoxelShape cullingShape) {
        ((BakedOpacity) originalModel).setCullingShape(cullingShape);
    }

    @Override
    public boolean canSetCullingShape() {
        return ((BakedOpacity) originalModel).canSetCullingShape();
    }
}
