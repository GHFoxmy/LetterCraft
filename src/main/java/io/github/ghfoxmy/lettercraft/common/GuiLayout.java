package io.github.ghfoxmy.lettercraft.common;

import io.github.ghfoxmy.lettercraft.util.WordTable;

/**
 * 工作台界面的尺寸与槽位坐标定义。
 *
 * <p>坐标集中在此处定义，菜单（服务端槽位）与界面（客户端绘制）均从此处取值，避免两处常量漂移。
 * 所有槽位（含玩家背包与快捷栏）都由代码按 {@code Slot} 坐标逐格绘制：不铺原版
 * {@code inventory.png} 的整段贴图，所以既没有贴图自带的边框接缝，也不会出现贴图格子与
 * 物品坐标差一两个像素的问题。</p>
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

	/** 9 列物品栏的总宽度，用来把整块物品栏在面板内居中。 */
	public static final int INV_GROUP_WIDTH = 9 * PITCH;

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

		/** 快捷栏与第三行背包的间距取原版的 58。 */
		public static final int HOTBAR_Y = INV_Y + 58;

		/** 玩家背包首列在面板内的 x 坐标：整块物品栏在面板里居中。 */
		public static int playerInvX() {
			return (WIDTH - GuiLayout.INV_GROUP_WIDTH) / 2;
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
		/** 箭头纵向与成果槽中线对齐：成果槽物品区上沿 +4 正好是 7 像素高箭头的中心。 */
		public static final int ARROW_Y = OUTPUT_Y + 4;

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

		/** 快捷栏与第三行背包的间距取原版的 58：行距 18、多出的 4 像素是分隔。 */
		public static final int HOTBAR_Y = INV_Y + 58;

		/** 面板高度：物品栏底部（快捷栏下沿）再留 6 像素底边。 */
		public static final int HEIGHT = HOTBAR_Y + GuiLayout.SLOT + 6;

		/** 玩家背包首列在面板内的 x 坐标：整块物品栏在面板里居中。 */
		public static int playerInvX() {
			return (WIDTH - GuiLayout.INV_GROUP_WIDTH) / 2;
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
