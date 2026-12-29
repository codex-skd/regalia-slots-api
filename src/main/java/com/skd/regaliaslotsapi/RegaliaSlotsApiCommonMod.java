/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi;

import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModProcessEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.SlotTypeMessage;
import com.skd.regaliaslotsapi.api.client.RegaliaSlotsApiRendererRegistry;
import com.skd.regaliaslotsapi.api.extensions.RegisterRegaliaSlotsApiExtensionsEvent;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;
import com.skd.regaliaslotsapi.client.ClientEventHandler;
import com.skd.regaliaslotsapi.client.RegaliaSlotsApiClientConfig;
import com.skd.regaliaslotsapi.client.IconHelper;
import com.skd.regaliaslotsapi.client.KeyRegistry;
import com.skd.regaliaslotsapi.client.gui.RegaliaSlotsApiScreen;
import com.skd.regaliaslotsapi.client.gui.GuiEventHandler;
import com.skd.regaliaslotsapi.compat.curios.CuriosCurioItemAdapter;
import top.theillusivec4.curios.client.render.CuriosLayer;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiHelper;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.common.capability.CurioInventoryCapability;
import com.skd.regaliaslotsapi.common.capability.CurioItemHandler;
import com.skd.regaliaslotsapi.common.capability.ItemizedCurioCapability;
import com.skd.regaliaslotsapi.common.capability.RegaliaInventoryProvider;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiEntityManager;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotManager;
import com.skd.regaliaslotsapi.common.event.RegaliaSlotsApiEventHandler;
import com.skd.regaliaslotsapi.common.integration.RegaliaSlotsApiIntegrations;
import com.skd.regaliaslotsapi.common.network.NetworkHandler;
import com.skd.regaliaslotsapi.common.slottype.LegacySlotManager;
import com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiImplMixinHooks;
import com.skd.regaliaslotsapi.server.SlotHelper;
import com.skd.regaliaslotsapi.server.command.CurioArgumentType;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiCommand;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiSelectorOptions;

@Mod(RegaliaSlotsApiConstants.MOD_ID)
public class RegaliaSlotsApiCommonMod {

