package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;
import io.github.santiagosantofimio.grimoria.platform.services.IPlatformHelper;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public Item spawnEgg(Supplier<EntityType<? extends Mob>> type, int background, int highlight, Item.Properties properties) {
        return new SpawnEggItem(type.get(), background, highlight, properties);
    }

    @Override
    public PedestalBlockEntity createPedestal() {
        return new FabricPedestalBlockEntity();
    }
}
