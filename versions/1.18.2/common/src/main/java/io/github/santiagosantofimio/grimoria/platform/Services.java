package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.platform.services.IMenus;
import io.github.santiagosantofimio.grimoria.platform.services.INetwork;
import io.github.santiagosantofimio.grimoria.platform.services.IPlatformHelper;
import io.github.santiagosantofimio.grimoria.platform.services.IRegistrar;
import io.github.santiagosantofimio.grimoria.platform.services.ITabs;

import java.util.ServiceLoader;

public class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final IRegistrar REGISTRAR = load(IRegistrar.class);
    public static final INetwork NETWORK = load(INetwork.class);
    public static final IMenus MENUS = load(IMenus.class);
    public static final ITabs TABS = load(ITabs.class);

    public static <T> T load(Class<T> clazz) {
        T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
