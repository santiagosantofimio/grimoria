package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.IMenus;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class FabricMenus implements IMenus {

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> create(MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.VANILLA_SET);
    }
}
