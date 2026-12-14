package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.util.ComposeService;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.WordEntry;
import io.github.ghfoxmy.lettercraft.util.WordTable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 合成台右侧的配方书面板。
 *
 * <p>面板固定在合成台界面右侧，不遮挡字母格。顶部为原版风格的分类页签
 * （食物、药品、战斗、红石、工具、材料、方块），每个分类独立分页；背包与储存袋中的字母
 * 满足需求的条目以绿色边框高亮，点击后自动摆盘。</p>
 */
public final class RecipeBookPanel {

	public static final int WIDTH = GuiLayout.Composer.BOOK_WIDTH;
	public static final int HEIGHT = GuiLayout.Composer.BOOK_HEIGHT;

	/** 每行 5 格：书板 140 宽，5×26 = 130，左右各留 5。 */
	private static final int COLS = 5;
	private static final int PITCH = 26;
	private static final int CELL = 20;
	private static final int PAD_LEFT = 6;

	/** 搜索框：位于标题行与格子区之间。 */
	private static final int FIELD_X = 6;
	private static final int FIELD_Y = 15;
	private static final int FIELD_H = 13;

	/** 格子区顶边，让出标题行与搜索框。 */
	private static final int GRID_TOP = 32;
	private static final int TAB_WIDTH = 14;
	private static final int TAB_HEIGHT = 13;

	private static final int BG = 0xFFF2E6C8;
	private static final int BORDER = 0xFF7A6238;
	private static final int INK = 0xFF5A4A2E;
	private static final int FIELD_BG = 0xFFFFFBEF;
	private static final int FIELD_LINE = 0xFFCDBB96;
	private static final int TAB_ON = 0xFFE3D3AF;
	private static final int TAB_OFF = 0xFF8E8E8E;
	private static final int CRAFTABLE = 0xFF3E7A3E;
	private static final int DIM = 0xA0F2E6C8;
	/** 创造专属条目的角标颜色。 */
	private static final int CREATIVE_DOT = 0xFFB04FD8;
	/** 搜索框可输入的最大字符数。 */
	private static final int QUERY_LIMIT = 24;

	private boolean open;
	private int tab;
	private int page;
	private String query = "";

	public boolean isOpen() {
		return this.open;
	}

	public void toggle() {
		this.open = !this.open;
		this.page = 0;
	}

	public void close() {
		this.open = false;
	}

	/** 当前搜索词，空白表示按分类浏览。 */
	public String query() {
		return this.query;
	}

	public boolean hasQuery() {
		return !this.query.isBlank();
	}

	/** 追加一个可见字符；超出长度上限或不可打印时忽略。 */
	public boolean appendQuery(char c) {
		if (!Character.isLetterOrDigit(c) && c != ' ' && c != '-' && c != '_') {
			return false;
		}
		if (this.query.length() >= QUERY_LIMIT) {
			return true;
		}
		this.query += Character.toUpperCase(c);
		this.page = 0;
		return true;
	}

	/** 删除最后一个字符；已经为空时返回 false，让调用方决定是否关闭面板。 */
	public boolean backspace() {
		if (this.query.isEmpty()) {
			return false;
		}
		this.query = this.query.substring(0, this.query.length() - 1);
		this.page = 0;
		return true;
	}

	public void clearQuery() {
		this.query = "";
		this.page = 0;
	}

	private static List<String> categories() {
		return WordTable.categories();
	}

	private static int rows() {
		return Math.max(1, (HEIGHT - GRID_TOP - 22) / PITCH);
	}

	private static int perPage() {
		return COLS * rows();
	}

	private List<Integer> currentIndexes() {
		if (this.hasQuery()) {
			return WordTable.search(this.query);
		}
		List<String> categories = categories();
		if (this.tab >= categories.size()) {
			this.tab = 0;
		}
		return categories.isEmpty() ? List.of() : WordTable.indexesOf(categories.get(this.tab));
	}

	private int pageCount() {
		int size = currentIndexes().size();
		return Math.max(1, (size + perPage() - 1) / perPage());
	}

	public void scroll(double delta) {
		if (!this.open) {
			return;
		}
		int pages = pageCount();
		if (pages > 1) {
			this.page = Math.floorMod(this.page + (delta > 0 ? -1 : 1), pages);
		}
	}

