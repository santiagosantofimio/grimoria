package io.github.santiagosantofimio.grimoria;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class GameTestRegistration {

    @SubscribeEvent
    public static void onRegister(RegisterGameTestsEvent event) {
        event.register(GrimoriaGameTests.class);
    }
}
