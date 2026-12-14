package io.github.ghfoxmy.lettercraft.block.entity;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.menu.ComposerMenu;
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
 * 字母合成工作台：字母槽数量随词表最长单词变化（见 {@link GuiLayout.Composer#INPUT_SLOTS}），
 * 末位为成果槽。
 */
public class ComposerBlockEntity extends InventoryBlockEntity implements MenuProvider {

	public static final int INPUT_SLOTS = GuiLayout.Composer.INPUT_SLOTS;
	public static final int OUTPUT_SLOT = GuiLayout.Composer.OUTPUT_SLOT;
	public static final int SLOTS = GuiLayout.Composer.CONTAINER_SLOTS;

	public ComposerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COMPOSER.get(), pos, state, SLOTS);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("container.lettercraft.composer");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return new ComposerMenu(containerId, playerInventory, this, this.worldPosition);
	}
}