# Changelog — Regalia Slots API
## [0.0.0-beta.12] - 2026-12-29

### Fixed

- **Objetos perdidos con los slots dinámicos**: al sacar un objeto con la ranura anterior vacía, la lista encogía a mitad de la retirada y el objeto desaparecía. Ahora encoge al final del tick.
- **Objetos perdidos al restaurar un inventario** (por ejemplo, mods de tumbas): lo que no cabe o tiene la ranura ocupada ya no se descarta.
- **Cosméticos perdidos al quitar ranuras**: ahora se devuelven al jugador.
- **Transacciones sin cerrar**: `insertItem`, `extractItem` y `handleInvalidStacks` abrían transacciones que no se cerraban y hacían fallar a las siguientes.
- **Textos que faltaban**: nombre de la ranura de los pies y textos de la pantalla de configuración en todos los idiomas incluidos.

## [0.0.0-beta.11] - 2026-12-28

### Fixed

- **Bonus de Saqueo de los accesorios perdido con versiones recientes de NeoForge**: NeoForge cambio el
  calculo del nivel de Saqueo en `EnchantedCountIncreaseFunction#run` y el mixin dejaba de aplicarse sin
  avisar. Ahora modifica el resultado de `EnchantmentHelper.getEnchantmentLevel`.

## [0.0.0-beta.10] - 2026-12-22

### Fixed

- **Cuelgue al arrancar**: el juego podia quedarse parado al cargar los mods porque dos hilos
  se esperaban mutuamente al inicializar las clases de ranuras. La instancia vacia de respaldo
  se crea ahora solo cuando hace falta.
- **Aviso al cargar mods**: se sustituye la propiedad obsoleta `logoFile` por `iconFile` (mod y capa de compatibilidad Curios), y desaparece la pantalla de avisos de NeoForge.

### Added

- **Ranuras dinamicas (`dynamicSlots`)**: nueva opcion de config de **servidor** (`regalia_slots_api-server.toml`), `false` por defecto. Con ella activa, cada tipo de ranura calcula su tamano solo a partir de lo ocupado, ignorando el tamano configurado en `slots` y los modificadores de tamano: minimo 2 ranuras y siempre una libre despues de la ultima ocupada.
- **`dynamicSlotsMax`**: tope de ranuras por tipo con `dynamicSlots` activo (por defecto 48, rango 2-48). Nunca elimina una ranura ocupada.
- **Sin perdida de objetos**: el tamano dinamico se calcula desde el contenido guardado al cargar al jugador, antes de aplicar el tamano de la config. El redimensionado dinamico nunca recorta una ranura ocupada. Con `dynamicSlots = false` el comportamiento es el de siempre.
- Portado desde NeoForge 26.1.2 (0.0.0-beta.5).

## [0.0.0-beta.9] - 2026-12-20

### Fixed

- **Desconexion en clientes multijugador (NPE)**: `RegaliaSlotsApiSlots.getSidedSlots(false)` devolvia
  `SERVER`, que es null en un cliente remoto (no hay servidor integrado). Kaelo's Curios llama a
  `getItemStackSlots(stack, false)` y Apotheosis lo dispara en cada proyectil, lo que expulsaba al
  jugador con "Error de protocolo de red". Ahora `getSidedSlots` nunca devuelve null: cae al otro
  lado (`CLIENT`) y, si no hay ninguno, a una instancia vacia.

## [0.0.0-beta.8] - 2026-12-09

### Fixed

- **Artifacts 15.1.3 no cargaba** (`NoClassDefFoundError: top/theillusivec4/curios/client/CuriosLayer`): el Curios real de 26.x tiene `CuriosLayer` en el paquete `client`, no en `client.render`. Se añade la clase en `top.theillusivec4.curios.client` (shim) y `client.render.CuriosLayer` pasa a heredar de ella, de modo que `instanceof` coincide en ambas rutas y Epic Fight sigue encontrando su clase exacta.

## [0.0.0-beta.7] - 2026-12-07

### Fixed

