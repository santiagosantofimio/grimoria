package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.ModContent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public final class MageArmorMaterial implements ArmorMaterial {

    public static final MageArmorMaterial INSTANCE = new MageArmorMaterial();

    private static final int DURABILITY = 15;

    private MageArmorMaterial() {
    }

    @Override
    public int getDurabilityForSlot(EquipmentSlot slot) {
        int base = switch (slot) {
            case HEAD -> 11;
            case CHEST -> 16;
            case LEGS -> 15;
            default -> 13;
        };
        return base * DURABILITY;
    }

    @Override
    public int getDefenseForSlot(EquipmentSlot slot) {
        return switch (slot) {
            case CHEST -> 5;
            case LEGS -> 4;
            default -> 2;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 25;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModContent.MAGE_CLOTH.get());
    }

    @Override
    public String getName() {
        return "grimoria_mage";
    }

    @Override
    public float getToughness() {
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
