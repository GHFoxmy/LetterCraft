package io.github.ghfoxmy.lettercraft.util;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 词表：物品、官方英文名与字母串之间的映射。
 *
 * <p>数据来自 {@code /assets/lettercraft/words.json}，该文件由原版英文语言文件与物品注册表生成，
 * 因此新增物品只需在 JSON 中追加记录，无需修改 Java 代码。</p>
 */
public final class WordTable {

	private static final String RESOURCE = "/assets/lettercraft/words.json";

	/** 单词长度上限，与 {@code words.json} 的生成规则一致，同时决定合成台格位上限。 */
	public static final int MAX_WORD_LENGTH = 34;

	/** 单词长度下限，单字母单词不构成有效配方。 */
	private static final int MIN_WORD_LENGTH = 2;

	/** 有序配方列表，顺序即配方书中的显示顺序。 */
	private static final List<WordEntry> ENTRIES = new ArrayList<>();
	private static final Map<Item, WordEntry> BY_ITEM = new LinkedHashMap<>();
	private static final Map<String, WordEntry> BY_VARIANT = new LinkedHashMap<>();
	private static final Map<String, WordEntry> BY_WORD = new LinkedHashMap<>();
	private static final Map<String, String> CATEGORY_LABELS = new LinkedHashMap<>();
	private static final Map<String, List<Integer>> BY_CATEGORY = new LinkedHashMap<>();

	/** 药水的官方强度前缀：同一显示名的延长、强化版共用一条记录，合成时随机取其一。 */
	private static final String[] POTION_STRENGTHS = {"", "long_", "strong_"};

	private static boolean loaded = false;

	private WordTable() {
	}

	private static synchronized void load() {
		if (loaded) {
			return;
		}
		loaded = true;
		try (InputStream stream = WordTable.class.getResourceAsStream(RESOURCE)) {
			if (stream == null) {
				LettercraftMod.LOGGER.error("找不到词表 {}", RESOURCE);
				loaded = false;
				return;
			}

			JsonObject root = JsonParser.parseReader(
				new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
			JsonArray array = root.getAsJsonArray("entries");
			int longest = MIN_WORD_LENGTH;

			for (JsonElement element : array) {
				JsonObject json = element.getAsJsonObject();
				WordEntry entry = readEntry(json);
				if (entry == null) {
					continue;
				}
				ENTRIES.add(entry);
				// 同名物品以别名形式挂在主记录上：每个物品都能分解出同一单词，配方书中只占一条。
				for (String alias : readAliases(json)) {
					Item aliased = ForgeRegistries.ITEMS.getValue(new ResourceLocation(alias));
					if (aliased != null && !entry.isVariant()) {
						BY_ITEM.put(aliased, entry);
					}
				}
				if (entry.isVariant()) {
					for (String variant : entry.variants()) {
						BY_VARIANT.put(variantKey(entry.item(), variant), entry);
					}
				} else {
					BY_ITEM.put(entry.item(), entry);
				}
				BY_WORD.put(entry.word(), entry);
				longest = Math.max(longest, entry.letterCount());
				CATEGORY_LABELS.putIfAbsent(entry.category(), entry.categoryZh());
				BY_CATEGORY.computeIfAbsent(entry.category(), key -> new ArrayList<>())
					.add(ENTRIES.size() - 1);
			}

			if (ENTRIES.isEmpty()) {
				// 物品注册表尚未就绪时解析结果为空，重置状态以便下次访问重新加载。
				loaded = false;
				return;
			}
			LettercraftMod.LOGGER.info("词表载入 {} 条，最长 {} 个字母", ENTRIES.size(), longest);
		} catch (Exception exception) {
			LettercraftMod.LOGGER.error("读取词表失败", exception);
			loaded = false;
		}
	}

	/** 读取同名物品的别名列表，字段缺省时返回空列表。 */
	private static List<String> readAliases(JsonObject json) {
		if (!json.has("aliases")) {
			return List.of();
		}
		List<String> aliases = new ArrayList<>();
		for (JsonElement element : json.getAsJsonArray("aliases")) {
			aliases.add(element.getAsString());
		}
		return aliases;
	}

	@Nullable
	private static WordEntry readEntry(JsonObject json) {
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(json.get("item").getAsString()));
		if (item == null) {
			return null;
		}
		String name = json.get("name").getAsString();
		String word = json.has("word") ? json.get("word").getAsString() : LetterMath.normalize(name);
		if (word.length() < MIN_WORD_LENGTH || word.length() > MAX_WORD_LENGTH) {
			return null;
		}
		String categoryZh = json.has("category_zh") ? json.get("category_zh").getAsString() : "";
		boolean creative = json.has("creative") && json.get("creative").getAsBoolean();
		String variantType = json.has("variant_type") ? json.get("variant_type").getAsString() : null;
		List<String> variants = new ArrayList<>();
		if (json.has("variants")) {
			for (JsonElement element : json.getAsJsonArray("variants")) {
				variants.add(element.getAsString());
			}
		}
		return new WordEntry(item, name, word, json.get("category").getAsString(), categoryZh, creative,
			variantType, variants);
	}

