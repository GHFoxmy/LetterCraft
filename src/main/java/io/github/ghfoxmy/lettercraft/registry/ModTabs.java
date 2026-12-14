package io.github.ghfoxmy.lettercraft.registry;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 「字母工坊」创造模式分类。
 */
public final class ModTabs {

	public static final DeferredRegister<CreativeModeTab> TABS =
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LettercraftMod.MOD_ID);

	public static final RegistryObject<CreativeModeTab> LETTERCRAFT = TABS.register("lettercraft",
		() -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup.lettercraft"))
			.icon(() -> new ItemStack(ModItems.letter(0)))
			.displayItems((parameters, output) -> {
				output.accept(ModItems.DECOMPOSER.get());
				output.accept(ModItems.COMPOSER.get());
				output.accept(ModItems.LETTER_POUCH.get());
				ModItems.letters().forEach(letter -> output.accept(letter.get()));
			})
			.build());

	private ModTabs() {
	}

	public static void register(IEventBus modBus) {
		TABS.register(modBus);
	}
}