package ca.fxco.moreculling.mixin.blocks.cullshape;
import ca.fxco.moreculling.api.block.MoreBlockCulling;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChorusFlowerBlock.class)
public class ChorusFlowerBlock_voxelMixin extends Block implements MoreBlockCulling {

    @Unique
    private static final VoxelShape CULL_SHAPE = Shapes.or(
            Block.box(0.0, 2.0, 2.0, 16.0, 14.0, 14.0),
            Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0),
            Block.box(2.0, 2.0, 0.0, 14.0, 14.0, 16.0)
    );

    public ChorusFlowerBlock_voxelMixin(BlockBehaviour.Properties settings) {
        super(settings);
    }

        public VoxelShape getCullingShape(BlockState state, BlockGetter world, BlockPos pos) {
        return CULL_SHAPE;
    }
}
