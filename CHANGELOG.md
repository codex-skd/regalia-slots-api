# Regalia Slots API (1.21.1) — Changelog
## [Unreleased]

## [1.0.9] - 2026-12-29

### Fixed

- **Objetos perdidos al volver a entrar**: solo se conservaba la primera ranura de cada tipo, con los slots dinámicos activados o no, porque el guardado no incluía el tamaño. Ahora se guarda y se restaura. Los datos de versiones anteriores se siguen leyendo.
- **Objetos perdidos con los slots dinámicos**: al sacar un objeto con la ranura anterior vacía, la lista encogía a mitad de la retirada y el objeto desaparecía. Ahora encoge al final del tick.
- **Objetos perdidos al restaurar un inventario** (por ejemplo, mods de tumbas): lo que no cabe o tiene la ranura ocupada ya no se descarta.
- **Cosméticos perdidos al quitar ranuras**: ahora se devuelven al jugador.
- **Textos que faltaban**: nombre de la ranura de los pies y textos de la pantalla de configuración en todos los idiomas incluidos.

## [1.0.8] - 2026-12-22

### Added

- **Ranuras dinamicas (`dynamicSlots`)**: nueva opcion de config de **servidor** (`regalia_slots_api-server.toml`), `false` por defecto. Con ella activa, cada tipo de ranura calcula su tamano solo a partir de lo ocupado, ignorando el tamano configurado en `slots` y los modificadores de tamano: minimo 2 ranuras y siempre una libre despues de la ultima ocupada.
- **`dynamicSlotsMax`**: tope de ranuras por tipo con `dynamicSlots` activo (por defecto 48, rango 2-48). Nunca elimina una ranura ocupada.
- **Sin perdida de objetos**: el tamano dinamico se calcula desde el contenido guardado al cargar al jugador, antes de aplicar el tamano de la config. El redimensionado dinamico nunca recorta una ranura ocupada. Con `dynamicSlots = false` el comportamiento es el de siempre.
- Portado desde NeoForge 26.1.2 (0.0.0-beta.5).

## [1.0.7] - 2026-11-22 — Forge

### Changed

- **Traducciones**: los 18 idiomas quedan completos (48 claves, igual que `en_us`): nuevo `es_mx` y `hu_hu`; completados los huecos de `es_es`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `ru_ru`, `pl_pl`, `ja_jp`, `ko_kr`, `zh_cn`, `zh_tw`, `lzh`, `tok`, `tr_tr`, `uk_ua` y `vi_vn`; corregidos marcadores (`%s`/`%d`) en orden incorrecto (`zh_cn`, `zh_tw`, `ja_jp`, `ko_kr`, `tr_tr`) y la marca en las claves de nombre; retiradas 6 claves obsoletas de `de_de`; revisado el texto de `es_es`.

## [1.0.6] - 2026-11-20

### Fixed

- **Puente `ICurioItem` de Curios.** `CuriosApi.registerCurio(item, curioItem)` hacia un cast entre
  el `ICurioItem` de Curios y el de Regalia, dos interfaces sin relacion, y fallaba con
  `ClassCastException` en cuanto un mod registraba un curio por la API de Curios. Ademas, los items
  cuya clase implementa el `ICurioItem` de Curios no se detectaban y se equipaban sin su
  comportamiento (equipar/desequipar, atributos, tooltips, reglas de drop...). Nueva clase
  `CuriosCurioItemAdapter` que envuelve el `ICurioItem` de Curios y convierte `SlotContext`,
  `SoundInfo` y `DropRule`; se usa en el mixin de `registerCurio` y en los proveedores de las
  capacidades de item de Regalia y de `curios`. Compila y arranca; en Forge 1.21.1 no existe ningun mod de terceros con el
  `ICurioItem` de Curios con el que probarlo en juego.
