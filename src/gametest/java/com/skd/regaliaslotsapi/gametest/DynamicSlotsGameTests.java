package com.skd.regaliaslotsapi.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import com.skd.regaliaslotsapi.api.CurioAttributeModifiers;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.IRegaliaSlotsApiItemHandler;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.common.capability.ItemCapabilityProvider;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotResources;
import com.skd.regaliaslotsapi.common.inventory.CurioSlot;
import com.skd.regaliaslotsapi.common.inventory.CurioStacksHandler;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiMenu;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiConfig;

@Mod(DynamicSlotsGameTests.MODID)
public final class DynamicSlotsGameTests {

  public static final String MODID = "regalia_slots_api_gametest";

  public DynamicSlotsGameTests(FMLJavaModLoadingContext context) {
    RegisterEvent.getBus(context.getModBusGroup())
        .addListener(DynamicSlotsGameTests::registerTestFunctions);
    AttachCapabilitiesEvent.ItemStacks.BUS.addListener(DynamicSlotsGameTests::attachCapabilities);
  }

  private static void attachCapabilities(AttachCapabilitiesEvent.ItemStacks event) {
    ItemStack stack = event.getObject();

    if (stack.getItem() == Items.NETHER_STAR) {
      event.addCapability(RegaliaSlotsApiCapability.ID_ITEM,
          new ItemCapabilityProvider<>(RegaliaSlotsApiCapability.ITEM, new ICurio() {

            @Override
            public ItemStack getStack() {
              return stack;
            }

            @Override
            public CurioAttributeModifiers getDefaultCurioAttributeModifiers() {
              return CurioAttributeModifiers.builder()
                  .addModifier(Attributes.ATTACK_DAMAGE,
                      new AttributeModifier(
                          Identifier.fromNamespaceAndPath(MODID, "attack_bonus"), 4,
                          AttributeModifier.Operation.ADD_VALUE))
                  .build();
            }
          }));
    }
  }

