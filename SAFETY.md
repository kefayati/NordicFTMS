# Safety

NordicFTMS can control fitness equipment that has moving parts (belts, incline motors, resistance). Read this before using any control feature.

## Remote start/stop (experimental)

- FTMS apps can request **Start/Resume** and **Stop/Pause** of the workout. A remote start can set the belt in motion without anyone touching the console.
- This feature is **off by default**. It is enabled only by an explicit opt-in switch in the app ("Allow FTMS apps to start/stop the workout"), which shows a warning dialog that must be confirmed before the setting turns on; cancelling leaves it off. While it is off, Start/Resume is rejected with FTMS result `0x05` (Control Not Permitted); Stop/Pause remains available to a client holding control so the belt can always be stopped.
- Even when enabled, a client must first request control. Nothing starts automatically on boot or on connection.
- Before a remote Start/Resume is dispatched, the app performs a **safety-key pre-check**: it freshly reads the console state from GlassOS and refuses to start (FTMS result `0x04`, Operation Failed) if the console reports `SAFETY_KEY_REMOVED`, an unknown/not-ready state (locked, sleep, error, disconnected), or the state cannot be read. Stop/Pause is never blocked by this check. Limits: GlassOS exposes no direct "key present" boolean, so console state is a proxy — operable states (idle, workout, paused, results, warm-up, cool-down, resume) are treated as key-present on the assumption the console reports `SAFETY_KEY_REMOVED` when the key is pulled, which is unverified on hardware; demo mode is refused. The check cannot detect a key removed in the brief window after the read, a console that misreports or does not transition its state on key removal, or whether anyone is wearing the clip. It is a fail-closed gate, not a safety device.
- Unknown or unsafe workout states, or an unavailable backend, cause the command to fail rather than guess.

## Safety key and console

The console controls and the **safety key remain the stop of record**. Do not rely on a Bluetooth or network command to stop the machine in an emergency. Always wear the safety key clip when the belt can move.

## Precautions

- Keep the belt area and surroundings clear before enabling remote start/stop or starting a workout.
- Do not leave the equipment unattended while remote start/stop is enabled. Keep children and pets away.
- Turn the option off when you are not actively using an app that needs it.
- Incline and start/stop behavior has not yet been verified on all hardware; hardware verification is pending.

## Disclaimer

This software is experimental and provided **as is, without warranty** of any kind, as stated in the GNU General Public License v3.0 (see [LICENSE](LICENSE)), which continues to apply in full. Use it at your own risk. This project is not affiliated with, endorsed by, or sponsored by NordicTrack or iFIT.

## Additional notes

- Stop and Pause are always accepted from a client that holds control, even
  when remote start is disabled, so a connected app can always stop the belt.
  Only Start/Resume requires the opt-in.
- Start from idle and Resume from paused can move the belt, possibly at a
  previously set speed. Treat every remote start as belt movement.
- A failed or timed-out result does not guarantee the command had no physical
  effect; the console may have applied it after the deadline. Verify belt
  state on the console.
- FTMS control is not authenticated: any Bluetooth client in range that
  connects and requests control can send commands. Enable remote start only
  in an environment where that is acceptable, and turn it off when not in use.
- The DIRCON transport does not implement Start/Stop/Pause; those opcodes
  return Not Supported there.
