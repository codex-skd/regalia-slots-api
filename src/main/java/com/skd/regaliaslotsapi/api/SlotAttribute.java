/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of RegaliaSlotsApi, a mod made for Minecraft.
 *
 * RegaliaSlotsApi is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * RegaliaSlotsApi is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import com.skd.regaliaslotsapi.api.internal.RegaliaSlotsApiServices;

/**
 * A wrapper class for representing slot types as attributes for use in attribute modifiers
 */
public class SlotAttribute extends Attribute {

  private static final Map<String, Holder<? extends Attribute>> SLOT_ATTRIBUTES =
      new Object2ObjectArrayMap<>();

  private final String id;

  @SuppressWarnings("unchecked")
  public static Holder<Attribute> getOrCreate(String id) {
    return (Holder<Attribute>) SLOT_ATTRIBUTES.computeIfAbsent(
        id, (_) -> new Holder.Direct<>(new SlotAttribute(id), DataComponentMap.EMPTY));
  }

  protected SlotAttribute(String id) {
    super("curios.identifier." + id, 0);
    this.id = id;
  }

  public String id() {
    return this.id;
  }

  public Identifier resourceLocation() {
    return RegaliaSlotsApiResources.resource(this.getIdentifier());
  }

  @Nonnull
  public MutableComponent toComponent(@Nonnull AttributeModifier modif, @Nonnull TooltipFlag flag) {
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

  private static final DecimalFormat FORMAT = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT;

  private MutableComponent toValueComponent(@Nullable AttributeModifier.Operation op, double value,
                                            TooltipFlag flag) {
    if (op == null || op == AttributeModifier.Operation.ADD_VALUE) {
      return Component.literal(FORMAT.format(value));
    }
    return Component.literal(FORMAT.format(value * 100) + "%");
  }

  private Component getDebugInfo(AttributeModifier modif, TooltipFlag flag) {
    Component debugInfo = Component.empty();

    if (flag.isAdvanced()) {
      double advValue =
          (modif.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL ? 1 : 0)
              + modif.amount();
      String valueStr = FORMAT.format(advValue);
      String txt = switch (modif.operation()) {
        case ADD_VALUE -> String.format(Locale.ROOT, advValue > 0 ? "[+%s]" : "[%s]", valueStr);
        case ADD_MULTIPLIED_BASE -> String.format(Locale.ROOT, advValue > 0 ? "[+%sx]" : "[%sx]",
            valueStr);
        case ADD_MULTIPLIED_TOTAL -> String.format(Locale.ROOT, "[x%s]", valueStr);
      };
      debugInfo = Component.literal(" ").append(Component.literal(txt).withStyle(ChatFormatting.GRAY));
    }
    return debugInfo;
  }

  @Deprecated()
  public String getIdentifier() {
    return this.id;
  }

  public static final Codec<Holder<Attribute>> CODEC = RegaliaSlotsApiServices.CODECS.slotAttributeCodec();
  public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Attribute>> STREAM_CODEC =
      RegaliaSlotsApiServices.CODECS.slotAttributeStreamCodec();
}
