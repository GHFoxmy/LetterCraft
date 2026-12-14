package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.menu.ComposerMenu;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * 字母合成工作台界面：顶部为单词纸条，中部为字母格与操作按钮，底部为玩家背包。
 *
 * <p>配方书固定在界面右侧，由「配方书」按钮控制显隐，不遮挡字母格。</p>
 */
public class ComposerScreen extends AbstractContainerScreen<ComposerMenu> {

	private final RecipeBookPanel book = new RecipeBookPanel();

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
				button -> sendButton(ComposerMenu.BUTTON_COMBINE))
			.bounds(this.leftPos + GuiLayout.Composer.BUTTON_COMBINE_X,
				this.topPos + GuiLayout.Composer.BUTTON_Y,
				GuiLayout.Composer.BUTTON_WIDTH, GuiLayout.Composer.BUTTON_HEIGHT)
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
			this.book.render(graphics, this.font, this.bookX(), this.bookY(), mouseX, mouseY,
				this.minecraft == null ? null : this.minecraft.player);
		}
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
		graphics.drawString(this.font, this.playerInventoryTitle, 8, GuiLayout.Composer.LABEL_Y, GuiPaint.INK, false);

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
		int color;
		ItemStack preview = this.menu.previewResult();
		if (!preview.isEmpty()) {
			line = Component.translatable("gui.lettercraft.spelling", spelled, preview.getHoverName());
			color = 0x2E6B2E;
		} else {
			line = Component.translatable("gui.lettercraft.not_a_word", spelled);
			color = 0xA34A1E;
		}

		// 长单词与物品名同时显示会超出纸条宽度：先退化为仅显示拼写，再退化为截断拼写。
		int available = right - textX;
		if (this.font.width(line) > available) {
			line = Component.translatable("gui.lettercraft.spelling_only", spelled);
		}
		if (this.font.width(line) > available) {
			line = Component.literal(this.font.plainSubstrByWidth(spelled, available - 6) + "…");
		}

		Component count = Component.translatable("gui.lettercraft.letter_count", LetterMath.total(spelled));
		graphics.drawString(this.font, line, textX, textY, color, false);
		if (this.font.width(line) + this.font.width(count) + 8 <= available) {
			graphics.drawString(this.font, count, right - this.font.width(count), textY, 0x6A5A3A, false);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (this.book.isOpen() && this.book.mouseClicked(mouseX, mouseY, this.bookX(), this.bookY(),
				this.minecraft == null ? null : this.minecraft.player,
				index -> sendButton(ComposerMenu.BOOK_BASE + index))) {
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		if (this.book.isOpen()
			&& mouseX >= this.bookX() && mouseX < this.bookX() + RecipeBookPanel.WIDTH
			&& mouseY >= this.bookY() - 14 && mouseY < this.bookY() + RecipeBookPanel.HEIGHT) {
			this.book.scroll(delta);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, delta);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == 256 && this.book.isOpen()) {
			this.book.close();
			this.rebuildWidgets();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}