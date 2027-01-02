# BetterNether Legacy 1.12.2 - Code Paths and Porting Map

This document is the English code-path reference for the 1.12.2 Forge port of BetterNether (RotN Edition). It lists the runtime entry points, every ASM hook, every RetroFuture API integration point, the feature-to-code mapping, the high-version Mixin mapping, and the complete Java source inventory.

## 1. Scope and Conventions

- Target: Minecraft 1.12.2, Forge 14.23.5.2847, Java 8, MCP `stable_39`.
- Root package: `paulevs.betternether`; mod id: `betternether`.
- Class names intentionally do not use a `Port` suffix.
- `dependencies.gradle` does not add a separate ASM dependency; the Core ASM utilities are taken from RetroFutureCore (`com.canoestudio.retrofuturecore.asm.AsmUtil`).
- `mcmod.info` keeps only basic mod information; hard dependencies are declared in the `@Mod(dependencies = ...)` annotation in `BetterNether.java`.
- LootTweaker compatibility is intentionally not handled.
- RetroFuture 2.0 unifies all modules under the single mod id and registry namespace `retrofuturecore`; the Java package names still keep the legacy module names (`com.canoestudio.retrofuturetrickytrials`, `com.canoestudio.retrofuturetrailsandtales`, etc.).
- Branch layout:
  - Main branch `mc_1.12.2`: RetroFuture is a hard prerequisite (`required-after:retrofuturecore`). Built-in Farmer's Future Delight (FFD) compatibility is removed because RetroFuture 2.0 includes `FarmersFutureDelightBridge`, which disables FFD for the session when both mods are installed.
  - Branch `mc_1.12.2-ffd`: Farmer's Future Delight (FFD) dedicated branch (`required-after:farmers_future_delight`). It depends only on FFD (no RetroFuture jar, imports, provider, or legacy namespace aliases); the main branch remains the RetroFuture-only branch.

### 1.1 Recent RetroFuture 2.0 Updates

- Migrated content registration to RetroFuture 2.0 public APIs: `RetroFutureContent`, `CoreApi`, `ModernContent`, `SignItem`, `HangingSignItem`, `ShelfItem`, `SpearItem`, `BoatItem` and `Tags`.
- Unified BN recipe/resource references from old `retrofuture*` module namespaces to `retrofuturecore`; hanging sign entity/GUI textures now live under `assets/betternether` because the custom block namespaces drive RetroFuture's texture lookup.
- Removed the built-in FFD compatibility layer and the `farmers_future_delight` Gradle/runtime dependency from the main branch; `BetterNether` on the main branch declares `required-after:retrofuturecore`.
- Review fixes shared by the branches:
  - Crafting, smelting, stonecutting and smithing recipes are registered in `RegistryEvent.Register<IRecipe>` so modern-provider items exist when `port_recipes.json` and smithing upgrades are resolved; ore dictionary entries are still registered during preInit after boats are created.
  - Added missing `item.*` translation keys for BN sign/hanging-sign items.
  - Fixed boat crash plank fallback for `stalagnate`, `wart`, `crimson` and `warped`.
  - Added `ModernContent.multipart` state mapping for RF shelves and chiseled bookshelves (RF path).
  - Marked BN custom shelf wood entries non-flammable to match the fallback shelf behavior.

### 1.1.1 FFD Branch (`mc_1.12.2-ffd`) Changes

- `gradle/scripts/dependencies.gradle` uses only `implementation rfg.deobf("curse.maven:farmers-future-delight-1637097:10698736")` for modern content; the RetroFuture jar is not a compile or runtime dependency on this branch because RetroFuture and FFD are mutually exclusive.
- `BetterNether` declares `dependencies = "required-after:farmers_future_delight"` on this branch (the main branch keeps `required-after:retrofuturecore`).
- `ModernCompat` is FFD-only and targets only the `farmers_future_delight` and `minecraft` namespaces (no `retrofuturecore` alias); `RecipeLoader.resolveStack` resolves items through `ModernCompat.findItem` with FFD resources directly.
- BN resources and code on this branch use the `farmers_future_delight` namespace directly: advancements, chest loot tables, block models, data tags, `port_recipes.json`, worldgen/biome ids, and biome surface rules were converted from `retrofuturecore:` (FFD's `blocks/modern/basalt_*` references use FFD's `blocks/basalt_*` path and chain uses `farmers_future_delight:iron_chain`).
- RetroFuture-only classes, APIs, hooks and compatibility methods were removed from this branch:
  - Deleted `RetroFutureProvider`, `RetroFutureSignCompat`, `RetroFutureFurnitureCompat`, `RetroFutureArmorTrimsCompat`, `RetroFutureLegacyLoot`, `RetroFutureClientCompat`, `RetroFutureCompat`, `TileEntityBHRFSign`, `BoatsRegister`, `SpearRegister`, `BNBlueRuinedPortalProcessor`, `BNRetroFutureHooks`.
  - Removed `BetterNether.hasRetroFuture()/hasRetroFutureModule()`, provider no-op methods (`spawnTear`, `getLootTableJson`, `addBiomeTag`, `registerClientPreInit/Init`), and all RetroFuture-only branches/reflection helpers from `BNTransformer` and `BNHooks`; only vanilla ASM hooks remain.
  - Loot classes renamed to `loot/ModernLoot` (FFD + minecraft chest/barter tables only) and `loot/ModernBlockLoot` (reads raw BN modern block tables directly, no `CoreApi` branch).
- FFD-specific adaptations replacing former RF-only behavior:
  - Biome registration uses Forge `BiomeDictionary.Type.NETHER` for all BN biomes, which FFD's modern biome resolver reads, instead of RF biome tags.
  - Crying-obsidian drip particles always use BN's own `ParticleObsidianDrip` path (no RF particle helper hook).
  - FFD smithing upgrades register through `WorkstationRecipes.Type.SMITHING`; FFD shelves pass `burns=false`; FFD signs/hanging signs/bookshelves/boats/spears/armor trims/loot remain registered through `FarmerFutureProvider`.
  - Removed provider-unavailable fallback paths inherited from the main branch: deleted the custom shelf/hanging-sign/sign blocks, items, tile entities and `BHSignRenderer`; removed `ModernCompat.hasModernProvider()`, `hasFurnitureProvider()` and `isFarmerFutureDelight()`, plus the `supportsChiseledBookshelf`/`supportsShelf`/`supportsSpears` gates; signs, hanging signs, shelves, chiseled bookshelves and spears register directly through `FarmerFutureProvider`/`FarmerFutureSignCompat`/`FarmerFutureFurnitureCompat`.
- FFD implementations:
  - `FarmerFutureProvider` implements the full `ModernProvider` interface (`findBlock`/`findItem`, signs, hanging signs, chiseled bookshelves, shelves, boats, spears, armor trims, loot, smithing transforms).
  - `FarmerFutureSignCompat`, `FarmerFutureFurnitureCompat`, `FarmerFutureArmorTrimsCompat`.
  - `BoatsFFDRegister` + `EntityBHBBoatFFD` / `ItemBHBBoatFFD` / `RenderBHBBoatFFD`.
  - `SpearRegisterFFD` + `BNItemSpearFFD` / `BNSpearItem`, with `SpearHeldModel` model hooks restored in `EquipmentRegister`.
  - `loot/ModernLoot` matches `farmers_future_delight` and `minecraft` chest/barter table ids only; `ModernBlockLoot` adapts BN modern block tables from raw resources.
- FFD smithing upgrades register through `WorkstationRecipes.Type.SMITHING` with template/base/addition inputs and `copySmithingData` (template slot 0, base slot 1, addition slot 2), in addition to BN's shapeless fallback recipe.
- FFD shelves pass `burns=false` to `BlockDisplayShelf` so BN Nether wood shelves stay non-flammable, matching the fallback shelf.

## 2. Runtime Entry Points and Build

| Path | Purpose |
|---|---|
| `src/main/java/paulevs/betternether/BetterNether.java` | `@Mod` entry point, creative tabs, proxy lifecycle, modern provider dependency (RetroFuture on `mc_1.12.2`, FFD on `mc_1.12.2-ffd`). |
| `src/main/java/paulevs/betternether/proxy/CommonProxy.java` | Server/common registration lifecycle. |
| `src/main/java/paulevs/betternether/proxy/ClientProxy.java` | Client registrations, renderers, particles, models. |
| `gradle.properties` | Mod metadata, `stable_39` mappings, and coremod flags (`is_coremod=true`, `coremod_plugin_class_name=paulevs.betternether.asm.BNCorePlugin`). |
| `build.gradle` | RetroFuturaGradle build, reobfuscation, coremod manifest generation. |
| `dependencies.gradle` | RetroFuture and other mod dependencies (no extra ASM library). |
| `mcp/fields.csv`, `mcp/methods.csv`, `mcp/params.csv`, `mcp/joined.srg` | Local MCP/SRG mapping reference used to verify SRG method and field names for ASM hooks. |

Build command: `./gradlew.bat build --no-daemon --console=plain`

Output jar: `build/libs/BetterNetherLegacy-0.2.0.2.jar`

