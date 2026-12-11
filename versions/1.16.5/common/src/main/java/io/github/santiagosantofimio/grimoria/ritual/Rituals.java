package io.github.santiagosantofimio.grimoria.ritual;

import java.util.stream.Collectors;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

public final class Rituals {

    public static final int PEDESTAL_DISTANCE = 2;
    public static final int STEP_TICKS = 10;
    public static final int DURATION_TICKS = 60;
    private static final double REACH_SQUARED = 16.0 * 16.0;

    private static final class Pending {

        private final Ritual ritual;
        private final UUID player;
        private final long startedAt;

        private Pending(Ritual ritual, UUID player, long startedAt) {
            this.ritual = ritual;
            this.player = player;
            this.startedAt = startedAt;
        }

        private Ritual ritual() {
            return ritual;
        }

        private UUID player() {
            return player;
        }

        private long startedAt() {
            return startedAt;
        }
    }

    private static final Map<ServerLevel, Map<BlockPos, Pending>> PENDING = new WeakHashMap<>();

    private Rituals() {
    }

    public static boolean attempt(ServerLevel level, ServerPlayer player, BlockPos altar) {
        List<PedestalBlockEntity> pedestals = pedestals(level, altar);
        Optional<Ritual> found = match(pedestals);
        if (!found.isPresent()) {
            return false;
        }
        Ritual ritual = found.get();
        Map<BlockPos, Pending> running = PENDING.computeIfAbsent(level, ignored -> new HashMap<>());
        Pending current = running.get(altar);
        if (current != null && level.getGameTime() - current.startedAt() <= DURATION_TICKS) {
            return true;
        }
        Optional<Component> problem = problem(ritual, level, player, altar, pedestals);
        if (problem.isPresent()) {
            Feedback.fail(player, problem.get());
            return true;
        }
        running.put(altar.immutable(), new Pending(ritual, player.getUUID(), level.getGameTime()));
        level.getBlockTicks().scheduleTick(altar, ModRegistries.ARCANE_ALTAR.get(), STEP_TICKS);
        level.playSound(null, altar, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.3F);
        channel(level, altar, pedestals);
        return true;
    }

    public static void tick(ServerLevel level, BlockPos altar) {
        Map<BlockPos, Pending> running = PENDING.get(level);
        Pending pending = running == null ? null : running.get(altar);
        if (pending == null) {
            return;
        }
        List<PedestalBlockEntity> pedestals = pedestals(level, altar);
        if (level.getGameTime() - pending.startedAt() < DURATION_TICKS) {
            channel(level, altar, pedestals);
            level.getBlockTicks().scheduleTick(altar, ModRegistries.ARCANE_ALTAR.get(), STEP_TICKS);
            return;
        }
        running.remove(altar);
        finish(level, altar, pending, pedestals);
    }

    private static void finish(ServerLevel level, BlockPos altar, Pending pending, List<PedestalBlockEntity> pedestals) {
        Player found = level.getPlayerByUUID(pending.player());
        if (!(found instanceof ServerPlayer) || found.distanceToSqr(Vec3.atCenterOf(altar)) > REACH_SQUARED) {
            return;
        }
        ServerPlayer player = (ServerPlayer) found;
        Ritual ritual = pending.ritual();
        if (!match(pedestals).filter(ritual::equals).isPresent()) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.ritual.broken"));
            return;
        }
        Optional<Component> problem = problem(ritual, level, player, altar, pedestals);
        if (problem.isPresent()) {
            Feedback.fail(player, problem.get());
            return;
        }
        ManaPool pool = ManaStorage.get(level).poolOf(player);
        pool.trySpend(GrimoriaConfig.get().ritualManaCost(ritual), level.getGameTime());
        RitualEffects.apply(ritual, level, altar, pedestals);
        consume(ritual, pedestals);
        ManaSync.send(player, pool);
        Feedback.success(player, new TranslatableComponent("message.grimoria.ritual.done", new TranslatableComponent("ritual.grimoria." + ritual.id())));
        level.playSound(null, altar, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.sendParticles(ParticleTypes.END_ROD, altar.getX() + 0.5, altar.getY() + 1.2, altar.getZ() + 0.5, 60, 0.2, 0.6, 0.2, 0.12);
        award(level, player);
    }

    private static Optional<Component> problem(Ritual ritual, ServerLevel level, ServerPlayer player, BlockPos altar, List<PedestalBlockEntity> pedestals) {
        GrimoriaConfig config = GrimoriaConfig.get();
        if (!config.ritualEnabled(ritual)) {
            return Optional.of(new TranslatableComponent("message.grimoria.ritual.disabled"));
        }
        Optional<Component> problem = RitualEffects.problem(ritual, level, altar, pedestals);
        if (problem.isPresent()) {
            return problem;
        }
        double cost = config.ritualManaCost(ritual);
        ManaPool pool = ManaStorage.get(level).poolOf(player);
        if (pool.mana() < cost) {
            ManaSync.send(player, pool);
            return Optional.of(new TranslatableComponent("message.grimoria.no_mana",
                    new TranslatableComponent("ritual.grimoria." + ritual.id()), (int) Math.ceil(cost), (int) pool.mana()));
        }
        return Optional.empty();
    }

    private static Optional<Ritual> match(List<PedestalBlockEntity> pedestals) {
        return Ritual.match(pedestals.stream().map(PedestalBlockEntity::item).filter(stack -> !stack.isEmpty()).collect(Collectors.toList()));
    }

    private static List<PedestalBlockEntity> pedestals(ServerLevel level, BlockPos altar) {
        List<PedestalBlockEntity> found = new ArrayList<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockEntity entity = level.getBlockEntity(altar.relative(direction, PEDESTAL_DISTANCE));
            if (entity instanceof PedestalBlockEntity) {
                found.add((PedestalBlockEntity) entity);
            }
        }
        return found;
    }

    private static void consume(Ritual ritual, List<PedestalBlockEntity> pedestals) {
        for (PedestalBlockEntity pedestal : pedestals) {
            boolean kept = ritual.needsRobe() && ritual.ingredients().stream().noneMatch(item -> item == pedestal.item().getItem());
            if (!kept) {
                pedestal.setItem(ItemStack.EMPTY);
            }
        }
    }

    private static void channel(ServerLevel level, BlockPos altar, List<PedestalBlockEntity> pedestals) {
        double x = altar.getX() + 0.5;
        double y = altar.getY() + 1.4;
        double z = altar.getZ() + 0.5;
        for (PedestalBlockEntity pedestal : pedestals) {
            BlockPos from = pedestal.getBlockPos();
            for (int i = 0; i < 6; i++) {
                level.sendParticles(ParticleTypes.ENCHANT, x, y, z, 0,
                        from.getX() - altar.getX() + level.random.nextDouble() * 0.2 - 0.1, 0.1,
                        from.getZ() - altar.getZ() + level.random.nextDouble() * 0.2 - 0.1, 1.0);
            }
            level.sendParticles(ParticleTypes.WITCH, from.getX() + 0.5, from.getY() + 1.2, from.getZ() + 0.5, 3, 0.1, 0.1, 0.1, 0.0);
        }
    }

    private static void award(ServerLevel level, ServerPlayer player) {
        Advancement advancement = level.getServer().getAdvancements().getAdvancement(Constants.id("ritual"));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "performed");
        }
    }
}
