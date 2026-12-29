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

import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiCommonEvents;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityDrops {

  @Shadow
  protected int lastHurtByPlayerMemoryTime;

  @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
  private void regaliaslotsapi$playerDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    boolean recentlyHit = this.lastHurtByPlayerMemoryTime > 0;
    ArrayList<ItemEntity> drops = new ArrayList<>();
    RegaliaSlotsApiCommonEvents.INSTANCE.playerDrops(self, source, recentlyHit, drops);
    for (ItemEntity item : drops) {
      level.addFreshEntity(item);
    }
  }
}
