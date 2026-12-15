package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.menu.ComposerMenu;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.WordTable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * 字母合成工作台界面：顶部为单词纸条，中部为字母格与操作按钮，底部为玩家背包。
 *
 * <p>配方书固定在界面右侧，由「配方书」按钮控制显隐，不遮挡字母格。配方书的搜索框使用
 * 输入框组件，支持光标移动、选中与复制粘贴；「合成」按钮在按住 Shift 时一次合成到上限。</p>
 */
public class ComposerScreen extends AbstractContainerScreen<ComposerMenu> {

	private final RecipeBookPanel book = new RecipeBookPanel();

	/** 配方书搜索框；面板收起时为 {@code null}。 */
	private EditBox searchField;

	public ComposerScreen(ComposerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = GuiLayout.Composer.WIDTH;
		this.imageHeight = GuiLayout.Composer.HEIGHT;
		this.inventoryLabelY = GuiLayout.Composer.LABEL_Y;
	}

	@Override
	protected void init() {
		super.init();
		// 配方书展开时界面整体左移，使工作台与配方书共同居中。
		int extra = this.book.isOpen() ? RecipeBookPanel.WIDTH + GuiLayout.Composer.BOOK_GAP : 0;
		this.leftPos = Math.max(2, (this.width - (this.imageWidth + extra)) / 2);
		this.topPos = Math.max(2, (this.height - this.imageHeight) / 2);

		this.addRenderableWidget(Button.builder(Component.translatable("gui.lettercraft.combine"),
				button -> sendButton(hasShiftDown()
					? ComposerMenu.BUTTON_COMBINE_ALL
					: ComposerMenu.BUTTON_COMBINE))
			.bounds(this.leftPos + GuiLayout.Composer.BUTTON_COMBINE_X,
				this.topPos + GuiLayout.Composer.BUTTON_Y,
				GuiLayout.Composer.BUTTON_WIDTH, GuiLayout.Composer.BUTTON_HEIGHT)
			.tooltip(Tooltip.create(Component.translatable("gui.lettercraft.combine_tip")))
			.build());

		this.addRenderableWidget(Button.builder(Component.translatable("gui.lettercraft.clear"),
				button -> sendButton(ComposerMenu.BUTTON_CLEAR))
			.bounds(this.leftPos + GuiLayout.Composer.BUTTON_CLEAR_X,
				this.topPos + GuiLayout.Composer.BUTTON_Y,
				GuiLayout.Composer.BUTTON_WIDTH, GuiLayout.Composer.BUTTON_HEIGHT)
			.build());

		this.addRenderableWidget(Button.builder(
				Component.translatable(this.book.isOpen()
					? "gui.lettercraft.recipe_book_close"
					: "gui.lettercraft.recipe_book"),
				button -> {
					this.book.toggle();
					this.rebuildWidgets();
				})
			.bounds(this.leftPos + GuiLayout.Composer.BUTTON_BOOK_X,
				this.topPos + GuiLayout.Composer.BUTTON_Y,
				GuiLayout.Composer.BUTTON_WIDTH, GuiLayout.Composer.BUTTON_HEIGHT)
			.build());

		this.searchField = this.book.isOpen() ? this.createSearchField() : null;
	}

	/** 在配方书搜索框的位置创建输入框组件，并把它接到面板的查询状态上。 */
	private EditBox createSearchField() {
		EditBox field = new EditBox(this.font,
			this.bookX() + RecipeBookPanel.FIELD_X + 3,
			this.bookY() + RecipeBookPanel.FIELD_Y + 3,
			RecipeBookPanel.FIELD_W - 6, 9,
			Component.translatable("gui.lettercraft.search_hint"));
		field.setBordered(false);
		field.setMaxLength(RecipeBookPanel.QUERY_LIMIT);
		field.setTextColor(0xFF5A4A2E);
		field.setFilter(text -> text.length() <= RecipeBookPanel.QUERY_LIMIT
			&& text.chars().allMatch(c -> RecipeBookPanel.isSearchChar((char) c)));
		field.setValue(this.book.query());
		field.setResponder(this.book::setQuery);
		field.setFocused(true);
		// 只登记为子组件，不参与通用渲染：面板纸面先画，输入框后画，避免被纸面盖住。
		this.addWidget(field);
		return field;
	}

