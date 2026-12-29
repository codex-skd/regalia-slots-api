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

package com.skd.regaliaslotsapi.common.capability;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;

/**
 * Fabric Data Attachment API registration for the per-entity {@link CurioInventory}.
 *
 * <p>Persistence is handled by {@code MixinLivingEntityAttachments}, which writes the inventory
 * into the entity save data with the 26.1.2 {@code ValueOutput}/{@code ValueInput} API.
 */
public class RegaliaSlotsApiAttachments {

  public static final AttachmentType<CurioInventory> INVENTORY =
      AttachmentRegistry.<CurioInventory>builder()
          .initializer(CurioInventory::new)
          .buildAndRegister(RegaliaSlotsApiResources.resource("inventory"));

  public static void init() {
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
      if (oldPlayer.hasAttached(INVENTORY)) {
        CurioInventory oldInventory = oldPlayer.getAttached(INVENTORY);
        if (oldInventory != null) {
          CompoundTag data;
          try (ProblemReporter.ScopedCollector collector = new ProblemReporter.ScopedCollector(
              oldPlayer.problemPath(), RegaliaSlotsApiConstants.LOG)) {
            TagValueOutput output = TagValueOutput.createWithContext(collector, oldPlayer.registryAccess());
            oldInventory.serialize(output);
            data = output.buildResult();
          }
          CurioInventory newInventory = newPlayer.getAttachedOrCreate(INVENTORY);
          newInventory.setOwner(newPlayer);
          try (ProblemReporter.ScopedCollector collector = new ProblemReporter.ScopedCollector(
              newPlayer.problemPath(), RegaliaSlotsApiConstants.LOG)) {
            newInventory.deserialize(
                TagValueInput.create(collector, newPlayer.registryAccess(), data));
          }
        }
      }
    });
  }
}
