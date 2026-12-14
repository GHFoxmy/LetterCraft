package io.github.ghfoxmy.lettercraft.client;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import io.github.ghfoxmy.lettercraft.client.screen.ComposerScreen;
import io.github.ghfoxmy.lettercraft.client.screen.DecomposerScreen;
import io.github.ghfoxmy.lettercraft.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端初始化：为两个菜单类型绑定对应界面。
 */
@Mod.EventBusSubscriber(modid = LettercraftMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientEvents {

	private ClientEvents() {
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(ModMenus.DECOMPOSER.get(), DecomposerScreen::new);
			MenuScreens.register(ModMenus.COMPOSER.get(), ComposerScreen::new);
		});
	}
}
