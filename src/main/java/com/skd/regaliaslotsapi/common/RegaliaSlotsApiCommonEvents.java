/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of RegaliaSlotsApi, a mod made for Minecraft.
 *
 * RegaliaSlotsApi is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * RegaliaSlotsApi is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.common;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import org.jetbrains.annotations.Nullable;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotAttribute;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.common.DropRule;
import com.skd.regaliaslotsapi.api.event.CurioChangeEvent;
import com.skd.regaliaslotsapi.api.event.CurioDropsEvent;
import com.skd.regaliaslotsapi.api.event.DropRulesEvent;
import com.skd.regaliaslotsapi.api.type.IRegaliaSlotsApiMenu;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.api.type.capability.IRegaliaSlotsApiItemHandler;
import com.skd.regaliaslotsapi.api.type.inventory.ICurioStacksHandler;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotResources;
import com.skd.regaliaslotsapi.common.inventory.CurioStacksHandler;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiMenu;
import com.skd.regaliaslotsapi.common.network.PacketDistributor;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncRegaliaSlotsApi;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncData;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncModifiers;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncStack;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncStack.HandlerType;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiRegistry;

public class RegaliaSlotsApiCommonEvents {

  public static final RegaliaSlotsApiCommonEvents INSTANCE = new RegaliaSlotsApiCommonEvents();
  public static final ThreadLocal<ServerPlayer> BLOCK_BREAKER = new ThreadLocal<>();

  private static MinecraftServer currentServer;

