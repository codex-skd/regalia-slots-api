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

package com.skd.regaliaslotsapi.common.network.client;

import org.jetbrains.annotations.NotNull;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;

public record CPacketDestroy() implements CustomPacketPayload {

  public static final Type<CPacketDestroy> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "destroy"));

  public static final StreamCodec<RegistryFriendlyByteBuf, CPacketDestroy> STREAM_CODEC =
      new StreamCodec<>() {
        @NotNull
        @Override
        public CPacketDestroy decode(@NotNull RegistryFriendlyByteBuf p_320376_) {
          return new CPacketDestroy();
        }

        @Override
        public void encode(@NotNull RegistryFriendlyByteBuf p_320158_,
                           @NotNull CPacketDestroy p_320396_) {

        }
      };

  @NotNull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
