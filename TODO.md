# To do

Open work for Drinking Buddy. Details for the larger items live in [IDEAS.md](IDEAS.md).

## Next

- [ ] **Reinstate the clock at the top of the tile.** Use a dynamic time so it never goes stale
      (see "Clock back on the tile" in IDEAS.md).
- [ ] **Responsive design, especially for small watches.** There are quite a few issues on small
      round screens. Check every screen on the small round emulator (384 px) and fix clipping,
      wrapping and crowding. Known suspects: the Settings page (title vs. selector spacing,
      "min/unit" label), the Drinks hint line, the tile grid with the pacing line below it.
- [ ] **Take a critical look at the drinking session screen with the chart**
      (`DrinkSeriesStatsScreen`): what it shows, whether the chart reads well on a watch, and layout.

## Later

- [ ] Colour picker swatches are 26 dp; Wear needs at least 48 dp touch targets
      (`ColorPickerScreen`).
- [ ] BAC complication as a gauge (`RANGED_VALUE`), see IDEAS.md.

## Done

- [x] Tile migrated to `protolayout-material3`, original round 2×2 design with BAC in the centre.
- [x] Pacing end time ("[lock] hh:mm") on the tile, below the grid.
