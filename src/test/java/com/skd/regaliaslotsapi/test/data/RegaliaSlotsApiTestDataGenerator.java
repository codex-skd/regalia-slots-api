/*
 * Copyright (c) 2018-2020 C4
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
 */

package com.skd.regaliaslotsapi.test.data;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import com.skd.regaliaslotsapi.test.RegaliaSlotsApiTest;

/**
 * Fabric data generation entry point of the test mod (replaces the NeoForge {@code GatherDataEvent}
 * listener of {@code RegaliaSlotsApiTest}).
 */
public class RegaliaSlotsApiTestDataGenerator implements DataGeneratorEntrypoint {

  @Override
  public void buildReloadableRegistry(RegistrySetBuilder registryBuilder) {
    registryBuilder.add(Registries.ADVANCEMENT, context -> new RegaliaSlotsApiGenerator(context).generate());
  }

  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    FabricDataGenerator.Pack pack = generator.createPack();
    pack.addProvider((output, registries) ->
        new RegaliaSlotsApiTestProvider(RegaliaSlotsApiTest.MODID, output, registries));
  }
}
