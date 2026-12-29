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

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Forge 64 equivalent of the old per-item capability attachment: wraps the single
 * {@link ICurio}-style value created for a stack in an {@link ICapabilityProvider} that exposes it
 * through a {@link LazyOptional} for the given capability token.
 *
 * @param <T> the type of the wrapped capability value
 */
public class ItemCapabilityProvider<T> implements ICapabilityProvider {

  private final Capability<?> capability;
  private final LazyOptional<T> value;

  public ItemCapabilityProvider(Capability<?> capability, T value) {
    this.capability = capability;
    this.value = LazyOptional.of(() -> value);
  }

  @Override
  public <A> LazyOptional<A> getCapability(Capability<A> cap, @Nullable Direction side) {
    if (cap == this.capability) {
      return this.value.cast();
    }
    return LazyOptional.empty();
  }
}
