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

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;

import org.jetbrains.annotations.NotNull;

/**
 * A wrapper class for representing slot types as attributes for use in attribute modifiers
 */
public class SlotAttribute extends Attribute {

  private static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = new DecimalFormat("#.##");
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

  @NotNull
  public MutableComponent toComponent(@NotNull AttributeModifier modif, @NotNull TooltipFlag flag) {
    double value = modif.amount();
    String key = value > 0 ? "curios.modifiers.slots.plus" : "curios.modifiers.slots.take";

    if (value > 1) {
      key = key + ".multiple";
    }
    ChatFormatting color = this.getStyle(value > 0);
    Component attrDesc = Component.translatable(this.getDescriptionId());
    Component valueComp = this.toValueComponent(modif.operation(), value, flag);
    MutableComponent comp = Component.translatable(key, valueComp, attrDesc).withStyle(color);
    return comp.append(this.getDebugInfo(modif, flag));
  }

  private Component toValueComponent(AttributeModifier.Operation op, double value, TooltipFlag flag) {
    double display = op == AttributeModifier.Operation.ADD_VALUE ? Math.abs(value) : Math.abs(value) * 100;
    String suffix = op == AttributeModifier.Operation.ADD_VALUE ? "" : "%";
    return Component.literal(ATTRIBUTE_MODIFIER_FORMAT.format(display) + suffix);
  }

  private Component getDebugInfo(AttributeModifier modif, TooltipFlag flag) {
    if (!flag.isAdvanced()) {
      return Component.empty();
    }
    return Component.literal(" (" + modif.id() + ")").withStyle(ChatFormatting.GRAY);
  }
}
