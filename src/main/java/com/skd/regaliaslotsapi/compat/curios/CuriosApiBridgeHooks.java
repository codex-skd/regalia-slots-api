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

package com.skd.regaliaslotsapi.compat.curios;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;
import com.skd.regaliaslotsapi.api.CurioAttributeModifiers;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.SlotAttribute;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.SlotResult;
import com.skd.regaliaslotsapi.api.event.CurioAttributeModifierEvent;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiEntityManager;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotManager;
import com.skd.regaliaslotsapi.common.network.server.SPacketBreak;
import com.skd.regaliaslotsapi.compat.curios.ShimSlotType;
import com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiImplMixinHooks;
import static com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiImplMixinHooks.*;

/**
 * Curios API adapters used by {@code MixinCuriosApi}. Moved out of
 * {@link RegaliaSlotsApiImplMixinHooks} in the Fabric port because the Curios compatibility layer
 * is excluded from the Fabric build.
 */
public final class CuriosApiBridgeHooks {

  private CuriosApiBridgeHooks() {
  }

  // ============ Curios API Adapters ============

  public static Map<String, top.theillusivec4.curios.api.type.ISlotType> getSlotsForCurios(boolean isClient) {
    return getSlots(isClient).entrySet().stream()
        .collect(java.util.stream.Collectors.toMap(
            entry -> entry.getKey(),
            entry -> new ShimSlotType(entry.getValue())));
  }

  public static Map<String, top.theillusivec4.curios.api.type.ISlotType> getEntitySlotsForCurios(EntityType<?> type, boolean isClient) {
    return getEntitySlots(type, isClient).entrySet().stream()
        .collect(java.util.stream.Collectors.toMap(
            entry -> entry.getKey(),
            entry -> new ShimSlotType(entry.getValue())));
  }

  public static Map<String, top.theillusivec4.curios.api.type.ISlotType> getItemStackSlotsForCurios(ItemStack stack, boolean isClient) {
    return getItemStackSlots(stack, isClient).entrySet().stream()
        .collect(java.util.stream.Collectors.toMap(
            entry -> entry.getKey(),
            entry -> new ShimSlotType(entry.getValue())));
  }

  public static Map<String, top.theillusivec4.curios.api.type.ISlotType> getItemStackSlotsForCurios(ItemStack stack, LivingEntity livingEntity) {
    return getItemStackSlots(stack, livingEntity).entrySet().stream()
        .collect(java.util.stream.Collectors.toMap(
            entry -> entry.getKey(),
            entry -> new ShimSlotType(entry.getValue())));
  }

  public static Optional<top.theillusivec4.curios.api.type.capability.ICurio> getCurioForCurios(ItemStack stack) {
    return getCurio(stack).map(curio -> new com.skd.regaliaslotsapi.compat.curios.ShimCurio(curio));
  }

  public static Optional<top.theillusivec4.curios.api.type.capability.ICuriosItemHandler> getCuriosInventoryForCurios(LivingEntity livingEntity) {
    return getCuriosInventory(livingEntity).map(handler -> new com.skd.regaliaslotsapi.compat.curios.ShimCuriosItemHandler(handler));
  }

  public static boolean isStackValidForCurios(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack stack) {
    return isStackValid(new com.skd.regaliaslotsapi.api.SlotContext(
        slotContext.identifier(), slotContext.entity(), slotContext.index(), slotContext.cosmetic(), slotContext.visible()), stack);
  }

  public static com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> getAttributeModifiersForCurios(
      top.theillusivec4.curios.api.SlotContext slotContext, ResourceLocation id, ItemStack stack) {
    return getAttributeModifiers(new com.skd.regaliaslotsapi.api.SlotContext(
        slotContext.identifier(), slotContext.entity(), slotContext.index(), slotContext.cosmetic(), slotContext.visible()), id, stack);
  }

  public static void registerCurioPredicateForCurios(ResourceLocation resourceLocation,
      java.util.function.Predicate<top.theillusivec4.curios.api.SlotResult> validator) {
    registerCurioPredicate(resourceLocation, (com.skd.regaliaslotsapi.api.SlotResult sr) ->
        validator.test(new top.theillusivec4.curios.api.SlotResult(
            new top.theillusivec4.curios.api.SlotContext(
                sr.slotContext().identifier(), sr.slotContext().entity(), sr.slotContext().index(), sr.slotContext().cosmetic(), sr.slotContext().visible()),
            sr.stack())));
  }

  public static Optional<java.util.function.Predicate<top.theillusivec4.curios.api.SlotResult>> getCurioPredicateForCurios(ResourceLocation resourceLocation) {
    return getCurioPredicate(resourceLocation).map(p -> (top.theillusivec4.curios.api.SlotResult sr) ->
        p.test(new com.skd.regaliaslotsapi.api.SlotResult(
            new com.skd.regaliaslotsapi.api.SlotContext(
                sr.slotContext().identifier(), sr.slotContext().entity(), sr.slotContext().index(), sr.slotContext().cosmetic(), sr.slotContext().visible()),
            sr.stack())));
  }

  public static Map<ResourceLocation, java.util.function.Predicate<top.theillusivec4.curios.api.SlotResult>> getCurioPredicatesForCurios() {
    return getCurioPredicates().entrySet().stream()
        .collect(java.util.stream.Collectors.toMap(
            entry -> entry.getKey(),
            entry -> (top.theillusivec4.curios.api.SlotResult sr) ->
                entry.getValue().test(new com.skd.regaliaslotsapi.api.SlotResult(
                    new com.skd.regaliaslotsapi.api.SlotContext(
                        sr.slotContext().identifier(), sr.slotContext().entity(), sr.slotContext().index(), sr.slotContext().cosmetic(), sr.slotContext().visible()),
                    sr.stack()))));
  }

  public static boolean testCurioPredicatesForCurios(Set<ResourceLocation> predicates, top.theillusivec4.curios.api.SlotResult slotResult) {
    return testCurioPredicates(predicates, new com.skd.regaliaslotsapi.api.SlotResult(
        new com.skd.regaliaslotsapi.api.SlotContext(
            slotResult.slotContext().identifier(), slotResult.slotContext().entity(), slotResult.slotContext().index(), slotResult.slotContext().cosmetic(), slotResult.slotContext().visible()),
        slotResult.stack()));
  }

  public static ResourceLocation getSlotIdForCurios(top.theillusivec4.curios.api.SlotContext slotContext) {
    return getSlotId(new com.skd.regaliaslotsapi.api.SlotContext(
        slotContext.identifier(), slotContext.entity(), slotContext.index(), slotContext.cosmetic(), slotContext.visible()));
  }

  public static void broadcastCurioBreakEventForCurios(top.theillusivec4.curios.api.SlotContext slotContext) {
    broadcastCurioBreakEvent(new com.skd.regaliaslotsapi.api.SlotContext(
        slotContext.identifier(), slotContext.entity(), slotContext.index(), slotContext.cosmetic(), slotContext.visible()));
  }
}
