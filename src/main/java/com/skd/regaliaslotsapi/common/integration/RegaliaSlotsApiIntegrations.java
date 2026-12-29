package com.skd.regaliaslotsapi.common.integration;

import net.fabricmc.loader.api.FabricLoader;

public class RegaliaSlotsApiIntegrations {

  public static void setup() {

    if (FabricLoader.getInstance().isModLoaded("emi")) {
      try {
        Class.forName("com.skd.regaliaslotsapi.common.integration.emi.RegaliaSlotsApiEmiIntegration")
            .getMethod("setup")
            .invoke(null);
      } catch (ReflectiveOperationException e) {
        // EMI integration is optional in this phase
      }
    }
  }
}
