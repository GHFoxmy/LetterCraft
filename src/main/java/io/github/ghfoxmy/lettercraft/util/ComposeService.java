package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.common.LettercraftConfig;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 合成逻辑：把按顺序摆放的字母还原为物品。
 *
 * <p>字母槽允许堆叠，每合成一次消耗每格 1 个字母，因此堆叠数量决定可连续合成的次数；
 * 界面上的「合成」按钮走单次合成，按住 Shift 时一次合成到上限。</p>
 */
public final class ComposeService {

	private static final int MIN_WORD_LENGTH = 2;

	/** 单个字母槽的堆叠上限，同时也是同一条配方一次能摆的份数上限。 */
	private static final int MAX_BATCHES = 64;

	/**
	 * 内容无法用字母还原的物品。
	 *
	 * <p>成书、已填地图、烟花火箭与烟花之星的内容是玩家自己写的地图、写下的文字或颜色组合，
	 * 没有任何官方名可以还原，拼出来只会是空壳，因此这类条目只允许分解，不允许合成。</p>
	 *
	 * <p>药水与附魔书不在此列：它们按具体种类拆成了独立词条（见 {@code words.json} 的
	 * {@code variant_type}），拼得出「是哪种药水、哪条附魔」，只是强度随机。</p>
	 */
	private static final Set<Item> VARIANT_SENSITIVE = Set.of(
		Items.WRITTEN_BOOK, Items.FILLED_MAP, Items.FIREWORK_ROCKET, Items.FIREWORK_STAR);

	/** 合成被拒绝的原因。 */
	public enum DenyReason {
		/** 允许合成。 */
		NONE,
		/** 需要具体变体，字母无法还原。 */
		VARIANT,
		/** 创造专属物品，当前游戏模式不允许。 */
		MODE,
		/** 创造专属物品，配置里已整体关闭。 */
		CONFIG
	}

	private ComposeService() {
	}

	/** 当前槽位拼出的字母序列，无法拼接时返回空串。 */
	public static String sequence(Container input, int slots) {
		String letters = LetterMath.sequence(input, slots);
		return letters == null ? "" : letters;
	}

	/**
	 * 当前槽位可合成的物品。
	 *
	 * @return 匹配到的物品；无法合成时返回 {@link ItemStack#EMPTY}
	 */
	public static ItemStack preview(Container input, int slots) {
		return WordTable.stackFor(matchedEntry(LetterMath.sequence(input, slots)));
	}

	/** 还能合成几次：取所有非空字母槽中最小的堆叠数；无法合成时为 0。 */
	public static int craftsAvailable(Container input, int slots) {
		if (matchedEntry(LetterMath.sequence(input, slots)) == null) {
			return 0;
		}
		int available = Integer.MAX_VALUE;
		for (int i = 0; i < slots; i++) {
			ItemStack stack = input.getItem(i);
			if (!stack.isEmpty()) {
				available = Math.min(available, stack.getCount());
			}
		}
		return available == Integer.MAX_VALUE ? 0 : available;
	}

	/**
	 * 一次合成到上限时可产出的份数：取字母槽可支持次数与成果槽剩余容量的较小值。
	 *
	 * <p>拼写无匹配、成果槽被别的物品占用或已满时返回 0。药水与附魔书的实际产物带随机变体，
	 * 因此这里按默认变体估算，界面只用于显示次数。</p>
	 */
	public static int craftTimes(Container container, int inputSlots, int outputSlot) {
		WordEntry entry = matchedEntry(LetterMath.sequence(container, inputSlots));
		if (entry == null) {
			return 0;
		}
		ItemStack result = WordTable.stackFor(entry);
		ItemStack output = container.getItem(outputSlot);
		if (!output.isEmpty()
			&& (!ItemStack.isSameItemSameTags(output, result) || output.getCount() >= output.getMaxStackSize())) {
			return 0;
		}
		int capacity = output.isEmpty()
			? result.getMaxStackSize()
			: result.getMaxStackSize() - output.getCount();
		return Math.min(craftsAvailable(container, inputSlots), capacity);
	}

	/**
	 * 执行一次合成：校验拼写顺序、消耗每格 1 个字母并将产物放入成果槽。
	 *
	 * @return 是否合成成功
	 */
	public static boolean craft(Container container, int inputSlots, int outputSlot, Player player) {
		return craft(container, inputSlots, outputSlot, player, 1);
	}

