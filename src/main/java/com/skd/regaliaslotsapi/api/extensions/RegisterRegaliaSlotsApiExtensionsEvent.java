package com.skd.regaliaslotsapi.api.extensions;

import javax.annotation.Nonnull;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;
import net.minecraftforge.fml.event.IModBusEvent;
import com.skd.regaliaslotsapi.api.internal.RegaliaSlotsApiServices;

/**
 * Allows registration of new behavior to various game objects used by RegaliaSlotsApi. Fired during {@link
 * net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent} on the mod-specific event bus.
 */
public class RegisterRegaliaSlotsApiExtensionsEvent extends MutableEvent implements IModBusEvent {

  public static EventBus<RegisterRegaliaSlotsApiExtensionsEvent> getBus(BusGroup modBusGroup) {
    return EventBus.create(modBusGroup, RegisterRegaliaSlotsApiExtensionsEvent.class);
  }

  /**
   * Registers an {@link ICurioSlotExtension} instance to a list of slot identifiers.
   *
   * <p>A slot identifier cannot be associated with more than one slot extension instance.
   * Attempting to register duplicates will throw an error.
   *
   * @param extension The slot extension instance
   * @param slotIds The list of slot identifiers to be associated with the specified slot extension
   */
  public void registerSlotExtension(@Nonnull ICurioSlotExtension extension, String... slotIds) {
    RegaliaSlotsApiServices.EXTENSIONS.registerSlotExtension(extension, slotIds);
  }

  /**
   * Checks if the slot identifier already has a registered slot extension.
   *
   * @param slotId The slot identifier
   * @return True if the slot identifier has a registered slot extension, otherwise false
   */
  public boolean isSlotExtensionRegistered(String slotId) {
    return RegaliaSlotsApiServices.EXTENSIONS.getSlotExtension(slotId) != null;
  }
}
