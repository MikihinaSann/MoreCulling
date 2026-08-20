package ca.fxco.moreculling.mixin.blocks;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.block.MoreBlockCulling;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EndGatewayBlock.class)
public abstract class EndGatewayBlock_cullMixin implements MoreBlockCulling {

        public RenderShape getRenderType(BlockState state) {
        return MoreCulling.CONFIG.endGatewayCulling ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    public boolean shouldAttemptToCull(BlockState state) {
        return MoreCulling.CONFIG.endGatewayCulling;
    }

    @Override
    public boolean shouldAttemptToCull(BlockState state, @Nullable Direction side) {
        return MoreCulling.CONFIG.endGatewayCulling;
    }

    @Override
    public boolean shouldAttemptToCullAgainst(BlockState state, @Nullable Direction direction) {
        return MoreCulling.CONFIG.endGatewayCulling;
    }

    public VoxelShape getCullingShape(BlockState state, BlockGetter world, BlockPos pos) {
        return Shapes.block();
    }
}