The generated manifest contains `FMLCorePlugin: paulevs.betternether.asm.BNCorePlugin`, `FMLCorePluginContainsFMLMod: true`, and `ForceLoadAsMod: true`.

## 3. Coremod and ASM Code Paths

### 3.1 Coremod loading path

- `src/main/java/paulevs/betternether/asm/BNCorePlugin.java`
  - Implements `IFMLLoadingPlugin` with `SortingIndex(1501)` and `TransformerExclusions({"paulevs.betternether.asm."})`.
  - Checks for `com/canoestudio/retrofuturecore/asm/AsmUtil.class` on the launch classloader; if RetroFutureCore is absent it registers no transformer and does not crash startup.
  - Registers `paulevs.betternether.asm.BNTransformer`.
- `src/main/java/paulevs/betternether/asm/BNTransformer.java`
  - Implements `IClassTransformer`.
  - Uses `AsmUtil.read`, `AsmUtil.write`, `AsmUtil.ifAtHead`, and `AsmUtil.named` from RetroFutureCore.
  - If a target class or method is not found, it returns the original byte array unchanged (silent fallback, no class-load crash).
- `src/main/java/paulevs/betternether/asm/BNHooks.java`
  - Runtime hook implementation called by injected bytecode.
- `src/main/java/paulevs/betternether/asm/BNBlueRuinedPortalProcessor.java`
  - Implements RetroFutureCore `TemplateProcessor` for blue ruined portals.
- `src/main/java/paulevs/betternether/client/BNThinArmorModel.java`
  - Slim-arm armor model used by the thin-armor ASM hook.

### 3.2 ASM target matrix

| Target class | Target method / descriptor | Hook | Behavior and gate |
|---|---|---|---|
| `com/canoestudio/retrofuturetrickytrials/coppergolem/CopperGolemTransport$Target` | `tryCreate(Lnet/minecraft/world/World;Lnet/minecraft/tileentity/TileEntityChest;)Lcom/canoestudio/retrofuturetrickytrials/coppergolem/CopperGolemTransport$Target;` | `BNHooks.isBNChest` + `BNHooks.createBNTarget` | If the chest block is `BlockBHChest`, constructs a RetroFuture `Target` backed by the BN `TileEntityChest`; vanilla and copper chests fall through to the original method. |
| `com/canoestudio/retrofuturetrickytrials/coppergolem/CopperGolemTransport` | `isWantedBlock(Lnet/minecraft/block/state/IBlockState;)Z` | `BNHooks.isBNChestDestination` | Returns true for `BlockBHChest` only when the copper golem is carrying an item (not picking up). Original predicate is used otherwise. |
| `net/minecraft/inventory/ContainerWorkbench` | `canInteractWith(Lnet/minecraft/entity/player/EntityPlayer;)Z` | `BNHooks.canUseWorkbench` | Returns true for non-vanilla `BlockWorkbench` subclasses (BN crafting tables) within the vanilla 64-block distance. Vanilla crafting table and all other containers use original logic. |
| `net/minecraft/block/BlockNetherWart` | `updateTick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/Random;)V` | `BNHooks.netherWartTick` | Replaces vanilla growth tick: 1/3 on BN `BlockFarmland`, 1/10 otherwise; keeps `ForgeHooks.onCropsGrowPre/Post`; cancels original tick via injected `RETURN`. |
| `net/minecraft/block/BlockLiquid` | `randomDisplayTick(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Ljava/util/Random;)V` | `BNHooks.lavaParticles` | Adds client lavafall smoke/lava particles for flowing lava above air/source lava with flowing lava three blocks above; gated by `BNConfig.lavafallParticles`. |
| `net/minecraft/item/ItemMap` | `updateMapData(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Lnet/minecraft/world/storage/MapData;)V` | `BNHooks.updateNetherMap` | Replaces map update only when the world is the Nether and the map dimension matches; ports the high-version ceiling-aware surface scan, brightness and color calculation. Overworld/End maps use original logic. |
| `net/minecraft/entity/player/EntityPlayer` | `getBedSpawnLocation(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)Lnet/minecraft/util/math/BlockPos;` | `BNHooks.hasStatueSpawn` + `BNHooks.getStatueSpawn` | When the stored spawn block is a BN statue, returns the block in front of the statue (using `FACING`, resolving the `TOP` half). Falls back to original logic for all other blocks or blocked fronts. |
| `com/canoestudio/retrofuturecore/structure/ModernProcessors` | `blockAge(F)Lcom/canoestudio/retrofuturecore/structure/TemplateProcessor;` | `BNHooks.wrapBlockAge` + `BNBlueRuinedPortalProcessor` | Wraps the returned processor. Before running original `block_age`, if the block is `minecraft:obsidian`, the world is the Nether, `generate_blue_ruined_portals` is enabled, and `(x + z) % 3 == 0`, replaces it with BN `blue_obsidian` (85%) or `blue_crying_obsidian` (15%). Other blocks and gamerule-off worlds use original processor. |
| `com/canoestudio/retrofuturenetherupdate/piglin/PiglinTasks` | `isWearingGold(Lnet/minecraft/entity/EntityLivingBase;)Z` | `BNHooks.isPiglinSafeArmor` | Returns true when `piglinIgnoreNetherArmor` is enabled and the entity wears any `BNItemArmor` piece; otherwise runs original check. |
| `com/canoestudio/retrofuturenetherupdate/piglin/EntityPiglin` | `onInitialSpawn` / SRG `func_180482_a` `(Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/entity/IEntityLivingData;)Lnet/minecraft/entity/IEntityLivingData;` | `BNHooks.tryApplyPiglinArmor` | Injected at the head of the adult armor block (before vanilla `maybeWear` golden armor and before difficulty equipment enchantment). Rolls 0-99: <2 flaming ruby, <10 nether ruby, <30 cincinnasite; when chosen, each BN piece has a 10% chance and the vanilla armor block is skipped. Gated by `piglinWearNetherArmor`. |
| `com/canoestudio/retrofuturenetherupdate/piglin/EntityPiglinBrute` | `onInitialSpawn` / SRG `func_180482_a` `(Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/entity/IEntityLivingData;)Lnet/minecraft/entity/IEntityLivingData;` | `BNHooks.applyPiglinBruteArmor` | Before `ARETURN`, same 0-99 set roll; if chosen, gives the matching BN helmet unconditionally (high-version brute behavior). Gated by `piglinWearNetherArmor`. |
| `net/minecraft/client/renderer/entity/layers/LayerBipedArmor` | `initArmor()V` / SRG `func_177177_a` | `BNHooks.useThinArmor` | When `BNConfig.thinArmor` is true, replaces `modelLeggings` and `modelArmor` with `BNThinArmorModel` (0.5F and 1.0F); when false runs original armor layer initialization. Applies to players and armor stands (matches high-version slim player armor geometry). |
| `net/minecraft/client/renderer/EntityRenderer` | `setupFog(IF)V` / SRG `func_78468_a` | `BNHooks.applyNetherFogRange` | Before each `RETURN`, calls `AmbienceHandler.applyFogRange(farPlaneDistance)`: in the Nether (not in water/lava) sets linear fog start/end from `BNConfig.fogDensity` using the high-version formula `start = -0.45 * d + 0.5`, `end = -0.5 * d + 1`, scaled by the far plane distance. |
| `net/minecraft/tileentity/TileEntityFurnace` | `update()V` / SRG `func_73660_a` | `BNHooks.onFurnaceFuelConsumed` | Right after `currentItemBurnTime` is assigned from `getItemBurnTime`, calls `AdvancementEvents.creditCrystalFuel(furnace)`; if the fuel slot holds a gloomsculk crystal/geode and burn time > 0, triggers `BURNED_GLOOMSCULK_CRYSTAL` for the nearest player within 8 blocks. |

### 3.3 Detailed hook behavior

#### Copper golem to BN wooden chests
- `BNHooks.isBNChest` checks `world.getBlockState(te.getPos()).getBlock() instanceof BlockBHChest`.
- `BNHooks.createBNTarget` reflectively invokes the package-private RetroFuture `CopperGolemTransport$Target(BlockPos, IInventory, TileEntityChest, IBlockState)` constructor with the BN `TileEntityChest` as both inventory and chest tile. Reflection result is cached in `targetConstructor`.
- `BNHooks.isBNChestDestination` calls RetroFuture `isPickingUpItems` reflectively; empty-handed golems do not treat BN chests as pickup sources.
- Vanilla chest, trapped chest and RetroFuture copper chest behavior remains untouched.

#### Workbench GUI validation
- Reflection locates `ContainerWorkbench` fields of type `World` and `BlockPos` (cached in `workbenchWorld` and `workbenchPos`), avoiding hard-coded field names.
- If the block is a `BlockWorkbench` and not `Blocks.CRAFTING_TABLE`, checks squared distance <= 64.0 and returns true.
- Vanilla `ContainerWorkbench` keeps its original path.