	/** 变体索引键：物品注册名 + 变体标识。 */
	private static String variantKey(Item item, String variant) {
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		return (id == null ? "minecraft:air" : id.toString()) + "#" + variant;
	}

	/** 全部配方，顺序与 {@code words.json} 一致。 */
	public static List<WordEntry> recipes() {
		load();
		return Collections.unmodifiableList(ENTRIES);
	}

	@Nullable
	public static WordEntry recipeAt(int index) {
		load();
		if (index < 0 || index >= ENTRIES.size()) {
			return null;
		}
		return ENTRIES.get(index);
	}

	/** 全部分类标识，顺序与 {@code words.json} 中的出现顺序一致。 */
	public static List<String> categories() {
		load();
		return new ArrayList<>(CATEGORY_LABELS.keySet());
	}

	/** 分类的中文名称，例如 {@code "战斗"}；未登记时返回分类标识本身。 */
	public static String categoryLabel(String category) {
		load();
		return CATEGORY_LABELS.getOrDefault(category, category);
	}

	/** 指定分类内全部配方在词表中的全局下标，供配方书翻页与点选使用。 */
	public static List<Integer> indexesOf(String category) {
		load();
		return BY_CATEGORY.getOrDefault(category, List.of());
	}

	public static int size() {
		load();
		return ENTRIES.size();
	}

	/** 可分解的物品数量，包含同名物品的别名与药水、附魔书的变体，因此大于配方条数。 */
	public static int itemCount() {
		load();
		return BY_ITEM.size() + BY_VARIANT.size();
	}

	/** 标记为创造专属的配方条数。 */
	public static int creativeCount() {
		load();
		int count = 0;
		for (WordEntry entry : ENTRIES) {
			if (entry.creative()) {
				count++;
			}
		}
		return count;
	}

	@Nullable
	public static WordEntry entry(Item item) {
		load();
		return BY_ITEM.get(item);
	}

	/**
	 * 按物品栈取词表记录：药水与附魔书先按数据组件里的具体种类匹配，再回退到物品级记录。
	 *
	 * @return 匹配到的记录；未收录时返回 {@code null}
	 */
	@Nullable
	public static WordEntry entry(ItemStack stack) {
		load();
		String variant = variantOf(stack);
		if (variant != null) {
			WordEntry entry = BY_VARIANT.get(variantKey(stack.getItem(), variant));
			if (entry != null) {
				return entry;
			}
		}
		return BY_ITEM.get(stack.getItem());
	}