- **Cuelgue al entrar a un mundo.** El proveedor de la capacidad de inventario de `curios`
  consultaba el inventario de Regalia ante cualquier capacidad que se le pidiera, y la consulta de
  la capacidad de Regalia volvia a pasar por el, en un bucle infinito (`StackOverflowError` al
  conectarse el jugador). Ahora solo responde a sus dos capacidades de Curios. Probado en juego.

## [1.0.5] - 2026-11-16 — Forge

### Added

- **Primera build para Forge** (Minecraft 1.21.1, Forge 52.1.16). Mismas ranuras, misma API pública y mismo formato de datos y de red que la build de NeoForge 1.0.5.
- **Capa de compatibilidad con Curios incluida**: los mods que buscan el Curios real reconocen las ranuras de Regalia, igual que en NeoForge.

### Changed

- **Attachments, capabilities, eventos, registros, red y config** pasan a las APIs de Forge (capabilities de Forge, canal de red de Forge, `ForgeConfigSpec`, `mods.toml`).
- **`pack.mcmeta`**: `pack_format` 10 → 34 (el de 1.21.1).

### Fixed

- **Cierre al arrancar**: `IItemHandler` ya no se registra en `RegisterCapabilitiesEvent`; Forge ya la registra y registrarla otra vez cerraba el juego.

### Removed

- **Migración desde el Curios real** (`LegacyCurioMigration`) e integraciones EMI/JEI/REI: excluidas del build de Forge, no borradas del repositorio. El Curios real nunca existió para Forge 1.21.1, así que no hay mundos que migrar.
- **Filtro de modificadores ocultos en tooltips**: dependía de un evento exclusivo de NeoForge; en Forge se muestran todos los modificadores.

Branch `minecraft/1.21.1/forge-52.1.16/production`, port de `minecraft/1.21.1/neoforge-21.1.259/production`.

## [1.0.5] - 2026-10-30 — herencia de NeoForge

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.0.4] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.0.3] - 2026-10-21

### Changed

- NeoForge bumped 21.1.249 -> 21.1.259. New branch `minecraft/1.21.1/neoforge-21.1.259/production`.
  No API changes.

### Fixed

- **CI**: `PUBLIC_OPTIONAL` vuelve a `"LICENSE NOTICE libs/ COPYING COPYING.LESSER"`. La allowlist
  anterior contenia `wiki/ mkdocs.yml .github/`, que podia publicar la wiki privada y los workflows
  del repositorio en el snapshot publico.
- **El snapshot publico no llevaba ningun texto de licencia.** `PUBLIC_OPTIONAL` incluia `LICENSE`,
  que este repositorio no tiene, pero **no** incluia `COPYING.LESSER`, que si. El resultado era
  codigo fuente con LGPL-3.0 declarado en `gradle.properties` y en el README, publicado sin el
  texto de la licencia. Para una obra LGPL-3.0 eso es incompleto: ahora ambos ficheros se publican.

### Aviso para instalaciones existentes — tu config puede estar obsoleto

**Si ya tenias este mod instalado antes de la 1.0.0 / 0.0.0-beta.1, comprueba tu config.**

La lista `slots` con los 11 presets (`back`, `belt`, `body`, `bracelet`, `charm`, `curio`, `feet`,
`hands`, `head`, `necklace`, `ring`) se anadio como **arreglo**, no como caracteristica de la
version. Motivo: ni Curios ni Regalia conceden ninguna ranura por su cuenta — cada mod tiene que
pedirla en su `data/<namespace>/curios/entities/*.json` — y algunos mods (Reliquary 2.0.92.1568
entre ellos) etiquetan sus items para una ranura, `curios:charm`, **sin declarar** ese
`entities.json`. Esos items se quedaban sin sitio.

El arreglo fue poner los 11 presets por defecto en `RegaliaSlotsApiConfig.Common.slots`, de modo que
cualquier item etiquetado con `curios:<slot>` tenga ranura aunque su mod no la pida.