#### Nether wart fertile growth
- `BNHooks.netherWartTick` reads `BlockNetherWart.AGE`; if age < 3, selects chance 3 for `BlockFarmland` below or 10 otherwise.
- On success, calls `ForgeHooks.onCropsGrowPre`, sets age + 1 with flag 2, calls `ForgeHooks.onCropsGrowPost`.
- Always returns true so the injected `RETURN` suppresses the old vanilla tick.

#### Lavafall particles
- Triggered only for `Material.LAVA`, `BlockLiquid` with non-zero level, below being air or source lava, and three blocks above being flowing lava.
- Spawns 10 iterations of `SMOKE_LARGE`, `SMOKE_NORMAL`, and `LAVA` with radial random velocity.
- Gated by `BNConfig.lavafallParticles` (client config).

#### Nether map rendering
- `BNHooks.updateNetherMap` mirrors the high-version `MapMixin`: computes map scale/center, halves scan width in the Nether, advances `MapInfo.step`, scans columns from the heightmap downward through bedrock/roof, finds the first solid surface below the roof, tracks liquid depth, and writes packed colors to `MapData.colors` with `data.updateMapData(x, z)`.
- Only active when `world.provider.isNether()`, `world.provider.getDimension() == data.dimension`, and viewer is `EntityPlayer`.

#### Statue respawn
- `BNHooks.getStatueSpawn` resolves `BlockBHStatueRespawner.TOP` to the base block, reads `FACING`, and checks the collision box of the front block.
- If the front block has no collision (`null` or `Block.NULL_AABB`), returns the front position; otherwise returns null so vanilla fails to use the spawn point and falls back to world spawn, matching high-version behavior.

#### Blue ruined portals
- `BNHooks.wrapBlockAge` returns a wrapper `TemplateProcessor`; if `BNBlueRuinedPortalProcessor.process` changes the block it returns the blue block directly, otherwise delegates to the original `ModernProcessors.blockAge` processor.
- `BNBlueRuinedPortalProcessor` uses RetroFutureCore `TemplateBlock.is`, `TemplateBlock.withState`, and BN `BuildingBlocksRegister.BLUE_OBSIDIAN` / `BLUE_CRYING_OBSIDIAN` states.
- Gated by `NetherGameRules.generateBlueRuinedPortals(world)`; gamerule default and behavior follow high version.

#### Piglin armor compatibility
- `BNHooks.isPiglinSafeArmor` checks all four armor slots for `BNItemArmor`; gated by `BNConfig.piglinIgnoreNetherArmor`.
- `BNHooks.tryApplyPiglinArmor` checks RetroFuture `EntityPiglin`, adult status, rolls 0-99 for set selection, gives each piece a 10% chance, and returns true so the vanilla golden armor block is skipped (high-version `populateDefaultEquipmentSlots` HEAD + cancel). Items come from `ForgeRegistries.ITEMS` (`betternether:<set>_helmet`, `_chestplate`, `_leggings`, `_boots`).
- `BNHooks.applyPiglinBruteArmor` handles `EntityPiglinBrute` with the same set roll and gives the matching helmet.
- Gated by `BNConfig.piglinWearNetherArmor`; runs on the server only.

#### Biome fog and fog density
- Per-biome fog color is handled by `AmbienceHandler.onFog` through Nether API `NetherAPIFogColorEvent.Nether`; Nether API has no fog-density API, so fog density uses the `EntityRenderer.setupFog` ASM hook instead.
- `AmbienceHandler.applyFogRange` applies `BNConfig.fogDensity` (default 0.75) in the Nether; `fogStart = (-0.45 * density + 0.5) * far`, `fogEnd = (-0.5 * density + 1) * far`, matching `BetterNether.changeFogDensity` / `getFogStart` / `getFogEnd`.

#### Crystal fuel advancement
- `AdvancementEvents.onFuelBurnTime` supplies the high-version burn times (1600 / 16000 ticks) when vanilla has no value.
- The `TileEntityFurnace.update` ASM hook fires exactly when a new fuel item is consumed, replacing the old next-tick furnace scan.

#### Smithing template tooltips
- `items/ItemBNSmithingTemplate` adds the high-version tooltip lines (`Applies to:` / `Ingredients:`) using the existing `item.smithing_template.<template>.*` localization keys; the three templates are registered with this class in `EquipmentRegister`.

#### Thin armor
- `BNThinArmorModel extends ModelBiped`, replaces `bipedRightArm` and `bipedLeftArm` with 3-pixel-wide slim arm boxes using texture offset 40,16 and standard armor rotation points.
- The ASM hook uses MCP names in development (`initArmor`, `modelLeggings`, `modelArmor`) and SRG names in production (`func_177177_a`, `field_177189_c`, `field_177186_d`).

## 4. RetroFuture API Integration

| RetroFuture API / class | Where used | Purpose |
|---|---|---|
| `com.canoestudio.retrofuturecore.asm.AsmUtil` | `BNTransformer` | Class reading/writing, head injection, MCP/SRG name matching. |
| `com.canoestudio.retrofuturecore.api.RetroFutureContent` | `compat/RetroFutureProvider` | Unified block/item lookup under the `retrofuturecore` namespace. |
| `com.canoestudio.retrofuturecore.api.CoreApi` | `RetroFutureProvider`, `RetroFutureArmorTrimsCompat`, `RetroFutureLegacyLoot`, `RetroFutureBlockLoot` | Modern/legacy loot table sources and edits, smithing transforms, armor trim settings. |
| `com.canoestudio.retrofuturecore.api.ModernContent` | `RetroFutureProvider` | Registers BN chiseled bookshelves, their items, models and multipart state mapping. |
| `com.canoestudio.retrofuturecore.api.SignItem` / `WoodSign` / `WoodKind` | `compat/RetroFutureSignCompat` | Custom BN wood standing/wall signs with RF text/tile behavior. |
| `com.canoestudio.retrofuturecore.api.HangingSignItem` | `RetroFutureProvider` | Custom BN ceiling/wall hanging signs and item. |
| `com.canoestudio.retrofuturecore.api.ShelfItem` / `BlockShelf` / `ShelfContent` | `RetroFutureProvider`, `RetroFutureFurnitureCompat` | Custom BN shelves with RF powered shelf behavior and `ShelfWood` entries. |
| `com.canoestudio.retrofuturecore.api.SpearItem` | `items/SpearRegister` | BN spears with RF jab/charge/Lunge behavior and automatic models. |
| `com.canoestudio.retrofuturecore.api.BoatItem` / `BoatWood` / `EntityWoodBoat` | `items/BoatsRegister` | BN boats/rafts and chest boats using RF boat entities/renderers. |
| `com.canoestudio.retrofuturecore.tag.Tags` / `TagRegistry` | `RetroFutureProvider.addBiomeTag` | Registers BN biome ids into RF biome tags. |
| `com.canoestudio.retrofuturelushcave.copper.BlockLightningRod` | `RetroFutureProvider.isLightningRod` | Powers obsidian/lightning conversion checks. |
| `com.canoestudio.retrofuturecore.compat.ffd.FarmersFutureDelightBridge` | RF 2.0 internals | Disables FFD for the session when both RF and FFD are installed (main branch relies on this and has no built-in FFD layer). |
| `com.canoestudio.retrofuturetrickytrials.coppergolem.CopperGolemTransport` / `$Target` | `BNTransformer` + `BNHooks` | BN wooden chest destination compatibility. |
| `com.canoestudio.retrofuturecore.structure.TemplateProcessor` / `TemplateBlock` | `BNBlueRuinedPortalProcessor`, `BNHooks.wrapBlockAge` | Blue ruined portal block replacement. |
| `com.canoestudio.retrofuturecore.structure.ModernProcessors.blockAge` | `BNTransformer` + `BNHooks` | Wrapped to apply blue portal conversion before `block_age`. |
| `com.canoestudio.retrofuturecore.wood.client.WoodSignRenderer` | `client/RetroFutureClientCompat` | Renders `TileEntityBHRFSign` with BN sign textures and dye colors. |
| `com.canoestudio.retrofuturenetherupdate.blocks.client.BlocksClient` | `client/RetroFutureClientCompat` | Reuses RF crying-obsidian tear particles. |
| `com.canoestudio.retrofuturenetherupdate.piglin.PiglinTasks` | `BNTransformer` + `BNHooks` | Safe armor target predicate. |
| `com.canoestudio.retrofuturenetherupdate.piglin.EntityPiglin` / `EntityPiglinBrute` | `BNTransformer` + `BNHooks` | Spawn armor compatibility. |
| RetroFuture blocks/items/systems | Various registries/events | `retrofuturecore` lookups (`sculk`, `crying_obsidian`, `chain`), lightning rod, copper golem, piglin armor, blue ruined portals, etc. |

## 5. Feature Implementation Code Paths

### 5.1 Blocks