  public RegaliaSlotsApiCommonMod(FMLJavaModLoadingContext context) {
    IEventBus eventBus = context.getModEventBus();
    RegaliaSlotsApiRegistry.init(eventBus);
    RegaliaSlotsApiIntegrations.setup(eventBus);
    eventBus.addListener(this::setup);
    eventBus.addListener(this::process);
    eventBus.addListener(this::registerCaps);
    NetworkHandler.register();
    MinecraftForge.EVENT_BUS.addListener(this::serverAboutToStart);
    MinecraftForge.EVENT_BUS.addListener(this::serverStopped);
    MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
    MinecraftForge.EVENT_BUS.addListener(this::reload);
    MinecraftForge.EVENT_BUS.addListener(this::onPlayerClone);
    MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, this::attachEntityCapabilities);
    MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class,
        this::attachItemCapabilities);
    context.registerConfig(ModConfig.Type.CLIENT, RegaliaSlotsApiClientConfig.CLIENT_SPEC);
    context.registerConfig(ModConfig.Type.COMMON, RegaliaSlotsApiConfig.COMMON_SPEC);
    context.registerConfig(ModConfig.Type.SERVER, RegaliaSlotsApiConfig.SERVER_SPEC);
  }

  private void setup(FMLCommonSetupEvent evt) {
    RegaliaSlotsApi.setRegaliaSlotsApiHelper(new RegaliaSlotsApiHelper());
    MinecraftForge.EVENT_BUS.register(new RegaliaSlotsApiEventHandler());
    ModLoader.get().postEvent(new RegisterRegaliaSlotsApiExtensionsEvent());
    evt.enqueueWork(RegaliaSlotsApiSelectorOptions::register);
  }

  private void registerCaps(RegisterCapabilitiesEvent evt) {
    evt.register(ICuriosItemHandler.class);
    evt.register(ICurio.class);
    // IItemHandler is already registered by Forge itself; registering it again crashes.
  }

  /**
   * Attaches the Forge equivalent of the old {@code regalia_slots_api:inventory} attachment to
   * every living entity: a single serializable provider that owns the inventory and exposes both
   * the Regalia and the Curios capability views over the same data.
   */
  private void attachEntityCapabilities(AttachCapabilitiesEvent<Entity> evt) {

    if (evt.getObject() instanceof LivingEntity livingEntity) {
      RegaliaInventoryProvider provider = new RegaliaInventoryProvider(livingEntity);
      evt.addCapability(RegaliaSlotsApiCapability.ID_INVENTORY, provider);
      evt.addListener(provider::invalidate);
    }
  }

  /**
   * Attaches the {@code regalia_slots_api:item} capability to item stacks, mirroring the previous
   * per-item capability registration.
   */
  private void attachItemCapabilities(AttachCapabilitiesEvent<ItemStack> evt) {
    ItemStack stack = evt.getObject();
    Item item = stack.getItem();
    ICurioItem curioItem = RegaliaSlotsApiImplMixinHooks.getCurioFromRegistry(item).orElse(null);

    if (curioItem == null && item instanceof ICurioItem itemCurio) {
      curioItem = itemCurio;
    }

    if (curioItem == null
        && item instanceof top.theillusivec4.curios.api.type.capability.ICurioItem) {
      curioItem = CuriosCurioItemAdapter.wrap(item);
    }

    if (curioItem != null && curioItem.hasCurioCapability(stack)) {
      evt.addCapability(RegaliaSlotsApiCapability.ID_ITEM,
          new CurioItemProvider(new ItemizedCurioCapability(curioItem, stack)));
    }
  }

  /**
   * Copies the slot inventory across player respawn/death/return from the End, replacing NeoForge's
   * {@code copyOnDeath} attachment semantics.
   */
  private void onPlayerClone(PlayerEvent.Clone evt) {
    evt.getOriginal().reviveCaps();
    evt.getOriginal().getCapability(RegaliaSlotsApiCapability.INVENTORY)
        .ifPresent(oldHandler ->
            evt.getEntity().getCapability(RegaliaSlotsApiCapability.INVENTORY)
                .ifPresent(newHandler -> {
                  newHandler.readTag(oldHandler.writeTag());
                  newHandler.reset();
                }));
    evt.getOriginal().invalidateCaps();
  }

  private void process(InterModProcessEvent evt) {
    LegacySlotManager.buildImcSlotTypes(
        InterModComms.getMessages(RegaliaSlotsApi.MODID, SlotTypeMessage.REGISTER_TYPE::equals),
        InterModComms.getMessages(RegaliaSlotsApi.MODID, SlotTypeMessage.MODIFY_TYPE::equals));
  }

  private static final class CurioItemProvider implements ICapabilityProvider {

    private final LazyOptional<ICurio> curio;

    private CurioItemProvider(ICurio curio) {
      this.curio = LazyOptional.of(() -> curio);
    }

    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap,
                                             @javax.annotation.Nullable net.minecraft.core.Direction side) {

      if (cap == RegaliaSlotsApiCapability.ITEM) {
        return this.curio.cast();
      }
      return LazyOptional.empty();
    }
  }

  private void serverAboutToStart(ServerAboutToStartEvent evt) {
    RegaliaSlotsApi.setSlotHelper(new SlotHelper());
    Set<String> slotIds = new HashSet<>();

    for (ISlotType value : RegaliaSlotsApiSlotManager.SERVER.getSlots().values()) {
      RegaliaSlotsApi.getSlotHelper().addSlotType(value);
      slotIds.add(value.getIdentifier());
    }
    CurioArgumentType.slotIds = slotIds;
  }

  private void serverStopped(ServerStoppedEvent evt) {
    RegaliaSlotsApi.setSlotHelper(null);
  }

  private void registerCommands(RegisterCommandsEvent evt) {
    RegaliaSlotsApiCommand.register(evt.getDispatcher(), evt.getBuildContext());
  }

  private void reload(final AddReloadListenerEvent evt) {
    RegaliaSlotsApiSlotManager.SERVER = new RegaliaSlotsApiSlotManager();
    evt.addListener(RegaliaSlotsApiSlotManager.SERVER);
    RegaliaSlotsApiEntityManager.SERVER = new RegaliaSlotsApiEntityManager();
    evt.addListener(RegaliaSlotsApiEntityManager.SERVER);
    evt.addListener(new SimplePreparableReloadListener<Void>() {
      @Nonnull
      @Override
      protected Void prepare(@Nonnull ResourceManager resourceManagerIn,
                             @Nonnull ProfilerFiller profilerIn) {
        return null;
      }

      @Override
      protected void apply(@Nonnull Void objectIn, @Nonnull ResourceManager resourceManagerIn,
                           @Nonnull ProfilerFiller profilerIn) {
        RegaliaSlotsApiEventHandler.dirtyTags = true;
      }
    });
  }

  @Mod.EventBusSubscriber(modid = RegaliaSlotsApiConstants.MOD_ID, value = Dist.CLIENT,
      bus = Mod.EventBusSubscriber.Bus.MOD)
  public static class ClientProxy {

    @SubscribeEvent
    public static void registerKeys(final RegisterKeyMappingsEvent evt) {
      evt.register(KeyRegistry.openCurios);
    }

    @SubscribeEvent
    public static void setupClient(FMLClientSetupEvent evt) {
      RegaliaSlotsApi.setIconHelper(new IconHelper());
      MinecraftForge.EVENT_BUS.register(new ClientEventHandler());
      MinecraftForge.EVENT_BUS.register(new GuiEventHandler());
      MenuScreens.register(RegaliaSlotsApiRegistry.CURIO_MENU.get(), RegaliaSlotsApiScreen::new);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers evt) {

      for (PlayerSkin.Model skin : evt.getSkins()) {
        addPlayerLayer(evt, skin);
      }
      RegaliaSlotsApiRendererRegistry.load();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addPlayerLayer(EntityRenderersEvent.AddLayers evt, PlayerSkin.Model model) {
      EntityRenderer<? extends Player> renderer = evt.getPlayerSkin(model);

      if (renderer instanceof LivingEntityRenderer livingRenderer) {
        // Registered as the Curios shim subclass so mods that look up Curios' layer by class
        // (e.g. Epic Fight) find and patch it.
        livingRenderer.addLayer(new CuriosLayer<>(livingRenderer));
      }
    }
  }

  public static String itemCacheKey(ItemStack stack) {
    return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() +
        (!stack.getComponents().isEmpty() ?
            stack.getComponents().stream().map(TypedDataComponent::toString)
                .reduce((s, s2) -> s + s2) : "");
  }
}
