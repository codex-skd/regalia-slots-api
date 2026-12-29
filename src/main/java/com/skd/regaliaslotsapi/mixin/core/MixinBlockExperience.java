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

package com.skd.regaliaslotsapi.mixin.core;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiCommonEvents;

@Mixin(Block.class)
public abstract class MixinBlockExperience {

  @ModifyVariable(method = "tryDropExperience", at = @At(value = "STORE"), ordinal = 0)
  private int regaliaslotsapi$onBreakBlock(int value, ServerLevel level, BlockPos pos,
                                           ItemStack tool, IntProvider experience) {
    return RegaliaSlotsApiCommonEvents.INSTANCE.onBreakBlock(
        level, tool, value, RegaliaSlotsApiCommonEvents.BLOCK_BREAKER.get());
  }
}
