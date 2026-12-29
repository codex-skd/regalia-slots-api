package com.skd.regaliaslotsapi.test.gametest;

import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.common.inventory.CurioSlot;
import com.skd.regaliaslotsapi.common.inventory.CurioStacksHandler;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiContainer;
import com.skd.regaliaslotsapi.test.RegaliaSlotsApiTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.gametest.GameTestHolder;

@GameTestHolder("regalia_slots_api")
public final class DynamicSlotsGameTests {

  private DynamicSlotsGameTests() {
  }

  private static ServerPlayer createPlayer(GameTestHelper helper) {
    ServerPlayer player = helper.makeMockServerPlayer();
    // A mock player never logs in, and the login sync is what fills the slots of a new player.
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(player).ifPresent(ICuriosItemHandler::reset);
    return player;
  }

  private static ICuriosItemHandler getInventory(ServerPlayer player) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(player).orElseThrow(
        () -> new IllegalStateException("No curios inventory, player slots: "
            + RegaliaSlotsApi.getEntitySlots(player).keySet()));
  }

  private static CurioStacksHandler getRing(ICuriosItemHandler inventory) {
    return getHandler(inventory, "ring");
  }

  private static CurioStacksHandler getHandler(ICuriosItemHandler inventory,
                                               String identifier) {
    return (CurioStacksHandler) inventory.getStacksHandler(identifier).orElseThrow(
        () -> new IllegalStateException("No " + identifier + " handler, found: "
            + inventory.getCurios().keySet()));
  }

  private static void tick(ServerPlayer player) {
    MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
  }

  private static void check(GameTestHelper helper, boolean condition, String message) {
    if (!condition) {
      helper.fail(message);
    }
  }

  private static int countInPlayer(ServerPlayer player, Item item) {
    int count = 0;

    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
      ItemStack stack = player.getInventory().getItem(i);

      if (!stack.isEmpty() && stack.getItem() == item) {
        count += stack.getCount();
      }
    }
    return count;
  }

  private static int countInHandler(IDynamicStackHandler handler, Item item) {
    int count = 0;

    for (int i = 0; i < handler.getSlots(); i++) {
      ItemStack stack = handler.getStackInSlot(i);

      if (!stack.isEmpty() && stack.getItem() == item) {
        count += stack.getCount();
      }
    }
    return count;
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void pickupAfterGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      stacks.setStackInSlot(1, new ItemStack(Items.EMERALD));
      stacks.setStackInSlot(2, new ItemStack(Items.GOLD_INGOT));
      stacks.setStackInSlot(1, ItemStack.EMPTY);
      check(helper, ring.getSlots() == 4, "Expected 4 ring slots, got " + ring.getSlots());
      CurioSlot slot = new CurioSlot(player, stacks, 2, "ring", 0, 0,
          ring.getRenders(), ring.getActiveStates(), ring.canToggleRendering(), false, false);
      ItemStack taken = slot.safeTake(1, Integer.MAX_VALUE, player);
      check(helper, taken.getItem() == Items.GOLD_INGOT && taken.getCount() == 1,
          "Expected taken gold ingot, got " + taken);
      check(helper, slot.getItem().isEmpty(), "Expected slot to be empty");
      check(helper, ring.getStacks().getStackInSlot(2).isEmpty(),
          "Expected ring index 2 to be empty");
      check(helper, ring.getSlots() == 4, "Expected deferred shrink before tick");
      check(helper, countInHandler(ring.getStacks(), Items.DIAMOND) == 1,
          "Expected diamond preserved");
      check(helper, countInHandler(ring.getStacks(), Items.EMERALD) == 0,
          "Expected emerald cleared");
      check(helper, countInHandler(ring.getStacks(), Items.GOLD_INGOT) == 0,
          "Expected gold ingot removed from handler");
      check(helper, countInPlayer(player, Items.DIAMOND) == 0
          && countInPlayer(player, Items.EMERALD) == 0
          && countInPlayer(player, Items.GOLD_INGOT) == 0,
          "Unexpected items in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void menuPickupAfterGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      stacks.setStackInSlot(1, new ItemStack(Items.EMERALD));
      stacks.setStackInSlot(2, new ItemStack(Items.GOLD_INGOT));
      stacks.setStackInSlot(1, ItemStack.EMPTY);
      RegaliaSlotsApiContainer menu = new RegaliaSlotsApiContainer(0, player.getInventory());
      player.containerMenu = menu;
      int slotIndex = -1;

      for (int i = 0; i < menu.slots.size(); i++) {
        ItemStack stack = menu.slots.get(i).getItem();

        if (!stack.isEmpty() && stack.getItem() == Items.GOLD_INGOT) {
          slotIndex = i;
          break;
        }
      }
      check(helper, slotIndex >= 0, "Expected to find ring index 2 slot in menu");
      menu.clicked(slotIndex, 0, ClickType.PICKUP, player);
      ItemStack carried = menu.getCarried();
      check(helper, carried.getItem() == Items.GOLD_INGOT && carried.getCount() == 1,
          "Expected gold ingot carried, got " + carried);
      check(helper, menu.slots.get(slotIndex).getItem().isEmpty(),
          "Expected menu slot to be empty");
      check(helper, ring.getStacks().getStackInSlot(2).isEmpty(),
          "Expected ring index 2 to be empty");
      check(helper, ring.getSlots() == 4, "Expected deferred shrink before tick");
      check(helper, countInHandler(ring.getStacks(), Items.DIAMOND) == 1,
          "Expected diamond preserved");
      check(helper, countInHandler(ring.getStacks(), Items.GOLD_INGOT) == 0,
          "Expected gold ingot removed from handler");
      check(helper, countInPlayer(player, Items.GOLD_INGOT) == 0,
          "Unexpected gold ingot in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void shrinksOnTick(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      stacks.setStackInSlot(1, new ItemStack(Items.EMERALD));
      stacks.setStackInSlot(2, new ItemStack(Items.GOLD_INGOT));
      stacks.setStackInSlot(1, ItemStack.EMPTY);
      stacks.setStackInSlot(2, ItemStack.EMPTY);
      int lastOccupied = 0;
      int expectedSize = Math.max(2, lastOccupied + 2);
      check(helper, ring.getSlots() == 4,
          "Expected size unchanged before tick, got " + ring.getSlots());
      tick(player);
      check(helper, ring.getSlots() == expectedSize,
          "Expected size " + expectedSize + ", got " + ring.getSlots());
      ItemStack first = ring.getStacks().getStackInSlot(0);
      check(helper, first.getItem() == Items.DIAMOND && first.getCount() == 1,
          "Expected diamond at index 0, got " + first);
      check(helper, ring.getStacks().getStackInSlot(1).isEmpty(),
          "Expected empty index 1");
      check(helper, countInHandler(ring.getStacks(), Items.EMERALD) == 0
          && countInHandler(ring.getStacks(), Items.GOLD_INGOT) == 0,
          "Expected cleared items gone");
      check(helper, countInPlayer(player, Items.DIAMOND) == 0,
          "Unexpected diamond in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void attributesRemovedAfterGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler hands = getHandler(inventory, "hands");
      tick(player);
      double baseAttack = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      Item star = Items.NETHER_STAR;
      inventory.setEquippedCurio("hands", 2, new ItemStack(star));
      check(helper, hands.getStacks().getStackInSlot(2).getItem() == star,
          "Expected nether star at hands index 2");
      check(helper, hands.getSlots() >= 4,
          "Expected hands dynamic size, got " + hands.getSlots());
      tick(player);
      double equippedAttack = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      check(helper, Math.abs(equippedAttack - (baseAttack + 4.0)) < 1e-6,
          "Expected attack damage bonus after equip, base=" + baseAttack
              + " equipped=" + equippedAttack);
      hands.getStacks().setStackInSlot(2, ItemStack.EMPTY);
      tick(player);
      double unequippedAttack = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      check(helper, Math.abs(unequippedAttack - baseAttack) < 1e-6,
          "Expected attack damage bonus removed, base=" + baseAttack
              + " unequipped=" + unequippedAttack);
      check(helper, hands.getSlots() == 2 && countInHandler(hands.getStacks(), star) == 0,
          "Expected hands to be empty and shrunk to 2, got " + hands.getSlots());
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void consumedAfterGapDoesNotCrash(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      stacks.setStackInSlot(1, new ItemStack(Items.EMERALD));
      stacks.setStackInSlot(2, new ItemStack(Items.GOLD_INGOT));
      stacks.setStackInSlot(1, ItemStack.EMPTY);
      tick(player);
      ItemStack stack = ring.getStacks().getStackInSlot(2);
      stack.shrink(stack.getCount());
      tick(player);
      check(helper, ring.getSlots() == 2,
          "Expected ring to shrink to 2, got " + ring.getSlots());
      ItemStack first = ring.getStacks().getStackInSlot(0);
      check(helper, first.getItem() == Items.DIAMOND && first.getCount() == 1,
          "Expected diamond at index 0, got " + first);
      check(helper, ring.getStacks().getStackInSlot(1).isEmpty(),
          "Expected empty index 1");
      check(helper, countInHandler(ring.getStacks(), Items.GOLD_INGOT) == 0,
          "Expected gold ingot consumed");
      check(helper, countInPlayer(player, Items.GOLD_INGOT) == 0,
          "Unexpected gold ingot in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void loadInventoryWithGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));

      for (int i = 1; i < 5; i++) {
        stacks.setStackInSlot(i, new ItemStack(Items.GOLD_INGOT));
      }
      stacks.setStackInSlot(5, new ItemStack(Items.EMERALD));

      for (int i = 1; i < 5; i++) {
        stacks.setStackInSlot(i, ItemStack.EMPTY);
      }
      ListTag saved = inventory.saveInventory(true);
      tick(player);
      check(helper, ring.getSlots() == 2,
          "Expected ring shrunk to 2 after tick, got " + ring.getSlots());
      check(helper, countInHandler(ring.getStacks(), Items.DIAMOND) == 0
          && countInHandler(ring.getStacks(), Items.EMERALD) == 0,
          "Expected ring emptied by saveInventory");
      inventory.loadInventory(saved);
      stacks = ring.getStacks();
      check(helper, stacks.getSlots() > 5,
          "Expected at least 6 slots after load, got " + stacks.getSlots());
      ItemStack first = stacks.getStackInSlot(0);
      ItemStack sixth = stacks.getStackInSlot(5);
      check(helper, first.getItem() == Items.DIAMOND && first.getCount() == 1,
          "Expected diamond at 0 after load, got " + first);
      check(helper, sixth.getItem() == Items.EMERALD && sixth.getCount() == 1,
          "Expected emerald at 5 after load, got " + sixth);
      check(helper, countInHandler(stacks, Items.DIAMOND) == 1
          && countInHandler(stacks, Items.EMERALD) == 1,
          "Expected exactly one of each item after load");
      check(helper, countInPlayer(player, Items.DIAMOND) == 0
          && countInPlayer(player, Items.EMERALD) == 0,
          "Unexpected loaded items in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void loadInventoryOccupied(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      ListTag saved = inventory.saveInventory(true);
      stacks.setStackInSlot(0, new ItemStack(Items.EMERALD));
      inventory.loadInventory(saved);
      tick(player);
      ItemStack equipped = ring.getStacks().getStackInSlot(0);
      check(helper, equipped.getItem() == Items.EMERALD && equipped.getCount() == 1,
          "Expected emerald at ring 0, got " + equipped);
      check(helper, countInHandler(ring.getStacks(), Items.EMERALD) == 1
          && countInHandler(ring.getStacks(), Items.DIAMOND) == 0,
          "Expected only emerald in ring");
      check(helper, countInPlayer(player, Items.DIAMOND) == 1,
          "Expected loaded diamond in player inventory once, got "
              + countInPlayer(player, Items.DIAMOND));
      check(helper, countInPlayer(player, Items.EMERALD) == 0,
          "Expected no emerald in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void setEquippedBeyondSize(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      inventory.setEquippedCurio("ring", 6, new ItemStack(Items.DIAMOND));
      ItemStack stored = ring.getStacks().getStackInSlot(6);
      check(helper, stored.getItem() == Items.DIAMOND && stored.getCount() == 1,
          "Expected diamond stored at 6, got " + stored);
      check(helper, countInPlayer(player, Items.DIAMOND) == 0,
          "Unexpected diamond in player inventory");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void cosmeticsReturnedWhenShrinking(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      ResourceLocation modifierId =
          ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiTest.MODID, "ring_size_test");
      inventory.addTransientSlotModifier("ring", modifierId, 2,
          AttributeModifier.Operation.ADD_VALUE);
      IDynamicStackHandler cosmetics = ring.getCosmeticStacks();
      check(helper, cosmetics.getSlots() == 3,
          "Expected 3 slots with modifier, got " + cosmetics.getSlots());
      cosmetics.setStackInSlot(2, new ItemStack(Items.EMERALD));
      inventory.removeSlotModifier("ring", modifierId);
      ring.update();
      check(helper, ring.getSlots() == 1,
          "Expected ring shrunk to 1, got " + ring.getSlots());
      tick(player);
      check(helper, countInPlayer(player, Items.EMERALD) == 1,
          "Expected cosmetic emerald in player inventory once, got "
              + countInPlayer(player, Items.EMERALD));
      check(helper, countInHandler(ring.getCosmeticStacks(), Items.EMERALD) == 0,
          "Expected cosmetic removed from handler");
      check(helper, countInHandler(ring.getStacks(), Items.EMERALD) == 0,
          "Unexpected emerald in normal stacks");
    } finally {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      player.discard();
    }
    helper.succeed();
  }

  // Forge's item handler does not store its size, so every slot after the first one was dropped when
  // a player logged in again. This has nothing to do with the dynamic slots.
  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void savedSlotsSurviveRelog(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      ring.grow(1);
      check(helper, ring.getSlots() >= 2, "Expected at least 2 rings, got " + ring.getSlots());
      ring.getStacks().setStackInSlot(0, new ItemStack(Items.DIAMOND));
      ring.getStacks().setStackInSlot(1, new ItemStack(Items.EMERALD));
      Tag saved = inventory.writeTag();
      ring.getStacks().setStackInSlot(0, ItemStack.EMPTY);
      ring.getStacks().setStackInSlot(1, ItemStack.EMPTY);
      inventory.readTag(saved);
      inventory = getInventory(player);
      inventory.handleInvalidStacks();
      IDynamicStackHandler stacks = getRing(inventory).getStacks();
      int diamonds = countInHandler(stacks, Items.DIAMOND) + countInPlayer(player, Items.DIAMOND);
      int emeralds = countInHandler(stacks, Items.EMERALD) + countInPlayer(player, Items.EMERALD);
      check(helper, diamonds == 1, "Expected the first ring once after relog, got " + diamonds);
      check(helper, emeralds == 1, "Expected the second ring once after relog, got " + emeralds);
    } finally {
      player.discard();
    }
    helper.succeed();
  }

  // Same as above with the data written by the versions that did not store the size.
  @GameTest(template = "regalia_slots_api:empty", timeoutTicks = 100)
  public static void oldSavedSlotsSurviveRelog(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      ICuriosItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      ring.grow(1);
      check(helper, ring.getSlots() >= 2, "Expected at least 2 rings, got " + ring.getSlots());
      ring.getStacks().setStackInSlot(0, new ItemStack(Items.DIAMOND));
      ring.getStacks().setStackInSlot(1, new ItemStack(Items.EMERALD));
      Tag saved = inventory.writeTag();
      ListTag savedSlots = ((CompoundTag) saved).getList("Curios", Tag.TAG_COMPOUND);
      check(helper, !savedSlots.isEmpty(), "Expected saved slots");

      for (int i = 0; i < savedSlots.size(); i++) {
        CompoundTag data = savedSlots.getCompound(i).getCompound("StacksHandler");
        data.getCompound("Stacks").remove("Size");
        data.getCompound("Cosmetics").remove("Size");
      }
      ring.getStacks().setStackInSlot(0, ItemStack.EMPTY);
      ring.getStacks().setStackInSlot(1, ItemStack.EMPTY);
      inventory.readTag(saved);
      inventory = getInventory(player);
      inventory.handleInvalidStacks();
      IDynamicStackHandler stacks = getRing(inventory).getStacks();
      int diamonds = countInHandler(stacks, Items.DIAMOND) + countInPlayer(player, Items.DIAMOND);
      int emeralds = countInHandler(stacks, Items.EMERALD) + countInPlayer(player, Items.EMERALD);
      check(helper, diamonds == 1, "Expected the first ring once after relog, got " + diamonds);
      check(helper, emeralds == 1, "Expected the second ring once after relog, got " + emeralds);
    } finally {
      player.discard();
    }
    helper.succeed();
  }
}
