# Changelog

## [1.0.0] (Minecraft 26.4.1 - Fabric)

### Added

- Support for **Minecraft `26.4.1`** on **Fabric Loader `0.20.1`** and **Fabric API `0.170.0+26.4.1`** with **Java `25`** (`fabric-loom=1.20.2`, Gradle `9.9.2`).
- `#minecraft:bundles` (`ItemTags.BUNDLES`) tag check in `ShapedRecipeMixin` alongside `BundleItem` inheritance checks so custom datapack recipes upgrading from tag-registered modded bundles preserve `DataComponents.BUNDLE_CONTENTS` and `DataComponents.CUSTOM_NAME`.
- Cooperative MixinExtras `@ModifyExpressionValue` capacity hooks in `BundleContentsBuilderMixin` (`getMaxAmountToAdd`, `canInsertNewSlots`, `getWeightWithAddedItems`) and `#minecraft:bundles` tag check in `HandledScreenMixin` for cross-mod compatibility without `@Redirect` collisions.

### Changed

- Updated `gradle.properties`, `fabric.mod.json` (`"minecraft": "~26.4.1"`), `README.md`, `CONTRIBUTING.md`, `tools/TextureGenerator.java`, and GitHub Actions workflows (`.github/workflows/build.yml`, `.github/workflows/release.yml`) for Minecraft `26.4.1`.
- Verified all common and client Mixin method and field descriptors against Minecraft `26.4.1` bytecode (`BundleContents`, `BundleContents.Mutable`, `BundleItem`, `BundleTooltip`, `ShapedRecipe`, `AbstractContainerScreen`, `ClientBundleTooltip`, `ClientTooltipComponent`).
- Standardized verified output artifact naming to `bundleupgrade-fabric-26.4.1-1.0.0.jar`.

### Fixed

- Preserved automatic stack-splitting protection when storing more than 64 identical items in an upgraded bundle across `tryInsert`, `BundleContents.Mutable.<init>`, `mergeIdenticalStacks`, and `BundleContents.<init>`.
- Verified clean client (`runClient`) and dedicated server (`runServer`) runtime startup on Minecraft `26.4.1` with zero Mixin, asset, recipe, or tag errors.

### Removed

- Kept tracked `gradle.properties` free of machine-specific local JDK home configuration for portable developer and CI builds.
