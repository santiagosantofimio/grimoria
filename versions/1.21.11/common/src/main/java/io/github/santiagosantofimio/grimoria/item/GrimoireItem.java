package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.world.InteractionResult;
import io.github.santiagosantofimio.grimoria.client.GuideScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class GrimoireItem extends LoreItem {

    public GrimoireItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            GuideScreen.open();
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }
}
