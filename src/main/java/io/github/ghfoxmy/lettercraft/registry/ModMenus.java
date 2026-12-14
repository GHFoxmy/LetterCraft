package io.github.ghfoxmy.lettercraft.registry;

import io.github.ghfoxmy.lettercraft.LettercraftMod;
import io.github.ghfoxmy.lettercraft.menu.ComposerMenu;
import io.github.ghfoxmy.lettercraft.menu.DecomposerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 容器菜单注册。
 */
public final class ModMenus {

	public static final DeferredRegister<MenuType<?>> MENUS =
		DeferredRegister.create(Registries.MENU, LettercraftMod.MOD_ID);

	public static final RegistryObject<MenuType<DecomposerMenu>> DECOMPOSER =
		MENUS.register("decomposer", () -> IForgeMenuType.create(
			(windowId, inv, data) -> new DecomposerMenu(windowId, inv, data.readBlockPos())));

	public static final RegistryObject<MenuType<ComposerMenu>> COMPOSER =
		MENUS.register("composer", () -> IForgeMenuType.create(
			(windowId, inv, data) -> new ComposerMenu(windowId, inv, data.readBlockPos())));

	private ModMenus() {
	}

	public static void register(IEventBus modBus) {
		MENUS.register(modBus);
	}
}