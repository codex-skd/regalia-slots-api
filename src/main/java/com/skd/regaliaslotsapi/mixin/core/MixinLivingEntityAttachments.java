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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.mixin.core;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.skd.regaliaslotsapi.common.capability.CurioInventory;
import com.skd.regaliaslotsapi.common.capability.RegaliaSlotsApiAttachments;

/**
 * Persists the attached {@link CurioInventory} in the entity save data using the 26.1.2
 * {@link ValueOutput}/{@link ValueInput} API, under the same key as the 1.21.1 Fabric port.
 */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityAttachments {

  private static final String INVENTORY_KEY = "regalia_slots_api:inventory";

  @Inject(at = @At("TAIL"), method = "addAdditionalSaveData")
  private void regaliaslotsapi$saveInventory(ValueOutput output, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    if (self.hasAttached(RegaliaSlotsApiAttachments.INVENTORY)) {
      CurioInventory inventory = self.getAttached(RegaliaSlotsApiAttachments.INVENTORY);
      if (inventory != null) {
        inventory.serialize(output.child(INVENTORY_KEY));
      }
    }
  }

  @Inject(at = @At("TAIL"), method = "readAdditionalSaveData")
  private void regaliaslotsapi$loadInventory(ValueInput input, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    input.child(INVENTORY_KEY).ifPresent(tag -> {
      CurioInventory inventory = self.getAttachedOrCreate(RegaliaSlotsApiAttachments.INVENTORY);
      inventory.setOwner(self);
      inventory.deserialize(tag);
    });
  }
}
