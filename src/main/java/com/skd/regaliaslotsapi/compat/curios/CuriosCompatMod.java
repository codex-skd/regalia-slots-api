package com.skd.regaliaslotsapi.compat.curios;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosCapability;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.common.capability.CurioInventoryCapability;
import com.skd.regaliaslotsapi.common.capability.ItemizedCurioCapability;
import com.skd.regaliaslotsapi.common.capability.RegaliaInventoryProvider;
import com.skd.regaliaslotsapi.mixin.RegaliaSlotsApiImplMixinHooks;

/**
 * Second logical mod declared in this same jar under modId "curios", so that
 * {@code ModList.get().isLoaded("curios")} returns true for third-party mods that only check for
 * the real Curios mod id (e.g. Sophisticated Backpacks).
 * <p>
 * This class owns the runtime wiring for the {@code curios:inventory} and {@code curios:item}
 * capabilities, both backed live by Regalia's own data via {@link CurioInventoryCapability} and
 * {@link ItemizedCurioCapability} - nothing is duplicated or resynced between the two mod ids.
 * <p>
 * The capability objects themselves are the verbatim ones declared by {@link CuriosCapability}
 * (the copied Curios API), so third-party mods compiled against real Curios resolve the exact
 * same {@code Capability} instances. We only attach the providers, wrapping Regalia's
 * implementations in the {@code Shim*} adapters so the returned objects implement the
 * {@code top.theillusivec4.curios.*} interfaces those mods expect. Declaring our own capability
 * objects for the same ids would clash with {@code CuriosCapability}'s at registration time.
 * <p>
 * Known limitation: if the real Curios mod is ever installed alongside this one, Forge will fail
 * to load with a duplicate mod id "curios" error. This is intentional - Curios and this
 * compatibility layer are mutually exclusive.
 */
@Mod("curios")
public class CuriosCompatMod {

  public CuriosCompatMod(FMLJavaModLoadingContext context) {
    IEventBus eventBus = context.getModEventBus();
    eventBus.addListener(this::registerCaps);
    MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, this::attachEntityCapabilities);
    MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class,
        this::attachItemCapabilities);
  }

  private void registerCaps(RegisterCapabilitiesEvent evt) {
    evt.register(top.theillusivec4.curios.api.type.capability.ICuriosItemHandler.class);
    evt.register(top.theillusivec4.curios.api.type.capability.ICurio.class);
  }

  /**
   * Attaches the {@code curios:inventory} and {@code curios:item_handler} views over the same
   * inventory that the Regalia capability provider owns for the entity.
   */
  private void attachEntityCapabilities(AttachCapabilitiesEvent<Entity> evt) {

    if (evt.getObject() instanceof LivingEntity livingEntity) {
      CuriosInventoryProvider provider = new CuriosInventoryProvider(livingEntity);
      evt.addCapability(CuriosCapability.ID_INVENTORY, provider);
      evt.addListener(provider::invalidate);
    }
  }

  /**
   * Attaches the {@code curios:item} capability to item stacks, wrapping Regalia's item capability
   * in the Curios shim type.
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
      evt.addCapability(CuriosCapability.ID_ITEM,
          new CuriosItemProvider(new ShimCurio(new ItemizedCurioCapability(curioItem, stack))));
    }
  }

  private static final class CuriosInventoryProvider implements ICapabilityProvider {

    private final LivingEntity livingEntity;
    private final LazyOptional<top.theillusivec4.curios.api.type.capability.ICuriosItemHandler>
        inventory;
    private final LazyOptional<IItemHandler> itemHandler;

    private CuriosInventoryProvider(LivingEntity livingEntity) {
      this.livingEntity = livingEntity;
      this.inventory = LazyOptional.of(
          () -> new ShimCuriosItemHandler(new CurioInventoryCapability(livingEntity)));
      this.itemHandler =
          LazyOptional.of(() -> new CurioInventoryCapability(livingEntity).getEquippedCurios());
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap,
                                             @Nullable Direction side) {

      // Only answer the Curios capabilities: getInventory below queries Regalia's own capability,
      // and answering it here would recurse forever through the capability dispatcher.
      if (cap != CuriosCapability.INVENTORY && cap != CuriosCapability.ITEM_HANDLER) {
        return LazyOptional.empty();
      }

      if (this.livingEntity.level() == null
          || RegaliaSlotsApi.getEntitySlots(this.livingEntity).isEmpty()) {
        return LazyOptional.empty();
      }

      // Keep the shared inventory in sync with any NBT deserialized since the views were built.
      RegaliaInventoryProvider.getInventory(this.livingEntity);

      if (cap == CuriosCapability.INVENTORY) {
        return this.inventory.cast();
      }

      if (cap == CuriosCapability.ITEM_HANDLER) {
        return this.itemHandler.cast();
      }
      return LazyOptional.empty();
    }

    private void invalidate() {
      this.inventory.invalidate();
      this.itemHandler.invalidate();
    }
  }

  private static final class CuriosItemProvider implements ICapabilityProvider {

    private final LazyOptional<top.theillusivec4.curios.api.type.capability.ICurio> curio;

    private CuriosItemProvider(top.theillusivec4.curios.api.type.capability.ICurio curio) {
      this.curio = LazyOptional.of(() -> curio);
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap,
                                             @Nullable Direction side) {

      if (cap == CuriosCapability.ITEM) {
        return this.curio.cast();
      }
      return LazyOptional.empty();
    }
  }
}
