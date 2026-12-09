package io.github.santiagosantofimio.grimoria.menu;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.StackData;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.network.chat.Component;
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
    public static final int STUDY_BUTTON = 0;

    private final Container container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;
    private final Player player;
    private final DataSlot learnedMask = DataSlot.standalone();
    private final DataSlot imbuedMask = DataSlot.standalone();

    public AltarMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public AltarMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModRegistries.ALTAR_MENU.get(), containerId);
        this.access = access;
        this.player = inventory.player;
        addSlot(new Slot(container, TOME_SLOT, 26, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof SpellTomeItem;
            }
        });
        addSlot(new Slot(container, WAND_SLOT, 26, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof WandItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
        addDataSlot(learnedMask);
        addDataSlot(imbuedMask);
    }

    public boolean isLearned(int spellIndex) {
        return (learnedMask.get() & (1 << spellIndex)) != 0;
    }

    public boolean isImbued(int spellIndex) {
        return (imbuedMask.get() & (1 << spellIndex)) != 0;
    }

    public boolean hasWand() {
        return container.getItem(WAND_SLOT).getItem() instanceof WandItem;
    }

    private void refreshMasks() {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        SpellbookStorage book = SpellbookStorage.get(serverPlayer.getLevel());
        int learned = 0;
        for (int i = 0; i < Spells.ALL.size(); i++) {
            if (book.isLearned(serverPlayer, Spells.ALL.get(i).id())) {
                learned |= 1 << i;
            }
        }
        int imbued = 0;
        for (String id : WandItem.imbuedSpells(container.getItem(WAND_SLOT))) {
            int index = Spells.indexOf(id);
            if (index >= 0) {
                imbued |= 1 << index;
            }
        }
        learnedMask.set(learned);
        imbuedMask.set(imbued);
    }

    @Override
    public void broadcastChanges() {
        refreshMasks();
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
        Optional<Spell> spell = Spells.byId(SpellTomeItem.spellId(tome));
        if (!spell.isPresent()) {
            return false;
        }
        SpellbookStorage book = SpellbookStorage.get(serverPlayer.getLevel());
        if (!book.learn(serverPlayer, spell.get().id())) {
            serverPlayer.displayClientMessage(new TranslatableComponent("message.grimoria.already_known", spell.get().displayName()), true);
            return false;
        }
        tome.shrink(1);
        container.setChanged();
        serverPlayer.displayClientMessage(new TranslatableComponent("message.grimoria.learned", spell.get().displayName()), false);
        serverPlayer.getLevel().playSound(null, serverPlayer.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    private boolean toggleImbue(ServerPlayer serverPlayer, Spell spell) {
        ItemStack wandStack = container.getItem(WAND_SLOT);
        if (!(wandStack.getItem() instanceof WandItem)) {
            return false;
        }
        WandItem wand = (WandItem) wandStack.getItem();
        SpellbookStorage book = SpellbookStorage.get(serverPlayer.getLevel());
        if (!book.isLearned(serverPlayer, spell.id())) {
            return false;
        }
        List<String> imbued = new ArrayList<>(WandItem.imbuedSpells(wandStack));
        if (!imbued.remove(spell.id())) {
            if (imbued.size() >= wand.tier().capacity()) {
                serverPlayer.displayClientMessage(new TranslatableComponent("message.grimoria.wand_full"), true);
                return false;
            }
            imbued.add(spell.id());
        }
        StackData.setImbuedSpells(wandStack, imbued);
        StackData.setSelectedIndex(wandStack, 0);
        container.setChanged();
        serverPlayer.getLevel().playSound(null, serverPlayer.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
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
        if (index < 2) {
            moved = moveItemStackTo(stack, 2, slots.size(), true);
        } else if (stack.getItem() instanceof SpellTomeItem) {
            moved = moveItemStackTo(stack, TOME_SLOT, TOME_SLOT + 1, false);
        } else if (stack.getItem() instanceof WandItem) {
            moved = moveItemStackTo(stack, WAND_SLOT, WAND_SLOT + 1, false);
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
        access.execute((level, pos) -> clearContainer(clicker, level, container));
        if (access == ContainerLevelAccess.NULL) {
            clearContainer(clicker, clicker.level, container);
        }
    }
}
