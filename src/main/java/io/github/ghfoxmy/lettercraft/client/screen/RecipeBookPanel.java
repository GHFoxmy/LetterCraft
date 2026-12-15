package io.github.ghfoxmy.lettercraft.client.screen;

import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.util.ComposeService;
import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.WordEntry;
import io.github.ghfoxmy.lettercraft.util.WordTable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 合成台右侧的配方书面板。
 *
 * <p>面板固定在合成台界面右侧，不遮挡字母格。顶部为原版风格的分类页签
 * （食物、药品、战斗、红石、工具、材料、方块），每个分类独立分页；搜索框由界面的
 * 输入框组件驱动，可输入物品名或单词；搜索框右侧的开关用于只显示当前字母能合成的条目。
 * 背包与储存袋中的字母满足需求的条目以绿色边框高亮，点击后自动摆盘。</p>
 */
public final class RecipeBookPanel {

	public static final int WIDTH = GuiLayout.Composer.BOOK_WIDTH;
	public static final int HEIGHT = GuiLayout.Composer.BOOK_HEIGHT;

	/** 每行 5 格：书板 140 宽，5×26 = 130，左右各留 5。 */
	private static final int COLS = 5;
	private static final int PITCH = 26;
	private static final int CELL = 20;
	private static final int PAD_LEFT = 6;

	/** 搜索框：位于标题行与格子区之间，右侧让出「只显示可合成」开关。 */
	public static final int FIELD_X = 6;
	public static final int FIELD_Y = 15;
	public static final int FIELD_H = 13;
	private static final int TOGGLE_W = 13;
	public static final int FIELD_W = WIDTH - FIELD_X * 2 - TOGGLE_W - 2;
	private static final int TOGGLE_X = FIELD_X + FIELD_W + 2;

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
	public static final int QUERY_LIMIT = 24;

	/** 当前语言下每个条目的物品名（小写）缓存；切换语言时清空。 */
	private static final Map<Integer, String> DISPLAY_NAMES = new HashMap<>();
	private static String displayLanguage = "";

	private boolean open;
	private int tab;
	private int page;
	private String query = "";
	private boolean craftableOnly;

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

