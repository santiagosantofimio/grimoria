package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.InteractionResult;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;


public class ElixirItem extends Item {

    private static final int DRINK_TICKS = 32;

    private final int mana;
    private final int regenerationTicks;

    public ElixirItem(Properties properties, int mana, int regenerationTicks) {
        super(properties);
        this.mana = mana;
        this.regenerationTicks = regenerationTicks;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return DRINK_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            ManaPool pool = ManaStorage.get(player.level()).poolOf(player);
            pool.restore(mana);
            ManaSync.send(player, pool);
            if (regenerationTicks > 0) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenerationTicks, 0));
            }
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.grimoria.elixir", mana).withStyle(ChatFormatting.AQUA));
    }
}
