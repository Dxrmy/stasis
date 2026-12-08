# Stasis

Client-side Fabric 26.3 idle-hook and tick-cache optimizer.

## Features
- **Zoomify**: Fast-paths `getZoomDivisor()` when zoom is idle.
- **PolyCompose**: Skips per-frame Compose overlay hooks when no screen is open.
- **Punchy**: Caches `PunchyTuningConfig.getActiveMixPackOptionIds()` and `getMixPackSlotOptionIds()` per `ResourceManager` reload cycle, cutting per-tick string normalization and collection churn across Punchy's state machines.
