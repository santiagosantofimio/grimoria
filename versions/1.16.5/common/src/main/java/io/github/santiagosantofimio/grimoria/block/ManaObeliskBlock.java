package io.github.santiagosantofimio.grimoria.block;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.Random;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ManaObeliskBlock extends Block {

    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");

    private static final double RESTORED = 75.0;
    private static final int RECHARGE_TICKS = 1200;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 4, 14), Block.box(4, 4, 4, 12, 16, 12));

    public ManaObeliskBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CHARGED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel && player instanceof ServerPlayer) {
            ServerLevel serverLevel = (ServerLevel) level;
            ServerPlayer serverPlayer = (ServerPlayer) player;
            draw(state, serverLevel, pos, serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void draw(BlockState state, ServerLevel level, BlockPos pos, ServerPlayer player) {
        if (!state.getValue(CHARGED)) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.obelisk.empty"));
            return;
        }
        ManaPool pool = ManaStorage.get(level).poolOf(player);
        if (pool.mana() >= pool.max() - 1.0) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.obelisk.full"));
            return;
        }
        pool.restore(RESTORED);
        ManaSync.send(player, pool);
        level.setBlockAndUpdate(pos, state.setValue(CHARGED, false));
        level.getBlockTicks().scheduleTick(pos, this, RECHARGE_TICKS);
        level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 40, 0.3, 0.4, 0.3, 0.8);
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.4F);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, Random random) {
        if (!state.getValue(CHARGED)) {
            level.setBlockAndUpdate(pos, state.setValue(CHARGED, true));
        }
    }
}
