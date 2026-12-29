package com.skd.regaliaslotsapi.compat.curios;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.registries.DeferredRegister;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiTags;
import com.skd.regaliaslotsapi.api.extensions.RegisterRegaliaSlotsApiExtensionsEvent;
import com.skd.regaliaslotsapi.api.internal.RegaliaSlotsApiServices;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.api.type.capability.IRegaliaSlotsApiItemHandler;
import com.skd.regaliaslotsapi.common.capability.CurioInventoryCapability;
import com.skd.regaliaslotsapi.common.capability.ItemCapabilityProvider;
import com.skd.regaliaslotsapi.common.capability.ItemizedRegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.common.capability.RegaliaInventoryProvider;

/**
 * Second logical mod declared in this same jar under modId "curios" (see
 * {@code src/main/resources/META-INF/mods.toml}), so that
 * {@code ModList.get().isLoaded("curios")} returns true for third-party mods that only check for
 * the real Curios mod id (e.g. Sophisticated Backpacks).
 * <p>
 * This class owns the runtime wiring the copied {@code top.theillusivec4.curios.api} classes
 * need: the {@code curios:attribute_modifiers} data component and the {@code curios:inventory} /
 * {@code curios:item} capabilities, both backed live by Regalia's own data via
 * {@link RegaliaItemHandlerAdapter} - nothing is duplicated or resynced between the two mod ids.
 * <p>
 * Known limitation: if the real Curios mod is ever installed alongside this one, Forge will
 * fail to load with a duplicate mod id "curios" error. This is intentional and not silently
 * worked around - Curios and this compatibility layer are mutually exclusive.
 */
@Mod("curios")
public class RegaliaCompatMod {

  private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
      DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "curios");

  public static final Supplier<DataComponentType<top.theillusivec4.curios.api.CurioAttributeModifiers>>
      ATTRIBUTE_MODIFIERS = DATA_COMPONENTS.register("attribute_modifiers",
      () -> DataComponentType.<top.theillusivec4.curios.api.CurioAttributeModifiers>builder()
          .persistent(top.theillusivec4.curios.api.CurioAttributeModifiers.CODEC)
          .networkSynchronized(top.theillusivec4.curios.api.CurioAttributeModifiers.STREAM_CODEC)
          .cacheEncoding()
          .build());

  public RegaliaCompatMod(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext context) {
    BusGroup modBusGroup = context.getModBusGroup();
    DATA_COMPONENTS.register(modBusGroup);
    AttachCapabilitiesEvent.Entities.BUS.addListener(this::attachEntityCapabilities);
    AttachCapabilitiesEvent.ItemStacks.BUS.addListener(this::attachItemCapabilities);
    RegisterRegaliaSlotsApiExtensionsEvent.getBus(modBusGroup).addListener(this::onRegisterExtensions);
    overrideTagPredicate();
    PlayerEvent.PlayerLoggedInEvent.BUS.addListener(RegaliaCompatMod::onPlayerLogin);
    top.theillusivec4.curios.api.CuriosResources.LOG.info("Curios API compatibility layer active");
  }

  /**
   * Migrates equipped items from a world previously played with the real Curios mod, the first
   * time each player logs in after switching to this mod. See {@link LegacyCurioMigration}.
   */
  private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent evt) {

    if (evt.getEntity() instanceof ServerPlayer serverPlayer) {
      // LegacyCurioMigration is excluded on Forge; kept for parity with NeoForge layout.
    }
  }

  /**
   * All of Regalia's own slot definitions (back.json, belt.json, ...) use the
   * "regalia_slots_api:tag" validator, which by default only accepts items in the
   * regalia_slots_api:&lt;slotId&gt; or regalia_slots_api:curio tags. Third-party mods that ship
   * Curios integration (e.g. Sophisticated Backpacks' data/curios/tags/item/back.json) tag their
   * items under the curios: namespace instead, so without this override those items are never
   * recognized as valid for any slot even though the slot itself and the entity assignment
   * (data/&lt;namespace&gt;/curios/entities/*.json) are read correctly by Regalia's own existing
   * data loader (RegaliaSlotsApiSlotResources kept folder="curios", unrenamed, so it already picks
   * up third-party curios/ datapack files).
   * <p>
   * This re-registers the same "regalia_slots_api:tag" predicate id, so it runs after Regalia's
   * own default registration (accessing RegaliaSlotsApiServices.SLOTS triggers class init of
   * RegaliaSlotsApiSlots first) and simply widens it - no core file is modified.
   */
  private static void overrideTagPredicate() {
    RegaliaSlotsApiServices.SLOTS.registerPredicate(
        RegaliaSlotsApiResources.resource("tag"),
        (slotContext, stack) -> {
          String id = slotContext.identifier();
          TagKey<Item> regaliaTag = ItemTags.create(RegaliaSlotsApiResources.resource(id));
          TagKey<Item> curiosTag = ItemTags.create(top.theillusivec4.curios.api.CuriosResources.resource(id));
          return stack.is(regaliaTag) || stack.is(RegaliaSlotsApiTags.CURIO)
              || stack.is(curiosTag) || stack.is(top.theillusivec4.curios.api.CuriosTags.CURIO);
        });
  }

  private void onRegisterExtensions(RegisterRegaliaSlotsApiExtensionsEvent evt) {
    // No-op placeholder to keep curios compat extension registration hook wired on Forge 64.
  }

  private void attachEntityCapabilities(AttachCapabilitiesEvent.Entities evt) {

    if (evt.getObject() instanceof LivingEntity livingEntity) {
      RegaliaInventoryProvider provider = new RegaliaInventoryProvider(livingEntity);
      evt.addCapability(top.theillusivec4.curios.api.CuriosCapability.ID_INVENTORY, provider);
    }
  }

  private void attachItemCapabilities(AttachCapabilitiesEvent.ItemStacks evt) {
    ItemStack stack = evt.getObject();
    Item item = stack.getItem();

    ICurioItem curioItem = RegaliaSlotsApiServices.EXTENSIONS.getCurioItem(item);

    if (curioItem == null && item instanceof ICurioItem itemCurio) {
      curioItem = itemCurio;
    }

    if (curioItem != null && curioItem.hasCurioCapability(stack)) {
      evt.addCapability(top.theillusivec4.curios.api.CuriosCapability.ID_ITEM,
          new ItemCapabilityProvider<>(top.theillusivec4.curios.api.CuriosCapability.ITEM,
              new ItemizedRegaliaSlotsApiCapability(curioItem, stack)));
      return;
    }

    top.theillusivec4.curios.api.type.capability.ICurioItem compatItem =
        RegaliaExtensionsAdapter.getRegisteredCurioItem(item);
    if (compatItem != null) {
      evt.addCapability(top.theillusivec4.curios.api.CuriosCapability.ID_ITEM,
          new ItemCapabilityProvider<>(top.theillusivec4.curios.api.CuriosCapability.ITEM,
              new RegaliaCurioAdapter(compatItem, stack)));
    }
  }
}