	/**
	 * 读出物品栈的具体变体标识：药水取药水注册名，附魔书取首条附魔注册名。
	 *
	 * <p>词表把同一显示名的普通、延长、强化药水合并成一条记录，只写基础药水名，
	 * 因此这里把 {@code long_}、{@code strong_} 前缀去掉再作为变体标识，
	 * 强化药水、延长药水也能对上同一条配方并正常分解。</p>
	 */
	@Nullable
	public static String variantOf(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)
			|| stack.is(Items.TIPPED_ARROW)) {
			ResourceLocation id = ForgeRegistries.POTIONS.getKey(PotionUtils.getPotion(stack));
			return id == null ? null : strengthBase(id.getPath());
		}
		if (stack.is(Items.ENCHANTED_BOOK)) {
			var enchantments = EnchantedBookItem.getEnchantments(stack);
			if (!enchantments.isEmpty()) {
				String id = enchantments.getCompound(0).getString("id");
				ResourceLocation key = ResourceLocation.tryParse(id);
				return key == null ? null : key.getPath();
			}
		}
		return null;
	}

	/** 去掉药水名里的强度前缀，得到词表记录使用的基础药水名。 */
	private static String strengthBase(String path) {
		for (String strength : POTION_STRENGTHS) {
			if (!strength.isEmpty() && path.startsWith(strength)) {
				return path.substring(strength.length());
			}
		}
		return path;
	}

	/**
	 * 按记录生成物品栈，用于配方书图标与工具提示，取该条目的默认变体。
	 *
	 * @return 对应物品栈；记录为空时返回 {@link ItemStack#EMPTY}
	 */
	public static ItemStack stackFor(@Nullable WordEntry entry) {
		return entry == null ? ItemStack.EMPTY : stackFor(entry, null);
	}

	/**
	 * 按记录生成物品栈；变体条目在官方强度之间随机，附魔书随机取一档等级。
	 *
	 * <p>药水与附魔书只拼得出「是哪一种」，拼不出具体强度，因此等级与时长随机是刻意的设计。</p>
	 *
	 * @param entry  词表记录
	 * @param random 随机源；{@code null} 表示取默认变体（图标用）
	 */
	public static ItemStack stackFor(@Nullable WordEntry entry, @Nullable RandomSource random) {
		if (entry == null) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = new ItemStack(entry.item());
		if (!entry.isVariant()) {
			return stack;
		}
		String type = entry.variantType();
		if ("potion".equals(type)) {
			Potion potion = random == null ? potionById(entry.primaryVariant()) : randomPotion(entry, random);
			if (potion != null) {
				PotionUtils.setPotion(stack, potion);
			}
			return stack;
		}
		if ("enchantment".equals(type)) {
			Enchantment enchantment = ForgeRegistries.ENCHANTMENTS
				.getValue(new ResourceLocation("minecraft:" + entry.primaryVariant()));
			if (enchantment != null) {
				int level = random == null ? Math.max(1, enchantment.getMaxLevel())
					: 1 + random.nextInt(Math.max(1, enchantment.getMaxLevel()));
				EnchantedBookItem.addEnchantment(stack, new EnchantmentInstance(enchantment, level));
				// 附魔书在游戏里的物品名只有「附魔书」，看不出是哪一条附魔，这里按当前语言补上附魔名
				stack.setHoverName(Component.translatable("item.lettercraft.enchanted_book",
					Component.translatable(enchantment.getDescriptionId()))
					.withStyle(style -> style.withItalic(false)));
			}
		}
		return stack;
	}

	@Nullable
	private static Potion potionById(String id) {
		Potion potion = ForgeRegistries.POTIONS.getValue(new ResourceLocation("minecraft:" + id));
		return potion == null ? null : potion;
	}

	/** 在同一显示名的官方强度（普通 / 延长 / 强化）之间随机，等级与时长因此浮动。 */
	@Nullable
	private static Potion randomPotion(WordEntry entry, RandomSource random) {
		List<Potion> candidates = new ArrayList<>(POTION_STRENGTHS.length);
		for (String base : entry.variants()) {
			for (String strength : POTION_STRENGTHS) {
				Potion potion = potionById(strength + base);
				if (potion != null) {
					candidates.add(potion);
				}
			}
		}
		if (candidates.isEmpty()) {
			return null;
		}
		return candidates.get(random.nextInt(candidates.size()));
	}

	/** 物品的官方英文名，例如 {@code "Enchanted Golden Apple"}；未收录时返回 {@code null}。 */
	@Nullable
	public static String displayName(Item item) {
		WordEntry entry = entry(item);
		return entry == null ? null : entry.name();
	}

	/** 物品去空格的大写单词，例如 {@code "ENCHANTEDGOLDENAPPLE"}；未收录时返回 {@code null}。 */
	@Nullable
	public static String wordFor(Item item) {
		WordEntry entry = entry(item);
		return entry == null ? null : entry.word();
	}

	/**
	 * 按顺序拼出的字母序列对应的记录，顺序必须完全一致。
	 *
	 * @return 匹配到的记录；无对应记录时返回 {@code null}
	 */
	@Nullable
	public static WordEntry exactMatch(String sequence) {
		load();
		return BY_WORD.get(LetterMath.normalize(sequence));
	}

	/**
	 * 分解使用的单词：优先取词表记录（药水与附魔书按具体种类匹配），未收录时退化为物品显示名。
	 *
	 * @return 可用于分解的单词；显示名归一化后长度不合法时返回 {@code null}
	 */
	@Nullable
	public static String decompositionWord(ItemStack stack) {
		WordEntry entry = entry(stack);
		if (entry != null) {
			return entry.word();
		}
		String fallback = LetterMath.normalize(stack.getHoverName().getString());
		return fallback.length() >= MIN_WORD_LENGTH && fallback.length() <= MAX_WORD_LENGTH ? fallback : null;
	}

	/** 物品栈对应的单词，例如 {@code "POTIONOFINVISIBILITY"}；未收录时返回 {@code null}。 */
	@Nullable
	public static String wordOf(ItemStack stack) {
		WordEntry entry = entry(stack);
		return entry == null ? null : entry.word();
	}

	/** 各分类的配方条数，供自检命令输出。 */
	public static Map<String, Integer> countByCategory() {
		load();
		Map<String, Integer> counts = new LinkedHashMap<>();
		for (WordEntry entry : ENTRIES) {
			counts.merge(entry.categoryZh(), 1, Integer::sum);
		}
		return counts;
	}

	/**
	 * 按片段搜索词条，返回全局下标。
	 *
	 * <p>查询同时匹配两条线：归一化后的单词片段（输入 {@code pork} 命中 {@code COOKEDPORKCHOP}），
	 * 以及不区分大小写的英文名片段（输入 {@code pork chop} 同样命中）。空白查询返回空列表，
	 * 由调用方回退到分类列表。</p>
	 */
	public static List<Integer> search(String query) {
		load();
		String raw = query == null ? "" : query.trim();
		if (raw.isEmpty()) {
			return List.of();
		}
		String wordPart = LetterMath.normalize(raw);
		String namePart = raw.toLowerCase(Locale.ROOT);
		List<Integer> result = new ArrayList<>();
		for (int index = 0; index < ENTRIES.size(); index++) {
			WordEntry entry = ENTRIES.get(index);
			boolean wordHit = !wordPart.isEmpty() && entry.word().contains(wordPart);
			boolean nameHit = entry.name().toLowerCase(Locale.ROOT).contains(namePart);
			if (wordHit || nameHit) {
				result.add(index);
			}
		}
		return result;
	}

	/** 以该字母序列开头的词条数量，用于拼写过程中的候选提示。 */
	public static int prefixCount(String prefix) {
		load();
		String part = LetterMath.normalize(prefix);
		if (part.isEmpty()) {
			return 0;
		}
		int count = 0;
		for (WordEntry entry : ENTRIES) {
			if (entry.word().startsWith(part)) {
				count++;
			}
		}
		return count;
	}
}
