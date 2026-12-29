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

package com.skd.regaliaslotsapi.client;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiSlotTypes;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiTags;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.client.ICurioRenderer;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenRegaliaSlotsApi;
import com.skd.regaliaslotsapi.common.network.client.ClientPacketDistributor;

@Environment(EnvType.CLIENT)
public class RegaliaSlotsApiClientEvents {

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(RegaliaSlotsApiClientEvents::onClientTick);
    ItemTooltipCallback.EVENT.register(RegaliaSlotsApiClientEvents::onAttributeTooltip);
    ItemTooltipCallback.EVENT.register(RegaliaSlotsApiClientEvents::onTooltip);
  }

  public static <T extends Avatar & ClientAvatarEntity> void renderHand(
      final HumanoidArm arm, final PoseStack poseStack, final SubmitNodeCollector nodeCollector,
      final int packedLight) {
    Minecraft mc = Minecraft.getInstance();

    if (mc.player != null) {
      poseStack.pushPose();
      AbstractClientPlayer clientPlayer = mc.player;
      EntityRenderer<? super AbstractClientPlayer, ?>
          entityRenderer = mc.getEntityRenderDispatcher().getRenderer(clientPlayer);
      EntityRenderState renderState = entityRenderer.createRenderState();

      if (renderState instanceof AvatarRenderState avatarRenderState) {
        RegaliaSlotsApi.getRegaliaSlotsApiInventory(clientPlayer)
            .ifPresent(handler -> handler.getRegaliaSlotsApi().forEach((id, stacksHandler) -> {
              IDynamicStackHandler stackHandler = stacksHandler.getStacks();
              IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();

              for (int i = 0; i < stackHandler.getSlots(); i++) {
                ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
                boolean cosmetic = true;
                NonNullList<Boolean> renderStates = stacksHandler.getRenders();
                boolean renderable = renderStates.size() > i && renderStates.get(i);

                if (stack.isEmpty() && renderable) {
                  stack = stackHandler.getStackInSlot(i);
                  cosmetic = false;
                }

                if (!stack.isEmpty()) {
                  SlotContext
                      slotContext = new SlotContext(id, clientPlayer, i, cosmetic, renderable);
                  ICurioRenderer.get(stack).renderFirstPersonHand(
                      stack,
                      slotContext,
                      arm,
                      poseStack,
                      nodeCollector,
                      avatarRenderState,
                      clientPlayer,
                      packedLight
                  );
                }
              }
            }));
      }
      poseStack.popPose();
    }
  }

  public static void onClientTick(Minecraft client) {

    if (RegaliaSlotsApiKeyMappings.OPEN_CURIOS_INVENTORY.consumeClick() &&
        client.isWindowActive()) {
      ClientPacketDistributor.sendToServer(new CPacketOpenRegaliaSlotsApi(ItemStack.EMPTY));
    }
  }

  public static void onAttributeTooltip(ItemStack stack, Item.TooltipContext tooltipContext,
      TooltipFlag tooltipType, List<Component> lines) {
    Player player = Minecraft.getInstance().player;
    Map<String, ISlotType> slots = getItemStackSlots(stack, player);

    if (slots.isEmpty()) {
      return;
    }
    List<Component> attributesTooltip = new ArrayList<>();

    for (String identifier : slots.keySet()) {
      SlotContext slotContext = new SlotContext(identifier, player, 0, false, true);
      Multimap<Holder<Attribute>, AttributeModifier> attributes = LinkedHashMultimap.create();
      ICurioItem.forEachModifier(stack, slotContext, attributes::put);

      if (attributes.isEmpty()) {
        continue;
      }
      attributesTooltip.add(Component.empty());
      attributesTooltip.add(
          Component.translatable("curios.modifiers." + identifier).withStyle(ChatFormatting.GOLD));
      addAttributeModifierTooltips(stack, attributesTooltip::add, attributes, player);
    }

    if (!attributesTooltip.isEmpty()) {
      lines.addAll(
          RegaliaSlotsApi.getCurio(stack)
              .map(curio -> curio.getAttributesTooltip(attributesTooltip, tooltipContext))
              .orElse(attributesTooltip));
    }
  }

  private static void addAttributeModifierTooltips(
      ItemStack stack,
      Consumer<Component> tooltipAdder,
      Multimap<Holder<Attribute>, AttributeModifier> attributes,
      Player player) {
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

  public static void onTooltip(ItemStack stack, Item.TooltipContext context, TooltipFlag flag,
      List<Component> lines) {

    if (stack.isEmpty()) {
      return;
    }
    Player player = Minecraft.getInstance().player;
    Map<String, ISlotType> slots = getItemStackSlots(stack, player);

    if (slots.isEmpty()) {
      return;
    }
    List<String> slotIds = slots.keySet().stream().toList();
    MutableComponent slotsTooltip =
        Component.translatable("curios.tooltip.slot").append(" ").withStyle(ChatFormatting.GOLD);

    for (int j = 0; j < slotIds.size(); j++) {
      String id = slotIds.get(j);
      String key = "curios.identifier." + id;
      MutableComponent type =
          Component.translatableWithFallback(
              key, id.substring(0, 1).toUpperCase(Locale.ROOT)
                  + id.substring(1).toLowerCase(Locale.ROOT));

      if (j < slotIds.size() - 1) {
        type = type.append(", ");
      }
      type = type.withStyle(ChatFormatting.YELLOW);
      slotsTooltip.append(type);
    }
    List<Component> toAdd = List.of(slotsTooltip);
    lines.addAll(
        1,
        RegaliaSlotsApi.getCurio(stack)
            .map(curio -> curio.getSlotsTooltip(toAdd, context))
            .orElse(toAdd));
  }

  private static Map<String, ISlotType> getItemStackSlots(ItemStack stack, Player player) {
    Map<String, ISlotType> result = new LinkedHashMap<>();
    Map<String, ISlotType> map =
        player != null
            ? RegaliaSlotsApiSlotTypes.getItemSlotTypes(stack, player)
            : RegaliaSlotsApiSlotTypes.getItemSlotTypes(stack,
                FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT);

    for (Map.Entry<String, ISlotType> entry : map.entrySet()) {
      ISlotType slotType = entry.getValue();

      // Avoid getting slots with "all" validators to solve tooltip bloat
      if (!slotType.getValidators().contains(RegaliaSlotsApiResources.resource("all"))) {
        result.put(entry.getKey(), slotType);
      }
    }
    String curio = RegaliaSlotsApiSlotTypes.Preset.CURIO.id();

    if (result.containsKey(curio)) {

      if (stack.is(RegaliaSlotsApiTags.CURIO)) {
        return Map.of(curio, result.get(curio));
      } else {
        result.remove(curio);
      }
    }
    return result;
  }
}