  public static void register() {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> {
      currentServer = server;
      INSTANCE.onTagsUpdated();
    });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
    ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
        (server, resourceManager, success) -> INSTANCE.onTagsUpdated());
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(
        (player, joined) -> INSTANCE.onDatapackSync(player));
    ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> INSTANCE.entityJoinWorld(entity));
    EntityTrackingEvents.START_TRACKING.register(
        (trackedEntity, player) -> INSTANCE.playerStartTracking(trackedEntity, player));
    UseItemCallback.EVENT.register(
        (player, level, hand) -> INSTANCE.curioRightClick(player, level, hand));
    ServerEntityEvents.EQUIPMENT_CHANGE.register((livingEntity, equipmentSlot, previousStack,
                                                 currentStack) ->
        INSTANCE.livingEquipmentChange(livingEntity, equipmentSlot, previousStack, currentStack));
  }

  private static void handleDrops(String identifier, LivingEntity livingEntity,
                                  List<Pair<Predicate<ItemStack>, DropRule>> dropRules,
                                  NonNullList<Boolean> renders, IDynamicStackHandler stacks,
                                  boolean cosmetic, Collection<ItemEntity> drops,
                                  boolean keepInventory, DamageSource source,
                                  boolean recentlyHit) {
    for (int i = 0; i < stacks.getSlots(); i++) {
      ItemStack stack = stacks.getStackInSlot(i);
      SlotContext slotContext = new SlotContext(identifier, livingEntity, i, cosmetic,
          renders.size() > i && renders.get(i));

      if (!stack.isEmpty()) {
        DropRule dropRuleOverride = null;

        for (Pair<Predicate<ItemStack>, DropRule> override : dropRules) {

          if (override.getFirst().test(stack)) {
            dropRuleOverride = override.getSecond();
          }
        }
        DropRule dropRule = dropRuleOverride != null ? dropRuleOverride : RegaliaSlotsApi.getCurio(stack)
            .map(curio -> curio.getDropRule(slotContext, source, recentlyHit))
            .orElse(DropRule.DEFAULT);

        if (dropRule == DropRule.DEFAULT) {
          ISlotType slotType = ISlotType.get(identifier);

          if (slotType != null) {
            dropRule = slotType.getDropRule();
          }
        }

        if ((dropRule == DropRule.DEFAULT && keepInventory) || dropRule == DropRule.ALWAYS_KEEP) {
          continue;
        }

        if (!EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) &&
            dropRule != DropRule.DESTROY) {
          drops.add(getDroppedItem(stack, livingEntity));
        }
        stacks.setStackInSlot(i, ItemStack.EMPTY);
      }
    }
  }

  private static ItemEntity getDroppedItem(ItemStack droppedItem, LivingEntity livingEntity) {
    double d0 = livingEntity.getY() - 0.30000001192092896D + livingEntity.getEyeHeight();
    ItemEntity entityitem = new ItemEntity(livingEntity.level(), livingEntity.getX(), d0,
        livingEntity.getZ(), droppedItem);
    entityitem.setPickUpDelay(40);
    float f = livingEntity.level().getRandom().nextFloat() * 0.5F;
    float f1 = livingEntity.level().getRandom().nextFloat() * ((float) Math.PI * 2F);
    entityitem.setDeltaMovement((-Mth.sin(f1) * f), 0.20000000298023224D, (Mth.cos(f1) * f));
    return entityitem;
  }

  private static boolean handleMending(Player player, IDynamicStackHandler stacks,
                                       ExperienceOrb orb) {
    Holder<Enchantment> mendingHolder =
        player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.MENDING);
    for (int i = 0; i < stacks.getSlots(); i++) {
      ItemStack stack = stacks.getStackInSlot(i);

      if (!stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(mendingHolder, stack) > 0
          && stack.isDamaged()) {
        player.takeXpDelay = 2;
        player.take(orb, 1);
        int value = orb.getValue();
        int toRepair = Math.min(value * 2, stack.getDamageValue());
        value -= toRepair / 2;
        stack.setDamageValue(stack.getDamageValue() - toRepair);

        if (value > 0) {
          player.giveExperiencePoints(value);
        }
        orb.remove(Entity.RemovalReason.KILLED);
        return true;
      }
    }
    return false;
  }

  public void onTagsUpdated() {
    if (RegaliaSlotsApiSlotResources.SERVER != null) {
      RegaliaSlotsApiSlotResources.SERVER.populateData();
    }
  }

  public void onDatapackSync() {
    PlayerList playerList = currentServer.getPlayerList();

    for (ServerPlayer player : playerList.getPlayers()) {
      SPacketSyncData.send(player);
      IRegaliaSlotsApiItemHandler inventory = RegaliaSlotsApi.getRegaliaSlotsApiInventoryOrNull(player);

      if (inventory != null) {
        inventory.loadDatapacks();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
            new SPacketSyncRegaliaSlotsApi(player.getId(), inventory.getRegaliaSlotsApi()));

        if (player.containerMenu instanceof IRegaliaSlotsApiMenu curiosContainer) {
          curiosContainer.resetSlots();
        }
      }
    }
  }

  public void onDatapackSync(ServerPlayer mp) {
    SPacketSyncData.send(mp);
    IRegaliaSlotsApiItemHandler inventory = RegaliaSlotsApi.getRegaliaSlotsApiInventoryOrNull(mp);

    if (inventory != null) {
      inventory.loadDatapacks();
      PacketDistributor.sendToPlayer(mp,
          new SPacketSyncRegaliaSlotsApi(mp.getId(), inventory.getRegaliaSlotsApi()));

      if (mp.containerMenu instanceof IRegaliaSlotsApiMenu curiosContainer) {
        curiosContainer.resetSlots();
      }
    }
  }

  public void entityConstructing(Entity entity) {
    if (entity instanceof LivingEntity livingEntity && !(entity instanceof Player)) {
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).ifPresent(IRegaliaSlotsApiItemHandler::loadDatapacks);
    }
  }

  public void entityJoinWorld(Entity entity) {
    if (entity instanceof ServerPlayer serverPlayerEntity) {
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(serverPlayerEntity).ifPresent(handler -> {
        ServerPlayer mp = (ServerPlayer) entity;
        PacketDistributor.sendToPlayer(mp, new SPacketSyncRegaliaSlotsApi(mp.getId(), handler.getRegaliaSlotsApi()));
      });
    }
  }

  public void playerStartTracking(Entity target, Player player) {
    if (player instanceof ServerPlayer serverPlayer && target instanceof LivingEntity livingBase) {
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingBase).ifPresent(
          handler -> PacketDistributor.sendToPlayer(serverPlayer,
              new SPacketSyncRegaliaSlotsApi(target.getId(),
                  handler.getRegaliaSlotsApi())));
    }
  }

  public void playerDrops(LivingEntity livingEntity, DamageSource source, boolean recentlyHit,
                          Collection<ItemEntity> drops) {
    if (!livingEntity.isSpectator()) {

      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).ifPresent(handler -> {
        Collection<ItemEntity> curioDrops = new ArrayList<>();
        Map<String, ICurioStacksHandler> curios = handler.getRegaliaSlotsApi();
        // todo: Fix looting levels when NeoForge has a new API or figure a workaround
        DropRulesEvent dropRulesEvent =
            new DropRulesEvent(livingEntity, handler, source, 0, recentlyHit);
        DropRulesEvent.EVENT.invoker().handle(dropRulesEvent);
        List<Pair<Predicate<ItemStack>, DropRule>> dropRules = dropRulesEvent.getOverrides();
        boolean keepInventory = false;

        if (livingEntity instanceof Player
            && livingEntity.level() instanceof ServerLevel serverLevel) {
          keepInventory =
              serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY);

          if (RegaliaSlotsApiConfig.SERVER.keepRegaliaSlotsApi.get() != RegaliaSlotsApiConfig.KeepRegaliaSlotsApi.DEFAULT) {
            keepInventory = RegaliaSlotsApiConfig.SERVER.keepRegaliaSlotsApi.get() == RegaliaSlotsApiConfig.KeepRegaliaSlotsApi.ON;
          }
        }
        boolean finalKeepInventory = keepInventory;
        curios.forEach((id, stacksHandler) -> {
          handleDrops(id, livingEntity, dropRules, stacksHandler.getRenders(),
              stacksHandler.getStacks(), false, curioDrops, finalKeepInventory, source, recentlyHit);
          handleDrops(id, livingEntity, dropRules, stacksHandler.getRenders(),
              stacksHandler.getCosmeticStacks(), true, curioDrops, finalKeepInventory, source,
              recentlyHit);
        });
        CurioDropsEvent dropsEvent =
            new CurioDropsEvent(livingEntity, handler, source, curioDrops, 0, recentlyHit);
        CurioDropsEvent.EVENT.invoker().handle(dropsEvent);

        if (!dropsEvent.isCanceled()) {
          drops.addAll(curioDrops);
        }
      });
    }
  }

  public boolean playerXPPickUp(Player player, ExperienceOrb orb) {
    if (!player.level().isClientSide()) {
      boolean[] repaired = new boolean[] { false };
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(player).ifPresent(handler -> {
        Map<String, ICurioStacksHandler> curios = handler.getRegaliaSlotsApi();
        for (ICurioStacksHandler stacksHandler : curios.values()) {

          if (handleMending(player, stacksHandler.getStacks(), orb) || handleMending(player,
              stacksHandler.getCosmeticStacks(), orb)) {
            repaired[0] = true;
            return;
          }
        }
      });
      return repaired[0];
    }
    return false;
  }

  public InteractionResult curioRightClick(Player player, Level level, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    InteractionResult[] result =
        new InteractionResult[] { InteractionResult.PASS };
    RegaliaSlotsApi.getCurio(stack).ifPresent(
        curio -> RegaliaSlotsApi.getRegaliaSlotsApiInventory(player).ifPresent(handler -> {
          Map<String, ICurioStacksHandler> curios = handler.getRegaliaSlotsApi();
          Pair<IDynamicStackHandler, SlotContext> firstSlot = null;

          for (Map.Entry<String, ICurioStacksHandler> entry : curios.entrySet()) {
            IDynamicStackHandler stackHandler = entry.getValue().getStacks();
            NonNullList<Boolean> activeStates = entry.getValue().getActiveStates();

            for (int i = 0; i < stackHandler.getSlots(); i++) {
              boolean active = activeStates.size() > i && activeStates.get(i);

              if (!active) {
                continue;
              }
              String id = entry.getKey();
              NonNullList<Boolean> renderStates = entry.getValue().getRenders();
              SlotContext slotContext = new SlotContext(id, player, i, false,
                  renderStates.size() > i && renderStates.get(
                      i));

              if (stackHandler.isItemValid(i, stack) && curio.canEquipFromUse(slotContext)) {
                ItemStack present = stackHandler.getStackInSlot(i);

                if (present.isEmpty()) {
                  stackHandler.setStackInSlot(i, stack.copy());
                  curio.onEquipFromUse(slotContext);

                  if (!player.isCreative()) {
                    int count = stack.getCount();
                    stack.shrink(count);
                  }
                  result[0] = level.isClientSide() ? InteractionResult.SUCCESS :
                      InteractionResult.SUCCESS_SERVER;
                  return;
                } else if (firstSlot == null) {

                  if (stackHandler.extractItem(i, stack.getMaxStackSize(), true).getCount() ==
                      stack.getCount()) {
                    firstSlot = new Pair<>(stackHandler, slotContext);
                  }
                }
              }
            }
          }

          if (firstSlot != null) {
            IDynamicStackHandler stackHandler = firstSlot.getFirst();
            SlotContext slotContext = firstSlot.getSecond();
            int i = slotContext.index();
            ItemStack present = stackHandler.getStackInSlot(i);
            stackHandler.setStackInSlot(i, stack.copy());
            curio.onEquipFromUse(slotContext);
            player.setItemInHand(hand, present.copy());
            result[0] = level.isClientSide() ? InteractionResult.SUCCESS :
                InteractionResult.SUCCESS_SERVER;
          }
        }));
    return result[0];
  }

  public int onBreakBlock(ServerLevel level, ItemStack tool, int droppedExperience,
                          @Nullable Entity breaker) {
    AtomicInteger experience = new AtomicInteger(droppedExperience);

    if (experience.get() <= 0 || !(breaker instanceof LivingEntity entity)) {
      return experience.get();
    }

    RegaliaSlotsApi.getRegaliaSlotsApiInventory(entity).ifPresent(handler -> {
      for (Map.Entry<String, ICurioStacksHandler> entry : handler.getRegaliaSlotsApi().entrySet()) {
        IDynamicStackHandler stacks = entry.getValue().getStacks();
        NonNullList<Boolean> renderStates = entry.getValue().getRenders();

        for (int i = 0; i < stacks.getSlots(); i++) {
          SlotContext context = new SlotContext(entry.getKey(), entity, i, false,
              renderStates.size() > i && renderStates.get(i));

          experience.addAndGet(
              EnchantmentHelper.processBlockExperience(level, tool,
                  RegaliaSlotsApi.getCurio(stacks.getStackInSlot(i))
                      .map(curio -> curio.getFortuneLevel(
                          context, null)).orElse(0)));
        }
      }
    });

    return experience.get();
  }

  static Map<UUID, Pair<Long, Boolean>> enderManMaskCache = new HashMap<>();

  public boolean enderManAnger(Player player, Enderman enderMan) {
    // Check cached value first
    if (enderManMaskCache.size() > 500) {
      enderManMaskCache.clear();
    }
    long gameTime = player.level().getGameTime();

    if (enderManMaskCache.containsKey(player.getUUID())) {
      var pair = enderManMaskCache.get(player.getUUID());

      if (pair.getFirst() == gameTime) {
        return pair.getSecond();
      }
    }
    boolean[] masked = new boolean[] { false };
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(player).ifPresent(handler -> {
      all:
      for (Map.Entry<String, ICurioStacksHandler> entry : handler.getRegaliaSlotsApi().entrySet()) {
        IDynamicStackHandler stacks = entry.getValue().getStacks();

        for (int i = 0; i < stacks.getSlots(); i++) {
          final int index = i;
          NonNullList<Boolean> renderStates = entry.getValue().getRenders();
          boolean hasMask = RegaliaSlotsApi.getCurio(stacks.getStackInSlot(i)).map(
                  curio -> curio.isEnderMask(new SlotContext(entry.getKey(), player, index, false,
                          renderStates.size() > index
                              && renderStates.get(index)),
                      enderMan))
              .orElse(false);

          if (hasMask) {
            enderManMaskCache.put(player.getUUID(), Pair.of(gameTime, true));
            masked[0] = true;
            break all;
          }
        }
      }
    });
    enderManMaskCache.put(player.getUUID(), Pair.of(gameTime, masked[0]));
    return masked[0];
  }

  public void tick(Entity entity) {
    if (currentServer != null && !currentServer.isDedicatedServer()) {

      if (RegaliaSlotsApiSlotResources.CLIENT.getSlots().isEmpty()) {
        return;
      }
    }

    if (entity instanceof LivingEntity livingEntity) {
      if (livingEntity instanceof Player player
          && player.containerMenu instanceof RegaliaSlotsApiMenu curiosMenu) {
        curiosMenu.checkQuickMove();
      }

      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).ifPresent(handler -> {
        handler.handleInvalidStacks();
        Map<String, ICurioStacksHandler> curios = handler.getRegaliaSlotsApi();

        for (Map.Entry<String, ICurioStacksHandler> entry : curios.entrySet()) {
          ICurioStacksHandler stacksHandler = entry.getValue();
          String identifier = entry.getKey();
          IDynamicStackHandler stackHandler = stacksHandler.getStacks();
          IDynamicStackHandler cosmeticStackHandler = stacksHandler.getCosmeticStacks();
          NonNullList<Boolean> renderStates = stacksHandler.getRenders();

          for (int i = 0; i < stacksHandler.getSlots(); i++) {
            stacksHandler.updateActiveState(i);
            NonNullList<Boolean> activeStates = stacksHandler.getActiveStates();
            boolean functional = activeStates.size() > i && activeStates.get(i);
            SlotContext slotContext = new SlotContext(identifier, livingEntity, i, false,
                renderStates.size() > i && renderStates.get(
                    i));
            ItemStack stack = stackHandler.getStackInSlot(i);
            Optional<ICurio> currentCurio = RegaliaSlotsApi.getCurio(stack);

            if (functional && !stack.isEmpty()) {
              stack.inventoryTick(livingEntity.level(), livingEntity, null);
              currentCurio.ifPresent(curio -> curio.curioTick(slotContext));
            }

            if (!livingEntity.level().isClientSide()) {
              ItemStack prevStack = stackHandler.getPreviousStackInSlot(i);

              if (!ItemStack.matches(stack, prevStack)) {
                boolean flag = false;
                Optional<ICurio> prevCurio = RegaliaSlotsApi.getCurio(prevStack);
                syncRegaliaSlotsApi(livingEntity, stack, currentCurio, prevCurio, identifier, i, false,
                    renderStates.size() > i && renderStates.get(i), HandlerType.EQUIPMENT);

                if (functional) {
                  CurioChangeEvent changeEvent;

                  if (ItemStack.isSameItem(stack, prevStack)) {
                    flag = true;
                    changeEvent =
                        new CurioChangeEvent.State(livingEntity, slotContext, prevStack, stack);
                  } else {
                    changeEvent =
                        new CurioChangeEvent.Item(livingEntity, slotContext, prevStack, stack);
                  }
                  CurioChangeEvent.EVENT.invoker().handle(changeEvent);
                  AttributeMap attributeMap = livingEntity.getAttributes();
                  final boolean isStateChange = flag;

                  if (!prevStack.isEmpty()) {
                    ICurioItem
                        .forEachModifier(prevStack, slotContext,
                            (attributeHolder, attributeModifier) -> {
                              if (attributeHolder.value() instanceof SlotAttribute slotAttribute) {
                                handler.removeSlotModifier(
                                    slotAttribute.id(),
                                    attributeModifier.id());
                              } else {
                                AttributeInstance instance =
                                    attributeMap.getInstance(attributeHolder);

                                if (instance != null) {
                                  instance.removeModifier(attributeModifier);
                                }
                              }
                            });
                    prevCurio.ifPresent(curio -> {

                      if (!isStateChange) {
                        curio.onUnequip(slotContext, stack);
                      }
                    });
                  }

                  if (!stack.isEmpty()) {
                    ICurioItem
                        .forEachModifier(stack, slotContext,
                            (attributeHolder, attributeModifier) -> {
                              if (attributeHolder.value() instanceof SlotAttribute slotAttribute) {
                                handler.addTransientSlotModifier(
                                    slotAttribute.id(),
                                    attributeModifier.id(), attributeModifier.amount(),
                                    attributeModifier.operation());
                              } else {
                                AttributeInstance instance =
                                    attributeMap.getInstance(attributeHolder);

                                if (instance != null) {
                                  instance.addOrUpdateTransientModifier(
                                      attributeModifier);
                                }
                              }
                            });
                    currentCurio.ifPresent(curio -> {

                      if (isStateChange) {
                        curio.onStateChange(slotContext, prevStack);
                      } else {
                        curio.onEquip(slotContext, prevStack);
                      }
                    });

                    if (livingEntity instanceof ServerPlayer) {
                      RegaliaSlotsApiRegistry.EQUIP_TRIGGER.get()
                          .trigger(slotContext, (ServerPlayer) livingEntity, stack);
                    }
                  }
                }
                stackHandler.setPreviousStackInSlot(i, stack.copy());
              }
              ItemStack cosmeticStack = cosmeticStackHandler.getStackInSlot(i);
              ItemStack prevCosmeticStack = cosmeticStackHandler.getPreviousStackInSlot(i);

              if (!ItemStack.matches(cosmeticStack, prevCosmeticStack)) {
                syncRegaliaSlotsApi(livingEntity, cosmeticStack, RegaliaSlotsApi.getCurio(cosmeticStack),
                    RegaliaSlotsApi.getCurio(prevCosmeticStack), identifier, i, true, true,
                    HandlerType.COSMETIC);
                cosmeticStackHandler.setPreviousStackInSlot(i, cosmeticStack.copy());
              }
            }
          }
        }

        if (!livingEntity.level().isClientSide()) {

          for (ICurioStacksHandler stacksHandler : curios.values()) {

            if (stacksHandler instanceof CurioStacksHandler curioStacksHandler) {
              curioStacksHandler.applyPendingShrink();
            }
          }
          handler.clearCachedSlotModifiers();
          Set<ICurioStacksHandler> updates = handler.getUpdatingInventories();

          if (!updates.isEmpty()) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(livingEntity,
                new SPacketSyncModifiers(
                    livingEntity.getId(),
                    updates));
            updates.clear();
          }
        }
      });
    }
  }

  public void livingEquipmentChange(LivingEntity livingEntity, EquipmentSlot slot,
                                    ItemStack from, ItemStack to) {
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).ifPresent(inv -> {
      if (!from.isEmpty()) {
        Multimap<String, AttributeModifier> slots = HashMultimap.create();
        from.forEachModifier(slot, (att, modifier) -> {
          if (att.value() instanceof SlotAttribute wrapper) {
            slots.putAll(wrapper.id(), Collections.singleton(modifier));
          }
        });
        inv.removeSlotModifiers(slots);
      }

      if (!to.isEmpty()) {
        Multimap<String, AttributeModifier> slots = HashMultimap.create();
        to.forEachModifier(slot, (att, modifier) -> {
          if (att.value() instanceof SlotAttribute wrapper) {
            slots.putAll(wrapper.id(), Collections.singleton(modifier));
          }
        });
        inv.addTransientSlotModifiers(slots);
      }
    });
  }

  private static void syncRegaliaSlotsApi(LivingEntity livingEntity, ItemStack stack,
                                  Optional<ICurio> currentCurio, Optional<ICurio> prevCurio,
                                  String identifier, int index, boolean cosmetic, boolean visible,
                                  HandlerType type) {
    SlotContext slotContext = new SlotContext(identifier, livingEntity, index, cosmetic, visible);
    boolean syncable = currentCurio.map(curio -> curio.canSync(slotContext)).orElse(false) ||
        prevCurio.map(curio -> curio.canSync(slotContext)).orElse(false);
    CompoundTag syncTag = syncable ?
        currentCurio.map(curio -> curio.writeSyncData(slotContext))
            .orElse(new CompoundTag()) :
        new CompoundTag();
    PacketDistributor.sendToPlayersTrackingEntityAndSelf(livingEntity,
        new SPacketSyncStack(livingEntity.getId(),
            identifier, index,
            stack, type.ordinal(),
            syncTag));
  }
}
