# Changelog

## [1.3.2] - Unreleased

- Verified and updated for Minecraft 26.4.1 (single JAR covers 26.1 through 26.4.1) with Fabric Loader 0.20.1, Fabric API 0.170.0+26.4.1, and NeoForge 26.4.1.3-beta.

## [1.3.1] - Unreleased

- The same JAR now also runs on Minecraft 26.4, so it covers every version from 26.1 to 26.4.
- `/home` and `/spawn` are now visible to the server console and command blocks too. Running them there gives vanilla's "A player is required to run this command here" error. Before, they just didn't show up. This is needed because 26.4 no longer lets mods hide commands with their own checks.

## [1.3.0] - 2026-12-02

OMWH 1.3.0 is one JAR that runs on Fabric and NeoForge, on every Minecraft version from 26.1 to 26.3.

### Added

- NeoForge support. The same JAR works on Fabric and NeoForge; each loader only reads its own part.
- Support for Minecraft 26.1, 26.1.1, 26.1.2 and 26.2, as well as 26.3.

### Under the hood

- The code is split into a shared part that only uses vanilla Minecraft, plus a small Fabric part and a small NeoForge part that pass their server events to it. The build packs both into one JAR, the same way 3rdVive and Who Stopped The Music do.
- OMWH is still compiled against 26.3. A link checker compares the JAR against every older version's game files and fails the build if OMWH calls something that isn't there.
- The only thing that didn't exist before 26.3 was the new parent class for beds (added for straw beds). OMWH now recognizes beds by their block state, which every bed has on every version.
- New server self-tests start a real Fabric and NeoForge server on each supported version with the finished JAR and check that `/home` and `/spawn` are registered.

## [1.2.1.1] - 2026-11-25

OMWH 1.2.1.1 makes `/spawn` and `/home` safety checks fast again and stops them from failing quietly.

### Changed

- `/spawn` safety searches now check the closest spots first: nearby columns before far ones, and heights 0, +1, -1, +2, -2 and so on, up to 16 blocks up or down. The search still reaches 48 blocks sideways.
- Slabs, stairs, dirt paths, farmland, soul sand, mud and similar blocks now count as ground for `/spawn`, and carpets or thin snow at foot level no longer block a spot. Fences and walls still do. Campfires, soul campfires and pointed dripstone are now hazards.
- Added `teleportCancelledMessage`. A waiting `/home` or `/spawn` that is dropped because the player or their ride changed now says so instead of doing nothing.

### Fixed

- `/spawn` and `/home` no longer take a very long time. A waiting search could check only one spot per server tick (about 20 a second); it now shares the full per-tick budget between waiting players. Chunk loading is still limited to two chunks per search per tick.
- `/home` no longer waits a server tick for every terrain read whose chunks are already loaded.
- Sneaking, swimming or crawling while a teleport waited no longer cancels it silently.

## [1.2.1] - 2026-09-19

### Changed

- Updated OMWH for Minecraft 26.3, Fabric Loader 0.19.5, Fabric API 0.161.0, and Java 25.
- `/home` now recognizes Minecraft 26.3's straw beds and applies the same saved-home terrain preparation and safety rules used for other beds.

## [1.2.0] - 2026-08-24

OMWH 1.2.0 expands dimension support, gives players an optional safety override, and makes mounted teleports and destination checks more predictable.

### Added

- `/home` can now use a valid bed, charged respawn anchor, or server-set respawn point in another dimension. Cross-dimension homes are enabled by default through `enableCrossDimensionTeleport`.
- Added `/home force` and `/spawn force`. They are enabled by default and available to every player who can run the parent command. Force skips destination safety and vehicle-size checks only; it does not bypass cooldowns, missing homes, dimension routing, disabled spawn destinations, unavailable worlds, or teleport failures.
- Added separate spawn settings for each dimension type. The exact defaults are:

  | Destination | Default |
  |---|---:|
  | Overworld | Enabled |
  | Nether | Disabled |
  | End | Disabled |
  | Modded dimensions | Disabled |

  When the current dimension's destination is disabled, `/spawn` may fall back to Overworld spawn only when both cross-dimension teleporting and Overworld spawn are enabled.
- All command feedback can now be configured, including success, cooldown, safety, disabled-dimension, pending-search, passenger-limit, group-verification, and internal-error messages. Messages support `&` and `§` color codes plus the documented `{time}`, `{command}`, `{player}`, `{destination}`, and conditional `{forceGuidance}` placeholders.

### Changed