	/**
	 * 连续合成若干次。
	 *
	 * <p>实际次数取三者最小值：请求次数、字母槽可支持次数、成果槽剩余容量。
	 * 次数大于 1 时只播放一次音效并合并成一条提示，避免刷屏。</p>
	 *
	 * @return 是否至少合成出一次
	 */
	public static boolean craft(Container container, int inputSlots, int outputSlot, Player player, int wanted) {
		String letters = LetterMath.sequence(container, inputSlots);
		if (letters == null || letters.length() < MIN_WORD_LENGTH) {
			player.displayClientMessage(Component.translatable("message.lettercraft.no_letters"), true);
			return false;
		}

		WordEntry entry = matchedEntry(letters);
		if (entry == null) {
			player.displayClientMessage(Component.translatable("message.lettercraft.no_match", letters), true);
			return false;
		}

		DenyReason denial = denyReason(entry, player);
		if (denial != DenyReason.NONE) {
			player.displayClientMessage(Component.translatable(denialKey(denial)), true);
			return false;
		}

		// 药水与附魔书的强度在这里掷一次骰子：同一批产物完全相同，可正常堆叠
		ItemStack result = WordTable.stackFor(entry, player.getRandom());
		ItemStack output = container.getItem(outputSlot);
		if (!output.isEmpty()
			&& (!ItemStack.isSameItemSameTags(output, result) || output.getCount() >= output.getMaxStackSize())) {
			player.displayClientMessage(Component.translatable("message.lettercraft.output_blocked"), true);
			return false;
		}

		int capacity = output.isEmpty()
			? result.getMaxStackSize()
			: result.getMaxStackSize() - output.getCount();
		int times = Math.min(Math.min(Math.max(1, wanted), craftsAvailable(container, inputSlots)), capacity);
		if (times <= 0) {
			player.displayClientMessage(Component.translatable("message.lettercraft.output_blocked"), true);
			return false;
		}

		for (int round = 0; round < times; round++) {
			for (int i = 0; i < inputSlots; i++) {
				if (!container.getItem(i).isEmpty()) {
					container.removeItem(i, 1);
				}
			}
		}
		if (output.isEmpty()) {
			result.setCount(times);
			container.setItem(outputSlot, result);
		} else {
			output.grow(times);
			container.setChanged();
		}

		player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
			SoundSource.PLAYERS, 0.35F, 1.6F);
		player.displayClientMessage(times > 1
			? Component.translatable("message.lettercraft.combined_many", result.getHoverName(), times)
			: Component.translatable("message.lettercraft.combined", result.getHoverName()), true);
		return true;
	}

	/**
	 * 清空字母槽：字母优先存入储存袋，其余进入背包，背包无法容纳时掉落在玩家脚下。
	 *
	 * @return 是否清空了至少一个槽位
	 */
	public static boolean clear(Container container, int inputSlots, Player player) {
		boolean moved = false;
		for (int i = 0; i < inputSlots; i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			ItemStack moving = stack.copy();
			container.setItem(i, ItemStack.EMPTY);
			moved = true;

			int letter = ModItems.letterIndex(moving.getItem());
			int stored = letter < 0 ? 0 : PouchData.deposit(player, letter, moving.getCount());
			if (stored < moving.getCount()) {
				ItemStack remainder = new ItemStack(moving.getItem(), moving.getCount() - stored);
				if (!player.getInventory().add(remainder)) {
					player.drop(remainder, false);
				}
			}
		}
		return moved;
	}

	/**
	 * 依据配方书条目自动摆盘一份。
	 *
	 * @return 是否摆放成功
	 */
	public static boolean fillFromRecipe(Container container, int inputSlots, WordEntry entry, Player player) {
		return fillFromRecipe(container, inputSlots, entry, player, false);
	}

	/**
	 * 依据配方书条目摆盘。
	 *
	 * <p>字母槽为空时按配方摆好一份；{@code stackMore} 为真且槽内已经是同一条配方时，
	 * 把每一格各加一份，连续点击即可一次合成多份。字母不足时不做任何改动，只提示缺口。</p>
	 *
	 * @return 是否改动过槽位
	 */
	public static boolean fillFromRecipe(Container container, int inputSlots, WordEntry entry, Player player,
			boolean stackMore) {
		String current = sequence(container, inputSlots);
		int batches = 0;
		if (!current.isEmpty()) {
			if (!stackMore || !current.equals(entry.word())) {
				player.displayClientMessage(Component.translatable("message.lettercraft.grid_not_empty"), true);
				return false;
			}
			batches = craftsAvailable(container, inputSlots);
			if (batches >= MAX_BATCHES) {
				player.displayClientMessage(
					Component.translatable("message.lettercraft.grid_full", MAX_BATCHES), true);
				return false;
			}
		}

		DenyReason denial = denyReason(entry, player);
		if (denial != DenyReason.NONE) {
			player.displayClientMessage(Component.translatable(denialKey(denial)), true);
			return false;
		}

		int target = batches + 1;
		int[] need = LetterMath.counts(entry.word());
		int[] owned = countLetters(player);
		List<String> missing = new ArrayList<>();
		for (int i = 0; i < need.length; i++) {
			int required = need[i] * (target - batches);
			if (owned[i] < required) {
				missing.add(LetterMath.letterOf(i) + "×" + (required - owned[i]));
			}
		}
		if (!missing.isEmpty()) {
			player.displayClientMessage(
				Component.translatable("message.lettercraft.missing_letters", String.join(" ", missing)), true);
			return false;
		}

		int[] indexes = LetterMath.letterIndexes(entry.word());
		if (batches == 0) {
			for (int i = 0; i < indexes.length; i++) {
				consumeOne(player, indexes[i]);
				container.setItem(i, new ItemStack(ModItems.letter(indexes[i]), 1));
			}
		} else {
			// 同一字母可能出现多次（如 APPLE 的两个 P）：逐格各自补一份
			for (int i = 0; i < indexes.length; i++) {
				consumeOne(player, indexes[i]);
				ItemStack stack = container.getItem(i);
				if (stack.isEmpty()) {
					container.setItem(i, new ItemStack(ModItems.letter(indexes[i]), target));
				} else {
					stack.setCount(target);
					container.setChanged();
				}
			}
		}

		player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN,
			SoundSource.PLAYERS, 0.6F, 1.0F);
		player.displayClientMessage(target > 1
			? Component.translatable("message.lettercraft.filled_more", entry.name(), target)
			: Component.translatable("message.lettercraft.filled", entry.name()), true);
		return true;
	}

	/** 从背包取 1 个指定字母；背包中没有时从储存袋扣除。 */
	private static boolean consumeOne(Player player, int letter) {
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || ModItems.letterIndex(stack.getItem()) != letter) {
				continue;
			}
			inventory.removeItem(i, 1);
			return true;
		}
		return PouchData.takeRaw(player, letter, 1) > 0;
	}

	/** 统计玩家可用的每种字母数量：背包与储存袋合计。 */
	public static int[] countLetters(Player player) {
		int[] counts = new int[LetterMath.LETTER_COUNT];
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			int index = ModItems.letterIndex(stack.getItem());
			if (index >= 0) {
				counts[index] += stack.getCount();
			}
		}
		int[] pouched = PouchData.countsOf(player);
		for (int i = 0; i < counts.length; i++) {
			counts[i] = (int) Math.min(Integer.MAX_VALUE - 1L, (long) counts[i] + pouched[i]);
		}
		return counts;
	}

	/**
	 * 判断条目当前是否允许合成。
	 *
	 * <p>三条规则：变体敏感物品一律不允许；创造专属物品只在创造模式且配置未关闭时允许；
	 * 其余物品不做限制。</p>
	 *
	 * @param entry  词表条目，{@code null} 视为允许
	 * @param player 发起合成的玩家，{@code null} 表示没有玩家上下文，按生存处理
	 */
	public static DenyReason denyReason(@Nullable WordEntry entry, @Nullable Player player) {
		if (entry == null) {
			return DenyReason.NONE;
		}
		if (VARIANT_SENSITIVE.contains(entry.item())) {
			return DenyReason.VARIANT;
		}
		if (!entry.creative()) {
			return DenyReason.NONE;
		}
		if (!LettercraftConfig.creativeCraftable()) {
			return DenyReason.CONFIG;
		}
		if (player == null || !player.isCreative()) {
			return DenyReason.MODE;
		}
		return DenyReason.NONE;
	}

	/** 是否允许合成，等价于 {@code denyReason(...) == NONE}。 */
	public static boolean craftAllowed(@Nullable WordEntry entry, @Nullable Player player) {
		return denyReason(entry, player) == DenyReason.NONE;
	}

	/** 拒绝原因对应的语言键。 */
	public static String denialKey(DenyReason reason) {
		return switch (reason) {
			case VARIANT -> "message.lettercraft.variant_blocked";
			case MODE -> "message.lettercraft.mode_blocked";
			case CONFIG -> "message.lettercraft.creative_blocked";
			case NONE -> "message.lettercraft.combined";
		};
	}

	/**
	 * 将槽位拼接结果解析为词表记录。
	 *
	 * @return 匹配到的记录；长度不足或无对应记录时返回 {@code null}
	 */
	@Nullable
	private static WordEntry matchedEntry(@Nullable String letters) {
		if (letters == null || letters.length() < MIN_WORD_LENGTH) {
			return null;
		}
		return WordTable.exactMatch(letters);
	}
}
