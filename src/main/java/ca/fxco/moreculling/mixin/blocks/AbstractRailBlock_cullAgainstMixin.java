package ca.fxco.moreculling.mixin.blocks;

import ca.fxco.moreculling.api.block.MoreBlockCulling;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BaseRailBlock.class)
public class AbstractRailBlock_cullAgainstMixin implements MoreBlockCulling {

    @Override
    public boolean cantCullAgainst(BlockState state, Direction side) {
        return true;
    }
}
