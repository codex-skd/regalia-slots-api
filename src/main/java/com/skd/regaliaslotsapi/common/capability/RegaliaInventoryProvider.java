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
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;

/**
 * Forge capability provider attached to every {@link LivingEntity}. It replaces the NeoForge
 * {@code regalia_slots_api:inventory} attachment: it owns the single {@link CurioInventory}
 * instance for the entity so every capability view (Regalia's own and the Curios compatibility
 * layer) reads and writes the same data, and it persists that data through Forge's capability
 * serialization under the same inner NBT layout the attachment used.
 */
public class RegaliaInventoryProvider implements ICapabilitySerializable<CompoundTag> {

  private final CurioInventory inventory = new CurioInventory();
  private final LivingEntity livingEntity;
  private final LazyOptional<ICuriosItemHandler> inventoryCapability;
  private final LazyOptional<IItemHandler> itemHandlerCapability;

  public RegaliaInventoryProvider(final LivingEntity livingEntity) {
    this.livingEntity = livingEntity;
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
        || RegaliaSlotsApi.getEntitySlots(this.livingEntity).isEmpty()) {
      return LazyOptional.empty();
    }

    // NeoForge created a fresh CurioInventoryCapability for every capability query, so its
    // constructor consumed markDeserialized and reset the inventory. The Forge provider caches a
    // single instance, so consume that flag explicitly before serving it (or the item handler).
    if (this.inventory.markDeserialized) {
      this.inventoryCapability.ifPresent(handler -> {
        if (this.inventory.markDeserialized) {
          handler.reset();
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

  /**
   * Returns the inventory owned by the provider attached to the given entity. If no provider is
   * attached (the entity was not created through Forge's entity hooks) a detached inventory is
   * returned so callers never NPE.
   */
  public static CurioInventory getInventory(final LivingEntity livingEntity) {
    return livingEntity.getCapability(RegaliaSlotsApiCapability.INVENTORY)
        .resolve()
        .filter(CurioInventoryCapability.class::isInstance)
        .map(CurioInventoryCapability.class::cast)
        .map(CurioInventoryCapability::getInventory)
        .orElseGet(CurioInventory::new);
  }

  public void invalidate() {
    this.inventoryCapability.invalidate();
    this.itemHandlerCapability.invalidate();
  }
}