**El problema:** NeoForge no sobreescribe un fichero de config ya existente. Si tu
`config/regalia_slots_api-common.toml` se genero antes del arreglo, **sigue con la lista vacia** y
no recibiras el cambio. No hay aviso en juego ni en el log: simplemente seguiras sin ver ranuras.

**Como resolverlo:** borra `config/regalia_slots_api-common.toml` y deja que se regenere, o edita a
mano el valor `gui.regalia_slots_api.config.slots` y pon las 11 entradas. Mientras no lo hagas, el
sintoma es "items que deberian ir a una ranura no aparecen en ninguna".

### Added

- **`COPYING`**: el repositorio tenia `COPYING.LESSER` pero no el `COPYING` (GPL-3.0). LGPL-3.0 es
  el GPL-3.0 mas las permisos adicionales de `COPYING.LESSER`, asi que **ambos** son obligatorios.
  Descargado del canonico del FSF, sin modificar.
- **README**: documenta los dos ficheros de licencia en lugar de enlazar solo a uno.

## [1.0.2] - 2026-09-29

### Fixed

- **Epic Fight failed to load its Curios compatibility with this mod installed**
  (`NoClassDefFoundError: top/theillusivec4/curios/client/render/CuriosLayer` while dispatching
  `EntityRenderersEvent.AddLayers`, after which the game dropped all selected resource packs).
  Because this mod declares the `curios` mod id, Epic Fight enables its Curios module, which
  references Curios' internal render layer class (not part of the public API) and looks it up by
  class on the player renderer to replace it with its animated version. Fix: new binary-compat
  shim `top.theillusivec4.curios.client.render.CuriosLayer` (a plain subclass of
  `RegaliaSlotsApiLayer`), and the player renderer layer is now registered as that class so Epic
  Fight finds and patches it.

## [1.0.1] - 2026-09-14

### Fixed

