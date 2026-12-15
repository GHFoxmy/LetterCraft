package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import io.github.ghfoxmy.lettercraft.block.entity.ComposerBlockEntity;
import io.github.ghfoxmy.lettercraft.common.GuiLayout;
import io.github.ghfoxmy.lettercraft.common.LettercraftConfig;
import io.github.ghfoxmy.lettercraft.registry.ModItems;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 管理员自检命令 {@code /lettercraft check}。
 *
 * <p>验证「物品 → 单词 → 按顺序摆放字母 → 还原为同一物品」的完整链路，并检查顺序判定、
 * 整组分解、堆叠合成、同名别名、创造专属标记、格位容量与储存袋行为。</p>
 */
@Mod.EventBusSubscriber(modid = LettercraftMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LettercraftCommands {

	private static final String CHECK_TARGET = "APPLE";
	private static final int BATCH_SIZE = 6;
	private static final int STACK_SIZE = 3;

	private LettercraftCommands() {
	}

	@SubscribeEvent
	public static void onRegisterCommands(RegisterCommandsEvent event) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("lettercraft")
			.requires(source -> source.hasPermission(2))
			.then(Commands.literal("check").executes(context -> {
				report(context.getSource());
				return 1;
			}));
		event.getDispatcher().register(root);
	}

	private static void report(CommandSourceStack source) {
		Report report = new Report();
		Context context = new Context();

		checkWordTable(report, context);
		checkOrdering(report);
		checkBatchDecompose(report, context);
		checkStackedCraft(report, context);
		checkAliases(report);
		checkCreativeFlags(report);
		checkCraftRules(report);
		checkLayout(report, context);
		checkPouch(report);

		int total = context.wordCount;
		int restorable = total - report.failedWords;
		String headline = "字母工坊自检：共 " + total + " 个单词，可还原 " + restorable + " 个，最长单词 "
			+ context.longestWord + " 个字母，问题 " + report.problems.size() + " 条";
		String categoryLine = categorySummary();
		String coverage = "覆盖 " + WordTable.itemCount() + " 个物品（每条配方对应一个单词，同名物品共用一条；"
			+ "其中创造专属 " + WordTable.creativeCount() + " 条"
			+ "，仅创造模式可合成" + (LettercraftConfig.creativeCraftable() ? "" : "（配置已整体关闭）") + "）";
		String batchLine = "整组分解 " + BATCH_SIZE + " 个 " + CHECK_TARGET + " → " + context.batchLetters
			+ " 个字母；堆叠合成 A/P/P/L/E 各 " + STACK_SIZE + " 个 → 可合 " + context.crafts + " 次";
		String layoutLine = "字母格 " + context.slots + " 个（按最长单词 " + context.longestWord
			+ " 个字母计算）；储存袋与分类索引" + (report.problems.isEmpty() ? "正常" : "存在异常");

		source.sendSuccess(() -> Component.literal(headline), false);
		source.sendSuccess(() -> Component.literal(categoryLine), false);
		source.sendSuccess(() -> Component.literal(coverage), false);
		source.sendSuccess(() -> Component.literal(batchLine), false);
		source.sendSuccess(() -> Component.literal(layoutLine), false);
		for (String problem : report.problems) {
			source.sendSuccess(() -> Component.literal("  校验失败：" + problem), false);
		}
	}

	/** 逐条验证单词与物品的双向映射，并统计最长单词长度。 */
	private static void checkWordTable(Report report, Context context) {
		List<WordEntry> recipes = WordTable.recipes();
		context.wordCount = recipes.size();
		for (WordEntry entry : recipes) {
			context.longestWord = Math.max(context.longestWord, entry.letterCount());

			WordEntry restored = WordTable.exactMatch(entry.word());
			if (restored != entry) {
				report.wordFailed(entry.word(),
					"还原为 " + (restored == null ? "空" : restored.word()));
			}
			if (entry.isVariant() && WordTable.variantOf(WordTable.stackFor(entry)) == null) {
				report.wordFailed(entry.word(), "变体条目无法生成物品栈");
			}

			int sum = 0;
			for (int count : LetterMath.counts(entry.word())) {
				sum += count;
			}
			if (sum != entry.letterCount()) {
				report.wordFailed(entry.word(), "字母计数与单词长度不一致");
			}
		}
	}

	/** 验证顺序参与判定：倒序拼写不得命中，正序拼写必须命中。 */
	private static void checkOrdering(Report report) {
		if (WordTable.exactMatch("ELPPA") != null) {
			report.failed("顺序校验失效：ELPPA 仍被识别");
		}
		WordEntry apple = WordTable.exactMatch(CHECK_TARGET);
		if (apple == null || apple.item() != Items.APPLE) {
			report.failed("顺序校验失效：" + CHECK_TARGET + " 无法识别");
		}
	}

	/** 验证整组分解的字母计算。 */
	private static void checkBatchDecompose(Report report, Context context) {
		int[] counts = LetterMath.countsFor(CHECK_TARGET, BATCH_SIZE);
		int sum = 0;
		for (int count : counts) {
			sum += count;
		}
		context.batchLetters = sum;
		int expected = CHECK_TARGET.length() * BATCH_SIZE;
		if (sum != expected) {
			report.failed("整组分解计算错误：" + BATCH_SIZE + " 个 " + CHECK_TARGET + " 应为 " + expected + " 个字母");
		}
		int[] single = LetterMath.counts(CHECK_TARGET);
		for (int i = 0; i < single.length; i++) {
			if (counts[i] != single[i] * BATCH_SIZE) {
				report.failed("整组分解计算错误：" + LetterMath.letterOf(i) + " 的数量不匹配倍率");
				break;
			}
		}
	}

	/** 验证堆叠字母的可合成次数，以及「一次合成到上限」的次数上限。 */
	private static void checkStackedCraft(Report report, Context context) {
		SimpleContainer demo = new SimpleContainer(ComposerBlockEntity.SLOTS);
		int[] letters = LetterMath.letterIndexes(CHECK_TARGET);
		for (int i = 0; i < letters.length; i++) {
			demo.setItem(i, new ItemStack(ModItems.letter(letters[i]), STACK_SIZE));
		}
		context.crafts = ComposeService.craftsAvailable(demo, ComposerBlockEntity.INPUT_SLOTS);
		if (context.crafts != STACK_SIZE) {
			report.failed("堆叠合成次数错误：应为 " + STACK_SIZE + " 次，实际 " + context.crafts + " 次");
		}
		int times = ComposeService.craftTimes(demo, ComposerBlockEntity.INPUT_SLOTS,
			ComposerBlockEntity.OUTPUT_SLOT);
		if (times != STACK_SIZE) {
			report.failed("一次合成到上限的次数错误：应为 " + STACK_SIZE + "，实际 " + times);
		}
		// 成果槽剩余容量小于字母次数时，应按容量收敛
		demo.setItem(ComposerBlockEntity.OUTPUT_SLOT, new ItemStack(Items.APPLE, 63));
		int capped = ComposeService.craftTimes(demo, ComposerBlockEntity.INPUT_SLOTS,
			ComposerBlockEntity.OUTPUT_SLOT);
		if (capped != 1) {
			report.failed("成果槽容量未参与次数计算：应为 1，实际 " + capped);
		}
		demo.setItem(ComposerBlockEntity.OUTPUT_SLOT, new ItemStack(Items.STONE, 1));
		if (ComposeService.craftTimes(demo, ComposerBlockEntity.INPUT_SLOTS,
				ComposerBlockEntity.OUTPUT_SLOT) != 0) {
			report.failed("成果槽被其他物品占用时仍可合成");
		}
	}

	/** 验证同名物品的别名解析。 */
	private static void checkAliases(Report report) {
		if (!"MUSICDISC".equals(WordTable.wordFor(Items.MUSIC_DISC_PIGSTEP))) {
			report.failed("同名物品别名未生效：唱片无法分解为 MUSICDISC");
		}
	}

	/** 验证创造专属标记与排除规则。 */
	private static void checkCreativeFlags(Report report) {
		Item[] creativeItems = {Items.STRUCTURE_BLOCK, Items.COMMAND_BLOCK, Items.BEDROCK, Items.BARRIER,
			Items.DEBUG_STICK, Items.ZOMBIE_SPAWN_EGG};
		for (Item item : creativeItems) {
			WordEntry entry = WordTable.entry(item);
			if (entry == null) {
				report.failed("创造专属物品漏收：" + item.getDescriptionId());
			} else if (!entry.creative()) {
				report.failed("创造专属物品缺少标记：" + entry.word());
			}
		}
		// 精准采集能挖下的物品不算创造专属：刷怪笼、虫蚀方块
		Item[] silkTouchable = {Items.SPAWNER, Items.INFESTED_STONE, Items.INFESTED_DEEPSLATE};
		for (Item item : silkTouchable) {
			WordEntry entry = WordTable.entry(item);
			if (entry == null) {
				report.failed("精准采集可获得的物品漏收：" + item.getDescriptionId());
			} else if (entry.creative()) {
				report.failed("精准采集可获得的物品被误标为创造专属：" + entry.word());
			}
		}
		if (WordTable.entry(Items.AIR) != null) {
			report.failed("air 不应收录进词表");
		}
		WordEntry apple = WordTable.entry(Items.APPLE);
		if (apple == null || apple.creative()) {
			report.failed("普通物品被误标为创造专属：" + CHECK_TARGET);
		}
	}

	/** 验证合成权限：内容无法还原的物品一律拒绝，药水与附魔书可合成，创造专属物品在没有创造模式上下文时拒绝。 */
	private static void checkCraftRules(Report report) {
		WordEntry writtenBook = WordTable.entry(Items.WRITTEN_BOOK);
		if (writtenBook == null) {
			report.failed("成书条目漏收");
		} else if (ComposeService.denyReason(writtenBook, null) != ComposeService.DenyReason.VARIANT) {
			report.failed("内容无法还原的物品（成书）仍可合成");
		}
		WordEntry potion = WordTable.exactMatch("POTIONOFINVISIBILITY");
		if (potion == null || !potion.isVariant()) {
			report.failed("药水变体条目漏收");
		} else if (ComposeService.denyReason(potion, null) != ComposeService.DenyReason.NONE) {
			report.failed("药水条目仍然不可合成");
		}
		WordEntry bedrock = WordTable.entry(Items.BEDROCK);
		if (bedrock == null) {
			report.failed("基岩条目漏收");
		} else if (ComposeService.denyReason(bedrock, null) == ComposeService.DenyReason.NONE) {
			report.failed("创造专属物品在无创造模式上下文时仍可合成");
		}
		WordEntry apple = WordTable.entry(Items.APPLE);
		if (apple == null || ComposeService.denyReason(apple, null) != ComposeService.DenyReason.NONE) {
			report.failed("普通物品被误判为不可合成");
		}
	}

	/** 验证格位容量足以容纳最长单词。 */
	private static void checkLayout(Report report, Context context) {
		context.slots = GuiLayout.Composer.INPUT_SLOTS;
		if (context.slots < context.longestWord) {
			report.failed("格位不足：现有 " + context.slots + " 格，最长单词 " + context.longestWord + " 个字母");
		}
	}

	/** 验证储存袋的计数与后进先出顺序。 */
	private static void checkPouch(Report report) {
		ItemStack pouch = new ItemStack(ModItems.LETTER_POUCH.get());
		PouchData.add(pouch, 0, 3);
		PouchData.add(pouch, 1, 2);
		int[] counts = PouchData.counts(pouch);
		if (counts[0] != 3 || counts[1] != 2 || PouchData.total(pouch) != 5) {
			report.failed("储存袋计数错误");
		}
		if (PouchData.lastLetter(pouch) != 1) {
			report.failed("储存袋未按后进先出返回字母");
		}
		PouchData.remove(pouch, 1, 2);
		if (PouchData.lastLetter(pouch) != 0 || PouchData.total(pouch) != 3) {
			report.failed("储存袋取空某一字母后状态错误");
		}
		if (PouchData.isEmpty(pouch)) {
			report.failed("储存袋空状态判断错误");
		}
	}

	/** 按分类汇总条数，用于输出一行统计。 */
	private static String categorySummary() {
		StringBuilder builder = new StringBuilder("分类：");
		boolean first = true;
		for (Map.Entry<String, Integer> entry : WordTable.countByCategory().entrySet()) {
			if (!first) {
				builder.append(" / ");
			}
			first = false;
			builder.append(entry.getKey()).append(' ').append(entry.getValue());
		}
		return builder.toString();
	}

	/** 自检结果收集器。 */
	private static final class Report {

		private final List<String> problems = new ArrayList<>();
		private int failedWords;

		/** 记录一条配方级失败。 */
		private void wordFailed(String word, String reason) {
			this.failedWords++;
			this.problems.add(word + " → " + reason);
		}

		/** 记录一条非配方级失败。 */
		private void failed(String message) {
			this.problems.add(message);
		}
	}

	/** 自检过程中需要回传的统计值。 */
	private static final class Context {
		private int wordCount;
		private int longestWord;
		private int batchLetters;
		private int crafts;
		private int slots;
	}
}
