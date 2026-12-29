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

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiCommonMixinHooks;

@Mixin(value = PowderSnowBlock.class, remap = false)
public class MixinPowderSnowBlock {

  @Inject(at = @At("RETURN"), method = "canEntityWalkOnPowderSnow", cancellable = true)
  private static void curios$canEntityWalkOnPowderSnow(Entity entity,
                                                       CallbackInfoReturnable<Boolean> cir) {

    if (entity instanceof LivingEntity livingEntity &&
        RegaliaSlotsApiCommonMixinHooks.canWalkOnPowderSnow(livingEntity)) {
      cir.setReturnValue(true);
    }
  }
}
