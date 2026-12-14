package io.github.ghfoxmy.lettercraft.common;

import io.github.ghfoxmy.lettercraft.util.WordTable;

/**
 * 工作台界面的尺寸与槽位坐标定义。
 *
 * <p>坐标集中在此处定义，菜单（服务端槽位）与界面（客户端绘制）均从此处取值，避免两处常量漂移。
 * 面板与工作台自有槽位由代码绘制，玩家物品栏段直接铺原版 {@code inventory.png} 的对应区域，
 * 因此界面没有随包贴图，也不存在贴图与槽位对不齐的问题。</p>
 *
 * <p>合成台格位数量不写死：取词表中最长单词的字母数（当前为
 * {@code WAYFINDERARMORTRIMSMITHINGTEMPLATE}，34 个字母）。每行最多 12 格，宽度因此封顶，
 * 超出部分换行（34 个字母为 12 + 12 + 10，最后一行居中）。</p>
 */
public final class GuiLayout {

	private GuiLayout() {
	}

	/** 单个槽位（含外框）的边长，与原版一致。 */
	public static final int SLOT = 18;

	/** 相邻槽位的间距。 */
	public static final int PITCH = 18;

	/** 原版 inventory.png 中玩家背包段的尺寸与起点：只含 3 行背包 + 快捷栏。 */
	public static final int VANILLA_INV_WIDTH = 176;
	public static final int VANILLA_INV_HEIGHT = 83;
	public static final int VANILLA_INV_U = 0;
	public static final int VANILLA_INV_V = 83;

	/** 玩家背包左上角 x 坐标。 */
	public static final int INV_X = 8;

	/** 字母分解工作台。 */
	public static final class Decomposer {
		public static final int WIDTH = 176;
		public static final int HEIGHT = 166;

		public static final int INPUT_X = 26;
		public static final int INPUT_Y = 30;

		public static final int BUTTON_X = 94;
		public static final int BUTTON_Y = 29;
		public static final int BUTTON_WIDTH = 74;
		public static final int BUTTON_HEIGHT = 20;

		public static final int STRIP_X = 7;
		public static final int STRIP_Y = 51;
		public static final int STRIP_WIDTH = 162;
		public static final int STRIP_HEIGHT = 18;
		public static final int TEXT_X = 10;
		public static final int TEXT_Y = 56;
		public static final int STRIP_RIGHT = 166;

		public static final int LABEL_Y = 72;
		public static final int INV_X = GuiLayout.INV_X;
		public static final int INV_Y = 84;
		public static final int HOTBAR_Y = 142;

		/** 玩家背包首列在面板内的 x 坐标：原版背包段在面板里居中。 */
		public static int playerInvX() {
			return (WIDTH - GuiLayout.VANILLA_INV_WIDTH) / 2 + GuiLayout.INV_X;
		}

		private Decomposer() {
		}
	}

	/** 字母合成工作台。 */
	public static final class Composer {
		/** 格位数量下限：词表加载前的布局按此值计算，避免出现零格位。 */
		public static final int MIN_LETTERS = 20;

		/** 词表中最长单词的字母数。 */
		public static final int MAX_LETTERS = Math.max(MIN_LETTERS, WordTable.MAX_WORD_LENGTH);

		/** 每行最多格数，决定面板宽度的上限。 */
		public static final int MAX_COLS = 12;

		/** 实际列数。 */
		public static final int COLS = Math.min(MAX_COLS, MAX_LETTERS);

		/** 行数（向上取整）。 */
		public static final int ROWS = (MAX_LETTERS + COLS - 1) / COLS;

		/** 字母格数量。 */
		public static final int INPUT_SLOTS = MAX_LETTERS;

		public static final int OUTPUT_SLOT = INPUT_SLOTS;
		public static final int CONTAINER_SLOTS = INPUT_SLOTS + 1;

		public static final int GRID_X = GuiLayout.INV_X;
		public static final int GRID_Y = 20;
		public static final int GRID_ROW_GAP = 20;

		/** 字母格区域的下边缘。 */
		public static final int GRID_BOTTOM = GRID_Y + ROWS * GRID_ROW_GAP;

		/** 面板宽度：左边距 + 字母格 + 间隙 + 成果槽 + 右边距。 */
		public static final int WIDTH = GRID_X + COLS * PITCH + 2 + SLOT + 8;

		/** 成果槽位于字母格右侧。 */
		public static final int OUTPUT_X = GRID_X + COLS * PITCH + 2;
		public static final int OUTPUT_Y = GRID_BOTTOM - 2;

		public static final int STRIP_X = 7;
		public static final int STRIP_Y = GRID_BOTTOM - 1;
		public static final int STRIP_WIDTH = OUTPUT_X - STRIP_X - 12;
		public static final int STRIP_HEIGHT = 18;
		public static final int TEXT_X = 10;
		public static final int TEXT_Y = STRIP_Y + 5;
		public static final int STRIP_RIGHT = STRIP_X + STRIP_WIDTH - 4;

		public static final int ARROW_X = STRIP_X + STRIP_WIDTH + 2;
		public static final int ARROW_Y = STRIP_Y + 5;

		/** 三个按钮（合成、清空、配方书）平分面板宽度。 */
		public static final int BUTTON_Y = STRIP_Y + 22;
		public static final int BUTTON_HEIGHT = 20;
		public static final int BUTTON_WIDTH = (WIDTH - 24) / 3;
		public static final int BUTTON_COMBINE_X = 8;
		public static final int BUTTON_CLEAR_X = BUTTON_COMBINE_X + BUTTON_WIDTH + 4;
		public static final int BUTTON_BOOK_X = BUTTON_CLEAR_X + BUTTON_WIDTH + 4;

		public static final int LABEL_Y = BUTTON_Y + 23;
		public static final int INV_X = GuiLayout.INV_X;
		public static final int INV_Y = LABEL_Y + 12;
		public static final int HOTBAR_Y = INV_Y + 60;

		/** 面板底边与原版背包段的底边对齐，避免物品栏下方留一条空白。 */
		public static final int HEIGHT = INV_Y + GuiLayout.VANILLA_INV_HEIGHT - 1;

		/** 玩家背包首列在面板内的 x 坐标：原版背包段在面板里居中。 */
		public static int playerInvX() {
			return (WIDTH - GuiLayout.VANILLA_INV_WIDTH) / 2 + GuiLayout.INV_X;
		}

		/** 配方书：位于界面右侧的独立面板，不遮挡字母格。 */
		public static final int BOOK_WIDTH = 140;
		public static final int BOOK_HEIGHT = HEIGHT - 34;
		public static final int BOOK_Y = 16;

		/** 界面右边缘与配方书之间的间距。 */
		public static final int BOOK_GAP = 4;

		/** 格位所在行。 */
		public static int rowOf(int index) {
			return index / COLS;
		}

		/** 该行实际格数，末行可能不满。 */
		public static int slotsInRow(int row) {
			return Math.max(0, Math.min(COLS, INPUT_SLOTS - row * COLS));
		}

		/** 格位 x 坐标，末行不满时整体居中。 */
		public static int slotX(int index) {
			int inset = (COLS - slotsInRow(rowOf(index))) * PITCH / 2;
			return GRID_X + (index % COLS) * PITCH + inset;
		}

		/** 格位 y 坐标。 */
		public static int slotY(int index) {
			return GRID_Y + rowOf(index) * GRID_ROW_GAP;
		}

		private Composer() {
		}
	}
}
