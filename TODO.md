# To do

Open work for Drinking Buddy. Details for the larger items live in [IDEAS.md](IDEAS.md).

## Next

- [ ] **Re-test the small-screen fixes on the 384 px emulator:** tile lock time fits; Quick Add
      label whole (no "+"); drink chip keeps "33cl" on one line and cuts long names instead;
      Settings title clear of the sex selector, "Weight" not cut; number keypad label, ✓ and
      backspace all on screen. Then the remaining responsive suspects: "min/unit" label,
      Drinks hint line.
- [ ] **Check the tile clock on the emulator:** it ticks without a tile refresh, and the drink
      grid is in the same place with and without the pacing line.
- [ ] **Check the stats screen on the emulator** (`DrinkSeriesStatsScreen`): axis labels on full
      hours (00:00, not 23:59) and not overlapping, a session that is still going (curve runs on
      to sober, small clock icon above the axis at the current time), dashed reference lines at
      0.02 / 0.05 / 0.15 / 0.3 (only those below the peak), an empty/missing session.
- [ ] **Swipe between pages while on a list.** Page swipes are locked once the list scrolls past
      the header (`PagerPage`, `lockPagerSwipe`), because the drink chips use a horizontal swipe
      for Delete / tile slot. Options: allow page swipes on lists without swipeable chips
      (History), or only lock while a swipe starts on a chip.

## Later

- [ ] Colour picker swatches are 26 dp; Wear needs at least 48 dp touch targets
      (`ColorPickerScreen`).
- [ ] BAC complication as a gauge (`RANGED_VALUE`), see IDEAS.md.

## Done

- [x] Tile migrated to `protolayout-material3`, original round 2×2 design with BAC in the centre.
- [x] Pacing end time ("[lock] hh:mm") on the tile, below the grid; grid stays centred.
- [x] Clock back on top of the tile as a dynamic time; grid fixed between equal top/bottom slots.
- [x] Stats screen review: peak BAC in ‰ like the tile, whole session in one chart view,
      drink overlay dropped for a clock-time legend, "Sober hh:mm", no endless "Loading...".
- [x] 24h notation everywhere (tile clock, lock time, stats screen).
