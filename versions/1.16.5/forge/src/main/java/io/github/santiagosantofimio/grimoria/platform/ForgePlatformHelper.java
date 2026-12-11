package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;
import io.github.santiagosantofimio.grimoria.platform.services.IPlatformHelper;
import net.minecraftforge.fml.loading.FMLPaths;
import java.nio.file.Path;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {

        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public Item spawnEgg(Supplier<EntityType<? extends Mob>> type, int background, int highlight, Item.Properties properties) {
        return new ForgeSpawnEggItem(type, background, highlight, properties);
    }

    @Override
    public PedestalBlockEntity createPedestal() {
        return new ForgePedestalBlockEntity();
    }
}
