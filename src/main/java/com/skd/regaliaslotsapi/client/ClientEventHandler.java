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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.common.network.NetworkHandler;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenCurios;

public class ClientEventHandler {

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent evt) {

    if (evt.phase == TickEvent.Phase.END && KeyRegistry.openCurios.consumeClick()
        && Minecraft.getInstance().isWindowActive()) {
      NetworkHandler.sendToServer(new CPacketOpenCurios(ItemStack.EMPTY));
    }
  }

  @SubscribeEvent
  public void onTooltip(final ItemTooltipEvent evt) {
    ItemStack stack = evt.getItemStack();
    Player player = evt.getEntity();

    if (stack.isEmpty()) {
      return;
    }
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
    Item.TooltipContext context = (player != null && player.level() != null) ? Item.TooltipContext.of(player.level().registryAccess()) : (Minecraft.getInstance().level != null ? Item.TooltipContext.of(Minecraft.getInstance().level.registryAccess()) : Item.TooltipContext.EMPTY);
    List<Component> toAdd = List.of(slotsTooltip);
    evt.getToolTip()
        .addAll(
            1,
            RegaliaSlotsApi.getCurio(stack)
                .map(curio -> curio.getSlotsTooltip(toAdd, context))
                .orElse(toAdd));

    // NeoForge GatherSkippedAttributeTooltipsEvent has no Forge equivalent; include all modifier lines.
    List<Component> attributesTooltip = new ArrayList<>();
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

      addAttributeModifierTooltips(stack, attributesTooltip::add, attributes, player, evt.getFlags());
    }
    if (!attributesTooltip.isEmpty()) {
      evt.getToolTip().addAll(
          RegaliaSlotsApi.getCurio(stack)
              .map(curio -> curio.getAttributesTooltip(attributesTooltip, context))
              .orElse(attributesTooltip));
    }
  }

  private static void addAttributeModifierTooltips(
      ItemStack stack,
      Consumer<Component> tooltipAdder,
      Multimap<Holder<Attribute>, AttributeModifier> attributes,
      Player player,
      TooltipFlag flag) {
    for (Map.Entry<Holder<Attribute>, AttributeModifier> entry : attributes.entries()) {
      Holder<Attribute> attribute = entry.getKey();
      AttributeModifier modifier = entry.getValue();
      double amount = modifier.amount();
      boolean baseId = false;

      if (player != null) {
        if (modifier.is(Item.BASE_ATTACK_DAMAGE_ID)) {
          amount += player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
          baseId = true;
        } else if (modifier.is(Item.BASE_ATTACK_SPEED_ID)) {
          amount += player.getAttributeBaseValue(Attributes.ATTACK_SPEED);
          baseId = true;
        }
      }

      double displayAmount;
      if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
          || modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
        displayAmount = amount * 100.0D;
      } else if (baseId) {
        displayAmount = amount;
      } else {
        displayAmount = amount;
      }

      if (baseId) {
        tooltipAdder.accept(
            CommonComponents.space()
                .append(
                    Component.translatable(
                        "attribute.modifier.equals." + modifier.operation().id(),
                        ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(displayAmount),
                        Component.translatable(attribute.value().getDescriptionId())))
                .withStyle(ChatFormatting.DARK_GREEN));
      } else if (amount > 0.0D) {
        tooltipAdder.accept(
            Component.translatable(
                    "attribute.modifier.plus." + modifier.operation().id(),
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(displayAmount),
                    Component.translatable(attribute.value().getDescriptionId()))
                .withStyle(attribute.value().getStyle(true)));
      } else if (amount < 0.0D) {
        displayAmount *= -1.0D;
        tooltipAdder.accept(
            Component.translatable(
                    "attribute.modifier.take." + modifier.operation().id(),
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(displayAmount),
                    Component.translatable(attribute.value().getDescriptionId()))
                .withStyle(attribute.value().getStyle(false)));
      }
    }
  }

  private static List<String> getItemStackSlots(ItemStack stack, Player player) {
    Set<String> slots =
        Set.copyOf(
            (player != null
                    ? RegaliaSlotsApi.getItemStackSlots(stack, player)
                    : RegaliaSlotsApi.getItemStackSlots(stack, FMLEnvironment.dist == Dist.CLIENT))
                .keySet());

    if (slots.contains("curio")) {
      slots = Set.of("curio");
    }
    return new ArrayList<>(slots);
  }
}
