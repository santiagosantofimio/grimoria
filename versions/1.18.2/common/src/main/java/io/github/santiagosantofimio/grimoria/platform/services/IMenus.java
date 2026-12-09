package io.github.santiagosantofimio.grimoria.platform.services;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public interface IMenus {

    @FunctionalInterface
    interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory inventory);
    }

    <T extends AbstractContainerMenu> MenuType<T> create(MenuFactory<T> factory);
}
