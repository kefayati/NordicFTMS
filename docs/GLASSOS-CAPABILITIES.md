# GlassOS capability catalog

Inventory of the GlassOS gRPC services defined by the proto files in this
repository (`app/src/main/proto/com/ifit/glassos/`), what this app wires up,
and what remains unused. This is a catalog only; unused capabilities are not
implemented here. Safety sensitivity is a rough guide for anyone considering
wiring them up: read [SAFETY.md](../SAFETY.md) first.

## Services and methods

| Service | Method | Used | Notes |
|---|---|---|---|
| SpeedService | `SetSpeed` | yes | FTMS/Dircon target speed, result awaited and mapped |
| SpeedService | `SpeedSubscription` | yes | live speed data |
| SpeedService | `GetSpeed` | no | one-shot read; subscription covers it. Low value, read-only |
| SpeedService | `CanRead` / `CanWrite` | no | capability probes. Could gate FTMS feature advertisement honestly instead of assuming. Read-only, low risk |
| InclineService | `SetIncline` | yes | result awaited and mapped for FTMS writes |
| InclineService | `InclineSubscription` | yes | live incline data |
| InclineService | `GetIncline` | no | one-shot read. Low value, read-only |
| InclineService | `CanRead` / `CanWrite` | no | as above; `CanWrite` could explain incline writes that succeed at the shim but do not move the deck. Read-only |
| ResistanceService | `SetResistance` | yes | FTMS target resistance (result not yet propagated to the FTMS response) |
| ResistanceService | `ResistanceSubscription` | yes | live resistance data |
| ResistanceService | `GetResistance` | no | one-shot read. Low value, read-only |
| ResistanceService | `CanRead` / `CanWrite` | no | capability probes. Read-only |
| CadenceService | `CadenceSubscription` | yes | live cadence |
| CadenceService | `GetCadence` / `CanRead` | no | one-shot/probe. Read-only |
| DistanceService | `DistanceSubscription` | yes | live distance |
| DistanceService | `GetDistance` / `CanRead` | no | one-shot/probe. Read-only |
| WattsService | `WattsSubscription` | yes | live power |
| WattsService | `GetWatts` / `CanRead` | no | one-shot/probe. Read-only |
| ConsoleService | `GetConsole` | yes | machine type, ranges, limits |
| ConsoleService | `ConsoleChanged` | yes | console info updates |
| ConsoleService | `GetConsoleState` | diagnostic | console state incl. `SAFETY_KEY_REMOVED`, `LOCKED`, `WARM_UP`, `COOL_DOWN` |
| ConsoleService | `ConsoleStateChanged` | diagnostic only | stream held open only with detailed tracing; could drive FTMS machine-status notifications. Read-only, medium value |
| ConsoleService | `GetKnownConsoleInfo` | no | cached console info variant. Read-only, low value |
| WorkoutService | `StartNewWorkout` | yes, opt-in | remote start, off by default (see SAFETY.md). **High safety sensitivity** |
| WorkoutService | `Resume` | yes, opt-in | as above. **High** |
| WorkoutService | `Pause` | yes, opt-in | as above. Medium |
| WorkoutService | `Stop` | yes, opt-in | attempted regardless of reported state. Medium (a stop that fails silently is its own hazard) |
| WorkoutService | `GetWorkoutState` | yes | start/resume decision input |
| WorkoutService | `WorkoutStateChanged` | diagnostic only | stream held open only with detailed tracing; could drive FTMS training-status/machine-status. Read-only, medium value |

## ConsoleInfo fields not consumed

`ConsoleInfo` carries more than the app reads today (machine type and
speed/incline/resistance ranges are used). Unused or partially used fields
worth knowing about:

- `canSetSpeed`, `canSetIncline`, `canSetResistance`, `canSetGear` —
  per-machine write capability. Could drive honest FTMS feature/range
  advertisement and explain accepted-but-not-applied writes. Read-only.
- `supportsStartRequested`, `supportsRequireStartRequested`,
  `supportsKeyPressObserved` — hints at console start-request semantics that
  may matter for remote start preconditions. **Safety-relevant; investigate
  before relying on remote start.**
- `supportsPulse` — pulse/heart-rate capability flag, but no heart-rate
  service or data message exists in these protos.
- `minGear`/`maxGear`, `canSetActivationLock`, `supportsConstantWatts` —
  gear/activation/constant-watts capabilities with no corresponding service
  methods in these protos.
- `weightKg`, `maxWeightKg` — user/machine weight. Privacy-sensitive if
  ever surfaced; no current use.
- `totalTimeSeconds`, `totalDistanceKm` — lifetime totals. Read-only.
- `warmUpTimeoutSeconds`, `coolDownTimeoutSeconds`, `pauseTimeoutSeconds`,
  `resultsTimeoutSeconds` — workout lifecycle timing. Relevant to
  start/pause behavior expectations.
- `supportsVerticalGain`, `supportsVerticalNet` — elevation accounting flags.
- Serial/firmware/controller version strings — diagnostics only; treat as
  device-identifying information in reports.

## Not present in these protos

No services or messages exist here for: heart rate/pulse data, fan control,
media/volume, user/profile management, workout programs/templates, calories
or other energy metrics, elevation gain data, or activation lock control.
Whether GlassOS exposes those elsewhere is unknown from this repository;
absence here is not proof of absence on the console.

## Data message fields

Speed/incline data messages carry `workoutID`, `timeSeconds`, and
last/max/avg/min values. Only the "last" values are surfaced today; elapsed
workout time and averages could enrich FTMS treadmill data. Read-only, low
risk, moderate value.
