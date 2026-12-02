# Ideas for later

## BAC complication as a gauge (`RANGED_VALUE`)

Add `RANGED_VALUE` to the types `BacComplicationService` supports, so watch faces that show
gauges draw the BAC as a filling ring with the number in the middle. Faces without gauge
support keep using the existing `SHORT_TEXT` / `LONG_TEXT` data.

- Decide what "full" means: e.g. 0.5‰, or the local legal driving limit (maybe a setting).
- Add the type to both `SUPPORTED_TYPES` entries in `AndroidManifest.xml`.
- Return `RangedValueComplicationData` (value = BAC, min = 0, max = chosen limit, with text
  and content description) from `onComplicationRequest` and `getPreviewData`.

## Clock back on the tile

The tile used to show the time in an arc at the top, but as static text it went stale between
refreshes, so it was removed. Bring it back so it stays correct without re-rendering the tile:

- Use a dynamic time expression (`DynamicInstant.platformTimeWithSecondsPrecision()` formatted to
  hours and minutes) so the watch updates the text itself. Needs a renderer that supports dynamic
  values; keep a static fallback text for older watches.
- Place it in the free space at the top (the pacing "[lock] time" line now sits below the grid).
