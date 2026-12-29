package com.skd.regaliaslotsapi.test.common.item;

import org.jetbrains.annotations.NotNull;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;

public class TestArmor extends Item {

  private static final Identifier ARMOR_ID =
      Identifier.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "armor");

  public TestArmor(Properties pProperties) {
    super(pProperties.humanoidArmor(ArmorMaterials.GOLD, ArmorType.CHESTPLATE));
  }

  @NotNull
  public ItemAttributeModifiers getDefaultAttributeModifiers(@NotNull ItemStack stack) {
    ItemAttributeModifiers modifiers = ItemAttributeModifiers.EMPTY;
    Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
    EquipmentSlot slot = equippable == null ? null : equippable.slot();

    if (slot != null) {
      modifiers = RegaliaSlotsApi.withSlotModifier(modifiers, "ring", ARMOR_ID, 1,
                                             AttributeModifier.Operation.ADD_VALUE,
                                             EquipmentSlotGroup.bySlot(slot));
      modifiers = RegaliaSlotsApi.withSlotModifier(modifiers, "necklace", ARMOR_ID, -3,
                                             AttributeModifier.Operation.ADD_VALUE,
                                             EquipmentSlotGroup.bySlot(slot));
    }
    return modifiers;
  }
}
