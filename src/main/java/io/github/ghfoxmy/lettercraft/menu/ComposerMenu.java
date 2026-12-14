package io.github.ghfoxmy.lettercraft.menu;

import io.github.ghfoxmy.lettercraft.block.entity.ComposerBlockEntity;
import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import io.github.ghfoxmy.lettercraft.registry.ModMenus;
import io.github.ghfoxmy.lettercraft.util.ComposeService;
import io.github.ghfoxmy.lettercraft.util.WordEntry;
import io.github.ghfoxmy.lettercraft.util.WordTable;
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
 * 字母合成工作台的容器菜单。
 *
 * <p>包含按拼写顺序排列的字母槽（可堆叠，数量随词表最长单词变化）、1 个只读成果槽，以及配方书按钮。</p>
 */
public class ComposerMenu extends BaseMenu {

	public static final int BUTTON_COMBINE = 0;
	public static final int BUTTON_CLEAR = 1;
	/** 按住 Shift 点「合成」：一次合成到上限。 */
	public static final int BUTTON_COMBINE_ALL = 2;

	/** 配方书条目按钮 id 的起始值，实际 id 为 {@code BOOK_BASE + 词表序号}。 */
	public static final int BOOK_BASE = 1000;

	private static final int INPUT_SLOTS = GuiLayout.Composer.INPUT_SLOTS;
	private static final int OUTPUT_SLOT = GuiLayout.Composer.OUTPUT_SLOT;
	private static final int PLAYER_START = GuiLayout.Composer.CONTAINER_SLOTS;

	private final Container container;
	private final ContainerLevelAccess access;

	public ComposerMenu(int containerId, Inventory playerInventory, BlockPos pos) {
		this(containerId, playerInventory, containerAt(playerInventory, pos), pos);
	}

	public ComposerMenu(int containerId, Inventory playerInventory, Container container, BlockPos pos) {
		super(ModMenus.COMPOSER.get(), containerId);
		this.container = container;
		this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);

		// 字母槽：索引顺序即拼写顺序，允许堆叠。
		for (int index = 0; index < INPUT_SLOTS; index++) {
			this.addSlot(new Slot(container, index,
				GuiLayout.Composer.slotX(index), GuiLayout.Composer.slotY(index)) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return ModItems.isLetter(stack.getItem());
				}
			});
		}

		this.addSlot(new Slot(container, OUTPUT_SLOT,
			GuiLayout.Composer.OUTPUT_X, GuiLayout.Composer.OUTPUT_Y) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});

		addPlayerInventory(playerInventory, GuiLayout.Composer.playerInvX(),
			GuiLayout.Composer.INV_Y, GuiLayout.Composer.HOTBAR_Y);
	}

	private static Container containerAt(Inventory playerInventory, BlockPos pos) {
		BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(pos);
		if (blockEntity instanceof ComposerBlockEntity composer) {
			return composer;
		}
		return new SimpleContainer(ComposerBlockEntity.SLOTS);
	}

	/** 当前槽位拼出的字母序列，供界面显示。 */
	public String currentSequence() {
		return ComposeService.sequence(this.container, INPUT_SLOTS);
	}

	/** 当前槽位可合成的物品，供界面预览。 */
	public ItemStack previewResult() {
		return ComposeService.preview(this.container, INPUT_SLOTS);
	}

	/** 当前摆盘还能合成几次，取各格堆叠数的最小值，供界面显示。 */
	public int craftsAvailable() {
		return ComposeService.craftsAvailable(this.container, INPUT_SLOTS);
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id == BUTTON_COMBINE || id == BUTTON_COMBINE_ALL) {
			boolean crafted = ComposeService.craft(this.container, INPUT_SLOTS, OUTPUT_SLOT, player,
				id == BUTTON_COMBINE_ALL ? Integer.MAX_VALUE : 1);
			if (crafted) {
				this.broadcastChanges();
			}
			return crafted;
		}
		if (id == BUTTON_CLEAR) {
			boolean cleared = ComposeService.clear(this.container, INPUT_SLOTS, player);
			if (cleared) {
				this.broadcastChanges();
			}
			return cleared;
		}
		if (id >= BOOK_BASE) {
			WordEntry entry = WordTable.recipeAt(id - BOOK_BASE);
			if (entry == null) {
				return false;
			}
			boolean filled = ComposeService.fillFromRecipe(this.container, INPUT_SLOTS, entry, player, true);
			if (filled) {
				this.broadcastChanges();
			}
			return filled;
		}
		return false;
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
			} else if (!this.moveItemStackTo(stack, 0, INPUT_SLOTS, false)) {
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
