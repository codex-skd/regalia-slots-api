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

package com.skd.regaliaslotsapi.client;

import com.google.common.collect.Multimap;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import com.skd.regaliaslotsapi.common.network.client.ClientPacketDistributor;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotAttribute;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenCurios;

@Environment(EnvType.CLIENT)
public class ClientEventHandler {

  private static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = new DecimalFormat("#.##");

  public static void register() {
    ClientEventHandler handler = new ClientEventHandler();
    ClientTickEvents.END_CLIENT_TICK.register(handler::onClientTick);
    ItemTooltipCallback.EVENT.register(handler::onTooltip);
    ItemTooltipCallback.EVENT.register(handler::onAttributeTooltip);
  }

  public void onClientTick(Minecraft client) {

    if (KeyRegistry.openCurios.consumeClick() && client.isWindowActive()) {
      ClientPacketDistributor.sendToServer(new CPacketOpenCurios(ItemStack.EMPTY));
    }
  }

  public void onAttributeTooltip(ItemStack stack, Item.TooltipContext tooltipContext,
      TooltipFlag tooltipType, List<Component> lines) {
    // NeoForge's GatherSkippedAttributeTooltipsEvent has no Fabric equivalent; no modifier is skipped.
    Player player = Minecraft.getInstance().player;
    List<Component> attributesTooltip = new ArrayList<>();
    List<String> slots = getItemStackSlots(stack, player);

    for (String identifier : slots) {
      SlotContext slotContext = new SlotContext(identifier, player, 0, false, true);
      Multimap<Holder<Attribute>, AttributeModifier> attributes =
          RegaliaSlotsApi.getAttributeModifiers(slotContext, RegaliaSlotsApi.getSlotId(slotContext), stack);

      if (attributes.isEmpty()) {
        continue;
      }
      attributesTooltip.add(Component.empty());
      attributesTooltip.add(
          Component.translatable("curios.modifiers." + identifier).withStyle(ChatFormatting.GOLD));
      addModifierLines(attributesTooltip::add, attributes, tooltipType);
    }

    if (!attributesTooltip.isEmpty()) {
      List<Component> toAdd = RegaliaSlotsApi.getCurio(stack)
          .map(curio -> curio.getAttributesTooltip(attributesTooltip, tooltipContext))
          .orElse(attributesTooltip);
      lines.addAll(toAdd);
    }
  }

  public void onTooltip(ItemStack stack, Item.TooltipContext tooltipContext,
      TooltipFlag tooltipType, List<Component> lines) {

    if (stack.isEmpty()) {
      return;
    }
    Player player = Minecraft.getInstance().player;
    List<String> slots = getItemStackSlots(stack, player);

    if (slots.isEmpty()) {
      return;
    }
    MutableComponent slotsTooltip =
        Component.translatable("curios.tooltip.slot").append(" ").withStyle(ChatFormatting.GOLD);

    for (int j = 0; j < slots.size(); j++) {
      String id = slots.get(j);
      String key = "curios.identifier." + id;
      MutableComponent type =
          Component.translatableWithFallback(
              key, Character.toUpperCase(id.charAt(0)) + id.substring(1).toLowerCase());

      if (j < slots.size() - 1) {
        type = type.append(", ");
      }
      type = type.withStyle(ChatFormatting.YELLOW);
      slotsTooltip.append(type);
    }
    List<Component> toAdd = List.of(slotsTooltip);
    lines.addAll(
        1,
        RegaliaSlotsApi.getCurio(stack)
            .map(curio -> curio.getSlotsTooltip(toAdd, tooltipContext))
            .orElse(toAdd));
  }

  private static List<String> getItemStackSlots(ItemStack stack, Player player) {
    Set<String> slots =
        Set.copyOf(
            (player != null
                    ? RegaliaSlotsApi.getItemStackSlots(stack, player)
                    : RegaliaSlotsApi.getItemStackSlots(stack,
                        FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT))
                .keySet());

    if (slots.contains("curio")) {
      slots = Set.of("curio");
    }
    return new ArrayList<>(slots);
  }

  private static void addModifierLines(Consumer<Component> out,
      Multimap<Holder<Attribute>, AttributeModifier> attributes, TooltipFlag flag) {

    for (Holder<Attribute> holder : attributes.keySet()) {
      for (AttributeModifier modifier : attributes.get(holder)) {

        if (holder.value() instanceof SlotAttribute slotAttribute) {
          out.accept(slotAttribute.toComponent(modifier, flag));
          continue;
        }
        double amount = modifier.amount();
        double display;

        if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            || modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
          display = amount * 100.0D;
        } else if (holder.is(Attributes.KNOCKBACK_RESISTANCE)) {
          display = amount * 10.0D;
        } else {
          display = amount;
        }

        if (amount > 0.0D) {
          out.accept(
              Component.translatable(
                      "attribute.modifier.plus." + modifier.operation().id(),
                      ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(display),
                      Component.translatable(holder.value().getDescriptionId()))
                  .withStyle(holder.value().getStyle(true)));
        } else if (amount < 0.0D) {
          out.accept(
              Component.translatable(
                      "attribute.modifier.take." + modifier.operation().id(),
                      ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(-display),
                      Component.translatable(holder.value().getDescriptionId()))
                  .withStyle(holder.value().getStyle(false)));
        }
      }
    }
  }
}
