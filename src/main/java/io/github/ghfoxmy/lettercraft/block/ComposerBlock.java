package io.github.ghfoxmy.lettercraft.block;

import io.github.ghfoxmy.lettercraft.block.entity.ComposerBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 字母合成工作台方块。
 */
public class ComposerBlock extends AbstractWorkstationBlock {

	public ComposerBlock(Properties properties) {
		super(properties);
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ComposerBlockEntity(pos, state);
	}
}
