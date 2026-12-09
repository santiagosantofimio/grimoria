package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class AegisSpell extends Spell {

    private static final int DURATION_TICKS = 400;

    public AegisSpell() {
        super(SpellDefaults.AEGIS);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        int amplifier = Math.max(0, (int) Math.round(power) );
        caster.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, DURATION_TICKS, amplifier));
        level.sendParticles(ParticleTypes.END_ROD, caster.getX(), caster.getY() + 1.0, caster.getZ(), 12, 0.5, 0.7, 0.5, 0.02);
        level.playSound(null, caster.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.6F);
        return CastResult.CAST;
    }
}