  public static void registerTestFunctions(RegisterEvent event) {
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_pickup_after_gap"),
        () -> DynamicSlotsGameTests::pickupAfterGap);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_menu_pickup_after_gap"),
        () -> DynamicSlotsGameTests::menuPickupAfterGap);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_shrinks_on_tick"),
        () -> DynamicSlotsGameTests::shrinksOnTick);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_attributes_removed_after_gap"),
        () -> DynamicSlotsGameTests::attributesRemovedAfterGap);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_consumed_after_gap_does_not_crash"),
        () -> DynamicSlotsGameTests::consumedAfterGapDoesNotCrash);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_load_inventory_with_gap"),
        () -> DynamicSlotsGameTests::loadInventoryWithGap);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_load_inventory_occupied"),
        () -> DynamicSlotsGameTests::loadInventoryOccupied);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_set_equipped_beyond_size"),
        () -> DynamicSlotsGameTests::setEquippedBeyondSize);
    event.register(Registries.TEST_FUNCTION,
        Identifier.fromNamespaceAndPath("regalia_slots_api", "dynamic_slots_cosmetics_returned_when_shrinking"),
        () -> DynamicSlotsGameTests::cosmeticsReturnedWhenShrinking);
  }

  // A mock player drops outgoing packets, so other mods in the run directory cannot break the tests.
  private static ServerPlayer createPlayer(GameTestHelper helper) {
    // On a non-dedicated server the tick handler waits for the client slot data, which no client
    // ever receives here.
    RegaliaSlotsApiSlotResources.CLIENT.setSlots(RegaliaSlotsApiSlotResources.SERVER.getSlots());
    RegaliaSlotsApiSlotResources.CLIENT.setAllEntitySlots(
        RegaliaSlotsApiSlotResources.SERVER.getAllEntitySlots());
    return helper.makeMockServerPlayerInLevel();
  }

  private static void cleanup(GameTestHelper helper, ServerPlayer player) {
    RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
    helper.getLevel().getServer().getPlayerList().remove(player);
  }

  private static IRegaliaSlotsApiItemHandler getInventory(ServerPlayer player) {
    IRegaliaSlotsApiItemHandler inventory =
        RegaliaSlotsApi.getRegaliaSlotsApiInventory(player).orElseThrow();
    inventory.loadDatapacks();
    return inventory;
  }

  private static CurioStacksHandler getRing(IRegaliaSlotsApiItemHandler inventory) {
    return getHandler(inventory, "ring");
  }

  private static CurioStacksHandler getHandler(IRegaliaSlotsApiItemHandler inventory,
                                               String identifier) {
    return (CurioStacksHandler) inventory.getStacksHandler(identifier).orElseThrow();
  }

  private static void tick(ServerPlayer player) {
    LivingEvent.LivingTickEvent.BUS.post(new LivingEvent.LivingTickEvent(player));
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

  private static void pickupAfterGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      stacks.setStackInSlot(1, new ItemStack(Items.EMERALD));
      stacks.setStackInSlot(2, new ItemStack(Items.GOLD_INGOT));
      stacks.setStackInSlot(1, ItemStack.EMPTY);
      check(helper, ring.getSlots() == 4, "Expected 4 ring slots, got " + ring.getSlots());
      CurioSlot slot = new CurioSlot(player, stacks, 2, "ring", 0, 0,
          ring.getRenders(), ring.getActiveStates(), ring.canToggleRendering(), false);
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
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void menuPickupAfterGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      IDynamicStackHandler stacks = ring.getStacks();
      stacks.setStackInSlot(0, new ItemStack(Items.DIAMOND));
      stacks.setStackInSlot(1, new ItemStack(Items.EMERALD));
      stacks.setStackInSlot(2, new ItemStack(Items.GOLD_INGOT));
      stacks.setStackInSlot(1, ItemStack.EMPTY);
      RegaliaSlotsApiMenu menu = new RegaliaSlotsApiMenu(0, player.getInventory());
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
      menu.clicked(slotIndex, 0, ContainerInput.PICKUP, player);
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
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void shrinksOnTick(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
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
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void attributesRemovedAfterGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
      CurioStacksHandler hands = getHandler(inventory, "hands");
      tick(player);
      double baseAttack = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      Item knuckles = Items.NETHER_STAR;
      inventory.setEquippedCurio("hands", 2, new ItemStack(knuckles));
      check(helper, hands.getStacks().getStackInSlot(2).getItem() == knuckles,
          "Expected knuckles at hands index 2");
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
      check(helper, hands.getSlots() == 2 && countInHandler(hands.getStacks(), knuckles) == 0,
          "Expected hands to be empty and shrunk to 2, got " + hands.getSlots());
    } finally {
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void consumedAfterGapDoesNotCrash(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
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
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void loadInventoryWithGap(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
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
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void loadInventoryOccupied(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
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
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void setEquippedBeyondSize(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(true);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      tick(player);
      inventory.setEquippedCurio("ring", 6, new ItemStack(Items.DIAMOND));
      ItemStack stored = ring.getStacks().getStackInSlot(6);
      check(helper, stored.getItem() == Items.DIAMOND && stored.getCount() == 1,
          "Expected diamond stored at 6, got " + stored);
      check(helper, countInPlayer(player, Items.DIAMOND) == 0,
          "Unexpected diamond in player inventory");
    } finally {
      cleanup(helper, player);
    }
    helper.succeed();
  }

  private static void cosmeticsReturnedWhenShrinking(GameTestHelper helper) {
    ServerPlayer player = createPlayer(helper);
    try {
      RegaliaSlotsApiConfig.SERVER.dynamicSlots.set(false);
      IRegaliaSlotsApiItemHandler inventory = getInventory(player);
      CurioStacksHandler ring = getRing(inventory);
      Identifier modifierId =
          Identifier.fromNamespaceAndPath(MODID, "ring_size_test");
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
      cleanup(helper, player);
    }
    helper.succeed();
  }
}
