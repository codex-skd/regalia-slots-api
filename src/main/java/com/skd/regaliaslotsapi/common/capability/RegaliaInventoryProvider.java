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

package com.skd.regaliaslotsapi.common.capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiSlotTypes;
import com.skd.regaliaslotsapi.api.type.capability.IRegaliaSlotsApiItemHandler;

public class RegaliaInventoryProvider implements ICapabilitySerializable<CompoundTag> {

  private final CurioInventory inventory;
  private final LivingEntity livingEntity;
  private final LazyOptional<IRegaliaSlotsApiItemHandler> inventoryCapability;
  private final LazyOptional<IItemHandler> itemHandlerCapability;

  public RegaliaInventoryProvider(final LivingEntity livingEntity) {
    this.livingEntity = livingEntity;
    this.inventory = new CurioInventory(livingEntity);
    this.inventoryCapability =
        LazyOptional.of(() -> new CurioInventoryCapability(livingEntity, this.inventory));
    this.itemHandlerCapability =
        LazyOptional.of(() -> new CurioItemHandler(livingEntity, this.inventory));
  }

  @Nonnull
  @Override
  public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap,
                                           @Nullable Direction side) {

    if (this.livingEntity.level() == null
        || RegaliaSlotsApiSlotTypes.getDefaultEntitySlotTypes(this.livingEntity).isEmpty()) {
      return LazyOptional.empty();
    }

    // Consume deserialized flag on access
    if (this.inventory.markDeserialized) {
      this.inventoryCapability.ifPresent(handler -> {
        if (this.inventory.markDeserialized) {
          ((CurioInventoryCapability) handler).getInventory().init(handler);
        }
      });
    }

    if (cap == RegaliaSlotsApiCapability.INVENTORY) {
      return this.inventoryCapability.cast();
    }

    if (cap == RegaliaSlotsApiCapability.ITEM_HANDLER) {
      return this.itemHandlerCapability.cast();
    }
    return LazyOptional.empty();
  }

  @Override
  public CompoundTag serializeNBT(@Nonnull HolderLookup.Provider provider) {
    return this.inventory.serializeNBT(provider);
  }

  @Override
  public void deserializeNBT(@Nonnull HolderLookup.Provider provider, @Nonnull CompoundTag nbt) {
    this.inventory.deserializeNBT(provider, nbt);
  }

  public CurioInventory getInventory() {
    return this.inventory;
  }

  public static CurioInventory getInventory(final LivingEntity livingEntity) {
    return livingEntity.getCapability(RegaliaSlotsApiCapability.INVENTORY)
        .resolve()
        .filter(CurioInventoryCapability.class::isInstance)
        .map(CurioInventoryCapability.class::cast)
        .map(CurioInventoryCapability::getInventory)
        .orElseGet(() -> new CurioInventory(livingEntity));
  }

  public void invalidate() {
    this.inventoryCapability.invalidate();
    this.itemHandlerCapability.invalidate();
  }
}
