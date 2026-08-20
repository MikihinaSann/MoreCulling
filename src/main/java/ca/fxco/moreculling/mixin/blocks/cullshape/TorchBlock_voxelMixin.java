package ca.fxco.moreculling.mixin.blocks.cullshape;
import ca.fxco.moreculling.api.block.MoreBlockCulling;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TorchBlock.class)
public class TorchBlock_voxelMixin extends Block implements MoreBlockCulling {
    @Unique
    private static final VoxelShape moreculling$occlusionShape = Block.box(7.0, 0.0, 7.0, 9.0, 10.0, 9.0);

    public TorchBlock_voxelMixin(BlockBehaviour.Properties settings) {
        super(settings);
    }


        public VoxelShape getCullingShape(BlockState state, BlockGetter world, BlockPos pos) {
        return moreculling$occlusionShape;
    }
}
