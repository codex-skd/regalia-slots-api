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

package com.skd.regaliaslotsapi.mixin.core;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiCommonMixinHooks;

@Mixin(EnchantedCountIncreaseFunction.class)
public class MixinEnchantedCountIncreaseFunction {

  @Shadow
  @Final
  private Holder<Enchantment> enchantment;

  // Modifies the call result, not the local variable: recent NeoForge builds patch this method and
  // the variable is no longer assigned right after the call.
  @ModifyExpressionValue(
      method = "run",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I",
          ordinal = 0)
  )
  private int curios$applyEnchantBonus(int enchantmentLevel,
                                       @Local(argsOnly = true) LootContext lootContext) {

    if (enchantment.is(Enchantments.LOOTING)) {
      return enchantmentLevel + RegaliaSlotsApiCommonMixinHooks.getLootingLevel(lootContext);
    }
    return enchantmentLevel;
  }
}
