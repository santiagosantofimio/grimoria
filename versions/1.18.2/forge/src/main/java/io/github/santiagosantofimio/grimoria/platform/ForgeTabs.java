package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.ITabs;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public class ForgeTabs implements ITabs {

    @Override
    public Supplier<CreativeModeTab> create(ResourceLocation id, Supplier<ItemStack> icon, Supplier<List<ItemStack>> items) {
        CreativeModeTab tab = new CreativeModeTab(id.getNamespace() + "." + id.getPath()) {
            @Override
            public ItemStack makeIcon() {
                return icon.get();
            }

            @Override
            public void fillItemList(NonNullList<ItemStack> stacks) {
                stacks.addAll(items.get());
            }
        };
        return () -> tab;
    }
}