- Terrain blocks: `blocks/BlockTerrain.java`, `blocks/TerrainBonemeal.java`, terrain block classes in `blocks/` and registrations in `blocks/BlocksRegister.java`, `blocks/BuildingBlocksRegister.java`, `blocks/DecorBlocksRegister.java`, `blocks/FunctionalBlocksRegister.java`, `blocks/PlantsBlocksRegister.java`, `blocks/VinesPlantsBlocksRegister.java`.
- Farmland and crop compatibility: `blocks/BlockFarmland.java`; vanilla mushroom survival/bonemeal: `blocks/BlockNetherMycelium.java`, `events/EventsHandler.java`; nether wart growth: `BNTransformer`/`BNHooks`.
- Wall plants, vines and moss: `blocks/BlockWallPlant.java`, `blocks/BlockMossCover.java`, `blocks/BlockSoulGrass.java`, `blocks/BlockBHVine.java`, `blocks/BlockWartRoots.java`, `blocks/BlockGoldenVine.java`, `blocks/BlockGloomsculkVine.java`, `blocks/BlockVeinedSand.java`.
- Pots, fire bowls, forges, chests, statues: `blocks/BlockBNPot.java`, `blocks/BlockBHFireBowl.java`, `blocks/BlockCincinnasiteFireBowl.java`, `blocks/BlockCincinnasiteForge.java`, `blocks/BlockNetherFurnace.java`, `blocks/BlockSmoker.java`, `blocks/BlockChestOfDrawers.java`, `blocks/BlockBHChest.java`, `blocks/BlockBHStatueRespawner.java`, `blocks/BlockStatueRespawner.java`.
- Sculk and crystal blocks: `blocks/BlockGloomsculkGeode.java`, `blocks/BlockGloomsculkCrystal.java`, `blocks/BlockMoltenGloomsculk.java`, `blocks/BlockBlackBush.java`, `blocks/BlockEyeball.java`, `blocks/BlockEyeSeed.java`, `blocks/BlockLucisSpore.java`, `blocks/BlockBoneMushroom.java`.
- Obsidian and lightning conversion: `blocks/BlockBNObsidian.java`, `blocks/BuildingBlocksRegister.java`, `advancements/AdvancementEvents.java` (`onEntityJoin`, `onFluidPlace`).
- Soul lily: `blocks/BlockBHSoulLily.java` (natural small-to-medium and medium-bottom-to-big growth, fertile 1/8 vs 1/16).
- All other block classes are listed in the complete inventory in section 7.

### 5.2 Items, equipment and enchantments

- Tool/armor materials: `items/BNToolMaterials.java`, `items/BNArmorMaterials.java`, `items/BNItemArmor.java`.
- Auto enchantments: `items/BNAutoEnchant.java`; tool classes `BNItemPickaxe`, `BNItemAxe`, `BNItemHoe`, `BNItemSpade`, `BNItemSword`, `BNItemHammer`, `BNItemExcavator`, `BNItemShears`, `BNItemSpear`.
- Medicine/food/bowl items: `items/ItemMedicine.java`, `items/ItemSoupStandart.java`, `items/ItemBowlFood.java`, `items/ItemBlackApple.java`; registration in `items/EquipmentRegister.java`, `items/ItemsRegister.java`.
- Enchantments: `enchantments/ObsidianBreaker.java`, `enchantments/RubyFire.java`; runtime behavior in `events/EnchantmentEvents.java`.

### 5.3 Entities

- Entity classes in `entities/`; models in `entities/model/` and `entities/models/`; renderers in `entities/render/`; registration in `entities/EntityRegister.java` and related registries.
- Firefly, flying pig, hydrogen jellyfish, jungle skeleton, naga, naga projectile and skull implementations are included in the entity inventory.

### 5.4 World generation, trees, biomes and structures

- World generation orchestration: `world/FeatureGenerator.java`, `world/LavaFeatures.java`, `world/NetherGameRules.java`, `world/WorldGenerator.java` and other classes in `world/`.
- Tree generation: `tree/TreeGenerator.java`, `tree/build/`, `tree/canopy/`, `tree/decay/`, `tree/features/` (all tree feature classes), `tree/math/`, `tree/palette/`, `tree/skeleton/`.
- Biomes: `biomes/` (`BiomeRegister.java`, `NewNetherBiomes.java`, biome classes and builders).
- Structures: `structures/` (common structure placement), `structures/big/`, `structures/city/` and `structures/city/palette/`, `structures/plants/`.
- NBT structure resources are under `src/main/resources/assets/betternether/structures/` (high-version templates mapped to 1.12 templates).
- Large brown/red mushroom generation: `FeatureGenerator.placeBigBrownMushroom` and `placeRedLargeMushroom`; crystal feature: `FeatureGenerator.placeObsidianCrystal` and related crystal helper methods.

### 5.5 Recipes, advancements, loot, portals, client and config

- Recipes: `recipes/` classes.
- Advancements and criteria: `advancements/` (`AdvancementsRegister.java`, `AdvancementEvents.java`, `BNCriterion.java`, lightning and crystal triggers).
- Loot: `loot/` classes.
- Portals: `portals/BNPortalShape.java`, `portals/PortalEventHandler.java`.
- Client rendering/particles: `client/` and `client/particle/`; thin armor model: `client/BNThinArmorModel.java`.
- Sounds: `sounds/` and `assets/betternether/sounds.json`.
- Configuration: `config/BNConfig.java`, `config/ConfigLoader.java`, `config/BNGuiFactory.java`; game rules: `world/NetherGameRules.java`.

## 6. High-Version Mixin to 1.12 Implementation Matrix

| High-version Mixin | 1.12 implementation path | Status |
|---|---|---|
| `client/LavaFluidMixin` | ASM `BlockLiquid.randomDisplayTick` -> `BNHooks.lavaParticles` | Implemented |
| `client/MinecraftClientMixin` | `BNConfig` load/save lifecycle | Equivalent configuration behavior |
| `client/PlayerArmorMixin` | ASM `LayerBipedArmor.initArmor` -> `BNThinArmorModel` | Implemented |
| `client/StandArmorMixin` | ASM `LayerBipedArmor.initArmor` -> `BNThinArmorModel` | Implemented (shared armor layer) |
| `client/TexturedModelDataMixin` | `client/BNThinArmorModel` custom geometry | Implemented differently for 1.12 model API |
| `common/AbstractFurnaceBlockEntityMixin` | `advancements/AdvancementEvents.java` crystal burn scan | Approximate implementation |
| `common/BlockAgeProcessorMixin` | `BNTransformer` `ModernProcessors.blockAge` wrapper + `BNBlueRuinedPortalProcessor` | Implemented through RetroFutureCore API |
| `common/BlockBehaviourAccessor` | 1.12 direct block access / no accessor needed | Not applicable |
| `common/BlockBehaviourPropertiesAccessor` | 1.12 direct block properties / no accessor needed | Not applicable |
| `common/BlockBehaviourMixin` | `events/EnchantmentEvents.java` RubyFire harvest drop conversion | Implemented |
| `common/CopperGolemAiMixin` | ASM `CopperGolemTransport` / `$Target` + `BNHooks` | Implemented |
| `common/CraftingScreenHandlerMixin` | ASM `ContainerWorkbench.canInteractWith` + `BNHooks.canUseWorkbench` | Implemented |
| `common/DefaultAttributeRegistryMixin` | 1.12 entity attribute registration in entity classes/registry | Equivalent 1.12 mechanism |
| `common/DeltaFeatureMixin` | 1.12 `world/LavaFeatures.java` replaceable-block checks | No dedicated ASM hook; equivalent protection for non-replaceable leaves |
| `common/FlatLevelGeneratorPresetsMixin` | No-op/commented out in high source | Not ported (no active behavior) |
| `common/LayerLightSectionStorageMixin` | Fully commented out in high source | Not ported (inactive) |
| `common/LightningRodBlockMixin` | `advancements/AdvancementEvents.java` `onEntityJoin` + `blocks/BlockBNObsidian.java` `convertByLightning` | Implemented |
| `common/LiquidBlockMixin` | `advancements/AdvancementEvents.java` `onFluidPlace` | Implemented |
| `common/MapMixin` | ASM `ItemMap.updateMapData` + `BNHooks.updateNetherMap` | Implemented |
| `common/MappedRegistryMixin` | Debug logging only in high source | Not needed |
| `common/MushroomMixin` | `events/EventsHandler.java` bonemeal branch + `blocks/BlockNetherMycelium.java` + `FeatureGenerator` mushroom methods | Implemented |
| `common/NetherWartMixin` | ASM `BlockNetherWart.updateTick` + `BNHooks.netherWartTick` + `BlockFarmland.canSustainPlant` | Implemented |
| `common/PlayerEntityMixin` | ASM `EntityPlayer.getBedSpawnLocation` + `BNHooks.getStatueSpawn` | Implemented |
| `common/PortalShapeMixin` | `portals/BNPortalShape.java` + `portals/PortalEventHandler.java` | Implemented |
| `common/obsidian_breaker/PlayerMixin` | `events/EnchantmentEvents.java` `onBreakSpeed` | Implemented |
| `common/piglin/PiglinAiMixin` | ASM `PiglinTasks.isWearingGold` + `BNHooks.isPiglinSafeArmor` + `BNConfig` | Implemented |
| `common/piglin/PiglinBruteMixin` | ASM `EntityPiglinBrute.func_180482_a` + `BNHooks.applyPiglinArmor` | Implemented |
| `common/piglin/PiglinMixin` | ASM `EntityPiglin.func_180482_a` + `BNHooks.applyPiglinArmor` | Implemented |

