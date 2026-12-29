package com.skd.regaliaslotsapi.client;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.NonNullList;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderAvatarEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.SlotResult;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.client.screen.RegaliaSlotsApiScreen;
import com.skd.regaliaslotsapi.client.screen.RegaliaSlotsApiScreenEvents;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiClientExtensions;
import top.theillusivec4.curios.client.render.CuriosLayer;

public class RegaliaSlotsApiClientMod {

  private static final WeakHashMap<LivingEntityRenderState, List<SlotResult>> CUSTOM_RENDERS =
      new WeakHashMap<>();

  public RegaliaSlotsApiClientMod(final FMLJavaModLoadingContext context) {
    if (FMLEnvironment.dist != Dist.CLIENT) {
      return;
    }
    BusGroup modBusGroup = context.getModBusGroup();
    FMLClientSetupEvent.getBus(modBusGroup).addListener(this::setupClient);
    RegisterKeyMappingsEvent.BUS.addListener(this::registerKeys);
    FMLClientSetupEvent.getBus(modBusGroup).addListener(this::registerMenuScreens);
    EntityRenderersEvent.AddLayers.BUS.addListener(this::addEntityLayers);
    FMLClientSetupEvent.getBus(modBusGroup).addListener(this::registerRenderStateModifiers);
  }

  private void registerKeys(final RegisterKeyMappingsEvent evt) {
    KeyMapping.Category.register(RegaliaSlotsApiKeyMappings.CURIOS_KEY_CATEGORY.id());
    evt.register(RegaliaSlotsApiKeyMappings.OPEN_CURIOS_INVENTORY);
  }

  private void setupClient(final FMLClientSetupEvent evt) {
    SlotIconResolver.install();
    RegaliaSlotsApiClientEvents.register();
    RegaliaSlotsApiScreenEvents.register();
  }

  private void registerMenuScreens(final FMLClientSetupEvent evt) {
    evt.enqueueWork(() -> MenuScreens.register(
        RegaliaSlotsApiRegistry.CURIO_MENU.get(), RegaliaSlotsApiScreen::new));
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private void addEntityLayers(final EntityRenderersEvent.AddLayers evt) {
    EntityRendererProvider.Context context = evt.getContext();

    for (EntityType<?> entityType : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {

      if (entityType != EntityTypes.PLAYER) {
        EntityRenderer<?, ?> renderer = evt.getEntityRenderer((EntityType) entityType);

        if (renderer instanceof LivingEntityRenderer livingRenderer) {
          // Registered as the Curios shim subclass so mods that look up Curios' layer by class
          // (e.g. Epic Fight) find and patch it.
          livingRenderer.addLayer(new CuriosLayer<>(livingRenderer, context));
        }
      }
    }

    for (PlayerModelType skin : evt.getModelTypes()) {
      AvatarRenderer<AbstractClientPlayer> avatarRenderer = evt.getPlayerRenderer(skin);

      if (avatarRenderer != null) {
        avatarRenderer.addLayer(new CuriosLayer<>(avatarRenderer, context));
      }
    }
    RegaliaSlotsApiClientExtensions.loadRenderers();
  }

  public static final ContextKey<List<SlotResult>> CUSTOM_RENDER =
      new ContextKey<>(RegaliaSlotsApiResources.resource("custom_render"));
  public static final ContextKey<List<SlotResult>> ARMOR_RENDER =
      new ContextKey<>(RegaliaSlotsApiResources.resource("armor_render"));
  public static final ContextKey<List<SlotResult>> HANDHELD_RENDER =
      new ContextKey<>(RegaliaSlotsApiResources.resource("handheld_render"));

  private void registerRenderStateModifiers(final FMLClientSetupEvent evt) {
    RenderLivingEvent.Pre.BUS.addListener(RegaliaSlotsApiClientMod::onRenderLivingPre);
    RenderAvatarEvent.Pre.BUS.addListener(RegaliaSlotsApiClientMod::onRenderAvatarPre);
  }

  private static void onRenderLivingPre(final RenderLivingEvent.Pre<?, ?, ?> evt) {
    applyRenderStateModifier(evt.getState());
  }

  private static void onRenderAvatarPre(final RenderAvatarEvent.Pre evt) {
    applyRenderStateModifier(evt.getState());
  }

  private static void applyRenderStateModifier(final LivingEntityRenderState renderState) {
    LivingEntity entity = findEntity(renderState);

    if (entity == null) {
      return;
    }
    List<SlotResult> customSlots = new ArrayList<>();
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(entity)
        .ifPresent(handler -> handler.getRegaliaSlotsApi().forEach((id, stacksHandler) -> {
          IDynamicStackHandler stackHandler = stacksHandler.getStacks();
          IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();

          for (int i = 0; i < stackHandler.getSlots(); i++) {
            ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
            boolean cosmetic = true;
            NonNullList<Boolean> renderStates = stacksHandler.getRenders();
            boolean renderable = renderStates.size() > i && renderStates.get(i);

            if (stack.isEmpty() && renderable) {
              stack = stackHandler.getStackInSlot(i);
              cosmetic = false;
            }

            if (!stack.isEmpty()) {
              SlotContext slotContext = new SlotContext(id, entity, i, cosmetic, renderable);
              customSlots.add(new SlotResult(slotContext, stack));
            }
          }
        }));
    CUSTOM_RENDERS.put(renderState, customSlots);
  }

  private static LivingEntity findEntity(final LivingEntityRenderState renderState) {
    Minecraft mc = Minecraft.getInstance();

    if (mc.level == null) {
      return null;
    }
    List<LivingEntity> entities = mc.level.getEntitiesOfClass(LivingEntity.class,
        new AABB(renderState.x - 0.5D, renderState.y - 1.0D, renderState.z - 0.5D,
            renderState.x + 0.5D, renderState.y + 1.0D, renderState.z + 0.5D));
    return entities.isEmpty() ? null : entities.getFirst();
  }

  public static List<SlotResult> getCustomRenderSlots(final LivingEntityRenderState renderState) {
    List<SlotResult> slots = CUSTOM_RENDERS.get(renderState);
    return slots == null ? List.of() : slots;
  }
}
