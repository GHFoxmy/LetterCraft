package io.github.ghfoxmy.lettercraft.menu;

import io.github.ghfoxmy.lettercraft.block.entity.DecomposerBlockEntity;
import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import io.github.ghfoxmy.lettercraft.registry.ModMenus;
import io.github.ghfoxmy.lettercraft.util.DecomposeService;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 字母分解工作台的容器：1 个输入槽（可放整组）+ 玩家背包。
 */
public class DecomposerMenu extends BaseMenu {

	public static final int BUTTON_DECOMPOSE = 0;
	private static final int PLAYER_START = 1;

	private final Container container;
	private final ContainerLevelAccess access;

	public DecomposerMenu(int containerId, Inventory playerInventory, BlockPos pos) {
		this(containerId, playerInventory, containerAt(playerInventory, pos), pos);
	}

	public DecomposerMenu(int containerId, Inventory playerInventory, Container container, BlockPos pos) {
		super(ModMenus.DECOMPOSER.get(), containerId);
		this.container = container;
		this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);

		// 输入槽：容纳整组物品，一次分解整组。
		this.addSlot(new Slot(container, 0,
			GuiLayout.Decomposer.INPUT_X, GuiLayout.Decomposer.INPUT_Y) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				// 字母物品与储存袋不可分解：前者本身是字母，后者内容也是字母。
				return !ModItems.isLetter(stack.getItem()) && !stack.is(ModItems.LETTER_POUCH.get());
			}
		});

		addPlayerInventory(playerInventory, GuiLayout.Decomposer.playerInvX(),
			GuiLayout.Decomposer.INV_Y, GuiLayout.Decomposer.HOTBAR_Y);
	}

	private static Container containerAt(Inventory playerInventory, BlockPos pos) {
		BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(pos);
		if (blockEntity instanceof DecomposerBlockEntity decomposer) {
			return decomposer;
		}
		return new SimpleContainer(DecomposerBlockEntity.SLOTS);
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id != BUTTON_DECOMPOSE) {
			return false;
		}
		boolean success = DecomposeService.decompose(this.container, player);
		if (success) {
			this.broadcastChanges();
		}
		return success;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();
			if (index < PLAYER_START) {
				if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, PLAYER_START, false)) {
				return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return result;
	}

	@Override
	public boolean stillValid(Player player) {
		if (this.container instanceof BlockEntity blockEntity) {
			return stillValid(this.access, player, blockEntity.getBlockState().getBlock());
		}
		return true;
	}
}