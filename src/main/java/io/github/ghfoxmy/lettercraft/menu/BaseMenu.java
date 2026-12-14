package io.github.ghfoxmy.lettercraft.menu;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/**
 * 工作台菜单的公共基类，统一玩家背包与快捷栏的槽位布局。
 */
public abstract class BaseMenu extends AbstractContainerMenu {

	protected BaseMenu(MenuType<?> type, int containerId) {
		super(type, containerId);
	}

	/**
	 * 添加玩家背包 3×9 与快捷栏槽位。
	 *
	 * @param inventoryX 背包首列 x 坐标，行间距与列间距取自 {@link GuiLayout#PITCH}
	 * @param inventoryY 背包首行 y 坐标
	 * @param hotbarY    快捷栏 y 坐标
	 */
	protected void addPlayerInventory(Inventory playerInventory, int inventoryX, int inventoryY, int hotbarY) {
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
					inventoryX + col * GuiLayout.PITCH, inventoryY + row * GuiLayout.PITCH));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, inventoryX + col * GuiLayout.PITCH, hotbarY));
		}
	}
}