## 7. Complete Java Source Inventory

The inventory below lists every Java source file currently present under `src/main/java`.

Total Java files: **374**.

### `src/main/java/paulevs/betternether/` (1 files)

- `src/main/java/paulevs/betternether/BetterNether.java`

### `src/main/java/paulevs/betternether/advancements/` (6 files)

- `src/main/java/paulevs/betternether/advancements/AdvancementEvents.java`
- `src/main/java/paulevs/betternether/advancements/AdvancementHelper.java`
- `src/main/java/paulevs/betternether/advancements/BNCriterion.java`
- `src/main/java/paulevs/betternether/advancements/BNCriterionTrigger.java`
- `src/main/java/paulevs/betternether/advancements/ConvertByLightningTrigger.java`
- `src/main/java/paulevs/betternether/advancements/ForgeResultSlot.java`

### `src/main/java/paulevs/betternether/asm/` (4 files)

- `src/main/java/paulevs/betternether/asm/BNBlueRuinedPortalProcessor.java`
- `src/main/java/paulevs/betternether/asm/BNCorePlugin.java`
- `src/main/java/paulevs/betternether/asm/BNHooks.java`
- `src/main/java/paulevs/betternether/asm/BNTransformer.java`

### `src/main/java/paulevs/betternether/biomes/` (15 files)

- `src/main/java/paulevs/betternether/biomes/BiomeRegister.java`
- `src/main/java/paulevs/betternether/biomes/BiomeSurfaceRules.java`
- `src/main/java/paulevs/betternether/biomes/ConfigurableNetherBiome.java`
- `src/main/java/paulevs/betternether/biomes/NetherAPIBiomes.java`
- `src/main/java/paulevs/betternether/biomes/NetherBiome.java`
- `src/main/java/paulevs/betternether/biomes/NetherBiomeGravelDesert.java`
- `src/main/java/paulevs/betternether/biomes/NetherBiomeJungle.java`
- `src/main/java/paulevs/betternether/biomes/NetherBoneReef.java`
- `src/main/java/paulevs/betternether/biomes/NetherGrasslands.java`
- `src/main/java/paulevs/betternether/biomes/NetherMushroomForest.java`
- `src/main/java/paulevs/betternether/biomes/NetherMushroomForestEdge.java`
- `src/main/java/paulevs/betternether/biomes/NetherPoorGrasslands.java`
- `src/main/java/paulevs/betternether/biomes/NetherWartForest.java`
- `src/main/java/paulevs/betternether/biomes/NetherWartForestEdge.java`
- `src/main/java/paulevs/betternether/biomes/NewNetherBiomes.java`

### `src/main/java/paulevs/betternether/blocks/` (155 files)

- `src/main/java/paulevs/betternether/blocks/BNBlockBone.java`
- `src/main/java/paulevs/betternether/blocks/BNNetherBrick.java`
- `src/main/java/paulevs/betternether/blocks/BNWall.java`
- `src/main/java/paulevs/betternether/blocks/BlockAgave.java`
- `src/main/java/paulevs/betternether/blocks/BlockAnchorTreeSapling.java`
- `src/main/java/paulevs/betternether/blocks/BlockAnchorTreeVine.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHBarrel.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHCeilingHangingSign.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHChest.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHComposter.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHCraftingTable.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHFireBowl.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHFurnace.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHGiantLucis.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHGiantMold.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHGrass.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHHangingSign.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHHorizontal.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHJellyfishMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHLadder.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHLeaves.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHNetherBrewingStand.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHPillar.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHSapling.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHSeat.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHShelf.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHSoulLily.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHStalagnateTrunk.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHStatueRespawner.java`
- `src/main/java/paulevs/betternether/blocks/BlockBHVine.java`
- `src/main/java/paulevs/betternether/blocks/BlockBM.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNDoor.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNObsidian.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNPot.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNSlab.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNSlabDouble.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNSlabHalf.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNStairs.java`
- `src/main/java/paulevs/betternether/blocks/BlockBNStoneSlab.java`
- `src/main/java/paulevs/betternether/blocks/BlockBarrelCactus.java`
- `src/main/java/paulevs/betternether/blocks/BlockBlackApple.java`
- `src/main/java/paulevs/betternether/blocks/BlockBlackAppleSeed.java`
- `src/main/java/paulevs/betternether/blocks/BlockBlackBush.java`
- `src/main/java/paulevs/betternether/blocks/BlockBoneMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockBrownLargeMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockChestOfDrawers.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasite.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasiteAnvil.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasiteFireBowl.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasiteForge.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasiteFrame.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasiteLantern.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasiteOre.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasitePedestal.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasitePillar.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasitePlate.java`
- `src/main/java/paulevs/betternether/blocks/BlockCincinnasitePot.java`
- `src/main/java/paulevs/betternether/blocks/BlockCommonPlant.java`
- `src/main/java/paulevs/betternether/blocks/BlockEggPlant.java`
- `src/main/java/paulevs/betternether/blocks/BlockEyeBase.java`
- `src/main/java/paulevs/betternether/blocks/BlockEyeSeed.java`
- `src/main/java/paulevs/betternether/blocks/BlockEyeVine.java`
- `src/main/java/paulevs/betternether/blocks/BlockEyeball.java`
- `src/main/java/paulevs/betternether/blocks/BlockEyeballSmall.java`
- `src/main/java/paulevs/betternether/blocks/BlockFarmland.java`
- `src/main/java/paulevs/betternether/blocks/BlockFeatherFern.java`
- `src/main/java/paulevs/betternether/blocks/BlockGeyser.java`
- `src/main/java/paulevs/betternether/blocks/BlockGloomsculkCrystal.java`
- `src/main/java/paulevs/betternether/blocks/BlockGloomsculkGeode.java`
- `src/main/java/paulevs/betternether/blocks/BlockGloomwispVine.java`
- `src/main/java/paulevs/betternether/blocks/BlockGrayMold.java`
- `src/main/java/paulevs/betternether/blocks/BlockHookMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockInkBush.java`
- `src/main/java/paulevs/betternether/blocks/BlockInkBushSeed.java`
- `src/main/java/paulevs/betternether/blocks/BlockInventoryUniversal.java`
- `src/main/java/paulevs/betternether/blocks/BlockLucisMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockLucisSpore.java`
- `src/main/java/paulevs/betternether/blocks/BlockLumabusSeed.java`
- `src/main/java/paulevs/betternether/blocks/BlockLumabusVine.java`
- `src/main/java/paulevs/betternether/blocks/BlockMagmaFlower.java`
- `src/main/java/paulevs/betternether/blocks/BlockMold.java`
- `src/main/java/paulevs/betternether/blocks/BlockMoltenGloomsculk.java`
- `src/main/java/paulevs/betternether/blocks/BlockMoltenGloomwoodLog.java`
- `src/main/java/paulevs/betternether/blocks/BlockMossCover.java`
- `src/main/java/paulevs/betternether/blocks/BlockMushroomFir.java`
- `src/main/java/paulevs/betternether/blocks/BlockNeonEquisetum.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherCactus.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherGrass.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherMycelium.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherOre.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherReed.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherrackFurnace.java`
- `src/main/java/paulevs/betternether/blocks/BlockNetherrackMoss.java`
- `src/main/java/paulevs/betternether/blocks/BlockOrangeMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockPillar.java`
- `src/main/java/paulevs/betternether/blocks/BlockPlateWooden.java`
- `src/main/java/paulevs/betternether/blocks/BlockPottedPlant.java`
- `src/main/java/paulevs/betternether/blocks/BlockQuartzGlass.java`
- `src/main/java/paulevs/betternether/blocks/BlockRedLargeMushroom.java`
- `src/main/java/paulevs/betternether/blocks/BlockRedMold.java`
- `src/main/java/paulevs/betternether/blocks/BlockReedsBlock.java`
- `src/main/java/paulevs/betternether/blocks/BlockReedsLadder.java`
- `src/main/java/paulevs/betternether/blocks/BlockRubeusCone.java`
- `src/main/java/paulevs/betternether/blocks/BlockRubeusLog.java`
- `src/main/java/paulevs/betternether/blocks/BlockSimple.java`
- `src/main/java/paulevs/betternether/blocks/BlockSimpleGlass.java`
- `src/main/java/paulevs/betternether/blocks/BlockSimplePane.java`
- `src/main/java/paulevs/betternether/blocks/BlockSmallLantern.java`
- `src/main/java/paulevs/betternether/blocks/BlockSmoker.java`
- `src/main/java/paulevs/betternether/blocks/BlockSoulGrass.java`
- `src/main/java/paulevs/betternether/blocks/BlockSoulSandstone.java`
- `src/main/java/paulevs/betternether/blocks/BlockSoulVein.java`
- `src/main/java/paulevs/betternether/blocks/BlockStainedQuartzGlass.java`
- `src/main/java/paulevs/betternether/blocks/BlockStainedQuartzGlassPane.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalactite.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateBark.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateBase.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateBottom.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateBowl.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateMiddle.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnatePlanks.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateSeed.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateSeedBottom.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateStem.java`
- `src/main/java/paulevs/betternether/blocks/BlockStalagnateTop.java`
- `src/main/java/paulevs/betternether/blocks/BlockStatue.java`
- `src/main/java/paulevs/betternether/blocks/BlockStatueRespawner.java`
- `src/main/java/paulevs/betternether/blocks/BlockTerrain.java`
- `src/main/java/paulevs/betternether/blocks/BlockVeinedSand.java`
- `src/main/java/paulevs/betternether/blocks/BlockWallPlant.java`
- `src/main/java/paulevs/betternether/blocks/BlockWartRoots.java`
- `src/main/java/paulevs/betternether/blocks/BlockWartSeed.java`
- `src/main/java/paulevs/betternether/blocks/BlockWhisperingGourdVine.java`
- `src/main/java/paulevs/betternether/blocks/BlockWillowBranch.java`
- `src/main/java/paulevs/betternether/blocks/BlockWillowTorch.java`
- `src/main/java/paulevs/betternether/blocks/BlockWillowTrunk.java`
- `src/main/java/paulevs/betternether/blocks/BlockWoodenButton.java`
- `src/main/java/paulevs/betternether/blocks/BlockWoodenGate.java`
- `src/main/java/paulevs/betternether/blocks/BlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/BuildingBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/CincinnasitePane.java`
- `src/main/java/paulevs/betternether/blocks/ClearQuartzGlassPane.java`
- `src/main/java/paulevs/betternether/blocks/DecorBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/FunctionalBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/FurnitureBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/PlantsBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/QuartzGlassBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/QuartzGlassPane.java`
- `src/main/java/paulevs/betternether/blocks/RoofsBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/StalagnateWartBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/StructuresBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/TerrainBonemeal.java`
- `src/main/java/paulevs/betternether/blocks/VinesPlantsBlocksRegister.java`
- `src/main/java/paulevs/betternether/blocks/WoodenFence.java`
- `src/main/java/paulevs/betternether/blocks/WoodsBlocksRegister.java`