	private void sendButton(int id) {
		if (this.minecraft != null && this.minecraft.gameMode != null) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
		}
	}

	private int bookX() {
		return this.leftPos + this.imageWidth + GuiLayout.Composer.BOOK_GAP;
	}

	private int bookY() {
		return this.topPos + GuiLayout.Composer.BOOK_Y;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		// 配方书位于面板外侧，最后绘制，不会遮挡字母格。
		if (this.book.isOpen()) {
			if (this.searchField != null) {
				this.searchField.tick();
			}
			this.book.render(graphics, this.font, this.bookX(), this.bookY(), mouseX, mouseY,
				this.minecraft == null ? null : this.minecraft.player);
			if (this.searchField != null) {
				this.searchField.render(graphics, mouseX, mouseY, partialTick);
			}
		}
		SlotTips.render(graphics, this.font, this.menu, this.hoveredSlot,
			this.leftPos, this.topPos, this.menu.getCarried().isEmpty(), mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.pose().pushPose();
		graphics.pose().translate((float) this.leftPos, (float) this.topPos, 0.0F);
		GuiPaint.panel(graphics, this.imageWidth, this.imageHeight);
		GuiPaint.header(graphics, this.imageWidth);
		GuiPaint.paperStrip(graphics, GuiLayout.Composer.STRIP_X, GuiLayout.Composer.STRIP_Y,
			GuiLayout.Composer.STRIP_WIDTH, GuiLayout.Composer.STRIP_HEIGHT);
		GuiPaint.slots(graphics, this.menu);
		GuiPaint.arrowRight(graphics, GuiLayout.Composer.ARROW_X, GuiLayout.Composer.ARROW_Y);
		graphics.pose().popPose();
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.title, 8, 6, GuiPaint.INK, false);
		graphics.drawString(this.font, this.playerInventoryTitle,
			GuiLayout.Composer.playerInvX(), GuiLayout.Composer.LABEL_Y, GuiPaint.INK, false);

		int textX = GuiLayout.Composer.TEXT_X;
		int textY = GuiLayout.Composer.TEXT_Y;
		int right = GuiLayout.Composer.STRIP_RIGHT;

		String spelled = this.menu.currentSequence();
		if (spelled.isEmpty()) {
			graphics.drawString(this.font, Component.translatable("gui.lettercraft.hint_spell"),
				textX, textY, 0x9A8A6A, false);
			return;
		}

		Component line;
		Component count;
		int color;
		ItemStack preview = this.menu.previewResult();
		if (!preview.isEmpty()) {
			line = Component.translatable("gui.lettercraft.spelling", spelled, preview.getHoverName());
			color = 0x2E6B2E;
			// 堆叠的字母可以连做多次，把次数直接写在纸条右侧
			int crafts = this.menu.craftsAvailable();
			count = crafts > 1
				? Component.translatable("gui.lettercraft.crafts", crafts)
				: Component.translatable("gui.lettercraft.letter_count", LetterMath.total(spelled));
		} else {
			int candidates = WordTable.prefixCount(spelled);
			if (candidates > 0) {
				// 还在某个单词的半途：提示还有多少条可能的词条，避免以为拼错了
				line = Component.translatable("gui.lettercraft.prefix_hint", spelled, candidates);
				color = 0x8A5A00;
			} else {
				line = Component.translatable("gui.lettercraft.not_a_word", spelled);
				color = 0xA34A1E;
			}
			count = Component.translatable("gui.lettercraft.letter_count", LetterMath.total(spelled));
		}

		// 长单词与物品名同时显示会超出纸条宽度：先退化为仅显示拼写，再退化为截断拼写。
		int available = right - textX;
		if (this.font.width(line) > available) {
			line = Component.translatable("gui.lettercraft.spelling_only", spelled);
		}
		if (this.font.width(line) > available) {
			line = Component.literal(this.font.plainSubstrByWidth(spelled, available - 6) + "…");
		}

		graphics.drawString(this.font, line, textX, textY, color, false);
		if (this.font.width(line) + this.font.width(count) + 8 <= available) {
			graphics.drawString(this.font, count, right - this.font.width(count), textY, 0x6A5A3A, false);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!this.book.isOpen()) {
			return super.mouseClicked(mouseX, mouseY, button);
		}
		// 搜索框优先：点它只移动光标，不触发后面的格子和翻页
		if (this.searchField != null && this.searchField.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		if (this.book.mouseClicked(mouseX, mouseY, this.bookX(), this.bookY(),
				this.minecraft == null ? null : this.minecraft.player,
				index -> sendButton(ComposerMenu.BOOK_BASE + index))) {
			// 点完配方继续能打字：焦点交还搜索框
			if (this.searchField != null && this.book.isOpen()) {
				this.searchField.setFocused(true);
			}
			return true;
		}
		// 点到配方书以外的区域（合成、清空、字母格、物品栏）：照常交给界面处理，
		// 配方书保持展开，按钮一次点击就能生效。
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		if (this.book.isOpen()
			&& mouseX >= this.bookX() && mouseX < this.bookX() + RecipeBookPanel.WIDTH
			&& mouseY >= this.bookY() - 14 && mouseY < this.bookY() + RecipeBookPanel.HEIGHT) {
			this.book.scroll(delta, this.minecraft == null ? null : this.minecraft.player);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, delta);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (this.book.isOpen()) {
			// 书展开时键盘归搜索框所有：先收回焦点，避免 E / Q 之类的容器快捷键误触发
			if (this.searchField != null && !this.searchField.isFocused()
				&& keyCode != 256 && keyCode != 257 && keyCode != 335) {
				this.searchField.setFocused(true);
			}
			// 退格、方向键、全选与复制粘贴交给输入框组件
			if (this.searchField != null && this.searchField.isFocused()
				&& this.searchField.keyPressed(keyCode, scanCode, modifiers)) {
				return true;
			}
			// ESC：先清空搜索词，再关书，最后才交还给原版（关界面）
			if (keyCode == 256) {
				if (this.book.hasQuery()) {
					this.book.clearQuery();
					if (this.searchField != null) {
						this.searchField.setValue("");
					}
					return true;
				}
				this.book.close();
				this.rebuildWidgets();
				return true;
			}
			// 回车：直接摆好结果里的第一条可合成配方
			if (keyCode == 257 || keyCode == 335) {
				return this.book.fillFirst(this.minecraft == null ? null : this.minecraft.player,
					index -> sendButton(ComposerMenu.BOOK_BASE + index));
			}
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean charTyped(char codePoint, int modifiers) {
		// 配方书展开时，键盘输入全部进入搜索框，不再触发容器快捷键
		if (this.book.isOpen()) {
			if (this.searchField == null) {
				return false;
			}
			// 之前在别处点过鼠标导致焦点丢失时，直接打字也能继续搜
			this.searchField.setFocused(true);
			return this.searchField.charTyped(codePoint, modifiers);
		}
		return super.charTyped(codePoint, modifiers);
	}
}
