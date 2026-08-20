package ca.fxco.moreculling.mixin.blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import ca.fxco.moreculling.api.block.MoreBlockCulling;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ShulkerBoxBlock.class)
public class ShulkerBoxBlock_cullMixin extends Block implements MoreBlockCulling {

    public ShulkerBoxBlock_cullMixin(BlockBehaviour.Properties settings) {
        super(settings);
    }

        public VoxelShape getCullingShape(BlockState state, BlockGetter world, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public boolean cantCullAgainst(BlockState state, @Nullable Direction side) {
        return side != state.getValue(DirectionalBlock.FACING).getOpposite();
    }
}
