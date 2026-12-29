package com.skd.regaliaslotsapi.common.capability;

import net.minecraft.world.entity.LivingEntity;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiImplMixinHooks;

public class RegaliaSlotsApiCapabilities {

  public static void register() {
    RegaliaSlotsApiCapability.ITEM_HANDLER.registerFallback((entity, context) -> {
      if (entity instanceof LivingEntity livingEntity) {
        if (!RegaliaSlotsApi.getEntitySlots(livingEntity).isEmpty()) {
          return new CurioItemHandler(livingEntity);
        }
      }
      return null;
    });

    RegaliaSlotsApiCapability.INVENTORY.registerFallback((entity, context) -> {
      if (entity instanceof LivingEntity livingEntity) {
        if (!RegaliaSlotsApi.getEntitySlots(livingEntity).isEmpty()) {
          return new CurioInventoryCapability(livingEntity);
        }
      }
      return null;
    });

    RegaliaSlotsApiCapability.ITEM.registerFallback((stack, context) -> {
      if (stack == null || stack.isEmpty()) {
        return null;
      }
      ICurioItem curioItem = RegaliaSlotsApiImplMixinHooks.getCurioFromRegistry(stack.getItem()).orElse(null);
      if (curioItem == null && stack.getItem() instanceof ICurioItem itemCurio) {
        curioItem = itemCurio;
      }
      if (curioItem != null && curioItem.hasCurioCapability(stack)) {
        return new ItemizedCurioCapability(curioItem, stack);
      }
      return null;
    });
  }
}