### `src/main/java/paulevs/betternether/client/` (3 files)

- `src/main/java/paulevs/betternether/client/AmbienceHandler.java`
- `src/main/java/paulevs/betternether/client/AmbientParticleFactory.java`
- `src/main/java/paulevs/betternether/client/BNThinArmorModel.java`

### `src/main/java/paulevs/betternether/client/particle/` (2 files)

- `src/main/java/paulevs/betternether/client/particle/ObsidianParticleSprites.java`
- `src/main/java/paulevs/betternether/client/particle/ParticleObsidianDrip.java`

### `src/main/java/paulevs/betternether/commands/` (3 files)

- `src/main/java/paulevs/betternether/commands/CommandBN.java`
- `src/main/java/paulevs/betternether/commands/CommandFindCity.java`
- `src/main/java/paulevs/betternether/commands/CommandsRegister.java`

### `src/main/java/paulevs/betternether/compat/` (1 files)

- `src/main/java/paulevs/betternether/compat/RetroFutureTags.java`

### `src/main/java/paulevs/betternether/compat/jei/` (1 files)

- `src/main/java/paulevs/betternether/compat/jei/BetterNetherJeiPlugin.java`

### `src/main/java/paulevs/betternether/config/` (3 files)

- `src/main/java/paulevs/betternether/config/BNConfig.java`
- `src/main/java/paulevs/betternether/config/BNGuiFactory.java`
- `src/main/java/paulevs/betternether/config/ConfigLoader.java`

### `src/main/java/paulevs/betternether/enchantments/` (3 files)

- `src/main/java/paulevs/betternether/enchantments/EnchantmentsRegister.java`
- `src/main/java/paulevs/betternether/enchantments/ObsidianBreaker.java`
- `src/main/java/paulevs/betternether/enchantments/RubyFire.java`

### `src/main/java/paulevs/betternether/entities/` (13 files)

- `src/main/java/paulevs/betternether/entities/EntityBHFlying.java`
- `src/main/java/paulevs/betternether/entities/EntityFirefly.java`
- `src/main/java/paulevs/betternether/entities/EntityFlyingPig.java`
- `src/main/java/paulevs/betternether/entities/EntityHydrogenJellyfish.java`
- `src/main/java/paulevs/betternether/entities/EntityJungleSkeleton.java`
- `src/main/java/paulevs/betternether/entities/EntityNaga.java`
- `src/main/java/paulevs/betternether/entities/EntityNagaProjectile.java`
- `src/main/java/paulevs/betternether/entities/EntityRegister.java`
- `src/main/java/paulevs/betternether/entities/EntitySeat.java`
- `src/main/java/paulevs/betternether/entities/EntitySkull.java`
- `src/main/java/paulevs/betternether/entities/ExampleEntityPropertySync.java`
- `src/main/java/paulevs/betternether/entities/NetherAmbient.java`
- `src/main/java/paulevs/betternether/entities/NetherCreature.java`

### `src/main/java/paulevs/betternether/entities/model/` (5 files)

- `src/main/java/paulevs/betternether/entities/model/ModelFlyingPig.java`
- `src/main/java/paulevs/betternether/entities/model/ModelHydrogenJellyfish.java`
- `src/main/java/paulevs/betternether/entities/model/ModelJungleSkeleton.java`
- `src/main/java/paulevs/betternether/entities/model/ModelNaga.java`
- `src/main/java/paulevs/betternether/entities/model/ModelSkull.java`

### `src/main/java/paulevs/betternether/entities/models/` (2 files)

- `src/main/java/paulevs/betternether/entities/models/IModelTechne.java`
- `src/main/java/paulevs/betternether/entities/models/ModelFirefly.java`

### `src/main/java/paulevs/betternether/entities/render/` (9 files)

- `src/main/java/paulevs/betternether/entities/render/EntityRenderRegister.java`
- `src/main/java/paulevs/betternether/entities/render/RenderFirefly.java`
- `src/main/java/paulevs/betternether/entities/render/RenderFlyingPig.java`
- `src/main/java/paulevs/betternether/entities/render/RenderHydrogenJellyfish.java`
- `src/main/java/paulevs/betternether/entities/render/RenderJungleSkeleton.java`
- `src/main/java/paulevs/betternether/entities/render/RenderNaga.java`
- `src/main/java/paulevs/betternether/entities/render/RenderNagaProjectile.java`
- `src/main/java/paulevs/betternether/entities/render/RenderSeat.java`
- `src/main/java/paulevs/betternether/entities/render/RenderSkull.java`

### `src/main/java/paulevs/betternether/events/` (2 files)

- `src/main/java/paulevs/betternether/events/EnchantmentEvents.java`
- `src/main/java/paulevs/betternether/events/EventsHandler.java`

### `src/main/java/paulevs/betternether/items/` (28 files)

- `src/main/java/paulevs/betternether/items/ArmorTrimsRegister.java`
- `src/main/java/paulevs/betternether/items/BNArmorMaterials.java`
- `src/main/java/paulevs/betternether/items/BNAutoEnchant.java`
- `src/main/java/paulevs/betternether/items/BNItemArmor.java`
- `src/main/java/paulevs/betternether/items/BNItemAxe.java`
- `src/main/java/paulevs/betternether/items/BNItemExcavator.java`
- `src/main/java/paulevs/betternether/items/BNItemFood.java`
- `src/main/java/paulevs/betternether/items/BNItemHammer.java`
- `src/main/java/paulevs/betternether/items/BNItemHoe.java`
- `src/main/java/paulevs/betternether/items/BNItemPickaxe.java`
- `src/main/java/paulevs/betternether/items/BNItemRecord.java`
- `src/main/java/paulevs/betternether/items/BNItemShears.java`
- `src/main/java/paulevs/betternether/items/BNItemSpade.java`
- `src/main/java/paulevs/betternether/items/BNItemSpawnEgg.java`
- `src/main/java/paulevs/betternether/items/BNItemSpear.java`
- `src/main/java/paulevs/betternether/items/BNItemSword.java`
- `src/main/java/paulevs/betternether/items/BNToolMaterials.java`
- `src/main/java/paulevs/betternether/items/BoatsRegister.java`
- `src/main/java/paulevs/betternether/items/EquipmentRegister.java`
- `src/main/java/paulevs/betternether/items/ItemBlackApple.java`
- `src/main/java/paulevs/betternether/items/ItemBowlEmpty.java`
- `src/main/java/paulevs/betternether/items/ItemBowlFood.java`
- `src/main/java/paulevs/betternether/items/ItemCincinnasite.java`
- `src/main/java/paulevs/betternether/items/ItemFoodStandart.java`
- `src/main/java/paulevs/betternether/items/ItemMedicine.java`
- `src/main/java/paulevs/betternether/items/ItemSoupStandart.java`
- `src/main/java/paulevs/betternether/items/ItemStandart.java`
- `src/main/java/paulevs/betternether/items/ItemsRegister.java`