	/** 画整个面板；(panelX, panelY) 是面板左上角在屏幕上的位置。 */
	public void render(GuiGraphics graphics, Font font, int panelX, int panelY,
			int mouseX, int mouseY, Player player) {
		int[] owned = player == null ? new int[LetterMath.LETTER_COUNT] : ComposeService.countLetters(player);
		List<String> categories = categories();
		int pages = pageCount();
		if (this.page >= pages) {
			this.page = pages - 1;
		}

		graphics.pose().pushPose();
		graphics.pose().translate((float) panelX, (float) panelY, 0.0F);

		// 分类页签：画在面板上沿，像原版配方书那样和纸面连在一起
		int tabsWidth = categories.size() * TAB_WIDTH;
		int tabX = (WIDTH - tabsWidth) / 2;
		for (int i = 0; i < categories.size(); i++) {
			int x = tabX + i * TAB_WIDTH;
			boolean active = i == this.tab;
			int color = active ? TAB_ON : TAB_OFF;
			graphics.fill(x, -TAB_HEIGHT, x + TAB_WIDTH - 1, 1, color);
			graphics.fill(x, -TAB_HEIGHT, x + 1, 1, 0xFFFFFFFF);
			graphics.fill(x + TAB_WIDTH - 2, -TAB_HEIGHT, x + TAB_WIDTH - 1, 1, 0xFF5E4E33);
			String label = shortLabel(WordTable.categoryLabel(categories.get(i)));
			graphics.drawString(font, label,
				x + (TAB_WIDTH - 1 - font.width(label)) / 2, -TAB_HEIGHT + 3,
				active ? INK : 0xFFE8E8E8, false);
		}

		// 纸面
		graphics.fill(-1, -1, WIDTH + 1, HEIGHT + 1, BORDER);
		graphics.fill(0, 0, WIDTH, HEIGHT, BG);
		graphics.fill(0, 0, WIDTH, 1, 0xFFCBB68C);

		// 标题：分类名（搜索时为结果条数） + 页码
		String title = this.hasQuery()
			? Component.translatable("gui.lettercraft.search_title").getString()
			: (categories.isEmpty() ? "" : WordTable.categoryLabel(categories.get(this.tab)));
		graphics.drawString(font, title, PAD_LEFT, 5, INK, false);
		String pageText = (this.page + 1) + "/" + pages;
		graphics.drawString(font, pageText, WIDTH - 4 - font.width(pageText), 5, INK, false);

		// 搜索框：始终可输入，空白时显示占位提示
		graphics.fill(FIELD_X, FIELD_Y, WIDTH - FIELD_X, FIELD_Y + FIELD_H, FIELD_BG);
		border(graphics, FIELD_X, FIELD_Y, WIDTH - FIELD_X * 2, FIELD_H, FIELD_LINE);
		String fieldText = this.query;
		int fieldColor = INK;
		if (fieldText.isEmpty()) {
			fieldText = Component.translatable("gui.lettercraft.search_hint").getString();
			fieldColor = 0xFFA08A62;
		}
		int fieldInner = WIDTH - FIELD_X * 2 - 8;
		while (!fieldText.isEmpty() && font.width(fieldText) > fieldInner) {
			fieldText = fieldText.substring(1);
		}
		graphics.drawString(font, fieldText, FIELD_X + 3, FIELD_Y + 3, fieldColor, false);
		if (this.hasQuery()) {
			int caretX = FIELD_X + 3 + font.width(fieldText) + 1;
			graphics.fill(caretX, FIELD_Y + 3, caretX + 1, FIELD_Y + FIELD_H - 3, INK);
		}

		int rows = rows();
		int perPage = COLS * rows;
		List<Integer> indexes = currentIndexes();
		int start = this.page * perPage;
		int hoveredRecipe = -1;

		for (int slot = 0; slot < perPage; slot++) {
			int row = slot / COLS;
			int col = slot % COLS;
			int x = PAD_LEFT + col * PITCH;
			int y = GRID_TOP + row * PITCH;
			int position = start + slot;
			boolean inside = pointIn(mouseX - panelX, mouseY - panelY, x, y, CELL, CELL);
			if (inside && position < indexes.size()) {
				hoveredRecipe = indexes.get(position);
			}
			if (position >= indexes.size()) {
				continue;
			}
			WordEntry entry = WordTable.recipeAt(indexes.get(position));
			if (entry == null) {
				continue;
			}
			boolean craftable = craftable(entry, owned);
			graphics.fill(x, y, x + CELL, y + CELL, 0xFFE8DCC0);
			graphics.fill(x, y, x + CELL, y + 1, 0xFFCDBB96);
			graphics.fill(x, y, x + 1, y + CELL, 0xFFCDBB96);
			graphics.renderItem(new ItemStack(entry.item()), x + 2, y + 2);
			if (craftable) {
				border(graphics, x, y, CELL, CELL, CRAFTABLE);
			} else {
				graphics.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, DIM);
			}
			if (entry.creative()) {
				graphics.fill(x + CELL - 4, y + 2, x + CELL - 2, y + 4, CREATIVE_DOT);
			}
			if (inside && craftable) {
				border(graphics, x, y, CELL, CELL, 0xFFFFFFFF);
			}
		}

