package io.github.santiagosantofimio.grimoria.platform.services;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public interface ITabs {

    Supplier<CreativeModeTab> create(ResourceLocation id, Supplier<ItemStack> icon, Supplier<List<ItemStack>> items);
}
