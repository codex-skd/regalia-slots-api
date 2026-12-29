package com.skd.regaliaslotsapi.fabric;

import net.fabricmc.api.ModInitializer;
import com.skd.regaliaslotsapi.RegaliaSlotsApiCommonMod;
import com.skd.regaliaslotsapi.common.capability.RegaliaSlotsApiAttachments;
import com.skd.regaliaslotsapi.common.capability.RegaliaSlotsApiCapabilities;

public class RegaliaSlotsApiFabric implements ModInitializer {

  @Override
  public void onInitialize() {
    RegaliaSlotsApiAttachments.init();
    RegaliaSlotsApiCapabilities.register();
    RegaliaSlotsApiCommonMod.init();
  }
}
