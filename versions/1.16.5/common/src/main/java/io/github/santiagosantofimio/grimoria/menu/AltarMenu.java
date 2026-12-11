package io.github.santiagosantofimio.grimoria.menu;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.item.CoreItem;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.StackData;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.mana.MageGear;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.spell.Mastery;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AltarMenu extends AbstractContainerMenu {

    public static final int TOME_SLOT = 0;
    public static final int WAND_SLOT = 1;
    public static final int CORE_SLOT = 2;
    public static final int STUDY_BUTTON = 0;
    private static final int ALTAR_SLOTS = 3;

    public static final int TOME_X = 12;
    public static final int TOME_Y = 30;
    public static final int WAND_X = 12;
    public static final int WAND_Y = 74;
    public static final int CORE_X = 12;
    public static final int CORE_Y = 104;
    public static final int INVENTORY_X = 44;
    public static final int INVENTORY_Y = 142;
    public static final int HOTBAR_Y = 200;

    private final Container container = new SimpleContainer(ALTAR_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private ItemStack mirroredWand = ItemStack.EMPTY;
    private boolean mirroring;
    private final ContainerLevelAccess access;
    private final Player player;
    private final DataSlot learnedMask = DataSlot.standalone();
    private final List<DataSlot> uses = new ArrayList<>();
    private final List<DataSlot> costs = new ArrayList<>();
    private final List<DataSlot> cooldowns = new ArrayList<>();

    public AltarMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public AltarMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModRegistries.ALTAR_MENU.get(), containerId);
        this.access = access;
        this.player = inventory.player;
        addSlot(new Slot(container, TOME_SLOT, TOME_X, TOME_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof SpellTomeItem;
            }
        });
        addSlot(new Slot(container, WAND_SLOT, WAND_X, WAND_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof WandItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addSlot(new Slot(container, CORE_SLOT, CORE_X, CORE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof CoreItem && container.getItem(WAND_SLOT).getItem() instanceof WandItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, INVENTORY_X + column * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, INVENTORY_X + column * 18, HOTBAR_Y));
        }
        addDataSlot(learnedMask);
        for (int i = 0; i < Spells.ALL.size(); i++) {
            uses.add(addDataSlot(DataSlot.standalone()));
            costs.add(addDataSlot(DataSlot.standalone()));
            cooldowns.add(addDataSlot(DataSlot.standalone()));
        }
    }

    @Override
    public void slotsChanged(Container changed) {
        if (changed == container && !mirroring && player instanceof ServerPlayer) {
            mirroring = true;
            mirrorCore();
            mirroring = false;
        }
        super.slotsChanged(changed);
    }

    private void mirrorCore() {
        ItemStack wandStack = container.getItem(WAND_SLOT);
        if (wandStack != mirroredWand) {
            mirroredWand = wandStack;
            CoreType held = wandStack.getItem() instanceof WandItem ? WandItem.core(wandStack) : CoreType.NONE;
            container.setItem(CORE_SLOT, held == CoreType.NONE ? ItemStack.EMPTY : new ItemStack(ModContent.coreItem(held)));
        } else if (wandStack.getItem() instanceof WandItem) {
            if (container.getItem(CORE_SLOT).getItem() instanceof CoreItem) {
                StackData.setCore(wandStack, ((CoreItem) container.getItem(CORE_SLOT).getItem()).type().id());
            } else {
                StackData.setCore(wandStack, "");
            }
        }
    }

    public ItemStack core() {
        return slots.get(CORE_SLOT).getItem();
    }

    public boolean isLearned(int spellIndex) {
        return (learnedMask.get() & (1 << spellIndex)) != 0;
    }

    public int uses(int spellIndex) {
        return uses.get(spellIndex).get();
    }

    public int cost(int spellIndex) {
        return costs.get(spellIndex).get();
    }

    public int cooldownTicks(int spellIndex) {
        return cooldowns.get(spellIndex).get();
    }

    public ItemStack tome() {
        return slots.get(TOME_SLOT).getItem();
    }

    public ItemStack wand() {
        return slots.get(WAND_SLOT).getItem();
    }

    private void refreshData() {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        SpellbookStorage book = SpellbookStorage.get(serverPlayer.getLevel());
        WandTier tier = wand().getItem() instanceof WandItem ? ((WandItem) wand().getItem()).tier() : WandTier.APPRENTICE;
        CoreType.Stats core = GrimoriaConfig.get().core(WandItem.core(wand()));
        int learned = 0;
        for (int i = 0; i < Spells.ALL.size(); i++) {
            Spell spell = Spells.ALL.get(i);
            if (book.isLearned(serverPlayer, spell.id())) {
                learned |= 1 << i;
            }
            double cost = spell.stats().manaCost() * tier.costMultiplier() * Mastery.costMultiplier(book.level(serverPlayer, spell.id())) * MageGear.costMultiplier(serverPlayer) * core.cost();
            uses.get(i).set(Math.min(Short.MAX_VALUE, book.uses(serverPlayer, spell.id())));
            costs.get(i).set((int) Math.min(Short.MAX_VALUE, Math.ceil(cost)));
            cooldowns.get(i).set((int) Math.min(Short.MAX_VALUE, Math.round(spell.stats().cooldownTicks() * tier.cooldownMultiplier() * core.cooldown())));
        }
        learnedMask.set(learned);
    }

    @Override
    public void broadcastChanges() {
        refreshData();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player clicker, int id) {
        if (!(clicker instanceof ServerPlayer)) {
            return false;
        }
        ServerPlayer serverPlayer = (ServerPlayer) clicker;
        if (id == STUDY_BUTTON) {
            return study(serverPlayer);
        }
        int spellIndex = id - 1;
        if (spellIndex < 0 || spellIndex >= Spells.ALL.size()) {
            return false;
        }
        return toggleImbue(serverPlayer, Spells.ALL.get(spellIndex));
    }

    private boolean study(ServerPlayer serverPlayer) {
        ItemStack tome = container.getItem(TOME_SLOT);
        if (!(tome.getItem() instanceof SpellTomeItem)) {
            return false;
        }
        Optional<Spell> found = Spells.byId(SpellTomeItem.spellId(tome));
        if (!found.isPresent()) {
            return false;
        }
        Spell spell = found.get();
        ServerLevel level = serverPlayer.getLevel();
        if (!SpellbookStorage.get(level).learn(serverPlayer, spell.id())) {
            Feedback.fail(serverPlayer, new TranslatableComponent("message.grimoria.already_known", spell.coloredName()));
            return false;
        }
        tome.shrink(1);
        container.setChanged();
        Feedback.success(serverPlayer, new TranslatableComponent("message.grimoria.learned", spell.coloredName()));
        if (imbue(container.getItem(WAND_SLOT), spell)) {
            Feedback.hint(serverPlayer, new TranslatableComponent("message.grimoria.learned.imbued"));
        } else {
            Feedback.hint(serverPlayer, new TranslatableComponent("message.grimoria.learned.next"));
        }
        level.playSound(null, serverPlayer.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.ENCHANT, serverPlayer.getX(), serverPlayer.getY() + 2.0, serverPlayer.getZ(), 40, 0.5, 0.4, 0.5, 0.6);
        ManaSync.send(serverPlayer);
        return true;
    }

    private boolean imbue(ItemStack wandStack, Spell spell) {
        if (!(wandStack.getItem() instanceof WandItem)) {
            return false;
        }
        WandItem wand = (WandItem) wandStack.getItem();
        List<String> imbued = new ArrayList<>(WandItem.imbuedSpells(wandStack));
        if (imbued.contains(spell.id()) || imbued.size() >= wand.tier().capacity()) {
            return false;
        }
        imbued.add(spell.id());
        StackData.setImbuedSpells(wandStack, imbued);
        StackData.setSelectedIndex(wandStack, imbued.size() - 1);
        container.setChanged();
        return true;
    }

    private boolean toggleImbue(ServerPlayer serverPlayer, Spell spell) {
        ItemStack wandStack = container.getItem(WAND_SLOT);
        if (!(wandStack.getItem() instanceof WandItem)) {
            return false;
        }
        WandItem wand = (WandItem) wandStack.getItem();
        if (!SpellbookStorage.get(serverPlayer.getLevel()).isLearned(serverPlayer, spell.id())) {
            return false;
        }
        List<String> imbued = new ArrayList<>(WandItem.imbuedSpells(wandStack));
        if (imbued.remove(spell.id())) {
            StackData.setImbuedSpells(wandStack, imbued);
            StackData.setSelectedIndex(wandStack, 0);
            container.setChanged();
        } else if (!imbue(wandStack, spell)) {
            Feedback.fail(serverPlayer, new TranslatableComponent("message.grimoria.wand_full"));
            return false;
        }
        serverPlayer.getLevel().playSound(null, serverPlayer.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player clicker, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < ALTAR_SLOTS) {
            moved = moveItemStackTo(stack, ALTAR_SLOTS, slots.size(), true);
        } else if (stack.getItem() instanceof SpellTomeItem) {
            moved = moveItemStackTo(stack, TOME_SLOT, TOME_SLOT + 1, false);
        } else if (stack.getItem() instanceof WandItem) {
            moved = moveItemStackTo(stack, WAND_SLOT, WAND_SLOT + 1, false);
        } else if (stack.getItem() instanceof CoreItem) {
            moved = moveItemStackTo(stack, CORE_SLOT, CORE_SLOT + 1, false);
        } else {
            moved = false;
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player clicker) {
        return stillValid(access, clicker, ModRegistries.ARCANE_ALTAR.get());
    }

    @Override
    public void removed(Player clicker) {
        super.removed(clicker);
        mirroring = true;
        container.removeItemNoUpdate(CORE_SLOT);
        access.execute((level, pos) -> clearContainer(clicker, level, container));
        if (access == ContainerLevelAccess.NULL) {
            clearContainer(clicker, clicker.level, container);
        }
    }
}
