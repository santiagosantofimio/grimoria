package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.IMenus;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeContainerType;

public class ForgeMenus implements IMenus {

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> create(MenuFactory<T> factory) {
        return IForgeContainerType.create((containerId, inventory, data) -> factory.create(containerId, inventory));
    }
}