- **Icono de ranura con textura ausente**: los mods que declaran una ranura con un icono de Curios (p. ej. `curios:slot/empty_back_slot` de Tom's Digital Storage) ya no sustituyen el icono propio de Regalia por un sprite inexistente; los iconos `curios:` se resuelven a los sprites equivalentes de Regalia (`SlotType.mapIcon`).
- **Icono de reserva**: si el sprite de una ranura no está en el atlas GUI, el cliente dibuja el icono genérico (`SlotIconResolver`, enganchado en `CurioSlot.getNoItemIcon()`) en vez de la textura magenta y negra. `ISlotType.GENERIC_ICON` apunta ahora a `regalia_slots_api:slot/empty_curio_slot`, un sprite que existe.

## [0.0.0-beta.6] - 2026-11-22

### Changed

- **Traducciones**: los 18 idiomas quedan completos (48 claves, igual que `en_us`): nuevo `es_mx`; completados los huecos de `es_es`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `ru_ru`, `pl_pl`, `ja_jp`, `ko_kr`, `zh_cn`, `zh_tw`, `lzh`, `tok`, `tr_tr`, `uk_ua` y `vi_vn`; corregidos marcadores (`%s`/`%d`) en orden incorrecto (`zh_cn`, `zh_tw`, `ja_jp`, `ko_kr`, `tr_tr`) y la marca en las claves de nombre; retiradas 6 claves obsoletas de `de_de`; revisado el texto de `es_es`.
- **Primera publicación desde la `0.0.0-beta.2`**: incluye la capa de compatibilidad Curios alineada con Curios 17.0.0-beta.3 de la `0.0.0-beta.3` (las `0.0.0-beta.4` y `0.0.0-beta.5` solo cambiaron documentación y no se publicaron).

## [0.0.0-beta.5] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.4] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.3] - 2026-10-29

### Changed

- **Capa de compatibilidad Curios alineada con Curios 17.0.0-beta.3 (26.3).** La copia verbatim de
  `top.theillusivec4.curios.api` reflejaba Curios 16.0.0 (26.2) bajo un numero de version inexistente
  (`16.0.0+26.3`); el Curios real para 26.3 es la 17.x. Se reemplazan los 15 ficheros de la API que
  difieren, se retiran de `RegaliaItemHandlerAdapter` y `StacksHandlerAdapter` los metodos eliminados en
  17 y el mod logico `curios` declara ahora `17.0.0-beta.3+26.3`. Se conservan `CuriosTooltip` y
  `CuriosRendererRegistry` (eliminados upstream) por no borrar ficheros. Informe en
  `docs/REPORT_PORT_CURIOS_17_API.md`. Compila; sin probar en partida con mods compilados contra Curios 17.

## [0.0.0-beta.2] - 2026-10-26

### Fixed

- **CI**: `PUBLIC_OPTIONAL` vuelve a `"LICENSE NOTICE libs/ COPYING COPYING.LESSER"`. La allowlist
  anterior contenia `wiki/ mkdocs.yml .github/`, que podia publicar la wiki privada y los workflows
  del repositorio en el snapshot publico.
- **El snapshot publico no llevaba ningun texto de licencia.** `PUBLIC_OPTIONAL` incluia `LICENSE`,
  que este repositorio no tiene, pero **no** incluia `COPYING.LESSER`, que si. El resultado era
  codigo fuente con LGPL-3.0 declarado en `gradle.properties` y en el README, publicado sin el
  texto de la licencia. Para una obra LGPL-3.0 eso es incompleto: ahora ambos ficheros se publican.
- **Compatibilidad Curios (renderizado)**: un mod que llamaba a
  `top.theillusivec4.curios.api.client.ICurioRenderer.register(...)` antes de renderizar (Reliquary,
  entre otros) rompia el cliente al arrancar con
  `NullPointerException: Failed to load service for ...ICuriosClientExtensions`, porque el sexto
  servicio de Curios no tenia implementacion. Ahora `RegaliaClientExtensionsAdapter` lo implementa
  y puentea los renderers registrados por la API de Curios al registro propio de Regalia, ademas de
  devolver la vista compatible en las consultas.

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

---

Registro de cambios de este fork. Para el historial completo de Curios API (mod original de TheIllusiveC4 del que procede este fork), ver el [CHANGELOG del proyecto original](https://github.com/TheIllusiveC4/Curios/blob/26.x/CHANGELOG.md).

## [0.0.0-beta.1] - 2026-10-14

### Added

- Port to Minecraft 26.3 (NeoForge 26.3.0.77). Branch `minecraft/26.3/neoforge-26.3.0.77/production`. Same API as `1.1.4` on 26.2.

### Changed

- Inventory handlers now use NeoForge's transfer API (`ResourceHandler<ItemResource>`) instead of the removed `IItemHandler`. **Saved curio inventories from 26.2 worlds are not guaranteed to load unchanged.**
- The Curios compatibility layer is kept (the real Curios does not exist for 26.3).

---

Historial anterior a la rama 26.3 (`0.0.0-beta.1` a `1.1.4`, Minecraft 26.2): ver el `CHANGELOG.md` de la rama
`minecraft/26.2/neoforge-26.2.0.57/production`. No se duplica aquí.
