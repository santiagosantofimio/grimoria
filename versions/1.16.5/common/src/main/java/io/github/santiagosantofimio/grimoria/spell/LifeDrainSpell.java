package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.world.damagesource.DamageSource;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

public final class LifeDrainSpell extends Spell {

    private static final float HEAL_SHARE = 0.5F;

    public LifeDrainSpell() {
        super(SpellDefaults.LIFE_DRAIN);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Optional<LivingEntity> target = Aim.target(level, caster, stats.range(), living -> Targeting.canHarm(caster, living));
        if (!target.isPresent()) {
            return CastResult.NO_EFFECT;
        }
        float before = target.get().getHealth();
        target.get().hurt(DamageSource.indirectMagic(caster, caster), (float) power);
        caster.heal(Math.max(0.0F, before - target.get().getHealth()) * HEAL_SHARE);
        Aim.line(level, ParticleTypes.DAMAGE_INDICATOR, Aim.middle(target.get()), Aim.middle(caster));
        level.playSound(null, caster.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 2.0F, 1.0F);
        return CastResult.CAST;
    }
}