### `src/main/java/paulevs/betternether/loot/` (3 files)

- `src/main/java/paulevs/betternether/loot/BNLootTables.java`
- `src/main/java/paulevs/betternether/loot/RetroFutureBlockLoot.java`
- `src/main/java/paulevs/betternether/loot/RetroFutureLoot.java`

### `src/main/java/paulevs/betternether/noise/` (11 files)

- `src/main/java/paulevs/betternether/noise/Dither.java`
- `src/main/java/paulevs/betternether/noise/OpenSimplexNoise.java`
- `src/main/java/paulevs/betternether/noise/PermutationTable.java`
- `src/main/java/paulevs/betternether/noise/PregennedOpenSimplexNoise.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoise.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoise3D.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoiseID3D.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoiseIDDistorted3D.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoiseOctaved.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoiseOctaved3D.java`
- `src/main/java/paulevs/betternether/noise/WorleyNoiseOctavedDistorted3D.java`

### `src/main/java/paulevs/betternether/portals/` (2 files)

- `src/main/java/paulevs/betternether/portals/BNPortalShape.java`
- `src/main/java/paulevs/betternether/portals/PortalEventHandler.java`

### `src/main/java/paulevs/betternether/proxy/` (2 files)

- `src/main/java/paulevs/betternether/proxy/ClientProxy.java`
- `src/main/java/paulevs/betternether/proxy/CommonProxy.java`

### `src/main/java/paulevs/betternether/recipes/` (4 files)

- `src/main/java/paulevs/betternether/recipes/BrewingRecipes.java`
- `src/main/java/paulevs/betternether/recipes/CraftingRecipesRegister.java`
- `src/main/java/paulevs/betternether/recipes/RecipeLoader.java`
- `src/main/java/paulevs/betternether/recipes/RecipeRegister.java`

### `src/main/java/paulevs/betternether/sounds/` (1 files)

- `src/main/java/paulevs/betternether/sounds/SoundRegister.java`

### `src/main/java/paulevs/betternether/structures/` (5 files)

- `src/main/java/paulevs/betternether/structures/IStructure.java`
- `src/main/java/paulevs/betternether/structures/IStructureWorld.java`
- `src/main/java/paulevs/betternether/structures/StructureAltar.java`
- `src/main/java/paulevs/betternether/structures/StructureBuilding.java`
- `src/main/java/paulevs/betternether/structures/StructureNBT.java`

### `src/main/java/paulevs/betternether/structures/big/` (4 files)

- `src/main/java/paulevs/betternether/structures/big/BigStructure.java`
- `src/main/java/paulevs/betternether/structures/big/StructureChunk.java`
- `src/main/java/paulevs/betternether/structures/big/StructureManager.java`
- `src/main/java/paulevs/betternether/structures/big/StructurePos.java`

### `src/main/java/paulevs/betternether/structures/city/` (9 files)

- `src/main/java/paulevs/betternether/structures/city/BigStructureCity.java`
- `src/main/java/paulevs/betternether/structures/city/BoundingBox.java`
- `src/main/java/paulevs/betternether/structures/city/BuildingInfo.java`
- `src/main/java/paulevs/betternether/structures/city/BuildingStructureProcessor.java`
- `src/main/java/paulevs/betternether/structures/city/CityGenerator.java`
- `src/main/java/paulevs/betternether/structures/city/CityStructureManager.java`
- `src/main/java/paulevs/betternether/structures/city/CompositeTemplateProcessor.java`
- `src/main/java/paulevs/betternether/structures/city/StructureAvoidingProcessor.java`
- `src/main/java/paulevs/betternether/structures/city/StructureCityBuilding.java`

### `src/main/java/paulevs/betternether/structures/city/palette/` (2 files)

- `src/main/java/paulevs/betternether/structures/city/palette/CityPalette.java`
- `src/main/java/paulevs/betternether/structures/city/palette/Palettes.java`

### `src/main/java/paulevs/betternether/structures/plants/` (16 files)

- `src/main/java/paulevs/betternether/structures/plants/StructureBlackApple.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureEggPlant.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureEye.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureGrayMold.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureInkBush.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureLucis.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureMagmaFlower.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureMedBrownMushroom.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureMedRedMushroom.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureOrangeMushroom.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureRedMold.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureReeds.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureSmoker.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureStalagnate.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureWartCap.java`
- `src/main/java/paulevs/betternether/structures/plants/StructureWartTree.java`

### `src/main/java/paulevs/betternether/tab/` (2 files)

- `src/main/java/paulevs/betternether/tab/BNCreativeTab.java`
- `src/main/java/paulevs/betternether/tab/CreativeTabAssigner.java`

### `src/main/java/paulevs/betternether/tileentities/` (7 files)

- `src/main/java/paulevs/betternether/tileentities/TileEntityBHShelf.java`
- `src/main/java/paulevs/betternether/tileentities/TileEntityBHSign.java`
- `src/main/java/paulevs/betternether/tileentities/TileEntityChestUniversal.java`
- `src/main/java/paulevs/betternether/tileentities/TileEntityForge.java`
- `src/main/java/paulevs/betternether/tileentities/TileEntityNetherrackFurnace.java`
- `src/main/java/paulevs/betternether/tileentities/TileEntityRegister.java`
- `src/main/java/paulevs/betternether/tileentities/TileEntitySmoker.java`

### `src/main/java/paulevs/betternether/tree/` (2 files)

- `src/main/java/paulevs/betternether/tree/TreeSpace.java`
- `src/main/java/paulevs/betternether/tree/WriteZone.java`

### `src/main/java/paulevs/betternether/tree/build/` (3 files)

- `src/main/java/paulevs/betternether/tree/build/LooseWood.java`
- `src/main/java/paulevs/betternether/tree/build/TreeBuilder.java`
- `src/main/java/paulevs/betternether/tree/build/TreeVoxels.java`

### `src/main/java/paulevs/betternether/tree/canopy/` (2 files)

- `src/main/java/paulevs/betternether/tree/canopy/CanopyShape.java`
- `src/main/java/paulevs/betternether/tree/canopy/GhostCanopy.java`

### `src/main/java/paulevs/betternether/tree/decay/` (2 files)

- `src/main/java/paulevs/betternether/tree/decay/DecayRepair.java`
- `src/main/java/paulevs/betternether/tree/decay/LeafDecay.java`

### `src/main/java/paulevs/betternether/tree/features/` (18 files)

- `src/main/java/paulevs/betternether/tree/features/AnchorTreeBranchFeature.java`
- `src/main/java/paulevs/betternether/tree/features/AnchorTreeFeature.java`
- `src/main/java/paulevs/betternether/tree/features/AnchorTreeRootFeature.java`
- `src/main/java/paulevs/betternether/tree/features/GiantMoldFeature.java`
- `src/main/java/paulevs/betternether/tree/features/GloomwoodTreeFeature.java`
- `src/main/java/paulevs/betternether/tree/features/JellyfishMushroomFeature.java`
- `src/main/java/paulevs/betternether/tree/features/MushroomFirFeature.java`
- `src/main/java/paulevs/betternether/tree/features/NetherSakuraBushFeature.java`
- `src/main/java/paulevs/betternether/tree/features/NetherSakuraFeature.java`
- `src/main/java/paulevs/betternether/tree/features/OldWillowTree.java`
- `src/main/java/paulevs/betternether/tree/features/RubeusBushFeature.java`
- `src/main/java/paulevs/betternether/tree/features/RubeusTreeFeature.java`
- `src/main/java/paulevs/betternether/tree/features/SoulLilyFeature.java`
- `src/main/java/paulevs/betternether/tree/features/TreeFeatureSupport.java`
- `src/main/java/paulevs/betternether/tree/features/TreeGenContext.java`
- `src/main/java/paulevs/betternether/tree/features/WartTreeFeature.java`
- `src/main/java/paulevs/betternether/tree/features/WillowBushFeature.java`
- `src/main/java/paulevs/betternether/tree/features/WillowTreeFeature.java`

### `src/main/java/paulevs/betternether/tree/features/configs/` (2 files)

- `src/main/java/paulevs/betternether/tree/features/configs/GloomwoodTreeConfiguration.java`
- `src/main/java/paulevs/betternether/tree/features/configs/NaturalTreeConfiguration.java`

### `src/main/java/paulevs/betternether/tree/math/` (5 files)

- `src/main/java/paulevs/betternether/tree/math/Crackle.java`
- `src/main/java/paulevs/betternether/tree/math/Spline.java`
- `src/main/java/paulevs/betternether/tree/math/Vector3f.java`
- `src/main/java/paulevs/betternether/tree/math/Volume.java`
- `src/main/java/paulevs/betternether/tree/math/Volumes.java`

### `src/main/java/paulevs/betternether/tree/palette/` (3 files)

- `src/main/java/paulevs/betternether/tree/palette/LeafMarks.java`
- `src/main/java/paulevs/betternether/tree/palette/LogBands.java`
- `src/main/java/paulevs/betternether/tree/palette/TreePalette.java`

