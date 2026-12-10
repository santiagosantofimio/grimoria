package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class FeatherSpell extends Spell {

    private static final int BASE_TICKS = 300;

    public FeatherSpell() {
        super(SpellDefaults.FEATHER);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        int ticks = (int) (BASE_TICKS * power);
        caster.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, ticks, 0));
        caster.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, ticks, 2));
        level.sendParticles(ParticleTypes.CLOUD, caster.getX(), caster.getY() + 0.2, caster.getZ(), 12, 0.4, 0.1, 0.4, 0.02);
        level.playSound(null, caster.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.0F, 1.6F);
        return CastResult.CAST;
    }
}