	/** 搜索可接受的字符：字母、数字、常见分隔符，以及中文（按当前语言的物品名搜索）。 */
	public static boolean isSearchChar(char c) {
		if (Character.isISOControl(c)) {
			return false;
		}
		if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) {
			return true;
		}
		if (c == ' ' || c == '-' || c == '_' || c == '\'') {
			return true;
		}
		// 中日韩统一表意文字：直接输入中文物品名也能搜
		return Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN;
	}

	/** 由输入框组件回写搜索词；只保留可搜索的字符，英文统一大写，与词表一致。 */
	public void setQuery(String value) {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < value.length() && builder.length() < QUERY_LIMIT; i++) {
			char c = value.charAt(i);
			if (isSearchChar(c)) {
				builder.append(Character.toUpperCase(c));
			}
		}
		String cleaned = builder.toString();
		if (!cleaned.equals(this.query)) {
			this.query = cleaned;
			this.page = 0;
		}
	}

	public void clearQuery() {
		this.query = "";
		this.page = 0;
	}

	public boolean craftableOnly() {
		return this.craftableOnly;
	}

	public void toggleCraftableOnly() {
		this.craftableOnly = !this.craftableOnly;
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

	private List<Integer> currentIndexes(Player player) {
		List<Integer> base;
		if (this.hasQuery()) {
			base = search(this.query);
		} else {
			List<String> categories = categories();
			if (this.tab >= categories.size()) {
				this.tab = 0;
			}
			base = categories.isEmpty() ? List.of() : WordTable.indexesOf(categories.get(this.tab));
		}
		// 能合成的条目照常列出；「只能分解」的条目与游戏模式无关，也照常列出（图标变暗、悬停写明原因），
		// 否则玩家在书里根本看不到烟花火箭、成书这些配方，会以为词表里没有。
		// 创造专属条目仍按当前模式隐藏，免得玩家照着摆盘再被拒。
		List<Integer> visible = new ArrayList<>(base.size());
		for (int index : base) {
			WordEntry entry = WordTable.recipeAt(index);
			if (entry == null) {
				continue;
			}
			ComposeService.DenyReason denial = ComposeService.denyReason(entry, player);
			if (denial == ComposeService.DenyReason.NONE || denial == ComposeService.DenyReason.VARIANT) {
				visible.add(index);
			}
		}
		if (!this.craftableOnly) {
			return visible;
		}
		int[] owned = player == null ? new int[LetterMath.LETTER_COUNT] : ComposeService.countLetters(player);
		List<Integer> filtered = new ArrayList<>();
		for (int index : visible) {
			WordEntry entry = WordTable.recipeAt(index);
			if (entry != null && craftable(entry, owned, player)) {
				filtered.add(index);
			}
		}
		return filtered;
	}

	private int pageCount(Player player) {
		int size = currentIndexes(player).size();
		return Math.max(1, (size + perPage() - 1) / perPage());
	}

	/**
	 * 搜索入口：英文单词与英文名交给词表；查询里含中文时，再按当前语言下的物品名与分类名匹配。
	 *
	 * <p>物品名来自 {@code ItemStack#getHoverName()}，也就是玩家实际在界面上看到的名字，
	 * 因此中文客户端可以直接用「苹果」「钻石剑」这类名字搜索。</p>
	 */
	private static List<Integer> search(String query) {
		List<Integer> hits = new ArrayList<>(WordTable.search(query));
		if (!hasHan(query)) {
			return hits;
		}
		String needle = query.toLowerCase(Locale.ROOT);
		String language = Minecraft.getInstance().getLanguageManager().getSelected();
		if (!language.equals(displayLanguage)) {
			DISPLAY_NAMES.clear();
			displayLanguage = language;
		}
		Set<Integer> seen = new HashSet<>(hits);
		for (int index = 0; index < WordTable.size(); index++) {
			WordEntry entry = WordTable.recipeAt(index);
			if (entry == null) {
				continue;
			}
			boolean hit = displayName(index).contains(needle) || entry.categoryZh().contains(needle);
			if (hit && seen.add(index)) {
				hits.add(index);
			}
		}
		return hits;
	}

	/** 查询是否含中文；只有含中文时才需要按本地化物品名比对。 */
	private static boolean hasHan(String query) {
		return query.chars().anyMatch(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN);
	}

	/** 当前语言下的物品名（小写），按词条下标缓存，切换语言时整体失效。 */
	private static String displayName(int index) {
		return DISPLAY_NAMES.computeIfAbsent(index, key -> {
			WordEntry entry = WordTable.recipeAt(key);
			return entry == null ? "" : WordTable.stackFor(entry).getHoverName().getString()
				.toLowerCase(Locale.ROOT);
		});
	}

	public void scroll(double delta, Player player) {
		if (!this.open) {
			return;
		}
		int pages = pageCount(player);
		if (pages > 1) {
			this.page = Math.floorMod(this.page + (delta > 0 ? -1 : 1), pages);
		}
	}

	/** 画整个面板；(panelX, panelY) 是面板左上角在屏幕上的位置。 */
	public void render(GuiGraphics graphics, Font font, int panelX, int panelY,
			int mouseX, int mouseY, Player player) {
		int[] owned = player == null ? new int[LetterMath.LETTER_COUNT] : ComposeService.countLetters(player);
		List<String> categories = categories();
		List<Integer> indexes = currentIndexes(player);
		int pages = Math.max(1, (indexes.size() + perPage() - 1) / perPage());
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

		// 搜索框底板：文字由界面上的输入框组件绘制，这里只负责纸面质感与占位提示
		graphics.fill(FIELD_X, FIELD_Y, TOGGLE_X - 2, FIELD_Y + FIELD_H, FIELD_BG);
		border(graphics, FIELD_X, FIELD_Y, FIELD_W, FIELD_H, FIELD_LINE);
		if (this.query.isEmpty()) {
			String hint = Component.translatable("gui.lettercraft.search_hint").getString();
			int inner = FIELD_W - 10;
			while (!hint.isEmpty() && font.width(hint) > inner) {
				hint = hint.substring(0, hint.length() - 1);
			}
			// 输入框常驻焦点，光标停在 FIELD_X+3：提示右移一格，避免和光标叠在一起
			graphics.drawString(font, hint, FIELD_X + 5, FIELD_Y + 3, 0xFFA08A62, false);
		}

		// 「只显示可合成」开关：关时是纸色小按钮，开时变绿并显示对勾
		boolean toggleHovered = pointIn(mouseX - panelX, mouseY - panelY, TOGGLE_X, FIELD_Y, TOGGLE_W, FIELD_H);
		graphics.fill(TOGGLE_X, FIELD_Y, TOGGLE_X + TOGGLE_W, FIELD_Y + FIELD_H,
			this.craftableOnly ? CRAFTABLE : FIELD_BG);
		border(graphics, TOGGLE_X, FIELD_Y, TOGGLE_W, FIELD_H,
			this.craftableOnly ? 0xFF2C5A2C : (toggleHovered ? INK : FIELD_LINE));
		graphics.drawString(font, "✓", TOGGLE_X + (TOGGLE_W - font.width("✓")) / 2, FIELD_Y + 3,
			this.craftableOnly ? 0xFFFFFFFF : 0xFF9A8560, false);

		int rows = rows();
		int perPage = COLS * rows;
		int start = this.page * perPage;
		int hoveredRecipe = -1;

		for (int slot = 0; slot < perPage; slot++) {
			int row = slot / COLS;
			int col = slot % COLS;
			int x = PAD_LEFT + col * PITCH;
			int y = GRID_TOP + row * PITCH;
			int position = start + slot;
			boolean inside = pointIn(mouseX - panelX, mouseY - panelY, x, y, CELL, CELL);
			if (position >= indexes.size()) {
				continue;
			}
			WordEntry entry = WordTable.recipeAt(indexes.get(position));
			if (entry == null) {
				continue;
			}
			boolean craftable = craftable(entry, owned, player);
			if (inside) {
				hoveredRecipe = indexes.get(position);
			}
			graphics.fill(x, y, x + CELL, y + CELL, 0xFFE8DCC0);
			graphics.fill(x, y, x + CELL, y + 1, 0xFFCDBB96);
			graphics.fill(x, y, x + 1, y + CELL, 0xFFCDBB96);
			graphics.renderItem(WordTable.stackFor(entry), x + 2, y + 2);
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

		// 空列表提示：搜索无结果、分类为空或筛选后无可合成条目时给出明确反馈
		if (indexes.isEmpty()) {
			String empty;
			if (this.craftableOnly) {
				empty = Component.translatable("gui.lettercraft.craftable_empty").getString();
			} else if (this.hasQuery()) {
				empty = Component.translatable("gui.lettercraft.search_empty").getString();
			} else {
				empty = Component.translatable("gui.lettercraft.book_empty").getString();
			}
			while (!empty.isEmpty() && font.width(empty) > WIDTH - 12) {
				empty = empty.substring(0, empty.length() - 1);
			}
			graphics.drawString(font, empty, (WIDTH - font.width(empty)) / 2,
				GRID_TOP + rows * PITCH / 2, 0xFF9A8560, false);
		}

		// 底部翻页
		int bottom = HEIGHT - 13;
		graphics.drawString(font, "<", PAD_LEFT, bottom, INK, false);
		graphics.drawString(font, ">", WIDTH - PAD_LEFT - font.width(">"), bottom, INK, false);
		String range = indexes.isEmpty() ? "—" : (start + 1) + "-" + Math.min(start + perPage, indexes.size());
		graphics.drawString(font, range, (WIDTH - font.width(range)) / 2, bottom, 0xFF8A7654, false);

		// 悬停提示：先把内容算好，退出面板坐标系后再按屏幕坐标绘制。
		// 面板整体做了 translate，若在面板坐标里画提示，提示会跟着偏移，靠近屏幕右边缘时整块被推出屏幕。
		List<Component> tip = null;

		if (hoveredRecipe >= 0) {
			WordEntry entry = WordTable.recipeAt(hoveredRecipe);
			if (entry != null) {
				ItemStack icon = WordTable.stackFor(entry);
				// 先放物品自己的提示行（名字、附魔等），与原版物品栏里看到的一致
				tip = new ArrayList<>(icon.getTooltipLines(player, TooltipFlag.Default.NORMAL));
				tip.add(Component.translatable("gui.lettercraft.book_word", entry.name())
					.withStyle(ChatFormatting.GOLD));
				tip.add(Component.translatable("gui.lettercraft.book_meta", entry.categoryZh(),
					entry.letterCount()).withStyle(ChatFormatting.GRAY));
				if (entry.creative()) {
					tip.add(Component.translatable("tooltip.lettercraft.creative")
						.withStyle(ChatFormatting.LIGHT_PURPLE));
				}
				ComposeService.DenyReason denial = ComposeService.denyReason(entry, player);
				if (denial == ComposeService.DenyReason.VARIANT) {
					tip.add(Component.translatable("gui.lettercraft.book_variant_blocked")
						.withStyle(ChatFormatting.RED));
				} else if (denial == ComposeService.DenyReason.MODE) {
					tip.add(Component.translatable("gui.lettercraft.book_mode_blocked")
						.withStyle(ChatFormatting.RED));
				} else if (denial == ComposeService.DenyReason.CONFIG) {
					tip.add(Component.translatable("gui.lettercraft.book_creative_blocked")
						.withStyle(ChatFormatting.RED));
				} else if (craftable(entry, owned, player)) {
					tip.add(Component.translatable("gui.lettercraft.book_click")
						.withStyle(ChatFormatting.GREEN));
					tip.add(Component.translatable("gui.lettercraft.book_click_more")
						.withStyle(ChatFormatting.DARK_GREEN));
				} else {
					tip.add(Component.translatable("gui.lettercraft.book_missing", missing(entry, owned))
						.withStyle(ChatFormatting.RED));
				}
			}
		}

		// 悬停开关时说明作用
		if (toggleHovered) {
			tip = new ArrayList<>();
			tip.add(Component.translatable("gui.lettercraft.only_craftable"));
			tip.add(Component.translatable(
					this.craftableOnly ? "gui.lettercraft.only_craftable_on" : "gui.lettercraft.only_craftable_off")
				.withStyle(ChatFormatting.GRAY));
		}

		// 悬停页签时说明是哪个分类
		int hoveredTab = tabAt(mouseX - panelX, mouseY - panelY);
		if (hoveredTab >= 0 && hoveredTab < categories.size()) {
			String label = WordTable.categoryLabel(categories.get(hoveredTab));
			int count = WordTable.indexesOf(categories.get(hoveredTab)).size();
			tip = List.of(Component.translatable("gui.lettercraft.book_tab", label, count));
		}

		graphics.pose().popPose();

		// 用屏幕坐标画提示，界面靠右时原版会自动翻到光标左侧
		if (tip != null && !tip.isEmpty()) {
			graphics.renderComponentTooltip(font, tip, mouseX, mouseY);
		}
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
			// 面板外的点击不属于配方书：不关书、也不吞掉这次点击，
			// 让「合成」「清空」、字母格与物品栏一次点击就能用。
			return false;
		}

		// 搜索框与开关：开关切换筛选，搜索框的点击已由输入框组件处理
		if (pointIn(x, y, TOGGLE_X, FIELD_Y, TOGGLE_W, FIELD_H)) {
			this.toggleCraftableOnly();
			return true;
		}
		if (pointIn(x, y, FIELD_X, FIELD_Y, FIELD_W, FIELD_H)) {
			return true;
		}

		// 底部左右箭头
		if (y >= HEIGHT - 15) {
			int pages = pageCount(player);
			if (x < WIDTH / 2) {
				this.page = Math.floorMod(this.page - 1, pages);
			} else {
				this.page = Math.floorMod(this.page + 1, pages);
			}
			return true;
		}

		int rows = rows();
		int perPage = COLS * rows;
		int start = this.page * perPage;
		List<Integer> indexes = currentIndexes(player);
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
		for (int index : currentIndexes(player)) {
			WordEntry entry = WordTable.recipeAt(index);
			if (entry != null && craftable(entry, owned, player)) {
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

	private static boolean craftable(WordEntry entry, int[] owned, Player player) {
		if (!ComposeService.craftAllowed(entry, player)) {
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