		// 空列表提示：搜索无结果或分类为空时给出明确反馈，而不是留一片格子
		if (indexes.isEmpty()) {
			String empty = this.hasQuery()
				? Component.translatable("gui.lettercraft.search_empty").getString()
				: Component.translatable("gui.lettercraft.book_empty").getString();
			graphics.drawString(font, empty, (WIDTH - font.width(empty)) / 2,
				GRID_TOP + rows() * PITCH / 2, 0xFF9A8560, false);
		}

		// 底部翻页
		int bottom = HEIGHT - 13;
		graphics.drawString(font, "<", PAD_LEFT, bottom, INK, false);
		graphics.drawString(font, ">", WIDTH - PAD_LEFT - font.width(">"), bottom, INK, false);
		String range = indexes.isEmpty() ? "—" : (start + 1) + "-" + Math.min(start + perPage, indexes.size());
		graphics.drawString(font, range, (WIDTH - font.width(range)) / 2, bottom, 0xFF8A7654, false);

		// 悬停提示
		if (hoveredRecipe >= 0) {
			WordEntry entry = WordTable.recipeAt(hoveredRecipe);
			if (entry != null) {
				List<Component> lines = new ArrayList<>();
				lines.add(new ItemStack(entry.item()).getHoverName());
				lines.add(Component.translatable("gui.lettercraft.book_word", entry.name())
					.withStyle(ChatFormatting.GOLD));
				lines.add(Component.translatable("gui.lettercraft.book_meta", entry.categoryZh(),
					entry.letterCount()).withStyle(ChatFormatting.GRAY));
				if (entry.creative()) {
					lines.add(Component.translatable("tooltip.lettercraft.creative")
						.withStyle(ChatFormatting.LIGHT_PURPLE));
				}
				if (!ComposeService.craftAllowed(entry)) {
					lines.add(Component.translatable("gui.lettercraft.book_creative_blocked")
						.withStyle(ChatFormatting.RED));
				} else if (craftable(entry, owned)) {
					lines.add(Component.translatable("gui.lettercraft.book_click")
						.withStyle(ChatFormatting.GREEN));
				} else {
					lines.add(Component.translatable("gui.lettercraft.book_missing", missing(entry, owned))
						.withStyle(ChatFormatting.RED));
				}
				graphics.renderComponentTooltip(font, lines, mouseX - panelX, mouseY - panelY);
			}
		}

		// 悬停页签时说明是哪个分类
		int hoveredTab = tabAt(mouseX - panelX, mouseY - panelY);
		if (hoveredTab >= 0 && hoveredTab < categories.size()) {
			String label = WordTable.categoryLabel(categories.get(hoveredTab));
			int count = WordTable.indexesOf(categories.get(hoveredTab)).size();
			graphics.renderComponentTooltip(font,
				List.of(Component.translatable("gui.lettercraft.book_tab", label, count)),
				mouseX - panelX, mouseY - panelY);
		}

