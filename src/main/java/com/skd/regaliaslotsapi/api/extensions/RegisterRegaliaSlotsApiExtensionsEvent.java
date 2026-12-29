package com.skd.regaliaslotsapi.api.extensions;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.jetbrains.annotations.NotNull;
import com.skd.regaliaslotsapi.api.internal.RegaliaSlotsApiServices;

/**
 * Allows registration of new behavior to various game objects used by RegaliaSlotsApi. Fired during
 * mod initialization.
 */
public class RegisterRegaliaSlotsApiExtensionsEvent {

  @FunctionalInterface
  public interface Listener {
    void handle(RegisterRegaliaSlotsApiExtensionsEvent event);
  }

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.handle(event);
        }
      });

  /**
   * Registers an {@link ICurioSlotExtension} instance to a list of slot identifiers.
   *
   * <p>A slot identifier cannot be associated with more than one slot extension instance.
   * Attempting to register duplicates will throw an error.
   *
   * @param extension The slot extension instance
   * @param slotIds The list of slot identifiers to be associated with the specified slot extension
   */
  public void registerSlotExtension(@NotNull ICurioSlotExtension extension, String... slotIds) {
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
