package com.skd.regaliaslotsapi.common.capability;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;

public class RegaliaSlotsApiAttachments {

  public static final AttachmentType<CurioInventory> INVENTORY =
      AttachmentRegistry.<CurioInventory>builder()
          .initializer(CurioInventory::new)
          .buildAndRegister(ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "inventory"));

  public static void init() {
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
      if (oldPlayer.hasAttached(INVENTORY)) {
        CurioInventory oldInventory = oldPlayer.getAttached(INVENTORY);
        if (oldInventory != null) {
          CompoundTag data = oldInventory.serializeNBT(oldPlayer.level().registryAccess());
          CurioInventory newInventory = newPlayer.getAttachedOrCreate(INVENTORY);
          newInventory.deserializeNBT(newPlayer.level().registryAccess(), data);
        }
      }
    });
  }
}
