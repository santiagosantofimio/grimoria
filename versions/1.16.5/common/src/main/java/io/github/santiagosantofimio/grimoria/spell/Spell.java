package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public abstract class Spell {

    private final SpellDefaults.Entry defaults;

    protected Spell(SpellDefaults.Entry defaults) {
        this.defaults = defaults;
    }

    public final String id() {
        return defaults.id();
    }

    public final SpellStats stats() {
        return GrimoriaConfig.get().spellStats(defaults.id(), defaults.stats());
    }

    public abstract CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats);

    public final Component displayName() {
        return new TranslatableComponent("spell.grimoria." + id());
    }

    public final int color() {
        return defaults.color();
    }

    public final Component coloredName() {
        return new TranslatableComponent("spell.grimoria." + id()).withStyle(style -> style.withColor(TextColor.fromRgb(defaults.color())));
    }

    public final Component description() {
        return new TranslatableComponent("spell.grimoria." + id() + ".desc");
    }
}