- Nether `/spawn` now applies Minecraft's normal 1:8 Overworld-to-Nether coordinate scaling and clamps the result to the Nether world border. For example, Overworld spawn at `(2400, 64, -1600)` maps near `(300, 64, -200)` in the Nether instead of using the raw Overworld X/Z values.
- End `/spawn` now uses Minecraft's vanilla End arrival. Minecraft recreates the obsidian platform and supplies the normal arrival height, west-facing orientation, portal sound, and related transition behavior. Normal `/spawn` checks that exact destination; force keeps the vanilla transition but skips OMWH's placement checks.
- Normal `/home` now prepares saved-home terrain as Minecraft's placement rules and OMWH's safety checks need it instead of loading a fixed area up front. Force still prepares the terrain Minecraft needs to resolve the home, but skips OMWH's safety checks.
- Normal `/spawn` now prepares terrain as each possible safe spot needs it while searching within 48 blocks of the spawn anchor on each axis. Cold terrain and longer searches can remain pending across server ticks instead of causing an immediate refusal.
- A second normal `/spawn` is refused while that player's search is pending. `/home` or `/spawn force` cancels the pending search and continues. OMWH also cancels a pending search when the player disconnects or respawns, or when their dimension, vehicle geometry, or passenger tree changes.
- Passenger groups are limited to 64 entities. Larger groups are refused before movement. Normal mounted searches also refuse roots wider than 14 blocks or requiring more than 16 blocks of clear height rather than scanning beyond those bounds.
- Cooldown state now clears when a player disconnects. This also clears the PvP cooldown: a player who reconnects receives the join cooldown instead. Servers concerned about combat logging should compare `joinCooldownSeconds` with `pvpCooldownSeconds`.
- OMWH no longer logs an INFO line for every `/spawn` use.
- The built-in `unsafeHomeMessage` and `unsafeSpawnMessage` now read `It is not safe to teleport here.` with force guidance when force is enabled. Existing configuration files are not rewritten. A configured old message remains unchanged; the new text applies to newly generated configs and existing configs that omit those fields.

### Fixed

- Mounted teleports now refresh Minecraft's tracking for the moved vehicle and passenger group, so boats, minecarts, horses, riders, and nested passengers remain visible and usable without relogging.
- Normal `/home` now rejects fluids and hazardous blocks in the player's or vehicle's destination space and supporting layer before anything moves.
- Hazard checks now match exact blocks. Blocks such as fire coral, or modded blocks whose names merely contain `fire`, `lava`, or `magma`, are no longer treated as hazards by name alone.
- Self-inflicted damage now uses the normal damage cooldown instead of the PvP cooldown.
- When event cooldowns overlap, the longer unexpired restriction wins. A shorter damage or join restriction can no longer replace a longer PvP restriction.
- If Minecraft starts moving a group but OMWH cannot verify every passenger afterward, players are told to check the group and the regular cooldown starts. A refusal before movement still starts no regular cooldown.

### Upgrade notes for server owners

- OMWH has no permission nodes. All player command sources can run the configured base commands, and any player who can run a base command can use its `force` child while `enableForceOverride` is enabled. Force can be toggled globally, but it cannot be permissioned separately.
- Existing configs are not rewritten. New fields omitted from an existing file use their built-in defaults, including Nether, End, and modded-dimension spawn being disabled.
- Configuration is loaded only during startup. Restart the server after editing `config/omwh.json`; OMWH has no reload command.
- Known config fields now require the documented JSON type and valid value. Quoted numbers or booleans, `null`, negative cooldowns, invalid or duplicate command names, malformed JSON, and a non-object root stop startup with a specific configuration error. Omitted fields still use defaults, and unknown fields are still ignored.
- Remove the old OMWH jar before installing 1.2.0. Leaving old and new jars together causes Fabric Loader to stop on a duplicate mod ID.
- Normal `/home` and `/spawn` may stay pending while OMWH prepares only the terrain their current placement work needs. Neither command needs spawn-area pregeneration or permanent chunk loading.

## [1.1.3] - 2026-07-29

### Fixed

- Fixed `/home` moving mounted players and vehicles upward, sometimes onto roofs, when the home did not have enough room.
- Fixed mounted `/home` and `/spawn` teleports sometimes leaving clients out of sync with vehicles and passengers.
- `/spawn` now chooses nearby safe ground with enough support and clear space for the player or vehicle.

## [1.1.0] - 2026-03-01

### Added

- Added `config/omwh.json` for cooldowns, command names, messages, sounds, and particles.
- Added Minecraft color-code and `{time}` support to configurable messages.

## [1.0.0] - 2026-03-01

### Added

- Added `/home` and `/spawn` with PvP, damage, join, and regular cooldowns.
- Added teleport support for vehicles and mounts.

[1.2.1.1]: https://github.com/ff-tech-xyz/omwh/compare/v1.2.1...v1.2.1.1
[1.2.1]: https://github.com/ff-tech-xyz/omwh/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/ff-tech-xyz/omwh/compare/v1.1.3...v1.2.0
[1.1.3]: https://github.com/ff-tech-xyz/omwh/compare/v1.1.0...v1.1.3
[1.1.0]: https://github.com/ff-tech-xyz/omwh/releases/tag/v1.1.0
[1.0.0]: https://github.com/ff-tech-xyz/omwh/releases/tag/v1.0.0
