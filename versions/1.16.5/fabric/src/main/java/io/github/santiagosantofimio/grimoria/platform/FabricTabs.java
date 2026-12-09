package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.ITabs;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public class FabricTabs implements ITabs {

    @Override
    public Supplier<CreativeModeTab> create(ResourceLocation id, Supplier<ItemStack> icon, Supplier<List<ItemStack>> items) {
        CreativeModeTab tab = FabricItemGroupBuilder.create(id)
                .icon(icon)
                .appendItems(stacks -> stacks.addAll(items.get()))
                .build();
        return () -> tab;
    }
}
