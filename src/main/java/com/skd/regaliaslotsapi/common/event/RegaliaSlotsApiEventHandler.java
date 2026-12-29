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

package com.skd.regaliaslotsapi.common.event;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import com.skd.regaliaslotsapi.common.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotAttribute;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.event.CurioChangeEvent;
import com.skd.regaliaslotsapi.api.event.CurioDropsEvent;
import com.skd.regaliaslotsapi.api.event.DropRulesEvent;
import com.skd.regaliaslotsapi.api.type.ICuriosMenu;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICurio.DropRule;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;
import com.skd.regaliaslotsapi.api.type.inventory.ICurioStacksHandler;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiEntityManager;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotManager;
import com.skd.regaliaslotsapi.common.inventory.CurioStacksHandler;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiContainer;
import com.skd.regaliaslotsapi.common.network.server.SPacketSetIcons;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncCurios;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncData;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncModifiers;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncStack;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncStack.HandlerType;

public class RegaliaSlotsApiEventHandler {

  public static final RegaliaSlotsApiEventHandler INSTANCE = new RegaliaSlotsApiEventHandler();
  public static final ThreadLocal<ServerPlayer> BLOCK_BREAKER = new ThreadLocal<>();

  public static boolean dirtyTags = false;

  public static void register() {
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) -> INSTANCE.playerLoggedIn(handler.getPlayer()));
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(
        (player, joined) -> INSTANCE.onDatapackSync(player, joined));
    ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> INSTANCE.entityJoinWorld(entity));
    EntityTrackingEvents.START_TRACKING.register(
        (trackedEntity, player) -> INSTANCE.playerStartTracking(trackedEntity, player));
    UseItemCallback.EVENT.register(
        (player, world, hand) -> INSTANCE.curioRightClick(player, world, hand));
    ServerEntityEvents.EQUIPMENT_CHANGE.register(
        (livingEntity, equipmentSlot, previousStack, currentStack) ->
            INSTANCE.livingEquipmentChange(livingEntity, equipmentSlot, previousStack, currentStack));
  }

  private static void handleDrops(
      String identifier,
      LivingEntity livingEntity,
      List<Tuple<Predicate<ItemStack>, DropRule>> dropRules,
      NonNullList<Boolean> renders,
      IDynamicStackHandler stacks,
      boolean cosmetic,
      Collection<ItemEntity> drops,
      boolean keepInventory,
      DamageSource source,
      boolean recentlyHit) {
    for (int i = 0; i < stacks.getSlots(); i++) {
      ItemStack stack = stacks.getStackInSlot(i);
      SlotContext slotContext =
          new SlotContext(
              identifier, livingEntity, i, cosmetic, renders.size() > i && renders.get(i));

      if (!stack.isEmpty()) {
        DropRule dropRuleOverride = null;

        for (Tuple<Predicate<ItemStack>, DropRule> override : dropRules) {

          if (override.getA().test(stack)) {
            dropRuleOverride = override.getB();
          }
        }
        DropRule dropRule = dropRuleOverride != null ? dropRuleOverride :
            RegaliaSlotsApi.getCurio(stack).map(curio -> curio
                .getDropRule(slotContext, source,
                             // todo: Fix looting levels when NeoForge has a new API or figure a workaround
                             recentlyHit)).orElse(DropRule.DEFAULT);

        if (dropRule == DropRule.DEFAULT) {
          dropRule =
              RegaliaSlotsApi.getSlot(identifier, livingEntity.level())
                  .map(ISlotType::getDropRule)
                  .orElse(DropRule.DEFAULT);
        }

        if ((dropRule == DropRule.DEFAULT && keepInventory) || dropRule == DropRule.ALWAYS_KEEP) {
          continue;
        }

        if (!EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)
            && dropRule != DropRule.DESTROY) {
          drops.add(getDroppedItem(stack, livingEntity));
        }
        stacks.setStackInSlot(i, ItemStack.EMPTY);
      }
    }
  }

  private static ItemEntity getDroppedItem(ItemStack droppedItem, LivingEntity livingEntity) {
    double d0 = livingEntity.getY() - 0.30000001192092896D + livingEntity.getEyeHeight();
    ItemEntity entityitem =
        new ItemEntity(livingEntity.level(), livingEntity.getX(), d0, livingEntity.getZ(),
                       droppedItem);
    entityitem.setPickUpDelay(40);
    float f = livingEntity.level().random.nextFloat() * 0.5F;
    float f1 = livingEntity.level().random.nextFloat() * ((float) Math.PI * 2F);
    entityitem.setDeltaMovement((-Mth.sin(f1) * f), 0.20000000298023224D, (Mth.cos(f1) * f));
    return entityitem;
  }

  private static boolean handleMending(
      Player player, IDynamicStackHandler stacks, ExperienceOrb orb) {
    Holder<Enchantment> mendingHolder =
        player
            .level()
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.MENDING);
    for (int i = 0; i < stacks.getSlots(); i++) {
      ItemStack stack = stacks.getStackInSlot(i);

      if (!stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(mendingHolder, stack) > 0
          && stack.isDamaged()) {
        player.takeXpDelay = 2;
        player.take(orb, 1);
        int toRepair = Math.min(orb.value * 2, stack.getDamageValue());
        orb.value -= toRepair / 2;
        stack.setDamageValue(stack.getDamageValue() - toRepair);

        if (orb.value > 0) {
          player.giveExperiencePoints(orb.value);
        }
        orb.remove(Entity.RemovalReason.KILLED);
        return true;
      }
    }
    return false;
  }

  public void playerLoggedIn(ServerPlayer serverPlayer) {

    if (serverPlayer != null) {
      Collection<ISlotType> slotTypes = RegaliaSlotsApi.getPlayerSlots(serverPlayer).values();
      Map<String, ResourceLocation> icons = new HashMap<>();
      slotTypes.forEach(type -> icons.put(type.getIdentifier(), type.getIcon()));
      PacketDistributor.sendToPlayer(serverPlayer, new SPacketSetIcons(icons));
    }
  }

  private void syncPlayerCuriosReset(ServerPlayer player, boolean sendToTracking) {
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(player)
        .ifPresent(
            handler -> {
              Tag tag = handler.writeTag();

              for (Map.Entry<String, ICurioStacksHandler> entry :
                  handler.getCurios().entrySet()) {
                ICurioStacksHandler stacks = entry.getValue();

                for (int i = 0; i < stacks.getSlots(); i++) {
                  stacks.getStacks().setStackInSlot(i, ItemStack.EMPTY);
                  stacks.getCosmeticStacks().setStackInSlot(i, ItemStack.EMPTY);
                }
              }
              handler.readTag(tag);
              if (sendToTracking) {
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    player, new SPacketSyncCurios(player.getId(), handler.getCurios()));
              } else {
                PacketDistributor.sendToPlayer(
                    player, new SPacketSyncCurios(player.getId(), handler.getCurios()));
              }

              if (player.containerMenu instanceof ICuriosMenu curiosContainer) {
                curiosContainer.resetSlots();
              }
            });
    Collection<ISlotType> slotTypes = RegaliaSlotsApi.getPlayerSlots(player).values();
    Map<String, ResourceLocation> icons = new HashMap<>();
    slotTypes.forEach(type -> icons.put(type.getIdentifier(), type.getIcon()));
    PacketDistributor.sendToPlayer(player, new SPacketSetIcons(icons));
  }

  public void onDatapackSync(ServerPlayer player, boolean joined) {

    if (joined) {
      PacketDistributor.sendToPlayer(
          player,
          new SPacketSyncData(
              RegaliaSlotsApiSlotManager.getSyncPacket(), RegaliaSlotsApiEntityManager.getSyncPacket()));
      syncPlayerCuriosReset(player, false);
    } else {
      PacketDistributor.sendToPlayer(
          player,
          new SPacketSyncData(
              RegaliaSlotsApiSlotManager.getSyncPacket(), RegaliaSlotsApiEntityManager.getSyncPacket()));
      syncPlayerCuriosReset(player, true);
    }
  }

  public void entityConstructing(Entity entity) {

    if (entity instanceof LivingEntity livingEntity) {
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity)
          .ifPresent(
              inv -> {
                Tag tag = inv.writeTag();

                for (Map.Entry<String, ICurioStacksHandler> entry : inv.getCurios().entrySet()) {
                  ICurioStacksHandler stacks = entry.getValue();

                  for (int i = 0; i < stacks.getSlots(); i++) {
                    stacks.getStacks().setStackInSlot(i, ItemStack.EMPTY);
                    stacks.getCosmeticStacks().setStackInSlot(i, ItemStack.EMPTY);
                  }
                }
                inv.readTag(tag);
              });
    }
  }

  public void entityJoinWorld(Entity entity) {

    if (entity instanceof ServerPlayer serverPlayerEntity) {
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(serverPlayerEntity)
          .ifPresent(
              handler -> {
                ServerPlayer mp = serverPlayerEntity;
                PacketDistributor.sendToPlayer(
                    mp, new SPacketSyncCurios(mp.getId(), handler.getCurios()));
              });
    }
  }

  public void playerStartTracking(Entity target, ServerPlayer player) {

    if (player != null && target instanceof LivingEntity livingBase) {
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingBase)
          .ifPresent(
              handler ->
                  PacketDistributor.sendToPlayer(
                      player, new SPacketSyncCurios(target.getId(), handler.getCurios())));
    }
  }

  // Not registered: RegaliaSlotsApiAttachments already copies the inventory via COPY_FROM.
  public void playerClone(Player oldPlayer, Player newPlayer) {
    Optional<ICuriosItemHandler> oldHandler = RegaliaSlotsApi.getRegaliaSlotsApiInventory(oldPlayer);
    Optional<ICuriosItemHandler> newHandler = RegaliaSlotsApi.getRegaliaSlotsApiInventory(newPlayer);
    oldHandler.ifPresent(
        oldCurios -> newHandler.ifPresent(newCurios -> newCurios.readTag(oldCurios.writeTag())));
  }

  public void playerDrops(LivingEntity livingEntity, DamageSource source, boolean recentlyHit,
                          Collection<ItemEntity> drops) {

    if (!livingEntity.isSpectator()) {

      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity)
          .ifPresent(
              handler -> {
                Collection<ItemEntity> curioDrops = new ArrayList<>();
                Map<String, ICurioStacksHandler> curios = handler.getCurios();
                // todo: Fix looting levels when NeoForge has a new API or figure a workaround
                DropRulesEvent dropRulesEvent =
                    new DropRulesEvent(
                        livingEntity, handler, source, 0, recentlyHit);
                DropRulesEvent.EVENT.invoker().handle(dropRulesEvent);
                List<Tuple<Predicate<ItemStack>, DropRule>> dropRules =
                    dropRulesEvent.getOverrides();
                boolean keepInventory = false;

                if (livingEntity instanceof Player) {
                  keepInventory =
                      livingEntity.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);

                  if (RegaliaSlotsApiConfig.SERVER.keepRegaliaSlotsApi.get() != RegaliaSlotsApiConfig.KeepRegaliaSlotsApi.DEFAULT) {
                    keepInventory =
                        RegaliaSlotsApiConfig.SERVER.keepRegaliaSlotsApi.get() == RegaliaSlotsApiConfig.KeepRegaliaSlotsApi.ON;
                  }
                }
                boolean finalKeepInventory = keepInventory;
                curios.forEach(
                    (id, stacksHandler) -> {
                      handleDrops(
                          id,
                          livingEntity,
                          dropRules,
                          stacksHandler.getRenders(),
                          stacksHandler.getStacks(),
                          false,
                          curioDrops,
                          finalKeepInventory,
                          source,
                          recentlyHit);
                      handleDrops(
                          id,
                          livingEntity,
                          dropRules,
                          stacksHandler.getRenders(),
                          stacksHandler.getCosmeticStacks(),
                          true,
                          curioDrops,
                          finalKeepInventory,
                          source,
                          recentlyHit);
                    });
                CurioDropsEvent dropsEvent =
                    new CurioDropsEvent(
                        livingEntity,
                        handler,
                        source,
                        curioDrops,
                        0,
                        recentlyHit);
                CurioDropsEvent.EVENT.invoker().handle(dropsEvent);

                if (!dropsEvent.isCanceled()) {
                  drops.addAll(curioDrops);
                }
              });
    }
  }

  public boolean playerXPPickUp(Player player, ExperienceOrb orb) {

    if (!player.level().isClientSide) {
      Optional<ICuriosItemHandler> opt = RegaliaSlotsApi.getRegaliaSlotsApiInventory(player);
      if (opt.isPresent()) {
        Map<String, ICurioStacksHandler> curios = opt.get().getCurios();
        for (ICurioStacksHandler stacksHandler : curios.values()) {

          if (handleMending(player, stacksHandler.getStacks(), orb)
              || handleMending(player, stacksHandler.getCosmeticStacks(), orb)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  public InteractionResultHolder<ItemStack> curioRightClick(Player player, Level level,
                                                            InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    InteractionResultHolder<ItemStack>[] result =
        new InteractionResultHolder[] { InteractionResultHolder.pass(player.getItemInHand(hand)) };
    RegaliaSlotsApi.getCurio(stack)
        .ifPresent(
            curio ->
                RegaliaSlotsApi.getRegaliaSlotsApiInventory(player)
                    .ifPresent(
                        handler -> {
                          Map<String, ICurioStacksHandler> curios = handler.getCurios();
                          Tuple<IDynamicStackHandler, SlotContext> firstSlot = null;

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
                              SlotContext slotContext =
                                  new SlotContext(
                                      id,
                                      player,
                                      i,
                                      false,
                                      renderStates.size() > i && renderStates.get(i));

                              if (stackHandler.isItemValid(i, stack)
                                  && curio.canEquipFromUse(slotContext)) {
                                ItemStack present = stackHandler.getStackInSlot(i);

                                if (present.isEmpty()) {
                                  stackHandler.setStackInSlot(i, stack.copy());
                                  curio.onEquipFromUse(slotContext);

                                  if (!player.isCreative()) {
                                    int count = stack.getCount();
                                    stack.shrink(count);
                                  }
                                  result[0] = InteractionResultHolder.sidedSuccess(
                                      player.getItemInHand(hand), level.isClientSide());
                                  return;
                                } else if (firstSlot == null) {

                                  if (stackHandler
                                      .extractItem(i, stack.getMaxStackSize(), true)
                                      .getCount()
                                      == stack.getCount()) {
                                    firstSlot = new Tuple<>(stackHandler, slotContext);
                                  }
                                }
                              }
                            }
                          }

                          if (firstSlot != null) {
                            IDynamicStackHandler stackHandler = firstSlot.getA();
                            SlotContext slotContext = firstSlot.getB();
                            int i = slotContext.index();
                            ItemStack present = stackHandler.getStackInSlot(i);
                            stackHandler.setStackInSlot(i, stack.copy());
                            curio.onEquipFromUse(slotContext);
                            player.setItemInHand(hand, present.copy());
                            result[0] = InteractionResultHolder.sidedSuccess(
                                player.getItemInHand(hand), level.isClientSide());
                          }
                        }));
    return result[0];
  }

  public int onBreakBlock(ServerLevel level, ItemStack tool, int droppedExperience,
                          @Nullable Entity breaker) {
    int experience = droppedExperience;

    if (experience <= 0 || !(breaker instanceof LivingEntity entity)) {
      return experience;
    }

    int[] exp = new int[] { experience };
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(entity)
        .ifPresent(
            handler -> {
              for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                IDynamicStackHandler stacks = entry.getValue().getStacks();
                NonNullList<Boolean> renderStates = entry.getValue().getRenders();

                for (int i = 0; i < stacks.getSlots(); i++) {
                  SlotContext context =
                      new SlotContext(
                          entry.getKey(),
                          entity,
                          i,
                          false,
                          renderStates.size() > i && renderStates.get(i));

                  exp[0] +=
                      EnchantmentHelper.processBlockExperience(
                          level,
                          tool,
                          RegaliaSlotsApi.getCurio(stacks.getStackInSlot(i))
                              .map(curio -> curio.getFortuneLevel(context, null))
                              .orElse(0));
                }
              }
            });

    return exp[0];
  }

  static Map<UUID, Pair<Long, Boolean>> enderManMaskCache = new HashMap<>();

  public boolean enderManAnger(Player player, EnderMan enderMan) {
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
    boolean[] result = new boolean[] { false };
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(player)
        .ifPresent(
            handler -> {
              all:
              for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                IDynamicStackHandler stacks = entry.getValue().getStacks();

                for (int i = 0; i < stacks.getSlots(); i++) {
                  final int index = i;
                  NonNullList<Boolean> renderStates = entry.getValue().getRenders();
                  boolean hasMask =
                      RegaliaSlotsApi.getCurio(stacks.getStackInSlot(i))
                          .map(
                              curio ->
                                  curio.isEnderMask(
                                      new SlotContext(
                                          entry.getKey(),
                                          player,
                                          index,
                                          false,
                                          renderStates.size() > index && renderStates.get(index)),
                                      enderMan))
                          .orElse(false);

                  if (hasMask) {
                    enderManMaskCache.put(player.getUUID(), Pair.of(gameTime, true));
                    result[0] = true;
                    break all;
                  }
                }
              }
            });
    if (!result[0]) {
      enderManMaskCache.put(player.getUUID(), Pair.of(gameTime, false));
    }
    return result[0];
  }

  public void tick(Entity entity) {

    if (entity instanceof LivingEntity livingEntity) {

      if (livingEntity instanceof Player player
          && player.containerMenu instanceof RegaliaSlotsApiContainer curiosContainer) {
        curiosContainer.checkQuickMove();
      }
      RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity)
          .ifPresent(
              handler -> {
                handler.clearCachedSlotModifiers();
                handler.handleInvalidStacks();
                Map<String, ICurioStacksHandler> curios = handler.getCurios();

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
                    SlotContext slotContext =
                        new SlotContext(
                            identifier,
                            livingEntity,
                            i,
                            false,
                            renderStates.size() > i && renderStates.get(i));
                    ItemStack stack = stackHandler.getStackInSlot(i);
                    Optional<ICurio> currentCurio = RegaliaSlotsApi.getCurio(stack);

                    if (functional && !stack.isEmpty()) {
                      stack.inventoryTick(livingEntity.level(), livingEntity, -1, false);
                      currentCurio.ifPresent(curio -> curio.curioTick(slotContext));
                    }

                    if (!livingEntity.level().isClientSide) {
                      ItemStack prevStack = stackHandler.getPreviousStackInSlot(i);

                      if (!ItemStack.matches(stack, prevStack)) {
                        Optional<ICurio> prevCurio = RegaliaSlotsApi.getCurio(prevStack);
                        syncCurios(
                            livingEntity,
                            stack,
                            currentCurio,
                            prevCurio,
                            identifier,
                            i,
                            false,
                            renderStates.size() > i && renderStates.get(i),
                            HandlerType.EQUIPMENT);

                        if (functional) {
                          CurioChangeEvent.EVENT.invoker().handle(
                              new CurioChangeEvent(livingEntity, identifier, i, prevStack, stack));
                          // The legacy Curios CurioChangeEvent is only posted by the NeoForge build; the Curios compat layer is excluded on Fabric.
                          ResourceLocation id = RegaliaSlotsApi.getSlotId(slotContext);
                          AttributeMap attributeMap = livingEntity.getAttributes();

                          if (!prevStack.isEmpty()) {
                            Multimap<Holder<Attribute>, AttributeModifier> map =
                                RegaliaSlotsApi.getAttributeModifiers(slotContext, id, prevStack);
                            Multimap<String, AttributeModifier> slots = HashMultimap.create();
                            Set<Holder<Attribute>> toRemove = new HashSet<>();

                            for (Holder<Attribute> attribute : map.keySet()) {

                              if (attribute.value() instanceof SlotAttribute wrapper) {
                                slots.putAll(wrapper.getIdentifier(), map.get(attribute));
                                toRemove.add(attribute);
                              }
                            }

                            for (Holder<Attribute> attribute : toRemove) {
                              map.removeAll(attribute);
                            }
                            map.forEach(
                                (key, value) -> {
                                  AttributeInstance attInst = attributeMap.getInstance(key);

                                  if (attInst != null) {
                                    attInst.removeModifier(value);
                                  }
                                });
                            handler.removeSlotModifiers(slots);
                            prevCurio.ifPresent(curio -> curio.onUnequip(slotContext, stack));
                          }

                          if (!stack.isEmpty()) {
                            Multimap<Holder<Attribute>, AttributeModifier> map =
                                RegaliaSlotsApi.getAttributeModifiers(slotContext, id, stack);
                            Multimap<String, AttributeModifier> slots = HashMultimap.create();
                            Set<Holder<Attribute>> toRemove = new HashSet<>();

                            for (Holder<Attribute> attribute : map.keySet()) {

                              if (attribute.value() instanceof SlotAttribute wrapper) {
                                slots.putAll(wrapper.getIdentifier(), map.get(attribute));
                                toRemove.add(attribute);
                              }
                            }

                            for (Holder<Attribute> attribute : toRemove) {
                              map.removeAll(attribute);
                            }
                            map.forEach(
                                (key, value) -> {
                                  AttributeInstance attInst = attributeMap.getInstance(key);

                                  if (attInst != null) {
                                    attInst.addOrUpdateTransientModifier(value);
                                  }
                                });
                            handler.addTransientSlotModifiers(slots);
                            currentCurio.ifPresent(curio -> curio.onEquip(slotContext, prevStack));

                            if (livingEntity instanceof ServerPlayer) {
                              RegaliaSlotsApiRegistry.EQUIP_TRIGGER
                                  .get()
                                  .trigger(slotContext, (ServerPlayer) livingEntity, stack);
                            }
                          }
                        }
                        stackHandler.setPreviousStackInSlot(i, stack.copy());
                      }
                      ItemStack cosmeticStack = cosmeticStackHandler.getStackInSlot(i);
                      ItemStack prevCosmeticStack = cosmeticStackHandler.getPreviousStackInSlot(i);

                      if (!ItemStack.matches(cosmeticStack, prevCosmeticStack)) {
                        syncCurios(
                            livingEntity,
                            cosmeticStack,
                            RegaliaSlotsApi.getCurio(cosmeticStack),
                            RegaliaSlotsApi.getCurio(prevCosmeticStack),
                            identifier,
                            i,
                            true,
                            true,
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
                  Set<ICurioStacksHandler> updates = handler.getUpdatingInventories();

                  if (!updates.isEmpty()) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                        livingEntity, new SPacketSyncModifiers(livingEntity.getId(), updates));
                    updates.clear();
                  }
                }
              });
    }
  }

  public void livingEquipmentChange(LivingEntity livingEntity, EquipmentSlot slot,
                                    ItemStack from, ItemStack to) {
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity)
        .ifPresent(
            inv -> {
              if (!from.isEmpty()) {
                Multimap<String, AttributeModifier> slots = HashMultimap.create();
                from.forEachModifier(
                    slot,
                    (att, modifier) -> {
                      if (att.value() instanceof SlotAttribute wrapper) {
                        slots.putAll(wrapper.getIdentifier(), Collections.singleton(modifier));
                      }
                    });
                inv.removeSlotModifiers(slots);
              }

              if (!to.isEmpty()) {
                Multimap<String, AttributeModifier> slots = HashMultimap.create();
                to.forEachModifier(
                    slot,
                    (att, modifier) -> {
                      if (att.value() instanceof SlotAttribute wrapper) {
                        slots.putAll(wrapper.getIdentifier(), Collections.singleton(modifier));
                      }
                    });
                inv.addTransientSlotModifiers(slots);
              }
            });
  }

  private static void syncCurios(
      LivingEntity livingEntity,
      ItemStack stack,
      Optional<ICurio> currentCurio,
      Optional<ICurio> prevCurio,
      String identifier,
      int index,
      boolean cosmetic,
      boolean visible,
      HandlerType type) {
    SlotContext slotContext = new SlotContext(identifier, livingEntity, index, cosmetic, visible);
    boolean syncable =
        currentCurio.map(curio -> curio.canSync(slotContext)).orElse(false)
            || prevCurio.map(curio -> curio.canSync(slotContext)).orElse(false);
    CompoundTag syncTag =
        syncable
            ? currentCurio.map(curio -> curio.writeSyncData(slotContext)).orElse(new CompoundTag())
            : new CompoundTag();
    PacketDistributor.sendToPlayersTrackingEntityAndSelf(
        livingEntity,
        new SPacketSyncStack(
            livingEntity.getId(), identifier, index, stack, type.ordinal(), syncTag));
  }
}
