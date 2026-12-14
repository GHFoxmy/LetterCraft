package io.github.ghfoxmy.lettercraft.block.entity;

import io.github.ghfoxmy.lettercraft.menu.DecomposerMenu;
import io.github.ghfoxmy.lettercraft.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 字母分解工作台：只有 1 个输入槽。
 */
public class DecomposerBlockEntity extends InventoryBlockEntity implements MenuProvider {

	public static final int SLOTS = 1;

	public DecomposerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.DECOMPOSER.get(), pos, state, SLOTS);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("container.lettercraft.decomposer");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return new DecomposerMenu(containerId, playerInventory, this, this.worldPosition);
	}
}