### `src/main/java/paulevs/betternether/tree/skeleton/` (5 files)

- `src/main/java/paulevs/betternether/tree/skeleton/Anchor.java`
- `src/main/java/paulevs/betternether/tree/skeleton/ForkingTrunk.java`
- `src/main/java/paulevs/betternether/tree/skeleton/Segment.java`
- `src/main/java/paulevs/betternether/tree/skeleton/Skeleton.java`
- `src/main/java/paulevs/betternether/tree/skeleton/TrunkShape.java`

### `src/main/java/paulevs/betternether/world/` (8 files)

- `src/main/java/paulevs/betternether/world/BNWorldGenerator.java`
- `src/main/java/paulevs/betternether/world/CaveGenerator.java`
- `src/main/java/paulevs/betternether/world/CityAvoids.java`
- `src/main/java/paulevs/betternether/world/FeatureGenerator.java`
- `src/main/java/paulevs/betternether/world/LavaFeatures.java`
- `src/main/java/paulevs/betternether/world/NetherGameRules.java`
- `src/main/java/paulevs/betternether/world/TerrainShaper.java`
- `src/main/java/paulevs/betternether/world/TreeGenerator.java`

## 8. Resource and Build Inventory

| Resource directory | File count | Purpose |
|---|---:|---|
| `src/main/resources/.` | 3 | Resource files |
| `src/main/resources/assets/betternether` | 2 | Resource files |
| `src/main/resources/assets/betternether/advancements` | 23 | Resource files |
| `src/main/resources/assets/betternether/blockstates` | 716 | Resource files |
| `src/main/resources/assets/betternether/lang` | 6 | Resource files |
| `src/main/resources/assets/betternether/loot_tables/chests` | 7 | Resource files |
| `src/main/resources/assets/betternether/loot_tables/entities` | 5 | Resource files |
| `src/main/resources/assets/betternether/models` | 1 | Resource files |
| `src/main/resources/assets/betternether/models/block` | 1887 | Resource files |
| `src/main/resources/assets/betternether/models/item` | 752 | Resource files |
| `src/main/resources/assets/betternether/optifine` | 1 | Resource files |
| `src/main/resources/assets/betternether/particles` | 9 | Resource files |
| `src/main/resources/assets/betternether/recipes` | 102 | Resource files |
| `src/main/resources/assets/betternether/sounds/ambient` | 4 | Resource files |
| `src/main/resources/assets/betternether/sounds/block` | 2 | Resource files |
| `src/main/resources/assets/betternether/sounds/mob` | 2 | Resource files |
| `src/main/resources/assets/betternether/sounds/mob/firefly` | 5 | Resource files |
| `src/main/resources/assets/betternether/sounds/mob/naga` | 3 | Resource files |
| `src/main/resources/assets/betternether/sounds/music` | 3 | Resource files |
| `src/main/resources/assets/betternether/sounds/sounds/ambient` | 4 | Resource files |
| `src/main/resources/assets/betternether/sounds/sounds/block` | 2 | Resource files |
| `src/main/resources/assets/betternether/sounds/sounds/mob` | 2 | Resource files |
| `src/main/resources/assets/betternether/sounds/sounds/mob/firefly` | 2 | Resource files |
| `src/main/resources/assets/betternether/sounds/sounds/mob/naga` | 3 | Resource files |
| `src/main/resources/assets/betternether/structures` | 72 | Resource files |
| `src/main/resources/assets/betternether/structures/city` | 37 | Resource files |
| `src/main/resources/assets/betternether/textures/blocks` | 1213 | Resource files |
| `src/main/resources/assets/betternether/textures/entities` | 3 | Resource files |
| `src/main/resources/assets/betternether/textures/entity` | 9 | Resource files |
| `src/main/resources/assets/betternether/textures/entity/boat` | 12 | Resource files |
| `src/main/resources/assets/betternether/textures/entity/chest` | 42 | Resource files |
| `src/main/resources/assets/betternether/textures/entity/chest_boat` | 12 | Resource files |
| `src/main/resources/assets/betternether/textures/entity/equipment/humanoid` | 3 | Resource files |
| `src/main/resources/assets/betternether/textures/entity/equipment/humanoid_leggings` | 3 | Resource files |
| `src/main/resources/assets/betternether/textures/entity/signs` | 11 | Resource files |
| `src/main/resources/assets/betternether/textures/items` | 173 | Resource files |
| `src/main/resources/assets/betternether/textures/models/armor` | 7 | Resource files |
| `src/main/resources/assets/betternether/textures/particle` | 3 | Resource files |
| `src/main/resources/assets/minecraft/blockstates` | 2 | Resource files |
| `src/main/resources/assets/minecraft/models/block` | 8 | Resource files |
| `src/main/resources/assets/minecraft/models/item` | 2 | Resource files |
| `src/main/resources/assets/minecraft/textures/blocks` | 2 | Resource files |
| `src/main/resources/assets/minecraft/textures/items` | 2 | Resource files |
| `src/main/resources/data/betternether/loot_table/blocks` | 634 | Resource files |
| `src/main/resources/data/betternether/tags` | 1 | Resource files |
| `src/main/resources/data/environmentz/tags/items` | 1 | Resource files |
| `src/main/resources/data/nourish` | 3 | Resource files |

Key root files: `build.gradle`, `gradle.properties`, `dependencies.gradle`, `mcp/fields.csv`, `mcp/methods.csv`, `mcp/params.csv`, `mcp/joined.srg`.

## 9. Verification and Safety

- `./gradlew.bat build --no-daemon --console=plain` succeeds and produces `build/libs/BetterNetherLegacy-0.2.0.2.jar`.
- Offline ASM tests verified that all target classes are actually modified:
  - `ContainerWorkbench`
  - `BlockNetherWart`
  - `BlockLiquid`
  - `ItemMap`
  - `EntityPlayer`
  - `LayerBipedArmor`
  - `EntityRenderer` (new `setupFog` fog-density hook)
  - `TileEntityFurnace` (new `update` crystal-fuel hook)
  - `CopperGolemTransport` and `$Target`
  - `ModernProcessors`
  - `PiglinTasks`
  - `EntityPiglin` and `EntityPiglinBrute`
- Missing target classes/methods are skipped without crashing class loading.
- Runtime behavior should still be smoke-tested in a real 1.12.2 Forge client/server with RetroFutureCore and RetroFuture modules installed.

## 10. Known Approximations and Remaining Gaps

- `CrystalFeature` (`FeatureGenerator.scatterCrystal` / `placeObsidianCrystal`) is line-by-line equivalent to the high-version feature except for the sign convention of the `Vec3` rotation helper (same symmetric distribution).
- `DeltaFeatureMixin` has no dedicated 1.12 ASM hook because neither 1.12.2 nor RetroFuture provides a `DeltaFeature` class; `world/LavaFeatures.java` keeps its own replaceable-block checks.
- Blue ruined portal conversion is applied to all structures using `ModernProcessors.blockAge`, matching the global scope of the high-version `BlockAgeProcessor` mixin (RetroFuture only uses `blockAge` in ruined portal pieces/extras); disable `generate_blue_ruined_portals` to restore original RetroFuture behavior.
- `magma_blob` / `molten_gloomsculk` follow the high-version count / clamped-normal offset / 16x16 stencil / every-layer surface / extend-down structure. The high-version `magma_blob` JSON clamps its horizontal offset to `[-4, -4]`; the port uses the intended `[-4, 4]` range so the feature can actually pass the stencil.
- Mega Lava Lake uses the exact high-version random-spread seeding/offsets, two `nextInt` draws for `LavaLakePiece`, lobe draw order, base-column surface/rim sampling (pre-carver `ChunkGeneratorHell` primer) and cached per-region lake results.
- Thin armor uses one shared slim armor model for players and armor stands, matching high-version `PLAYER_SLIM_ARMOR` selection; it applies to all armor when `thinArmor` is enabled.
- No runtime game launch was performed in this workspace; only compilation and offline bytecode transformation checks were run.

## 11. Maintenance Notes

- If RetroFuture updates class or method names used by `BNTransformer`, update the target constants/descriptors in `BNTransformer.java` and re-run offline ASM checks.
- In production, vanilla methods are SRG-named; `BNTransformer` matches MCP names in development and SRG names in production where applicable. The local `mcp/` directory is the reference for those names.
- `BNHooks` is excluded from transformation by `BNCorePlugin` and is only loaded when injected code executes.
- Keep `BNCorePlugin` resource guard in place so class transformation stays safe if RetroFutureCore is missing; on the main branch the `@Mod` hard dependency (`required-after:retrofuturecore`) prevents the mod from loading without RetroFuture.
- Branch maintenance:
  - Land RetroFuture API/dependency changes on `mc_1.12.2` (main branch).
  - Keep FFD compatibility and the `farmers_future_delight` dependency on `mc_1.12.2-ffd`; changes shared by both branches should be merged/cherry-picked rather than duplicated.
  - When RetroFuture updates an API used here, update the adapters in `compat/`, `items/` and `loot/`, re-run `compileJava`, and refresh section 1.1 / section 4 in this file.
