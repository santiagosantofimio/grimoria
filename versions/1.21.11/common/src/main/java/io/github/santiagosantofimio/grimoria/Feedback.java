package io.github.santiagosantofimio.grimoria;

import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class Feedback {

    private Feedback() {
    }

    public static void fail(ServerPlayer player, Component message) {
        player.displayClientMessage(Component.literal("✖ ").append(message).withStyle(ChatFormatting.RED), true);
        chime(player, SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F);
    }

    public static void success(ServerPlayer player, Component message) {
        player.displayClientMessage(prefixed(message), false);
    }

    public static void hint(ServerPlayer player, Component message) {
        player.displayClientMessage(Component.literal("  ➤ ").append(message).withStyle(ChatFormatting.GRAY), false);
    }

    public static void celebrate(ServerPlayer player, Component message) {
        success(player, message);
        chime(player, SoundEvents.PLAYER_LEVELUP, 1.4F);
    }

    private static MutableComponent prefixed(Component message) {
        return Component.literal("✦ ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.empty().append(message).withStyle(ChatFormatting.WHITE));
    }

    private static void chime(ServerPlayer player, SoundEvent sound, float pitch) {
        chime(player, sound, 0.5F, pitch);
    }

    public static void chime(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        if (player.connection != null) {
            player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.PLAYERS,
                    player.getX(), player.getY(), player.getZ(), volume, pitch, player.getRandom().nextLong()));
        }
    }
}
