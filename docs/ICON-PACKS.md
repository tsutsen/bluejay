# Icon packs

Bluejay renders icons through the `IconPack` seam
(`core/designsystem/.../icon/Icon.kt`). The theme editor exposes a per-theme
**Icon pack** choice and an **Icon thickness** slider. The theme stores the pack
id and the weight (`100..700`, Material Symbols `wght` semantics); themes that
never set them use Material Symbols at 400.

## Bundled packs

| Id | Name | Source | License |
| --- | --- | --- | --- |
| `material_symbols` | Material Symbols | https://fonts.google.com/icons | Apache License 2.0 |
| `lucide` | Lucide | https://github.com/lucide-icons/lucide | ISC |
| `phosphor` | Phosphor | https://github.com/phosphor-icons/homepage | MIT |
| `iconoir` | Iconoir | https://github.com/iconoir-icons/iconoir | MIT |

The three SVG packs are stroke based. Their paths are generated into
`PackData.kt` from the official SVGs; only the icons the app uses are bundled.
The icon weight scales the SVG stroke width (100 → 0.6×, 400 → 1.0×,
700 → 1.5×). Material Symbols uses the font's variable `wght` axis, with the
`FILL` axis matching the Filled/Outlined variant of each call site.

## Fallback

`IconPack` reports `supportsWeight`. A pack that cannot render a weight (for
example a future fixed-outline set) makes the editor disable the slider; the
stored weight is kept for a later pack. Icons a pack does not contain fall back
to the Material Symbols rendering, so the app never loses an icon.

## Regenerating the SVG packs

The generator lives outside the repo (it needs the upstream SVG checkouts). The
generated artifact is `PackData.kt`; keep the source links and licenses above
when adding or refreshing a pack.
