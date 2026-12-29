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

package com.skd.regaliaslotsapi.common.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import javax.annotation.Nonnull;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.extensions.ICurioSlotExtension;
import com.skd.regaliaslotsapi.api.type.ICurioSlot;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.mixin.core.AccessorEntity;

public class CurioSlot extends ResourceHandlerSlot implements ICurioSlot {

  public static UnaryOperator<Identifier> iconResolver = UnaryOperator.identity();

  private final String identifier;
  private final Player player;
  private final ICurioSlotExtension extension;

  private final NonNullList<Boolean> renderStatuses;
  private final boolean canToggleRender;
  private List<Boolean> activeStatuses;
  private boolean isCosmetic;

  public CurioSlot(
      Player player,
      IDynamicStackHandler handler,
      int index,
      String identifier,
      int xPosition,
      int yPosition,
      NonNullList<Boolean> renders,
      List<Boolean> actives,
      boolean canToggleRender,
      boolean isCosmetic) {
    super(handler,
        (index1, resource, amount) -> handler.setStackInSlot(index1, resource.toStack(amount)),
        index, xPosition, yPosition);
    this.identifier = identifier;
    this.renderStatuses = renders;
    this.activeStatuses = actives;
    this.player = player;
    this.canToggleRender = canToggleRender;
    ISlotType slotType = ISlotType.get(identifier);

    if (slotType != null) {
      this.setBackground(slotType.getIcon());
    }
    this.extension = ICurioSlotExtension.from(identifier);
    this.isCosmetic = isCosmetic;
  }

  @Override
  public Identifier getNoItemIcon() {
    Identifier icon = super.getNoItemIcon();
    return icon == null ? null : iconResolver.apply(icon);
  }

  @Deprecated(forRemoval = true)
  public String getIdentifier() {
    return this.identifier;
  }

  public boolean canToggleRender() {
    return this.canToggleRender;
  }

  public boolean isActiveState() {
    return this.activeStatuses.size() > this.getSlotIndex() && this.activeStatuses.get(
        this.getSlotIndex());
  }

  public boolean isCosmetic() {
    return this.isCosmetic;
  }

  public ICurioSlotExtension getSlotExtension() {
    return this.extension;
  }

  public SlotContext getSlotContext() {
    return new SlotContext(identifier, player, index, isCosmetic,
        isCosmetic || this.getRenderStatus());
  }

  public boolean getRenderStatus() {

    if (!this.canToggleRender) {
      return true;
    }
    return this.renderStatuses.size() > this.getSlotIndex()
        && this.renderStatuses.get(this.getSlotIndex());
  }

  public List<Component> getSlotTooltip() {
    List<Component> tooltip = new ArrayList<>();
    List<Component> oldTooltipCall = this.extension.getSlotTooltip(
        this.getSlotContext(),
        ClientTooltipFlag.of(Minecraft.getInstance().options.advancedItemTooltips
            ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL));

    if (!oldTooltipCall.isEmpty()) {
      return oldTooltipCall;
    }
    tooltip.add(
        Component.translatableWithFallback("curios.identifier." + this.identifier,
            this.identifier.substring(0, 1).toUpperCase(Locale.ROOT)
                + this.identifier.substring(1).toLowerCase(Locale.ROOT)));

    if (this.isCosmetic) {
      tooltip.add(Component.translatable("curios.cosmetic").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    if (!this.isActiveState()) {
      tooltip.add(Component.translatable("curios.tooltip.inactive").withStyle(ChatFormatting.RED));
    }
    tooltip = this.extension.getSlotTooltip(
        this.getSlotContext(),
        tooltip,
        ClientTooltipFlag.of(Minecraft.getInstance().options.advancedItemTooltips
            ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL));
    return tooltip;
  }

  @Override
  public void setStackCopy(@Nonnull ItemStack stack) {
    ItemStack current = this.getItem();
    boolean flag = current.isEmpty() && stack.isEmpty();
    super.setStackCopy(stack);

    if (!flag
        && !ItemStack.matches(current, stack)
        && !((AccessorEntity) this.player).getFirstTick()
        && this.isActiveState()) {
      RegaliaSlotsApi.getCurio(stack).ifPresent(curio -> curio.onEquipFromUse(this.getSlotContext()));
    }
  }

  @Override
  public boolean allowModification(@Nonnull Player pPlayer) {
    return true;
  }

  @Override
  public String getId() {
    return this.identifier;
  }
}
