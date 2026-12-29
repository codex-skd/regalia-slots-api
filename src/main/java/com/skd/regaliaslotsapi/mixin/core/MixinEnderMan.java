/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 */

package com.skd.regaliaslotsapi.mixin.core;

import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiCommonEvents;

@Mixin(value = EnderMan.class, remap = false)
public abstract class MixinEnderMan {

  @Inject(method = "isBeingStaredBy", at = @At("HEAD"), cancellable = true, require = 1)
  private void regaliaslotsapi$enderManAnger(Player player, CallbackInfoReturnable<Boolean> cir) {
    if (RegaliaSlotsApiCommonEvents.isEnderMasked(player, (EnderMan) (Object) this)) {
      cir.setReturnValue(false);
    }
  }
}
