package io.github.ghfoxmy.lettercraft.util;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.Item;

/**
 * 词表单条记录，描述物品与其官方英文名、字母串之间的对应关系。
 *
 * <p>药水与附魔书的「是哪一种」不在物品类型里，而在数据组件里，因此这类记录带有变体信息：
 * 一条记录对应一种具体药水或一条附魔，单词取它自己的官方英文名。</p>
 *
 * @param item        对应物品
 * @param name        官方英文名，保留空格，例如 {@code "Enchanted Golden Apple"}
 * @param word        去除空格的大写单词，例如 {@code "ENCHANTEDGOLDENAPPLE"}
 * @param category    分类标识，例如 {@code "combat"}
 * @param categoryZh  分类中文名，例如 {@code "战斗"}
 * @param creative    是否为生存模式拿不到的物品，例如基岩、刷怪蛋、命令方块
 * @param variantType 变体类型，{@code "potion"} 或 {@code "enchantment"}；普通物品为 {@code null}
 * @param variants    变体标识：药水为药水注册名（如 {@code invisibility}），附魔为附魔注册名
 */
public record WordEntry(Item item, String name, String word, String category, String categoryZh,
		boolean creative, @Nullable String variantType, List<String> variants) {

	/** 单词的字母数量。 */
	public int letterCount() {
		return this.word.length();
	}

	/** 是否需要按数据组件区分具体种类。 */
	public boolean isVariant() {
		return this.variantType != null && !this.variants.isEmpty();
	}

	/** 变体的首个标识，用作图标与默认产物。 */
	public String primaryVariant() {
		return this.variants.isEmpty() ? "" : this.variants.get(0);
	}
}