- **Third-party mods (e.g. Iron's Spellbooks) sometimes failed to notice a curio being equipped or
  unequipped, and did not refresh state that depends on it** (e.g. known spells from an equipped
  spell book, reported as intermittent detection). Root cause: the compat layer only posted the
  internal `com.skd.regaliaslotsapi.api.event.CurioChangeEvent` on a curio slot content change.
  Mods compiled against the real Curios API subscribe to
  `top.theillusivec4.curios.api.event.CurioChangeEvent` instead — a separate compiled class, not an
  alias of the internal one (confirmed via `javap`/jar inspection) — so NeoForge's event bus never
  delivered the notification to them; the client only picked up the change on the next unrelated
  full refresh (e.g. re-login), which read as "sometimes works, sometimes doesn't". Fix: post the
  mirrored event alongside the internal one on every equip/unequip, in both
  `CurioStacksHandler#activateSlot`/`deactivateSlot` and the main tick loop in
  `RegaliaSlotsApiEventHandler#tick`.

## [1.0.0] - 2026-09-09

First stable release for **Minecraft 1.21.1 / NeoForge 21.1.249** (Java 21). Consolidates the
`0.0.0-beta.1` → `0.0.0-beta.15` line with no further code changes. This build has been running in
the *(Develop) Mystical Realms* modded-server pack and is the accessory-slot dependency for the
team's other 1.21.1 mods.

### Summary of the beta line

- **beta.1** — initial port by **re-forking** the upstream Curios API 1.21.1 sources
  (9.5.1+1.21.1), flattened from multi-loader into a single NeoForge module and rebranded to the
  Regalia Slots API identity (package `top.theillusivec4.curios` → `com.skd.regaliaslotsapi`,
  mod id `curios` → `regalia_slots_api`). Ships the bundled **Curios API compatibility layer**:
  a verbatim `top.theillusivec4.curios.api` copy, a second logical `curios` mod id registering the
  `curios:inventory` / `curios:item` capabilities, an `ICuriosPlatform` SPI adapter, and
  `LegacyCurioMigration` (first-login carry-over from a world that used the real Curios). 11 preset
  slots granted to `player_like` entities by default.
- **beta.2 – beta.8** — hardened the compat layer against real third-party mods, fixing a chain of
  load/tick/render crashes and missing bridges: `CuriosApi` mixin implementation (Ars Nouveau),
  `ResourceLocation` validation on slot ids, missing `top.theillusivec4.curios.mixin.*` hook
  classes (Iron's Spellbooks), `#`-prefixed entity tag parsing, legacy `getCuriosHelper()`
  returning `null` (Supplementaries, L_Ender's Cataclysm), `ClassCastException` in the inventory
  adapter (forwarding shims added), and the `curios:inventory` / `curios:item` capability
  double-registration crash (Create's goggles).
- **beta.9 – beta.11** — Curios-native advancements: register the `equip_curio` trigger under the
  `curios` namespace so hard-coded `curios:equip_curio` criteria load (Iron's Spellbooks), key its
  slot sub-predicate on `curios:slot` for parity, and split the trigger into two instances to fix
  the `MappedRegistry` duplicate-value load crash while still firing criteria authored under either
  id.
- **beta.12** — added `top.theillusivec4.curios.client.gui.CuriosScreen` as a load-only
  binary-compat shim so mods referencing Curios' client screen (Apothic Attributes) no longer abort
  mod loading with `NoClassDefFoundError`.
- **beta.13** — the default `regalia_slots_api:tag` slot validator now also tests `#curios:<slotId>`
  / `#curios:curio`, so wearables from every mod that ships Curios integration (Iron's Spellbooks,
  Reliquary, Relics, Jewelry, Equivalent Legacy, …) can actually be equipped.
- **beta.14** — completed the Spanish (`es_es`) locale (12 missing keys).
- **beta.15** — bridged third-party Curios client renderers (`CuriosRendererRegistry`) into the
  real render layer, so curio models from mods like Relics show on the player model instead of
  being invisible.

### Notes

- No code change relative to `0.0.0-beta.15`. Verified: `./gradlew clean build` is green (main +
  api + sources jars); `./gradlew runServer` reaches `Done` with both `regalia_slots_api` and
  `curios` mods loading and no mixin/registration errors.
- Same CurseForge project as the 26.2 line (`1659506`); pick the file that matches your Minecraft
  version. **Incompatible with the real Curios API installed at the same time** (same `modId`).

## [0.0.0-beta.15] - 2026-09-09

### Fixed

- **Curios items from third-party mods rendered as nothing on the player model.** The bundled
  Curios compatibility layer bridged capabilities, slot types, predicates and attribute
  modifiers, but not the client renderer registry. Mods like Relics register their curio models
  through `top.theillusivec4.curios.api.client.CuriosRendererRegistry`, a verbatim copy of the
  Curios class whose maps nothing ever read: its `load()` was never called and the actual render
  layer (`RegaliaSlotsApiLayer`) only queries `RegaliaSlotsApiRendererRegistry`, which no
  third-party mod populates. Result: the item equipped and applied its effects, but was invisible
  on the body (e.g. Relics' `amphibian_boot`).

### Technical

- New `com.skd.regaliaslotsapi.compat.curios.CuriosRendererAdapter`: adapts between the two
  identical-but-separate `ICurioRenderer` / `SlotContext` type hierarchies
  (`top.theillusivec4.curios.api.*` ↔ `com.skd.regaliaslotsapi.api.*`). Anonymous classes, not
  lambdas, because `ICurioRenderer#render` is generic.
- `top.theillusivec4.curios.api.client.CuriosRendererRegistry#register` now forwards every
  registration to `RegaliaSlotsApiRendererRegistry` (wrapped through the adapter). The existing
  `RegaliaSlotsApiRendererRegistry.load()` call in `EntityRenderersEvent.AddLayers` materialises
  them, so no second listener is added. No behaviour change for renderers registered directly
  into `RegaliaSlotsApiRendererRegistry`.

## [0.0.0-beta.14] - 2026-09-08

### Fixed

- **Spanish (`es_es`) locale**: added the 12 keys present in `en_us` but missing from `es_es`
  — the `/curios` command feedback, the entity-selector argument description, the slot-count
  modifier tooltips (`curios.modifiers.slots.*`), the cosmetics toggle, the page counter and the
  networking-failure message. Values from the Mystical Realms Translation & Fixes resource-pack QA
  pass, moved here so they ship with the mod. No code change.

## [0.0.0-beta.13] - 2026-09-03

### Fixed

- **No curio from any third-party mod could be equipped into any slot.** The default slot
  validator `regalia_slots_api:tag` only accepted items in the `#regalia_slots_api:<slotId>` or
  `#regalia_slots_api:curio` item tags. Every mod that ships Curios integration (Iron's
  Spellbooks, Reliquary, Relics, Jewelry, Equivalent Legacy, …) tags its wearables under the
  `curios:` namespace instead (`data/curios/tags/item/<slotId>.json`). Regalia's data loader
  already reads those mods' `curios/slots` and `curios/entities` files, so slots appeared in the
  GUI and were granted to the player, but every item was silently rejected on drop because the
  validator's tags were always empty. This affected our own `equivalent_legacy` too.

### Technical

- `RegaliaSlotsApiImplMixinHooks`: the built-in `regalia_slots_api:tag` predicate now also tests
  `#curios:<slotId>` and `#curios:curio`. The generic `curio`-slot fallback in `isStackValid`
  likewise now accepts item tags in the `curios` namespace, not just `regalia_slots_api`.
- Brings the 1.21.1 branch in line with 26.2, where `RegaliaCompatMod#overrideTagPredicate`
  already widened the same predicate.

## [0.0.0-beta.12] - 2026-09-03

### Fixed

- **Client load crash: missing Curios client screen** (`NoClassDefFoundError:
  top/theillusivec4/curios/client/gui/CuriosScreen`, thrown from `EventBus.register` during
  `FMLClientSetupEvent` for `apothic_attributes`). Apothic Attributes registers a client Curios
  integration handler whenever `curios` is loaded (Regalia's compat layer declares that id). Bus
  registration calls `Class.getDeclaredMethods()`, which resolves every handler parameter type —
  one of them is `top.theillusivec4.curios.client.gui.CuriosScreen`, a class the Curios mirror
  never carried (it only mirrored `api/**`, `mixin/**`, `platform/**`). The class failed to load
  and the whole mod-loading phase aborted. Any pack combining Regalia with a mod that references
  Curios' client screen was affected.

### Technical

- Added `top.theillusivec4.curios.client.gui.CuriosScreen` as a load-only binary-compat shim:
  `abstract class CuriosScreen extends AbstractContainerScreen<AbstractContainerMenu> implements
  ICuriosScreen`. It is never instantiated and nothing in Regalia extends it — it exists solely so
  reflection-driven type resolution at mod-loading time succeeds.
- The three members third-party consumers touch (`getGuiLeft()`, `getGuiTop()`, `getMinecraft()`)
  resolve through the inherited NeoForge patches on `AbstractContainerScreen` / `Screen`; the shim
  declares none of them.
- **Known gap** (unchanged behaviour, now documented): Regalia's real curios GUI
  (`RegaliaSlotsApiScreen`) does not extend this type, so a mod's `instanceof CuriosScreen` check
  on the live screen returns `false` and its curios-screen integration (e.g. Apothic Attributes'
  attribute-panel button) is silently skipped. No crash.

## [0.0.0-beta.11] - 2026-09-01

### Fixed

- **Load crash: duplicate trigger value** (`IllegalStateException: Adding duplicate value
  'com.skd.regaliaslotsapi.common.util.EquipCurioTrigger@…' to registry`, thrown from
  `MappedRegistry.register` during `RegisterEvent`). beta.9 registered `curios:equip_curio` with
  the very same `EquipCurioTrigger.INSTANCE` object already registered as
  `regalia_slots_api:equip_curio`. Vanilla `MappedRegistry` dedupes by value identity and rejects
  the second key — the whole mod-loading phase aborted. This masked itself until now because the
  mystical_realms datapack stopped shipping its `curios:equip_curio` override (trusting beta.9's
  native fix), so both registrations were exercised.

### Technical

- `EquipCurioTrigger` now has two instances: `INSTANCE` (id `regalia_slots_api:equip_curio`) and
  `CURIOS_COMPAT_INSTANCE` (id `curios:equip_curio`). `RegaliaSlotsApiRegistry.CURIOS_EQUIP_TRIGGER`
  registers the latter.
- Runtime `EquipCurioTrigger#trigger(...)` fans out through a private `fire(...)` that notifies the
  advancement listeners of **both** instances, so criteria authored under either id still fire on a
  curio equip. The loot context is built once and shared. No behaviour change for existing
  `regalia_slots_api:equip_curio` advancements; `curios:equip_curio` advancements now both load
  (beta.9) and trigger (this release).
- Programmatic criterion builders (`MixinRegaliaSlotsApiTriggers*`) still target `INSTANCE`
  (unchanged) — they author `regalia_slots_api:equip_curio` criteria.

## [0.0.0-beta.10] - 2026-09-01

### Fixed

- **`equip_curio` slot filter (beta.9 caveat)**: the trigger's slot sub-predicate codec keyed on
  `regalia_slots_api:slot`, so a Curios-native criterion using `curios:slot` (as Iron's Spellbooks
  writes) loaded but its slot filter was silently ignored. Renamed the field to `curios:slot` in
  `EquipCurioTrigger.TriggerInstance.CODEC` — it is the only advancement-criterion consumer of that
  key (nothing authored uses `regalia_slots_api:slot`), so this is a clean move to full Curios
  parity. `curios:slot` filters now apply.

## [0.0.0-beta.9] - 2026-09-01

### Fixed

- **Curios-native advancements failed to load**: mods built against the real Curios API hard-code
  the trigger id `curios:equip_curio` in their advancement JSON (Iron's Spellbooks does this for
  `spell_book_equip` + 13 tiered child advancements). Regalia only registered the trigger as
  `regalia_slots_api:equip_curio`, so those advancements threw
  `Unknown registry key ...:trigger_type: curios:equip_curio` and the whole branch was dropped.

### Technical

- `RegaliaSlotsApiRegistry` now also registers the same `EquipCurioTrigger.INSTANCE` under the
  `curios` namespace via a second `DeferredRegister<CriterionTrigger<?>>` created with `"curios"`,
  wired into the mod event bus in `init(...)`. The trigger's `curios:equip_curio` id now resolves.
- Caveat: the trigger's slot sub-predicate codec still keys on `regalia_slots_api:slot`, so a
  Curios-native criterion using `curios:slot` loads but its slot filter is ignored (the advancement
  fires on any Regalia-slot equip). Restoring that filter is a follow-up.

## [0.0.0-beta.8] - 2026-09-01

### Fixed

- **Curios capability double-registration crash**: any mod that resolved
  `top.theillusivec4.curios.api.CuriosCapability` (Create's goggles overlay, and others) crashed
  with `IllegalStateException: Attempted to register capability curios:inventory with existing
  type ... com.skd...ICuriosItemHandler != top.theillusivec4...ICuriosItemHandler`. `CuriosCompatMod`
  declared its own `curios:inventory` / `curios:item` capability objects typed against Regalia's
  interfaces, colliding with the identically-named ones in the copied Curios API as soon as that
  class was loaded. Earlier render-path crashes had been masking it.

### Technical

- `CuriosCompatMod` no longer creates its own `EntityCapability` / `ItemCapability` for the
  `curios` ids; it registers its providers against the verbatim `CuriosCapability.INVENTORY` /
  `ITEM_HANDLER` / `ITEM`, so third-party mods resolve the exact same capability instances.
- Providers wrap Regalia's implementations in the beta.7 shims (`ShimCuriosItemHandler`,
  `ShimCurio`); the `ITEM_HANDLER` provider returns the entity's equipped-curios `IItemHandler` view.

## [0.0.0-beta.7] - 2026-09-01

### Fixed

- **`ClassCastException` in the Curios inventory adapter**: the next link in the same chain as
  beta.6 — L_Ender's Cataclysm first-person arm rendering, and any mod calling
  `CuriosApi.getCuriosInventory()` / `getCurio()` — crashed with
  `com.skd.regaliaslotsapi.common.capability.CurioInventoryCapability cannot be cast to
  top.theillusivec4.curios.api.type.capability.ICuriosItemHandler`. The adapter methods returned
  Regalia's internal implementation objects cast straight to the verbatim `top.theillusivec4.curios.*`
  interfaces, which those objects never implement. They are now wrapped in forwarding shims, the same
  pattern already used for slot types (`ShimSlotType`).

### Technical

- New shims in `com.skd.regaliaslotsapi.compat.curios`: `ShimCuriosItemHandler`, `ShimCurio`,
  `ShimCurioStacksHandler`, `ShimDynamicStackHandler` — each implements the verbatim
  `top.theillusivec4.curios.*` interface and forwards to the parallel Regalia implementation,
  wrapping/unwrapping nested capability types and translating `SlotContext` / `SlotResult` by value.
- `RegaliaSlotsApiImplMixinHooks.getCurioForCurios` / `getCuriosInventoryForCurios` now return
  `new ShimCurio(...)` / `new ShimCuriosItemHandler(...)` instead of an unchecked cast.

## [0.0.0-beta.6] - 2026-09-01

### Fixed

- **Legacy `CuriosApi.getCuriosHelper()` returned `null`**: mods that still use the deprecated
  Curios helper accessor (Supplementaries' quiver, L_Ender's Cataclysm arm rendering, and others)
  crashed with `NullPointerException` — `curiosHelper` was never wired. `MixinCuriosApi` bridged
  the modern static methods but left `getCuriosHelper()` unhandled, so `CuriosApi.getCuriosHelper()`
  stayed `null` and every caller NPE'd (server "Ticking player" crash and client render FATAL).
  Now `getCuriosHelper()` returns a shim `ICuriosHelper` backed by the same compat layer.

### Technical

- New `com.skd.regaliaslotsapi.compat.curios.LegacyCuriosHelperShim` implementing
  `top.theillusivec4.curios.api.type.util.ICuriosHelper`, delegating to `CuriosImplMixinHooks`
  (`getCurio` / `getCuriosHandler` / `getCurioTags` / `isStackValid` / `onBrokenCurio` direct;
  `findCurios*` / `findFirstCurio*` / `findCurio` / `getEquippedCurios` / `setEquippedCurio` /
  `findEquippedCurio` resolved through the entity's `ICuriosItemHandler`).
- `MixinCuriosApi` gains a `@Inject` on `getCuriosHelper` returning the shim singleton.

## [0.0.0-beta.5] - 2026-09-01

### Fixed

- **Entity slot assignment via tags never worked**: `data/<mod>/curios/entities/*.json` files using a tag
  reference in `"entities"` (e.g. `"#regalia_slots_api:player_like"`, the standard Curios pattern) crashed
  datapack loading with `ResourceLocationException: Non [a-z0-9_.-] character in namespace`.
  `RegaliaSlotsApiEntityManager.getSlotsForEntities` detected the leading `#` but passed the whole string
  (including `#`) to `ResourceLocation.parse`. Now strips the `#` before parsing the tag id, matching Curios.

## [0.0.0-beta.4] - 2026-09-01

### Fixed

- **Curios compatibility layer**: Added missing internal mixin hook classes (`CuriosImplMixinHooks`, `CuriosUtilMixinHooks`) at `top.theillusivec4.curios.mixin.*` so third-party mods (Iron's Spellbooks, etc.) that mix into Curios internals can find their target classes. Previously these mods crashed with `ClassNotFoundException: top.theillusivec4.curios.mixin.CuriosImplMixinHooks`.

### Technical

- New compat shim classes in `src/main/java/top/theillusivec4/curios/mixin/` delegating to the renamed `RegaliaSlotsApiImplMixinHooks` implementation.

## [0.0.0-beta.3] - 2026-09-01

### Fixed

- **ResourceLocation validation**: Fixed crash in `ResourceLocation.assertValidPath` when viewing item tooltips with slot identifiers containing invalid ResourceLocation characters (uppercase, spaces, special characters). The "tag" curio predicate now validates slot identifiers before creating ResourceLocations.

### Technical

- Added `ResourceLocation.isValidPath(id)` check in `RegaliaSlotsApiImplMixinHooks` static initializer for the "tag" predicate to prevent invalid path exceptions from third-party slot type identifiers.

## [0.0.0-beta.2] - 2026-08-31

### Fixed

- **Curios API compatibility**: Added mixin implementation for `top.theillusivec4.curios.api.CuriosApi` so other mods (Ars Nouveau, etc.) can properly access Curios inventory capabilities without spamming "Missing Curios API implementation!" errors in server logs.
- Other mods using `CuriosApi.getCuriosInventory()`, `CuriosApi.getCurio()`, `CuriosApi.getSlots()`, etc. now work correctly with Regalia Slots API as the Curios provider.

### Technical

- New mixin `MixinCuriosApi` targeting `top.theillusivec4.curios.api.CuriosApi` with adapter methods bridging Regalia's internal API to the Curios API types.
- Adapter methods in `RegaliaSlotsApiImplMixinHooks` for slot types, capabilities, predicates, and slot contexts.
- Made `ShimSlotType` constructor public for cross-package usage.

## [0.0.0-beta.1] - 2026-08-31

### Added

- **Initial port to Minecraft 1.21.1 / NeoForge 21.1.249** (Java 21). Strategy: **re-fork**
  from the upstream Curios API 1.21.1 sources (9.5.1+1.21.1, NeoForge 21.1.60), flattened
  from multi-loader (`common/` + `neoforge/`) into a single NeoForge module and rebranded to
  the Regalia Slots API identity — not a back-port of the 26.2 fork (whose internal
  architecture is Curios 26.2's).
- **Curios compatibility layer**: verbatim `top.theillusivec4.curios.api` copy (1.21.1 shape,
  42 files), second logical `curios` mod id (`@Mod("curios")`) registering the
  `curios:inventory` / `curios:item` capabilities, `ICuriosPlatform` SPI adapter, and
  `LegacyCurioMigration` (first-login carry-over of items from a world that used the real
  Curios, keyed on the original `"Curios"` NBT compound).
- **11 preset slots** (back, belt, body, bracelet, charm, curio, feet, hands, head, necklace,
  ring) granted to `player_like` entities by default.

### Technical

- Package `top.theillusivec4.curios` → `com.skd.regaliaslotsapi`; class `Curios*` →
  `RegaliaSlotsApi*` (`Curio` singular, LGPL headers and NBT/datapack strings kept verbatim);
  mod id `curios` → `regalia_slots_api`.
- Build: RSA 26.2 `net.neoforged.moddev` shell retargeted to NeoForge 21.1.249 / Java 21
  (EMI/REI `compileOnly` re-enabled, `regalia_slots_api_test` sourceSet wiring dropped).
- `RegaliaCuriosPlatformAdapter.getItemStackSlots` wired via `ShimSlotType` so third-party
  mods resolving item→slot through the real Curios API entry point see Regalia's slots.
- Verified: `./gradlew build` OK (main + api + sources jars); `./gradlew runServer` reaches
  `Done`, both `regalia_slots_api` and `curios` mods load, no mixin/registration errors.
- Port detail: `docs/PORT_REPORT_1.21.1_PHASE2.md`.
