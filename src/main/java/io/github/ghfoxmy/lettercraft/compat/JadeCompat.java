package io.github.ghfoxmy.lettercraft.compat;

import io.github.ghfoxmy.lettercraft.util.LetterMath;
import io.github.ghfoxmy.lettercraft.util.WordEntry;
import io.github.ghfoxmy.lettercraft.util.WordTable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * 玉（Jade）方块信息兼容：方块有对应物品形式时，显示该物品的拼写单词。
 *
 * <p>方块与物品并非一一对应：火、水、耕地这类方块没有物品形式，取到空气就跳过；
 * 模组方块若不在词表里，查询结果为 {@code null}，同样跳过，不显示空行。</p>
 *
 * <p>本类只被 Jade 的插件扫描加载。未安装 Jade 时，Forge 不会加载这个类，也就不会出现
 * 缺类错误，因此兼容代码可以与主 jar 放在一起，不需要单独分包。</p>
 */
@WailaPlugin
public final class JadeCompat implements IWailaPlugin {

	/** 兼容模块的标识，同时用作 Jade 配置项的键。 */
	public static final ResourceLocation UID = new ResourceLocation("lettercraft", "block_word");

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(new WordProvider(), net.minecraft.world.level.block.Block.class);
	}

	/** 把方块换成物品，再查词表。 */
	private static final class WordProvider implements IBlockComponentProvider {

		@Override
		public ResourceLocation getUid() {
			return UID;
		}

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
			Item item = accessor.getBlockState().getBlock().asItem();
			if (item == Items.AIR) {
				return;
			}
			String word = WordTable.wordFor(item);
			if (word == null || word.isEmpty()) {
				return;
			}
			WordEntry entry = WordTable.entry(item);
			String label = entry == null ? word : upperCamel(entry.name());
			tooltip.add(Component.translatable("gui.lettercraft.jade_word", label, LetterMath.total(word))
				.withStyle(ChatFormatting.GOLD));
		}

		/**
		 * 英文名转大驼峰：按空格与标点分段，每段首字母大写，其余字符原样保留。
		 *
		 * <p>{@code Grass Block} → {@code GrassBlock}，{@code TNT} 仍为 {@code TNT}。
		 * 单词本身没有分隔，直接对 {@code GRASSBLOCK} 做转换会切错段，因此借英文名分段。</p>
		 */
		private static String upperCamel(String name) {
			StringBuilder out = new StringBuilder(name.length());
			boolean boundary = true;
			for (int i = 0; i < name.length(); i++) {
				char c = name.charAt(i);
				if (!Character.isLetterOrDigit(c)) {
					boundary = true;
					continue;
				}
				out.append(boundary ? Character.toUpperCase(c) : c);
				boundary = false;
			}
			return out.toString();
		}
	}
}
