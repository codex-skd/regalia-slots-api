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

package com.skd.regaliaslotsapi.service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Early dependency locator that relaxes third-party mod version ranges on the emulated
 * {@code curios} mod id. This jar declares {@code curios} at a fixed version, so ranges such as
 * {@code [15.0.0,16)} would otherwise fail NeoForge's dependency verification; replacing them
 * with an unbounded range lets those mods load against the bundled compatibility layer.
 */
public class CuriosVersionRangeRelaxer implements IDependencyLocator {

  private static final Logger LOG = LoggerFactory.getLogger("RegaliaSlotsApi/CuriosVersionRangeRelaxer");
  private static final String MOD_ID = "regalia_slots_api";
  private static final String CURIOS_ID = "curios";
  private static final VersionRange UNBOUNDED_RANGE = createUnboundedRange();

  private static VersionRange createUnboundedRange() {
    try {
      return VersionRange.createFromVersionSpec("[0,)");
    } catch (Exception e) {
      throw new IllegalStateException("Failed to create unbounded version range", e);
    }
  }

  @Override
  public int getPriority() {
    return LOWEST_SYSTEM_PRIORITY;
  }

  @Override
  public void scanMods(List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
    try {
      relaxRanges(loadedMods, pipeline);
    } catch (Throwable t) {
      LOG.warn("Regalia Slots API failed to relax curios dependency ranges; the normal version check stays in place.", t);
    }
  }

  private void relaxRanges(List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
    List<IModFile> modFiles = collectModFiles(loadedMods, pipeline);

    IModFile providerFile = null;
    IModInfo curiosInfo = null;
    for (IModFile modFile : modFiles) {
      List<IModInfo> modInfos;
      try {
        modInfos = modFile.getModInfos();
      } catch (Throwable t) {
        LOG.warn("Regalia Slots API could not inspect a mod file for curios ranges; the normal version check stays in place for it.", t);
        continue;
      }
      if (modInfos == null || modInfos.isEmpty()) {
        continue;
      }
      boolean declaresRegalia = false;
      boolean declaresCurios = false;
      IModInfo curiosInFile = null;
      for (IModInfo info : modInfos) {
        String id = info.getModId();
        if (MOD_ID.equals(id)) {
          declaresRegalia = true;
        } else if (CURIOS_ID.equals(id)) {
          declaresCurios = true;
          curiosInFile = info;
        }
      }
      if (declaresCurios) {
        if (!declaresRegalia) {
          LOG.info("Curios is provided by another mod; not relaxing curios version ranges.");
          return;
        }
        providerFile = modFile;
        curiosInfo = curiosInFile;
      }
    }

    if (providerFile == null || curiosInfo == null) {
      return;
    }

    String emulatedVersion = String.valueOf(curiosInfo.getVersion());
    DefaultArtifactVersion emulatedArtifactVersion;
    try {
      emulatedArtifactVersion = new DefaultArtifactVersion(emulatedVersion);
    } catch (Throwable t) {
      LOG.warn("Regalia Slots API could not parse its emulated Curios version '{}'; the normal version check stays in place.", emulatedVersion, t);
      return;
    }

    for (IModFile modFile : modFiles) {
      if (modFile == providerFile) {
        continue;
      }
      List<IModInfo> modInfos;
      try {
        modInfos = modFile.getModInfos();
      } catch (Throwable t) {
        LOG.warn("Regalia Slots API could not inspect a mod file for curios ranges; the normal version check stays in place for it.", t);
        continue;
      }
      if (modInfos == null) {
        continue;
      }
      for (IModInfo modInfo : modInfos) {
        String modId = modInfo.getModId();
        if (MOD_ID.equals(modId) || CURIOS_ID.equals(modId)) {
          continue;
        }
        List<? extends IModInfo.ModVersion> dependencies;
        try {
          dependencies = modInfo.getDependencies();
        } catch (Throwable t) {
          LOG.warn("Regalia Slots API could not inspect dependencies of mod '{}'; the normal version check stays in place for that mod.", modId, t);
          continue;
        }
        if (dependencies == null) {
          continue;
        }
        for (IModInfo.ModVersion dependency : new ArrayList<>(dependencies)) {
          relaxDependency(dependency, modId, emulatedArtifactVersion, emulatedVersion);
        }
      }
    }
  }

  private void relaxDependency(IModInfo.ModVersion dependency, String modId, DefaultArtifactVersion emulatedVersion, String emulatedVersionString) {
    try {
      if (dependency == null || !CURIOS_ID.equals(dependency.getModId())) {
        return;
      }
      String type = String.valueOf(dependency.getType());
      if (!"REQUIRED".equals(type) && !"OPTIONAL".equals(type)) {
        return;
      }
      VersionRange originalRange = dependency.getVersionRange();
      if (originalRange == null || originalRange.containsVersion(emulatedVersion)) {
        return;
      }
      Field rangeField = dependency.getClass().getDeclaredField("versionRange");
      rangeField.setAccessible(true);
      rangeField.set(dependency, UNBOUNDED_RANGE);
      VersionRange resultingRange = dependency.getVersionRange();
      if (resultingRange == null || !UNBOUNDED_RANGE.toString().equals(resultingRange.toString())) {
        LOG.warn("Regalia Slots API could not verify the relaxed curios version range for mod '{}'; the normal version check stays in place for that mod.", modId);
        return;
      }
      LOG.info("Regalia Slots API relaxed curios version range for mod '{}' from {} to [0,) (emulated Curios version {})", modId, originalRange, emulatedVersionString);
    } catch (Exception | LinkageError e) {
      LOG.warn("Regalia Slots API failed to relax curios dependency version range for mod '{}'; the normal version check stays in place for that mod.", modId, e);
    }
  }

  private List<IModFile> collectModFiles(List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
    Set<IModFile> files = new LinkedHashSet<>();
    try {
      Field loadedFilesField = pipeline.getClass().getDeclaredField("loadedFiles");
      loadedFilesField.setAccessible(true);
      Object value = loadedFilesField.get(pipeline);
      if (value instanceof Collection<?> collection) {
        for (Object element : collection) {
          if (element instanceof IModFile modFile) {
            files.add(modFile);
          }
        }
      } else if (value instanceof IModFile[] array) {
        for (IModFile modFile : array) {
          if (modFile != null) {
            files.add(modFile);
          }
        }
      }
    } catch (Throwable t) {
      LOG.warn("Regalia Slots API could not read the live loaded mod files list; falling back to the initial mod file snapshot.", t);
      files.clear();
    }
    if (loadedMods != null) {
      files.addAll(loadedMods);
    }
    return new ArrayList<>(files);
  }
}
