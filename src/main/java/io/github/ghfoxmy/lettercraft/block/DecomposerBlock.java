package io.github.ghfoxmy.lettercraft.block;

import io.github.ghfoxmy.lettercraft.block.entity.DecomposerBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 字母分解工作台方块。
 */
public class DecomposerBlock extends AbstractWorkstationBlock {

	public DecomposerBlock(Properties properties) {
		super(properties);
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DecomposerBlockEntity(pos, state);
	}
}
