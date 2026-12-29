/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import javax.annotation.Nonnull;

/**
 * A wrapper class for representing slot types as attributes for use in attribute modifiers
 */
public class SlotAttribute extends Attribute {

  private static final Map<String, Holder<? extends Attribute>> SLOT_ATTRIBUTES = new HashMap<>();

  private final String identifier;

  @SuppressWarnings("unchecked")
  public static Holder<Attribute> getOrCreate(String id) {
    return (Holder<Attribute>) SLOT_ATTRIBUTES.computeIfAbsent(id,
        (k) -> new Holder.Direct<>(new SlotAttribute(id)));
  }

  protected SlotAttribute(String identifier) {
    super("curios.identifier." + identifier, 0);
    this.identifier = identifier;
  }

  public String getIdentifier() {
    return this.identifier;
  }

  @Nonnull
  public MutableComponent toComponent(@Nonnull AttributeModifier modif, @Nonnull TooltipFlag flag) {
    double value = modif.amount();
    String key = value > 0 ? "curios.modifiers.slots.plus" : "curios.modifiers.slots.take";

    if (Math.abs(value) > 1.0D) {
      key = key + ".multiple";
    }
    double displayValue = modif.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        || modif.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL ? value * 100.0D : value;
    if (value < 0.0D) {
      displayValue *= -1.0D;
    }
    Component attrDesc = Component.translatable(this.getDescriptionId());
    Component valueComp = Component.literal(
        modif.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            || modif.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ? ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(displayValue) + "%"
            : ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(displayValue));
    ChatFormatting color = value > 0.0D ? ChatFormatting.BLUE : ChatFormatting.RED;
    return Component.translatable(key, valueComp, attrDesc).withStyle(color);
  }
}
