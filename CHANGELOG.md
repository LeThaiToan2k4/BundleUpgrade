# Changelog

## [1.0.0] (Minecraft 26.4 - Fabric)

### Added

- Support for **Minecraft `26.4`** on **Fabric Loader `0.20.1`** and **Fabric API `0.169.4+26.4`** with **Java `25`** (`fabric-loom=1.20.2`, Gradle `9.9.2`).
- Cooperative MixinExtras `@ModifyExpressionValue` capacity hooks in `BundleContentsBuilderMixin` (`getMaxAmountToAdd`, `canInsertNewSlots`, `getWeightWithAddedItems`) so other bundle mods can chain safely without `@Redirect` collisions.
- Post-flattening oversized stack splitting hook on `BundleContents.Mutable#mergeIdenticalStacks` to keep all internal slot entries within `1 <= count <= maxStackSize` when modified via slot/item commands.
- `#minecraft:bundles` (`ItemTags.BUNDLES`) tag check in `HandledScreenMixin` so right-click-and-drag bundle distribution works across both `BundleItem` subclasses and tag-registered modded bundles carrying `DataComponents.BUNDLE_CONTENTS`.

### Changed

- Updated `gradle.properties`, `fabric.mod.json` (`"minecraft": "~26.4"`), `README.md`, `CONTRIBUTING.md`, `tools/TextureGenerator.java`, and GitHub Actions workflows (`.github/workflows/build.yml`, `.github/workflows/release.yml`) for Minecraft `26.4`.
- Migrated `HandledScreenMixin` (`AbstractContainerScreen`) to Minecraft `26.4`'s `SlotWidget` container screen architecture:
  - Updated `quickCraftSlots` (`Set<SlotWidget>`), `getHoveredSlot()`, and `slotClicked(@Nullable SlotWidget, int, int, ContainerInput)` shadows and drag slot handling.
  - Updated quick-craft state access to `isQuickCrafting()` / `setQuickCrafting(boolean)` and aligned right-click drag detection and release verification with `MouseButtonEvent#isRightMouse()` and `getContainerClickButton(MouseButtonEvent)` (`quickCraftingButton == 1`).
- Migrated `BundleTooltipComponentMixin` (`ClientBundleTooltip#getProgressBarFill`) from removed `Mth.clamp(int, int, int)` to `Math.clamp(long, int, int)`.
- Added explicit JVM method descriptors across all Mixin injection points (`BundleContentsBuilderMixin`, `BundleItemMixin`, `BundleTooltipComponentMixin`, `HandledScreenMixin`, `TooltipComponentMixin`, `ShapedRecipeMixin`, `BundleContentsComponentMixin`).
- Standardized verified output artifact naming to `bundleupgrade-fabric-26.4-1.0.0.jar`.

### Fixed

- Fixed client compilation and container screen drag distribution against Minecraft `26.4`'s `Mth` cleanup and `AbstractContainerScreen` `SlotWidget` / container click button refactor.
- Preserved automatic stack-splitting protection when storing more than 64 identical items in an upgraded bundle across `tryInsert`, `BundleContents.Mutable.<init>`, `mergeIdenticalStacks`, and `BundleContents.<init>`.

### Removed

- Removed machine-specific local JDK home configuration from tracked `gradle.properties` for portable developer and CI builds.
- Removed all `@Redirect` injectors in favor of MixinExtras `@ModifyExpressionValue`.