		graphics.pose().popPose();
	}

	/** 点面板或页签；返回 true 表示这次点击被配方书吃掉了。 */
	public boolean mouseClicked(double mouseX, double mouseY, int panelX, int panelY, Player player,
			IntConsumer onClick) {
		if (!this.open) {
			return false;
		}
		double x = mouseX - panelX;
		double y = mouseY - panelY;

		int hitTab = tabAt(x, y);
		if (hitTab >= 0) {
			this.tab = hitTab;
			this.page = 0;
			return true;
		}

		boolean inside = x >= -1 && x < WIDTH + 1 && y >= -TAB_HEIGHT && y < HEIGHT + 1;
		if (!inside) {
			this.open = false;
			return true;
		}

		int rows = rows();
		int perPage = COLS * rows;
		int start = this.page * perPage;
		List<Integer> indexes = currentIndexes();
		int[] owned = player == null ? new int[LetterMath.LETTER_COUNT] : ComposeService.countLetters(player);

		// 搜索框照常吃掉点击，避免误触到框后的格子
		if (pointIn(x, y, FIELD_X, FIELD_Y, WIDTH - FIELD_X * 2, FIELD_H)) {
			return true;
		}

		// 底部左右箭头
		if (y >= HEIGHT - 15) {
			if (x < WIDTH / 2) {
				this.page = Math.floorMod(this.page - 1, pageCount());
			} else {
				this.page = Math.floorMod(this.page + 1, pageCount());
			}
			return true;
		}

		for (int slot = 0; slot < perPage; slot++) {
			int row = slot / COLS;
			int col = slot % COLS;
			int cellX = PAD_LEFT + col * PITCH;
			int cellY = GRID_TOP + row * PITCH;
			if (!pointIn(x, y, cellX, cellY, CELL, CELL)) {
				continue;
			}
			int position = start + slot;
			if (position >= indexes.size()) {
				return true;
			}
			// 字母不足时也发送请求：服务端会回一条说明缺哪些字母，比点了没反应更好懂
			onClick.accept(indexes.get(position));
			return true;
		}
		return true;
	}

	/** 回车快捷摆盘：在结果中找第一条当前可合成的词条，交给 {@code onClick}。 */
	public boolean fillFirst(Player player, IntConsumer onClick) {
		if (!this.open) {
			return false;
		}
		int[] owned = player == null ? new int[LetterMath.LETTER_COUNT] : ComposeService.countLetters(player);
		for (int index : currentIndexes()) {
			WordEntry entry = WordTable.recipeAt(index);
			if (entry != null && craftable(entry, owned)) {
				onClick.accept(index);
				return true;
			}
		}
		return false;
	}

	private int tabAt(double x, double y) {
		List<String> categories = categories();
		if (categories.isEmpty() || y > 0 || y < -TAB_HEIGHT) {
			return -1;
		}
		int tabsWidth = categories.size() * TAB_WIDTH;
		int tabX = (WIDTH - tabsWidth) / 2;
		if (x < tabX || x >= tabX + tabsWidth) {
			return -1;
		}
		return (int) ((x - tabX) / TAB_WIDTH);
	}

	private static String shortLabel(String label) {
		return label.isEmpty() ? "?" : label.substring(0, 1);
	}

	private static boolean craftable(WordEntry entry, int[] owned) {
		if (!ComposeService.craftAllowed(entry)) {
			return false;
		}
		int[] need = LetterMath.counts(entry.word());
		for (int i = 0; i < LetterMath.LETTER_COUNT; i++) {
			if (owned[i] < need[i]) {
				return false;
			}
		}
		return true;
	}

	private static String missing(WordEntry entry, int[] owned) {
		int[] need = LetterMath.counts(entry.word());
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < LetterMath.LETTER_COUNT; i++) {
			if (owned[i] < need[i]) {
				if (builder.length() > 0) {
					builder.append(' ');
				}
				builder.append(LetterMath.letterOf(i)).append('×').append(need[i] - owned[i]);
			}
		}
		return builder.toString();
	}

	private static boolean pointIn(double x, double y, int rx, int ry, int width, int height) {
		return x >= rx && x < rx + width && y >= ry && y < ry + height;
	}

	private static void border(GuiGraphics graphics, int x, int y, int width, int height, int color) {
		graphics.fill(x, y, x + width, y + 1, color);
		graphics.fill(x, y + height - 1, x + width, y + height, color);
		graphics.fill(x, y, x + 1, y + height, color);
		graphics.fill(x + width - 1, y, x + width, y + height, color);
	}
}