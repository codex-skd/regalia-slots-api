package com.skd.regaliaslotsapi.mixin.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.skd.regaliaslotsapi.common.capability.CurioInventory;
import com.skd.regaliaslotsapi.common.capability.RegaliaSlotsApiAttachments;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityAttachments {

  @Inject(at = @At("TAIL"), method = "addAdditionalSaveData")
  private void regaliaslotsapi$saveInventory(CompoundTag compound, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    if (self.hasAttached(RegaliaSlotsApiAttachments.INVENTORY)) {
      CurioInventory inventory = self.getAttached(RegaliaSlotsApiAttachments.INVENTORY);
      if (inventory != null) {
        compound.put("regalia_slots_api:inventory",
            inventory.serializeNBT(self.level().registryAccess()));
      }
    }
  }

  @Inject(at = @At("TAIL"), method = "readAdditionalSaveData")
  private void regaliaslotsapi$loadInventory(CompoundTag compound, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    if (compound.contains("regalia_slots_api:inventory", Tag.TAG_COMPOUND)) {
      CompoundTag tag = compound.getCompound("regalia_slots_api:inventory");
      CurioInventory inventory = self.getAttachedOrCreate(RegaliaSlotsApiAttachments.INVENTORY);
      inventory.deserializeNBT(self.level().registryAccess(), tag);
    }
  }
}
