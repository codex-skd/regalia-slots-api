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

package com.skd.regaliaslotsapi.mixin.core.client;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.skd.regaliaslotsapi.api.SlotAttribute;

@Mixin(ItemStack.class)
public class MixinItemStackTooltip {

  @Inject(
      at = @At("HEAD"),
      method = "lambda$addAttributeTooltips$0",
      cancellable = true)
  private static void regaliaslotsapi$slotAttributeTooltip(MutableBoolean first,
      Consumer<Component> consumer, EquipmentSlotGroup group, Player player,
      Holder<Attribute> attribute, AttributeModifier modifier,
      ItemAttributeModifiers.Display display, CallbackInfo ci) {

    if (attribute.value() instanceof SlotAttribute slotAttribute) {
      TooltipFlag flag = Minecraft.getInstance().options.advancedItemTooltips
          ? TooltipFlag.Default.ADVANCED
          : TooltipFlag.Default.NORMAL;
      consumer.accept(slotAttribute.toComponent(modifier, flag));
      ci.cancel();
    }
  }
}
