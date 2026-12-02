package ca.fxco.moreculling.mixin.blockstates;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.block.MoreBlockCulling;
import ca.fxco.moreculling.api.blockstate.MoreStateCulling;
import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.utils.BitUtils;
import ca.fxco.moreculling.utils.CacheUtils;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class AbstractBlockState_moreMixin implements MoreStateCulling {

    @Unique
    private byte moreculling$emptyFaces = -1;
    @Unique
    private boolean moreculling$hasTextureTranslucency = true;

    @Shadow
    public abstract Block getBlock();

    @Shadow
    protected abstract BlockState asState();

    @Override
    public boolean moreculling$hasQuadsOnSide(@Nullable Direction direction) {
        if (moreculling$emptyFaces == -1) {
            moreculling$emptyFaces = 0;
            BakedModel model = MoreCulling.blockRenderManager.getBlockModel(this.asState());
            if (model != null) {
                ((BakedOpacity) model).resetTranslucencyCache(this.asState());
            }
        }
        if (direction == null) {
            return moreculling$emptyFaces != BitUtils.ALL_DIRECTIONS;
        }
        return !BitUtils.get(moreculling$emptyFaces, direction.ordinal());
    }

    @Override
    public void moreculling$setHasQuadsOnSide(byte value) {
        moreculling$emptyFaces = value;
    }

    @Override
    public boolean moreculling$hasTextureTranslucency(@Nullable Direction direction) {
        return moreculling$hasTextureTranslucency;
    }

    @Override
    public void moreculling$setHasTextureTranslucency(boolean value) {
        moreculling$hasTextureTranslucency = value;
    }

    @Override
    public final boolean usesCustomShouldDrawFace() {
        return ((MoreBlockCulling) this.getBlock()).usesCustomShouldDrawFace(this.asState());
    }

    @Override
    public final Optional<Boolean> customShouldDrawFace(BlockGetter view, BlockState sideState,
                                                        BlockPos thisPos, BlockPos sidePos, Direction side) {
        return ((MoreBlockCulling) this.getBlock()).customShouldDrawFace(
                view, this.asState(), sideState, thisPos, sidePos, side
        );
    }

    @Override
    public boolean shouldAttemptToCull() {
        return ((MoreBlockCulling) this.getBlock()).shouldAttemptToCull(this.asState());
    }

    @Override
    public boolean shouldAttemptToCull(Direction side) {
        return ((MoreBlockCulling) this.getBlock()).shouldAttemptToCull(this.asState(), side);
    }

    @Override
    public boolean shouldAttemptToCullAgainst(Direction side) {
        return ((MoreBlockCulling) this.getBlock()).shouldAttemptToCullAgainst(this.asState(), side);
    }

    @Override
    public final boolean cantCullAgainst() {
        return ((MoreBlockCulling) this.getBlock()).cantCullAgainst(this.asState());
    }

    @Override
    public final boolean cantCullAgainst(Direction side) {
        return ((MoreBlockCulling) this.getBlock()).cantCullAgainst(this.asState(), side);
    }

    @Override
    public final boolean canCull() {
        return ((MoreBlockCulling) this.getBlock()).canCull();
    }
}
