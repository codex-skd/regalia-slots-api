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

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiCommonEvents;

@Mixin(ServerPlayerGameMode.class)
public abstract class MixinServerPlayerGameMode {

  @Shadow
  @Final
  protected ServerPlayer player;

  @Inject(method = "destroyBlock", at = @At("HEAD"))
  private void regaliaslotsapi$pushBlockBreaker(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    RegaliaSlotsApiCommonEvents.BLOCK_BREAKER.set(this.player);
  }

  @Inject(method = "destroyBlock", at = @At("RETURN"))
  private void regaliaslotsapi$popBlockBreaker(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    RegaliaSlotsApiCommonEvents.BLOCK_BREAKER.remove();
  }
}
