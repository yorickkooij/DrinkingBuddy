# Ideas for later

## BAC complication as a gauge (`RANGED_VALUE`)

Add `RANGED_VALUE` to the types `BacComplicationService` supports, so watch faces that show
gauges draw the BAC as a filling ring with the number in the middle. Faces without gauge
support keep using the existing `SHORT_TEXT` / `LONG_TEXT` data.

- Decide what "full" means: e.g. 0.5‰, or the local legal driving limit (maybe a setting).
- Add the type to both `SUPPORTED_TYPES` entries in `AndroidManifest.xml`.
- Return `RangedValueComplicationData` (value = BAC, min = 0, max = chosen limit, with text
  and content description) from `onComplicationRequest` and `getPreviewData`.
