# MultiLobby

MultiLobby is a Folia-ready multi-lobby hub management plugin for Paper and Folia `1.21.11`.

It assigns players across multiple configured hub spawns, provides a locked hub selector item, opens a GUI for lobby switching, and supports controlled overflow when every hub has reached its soft capacity.

## Features

- Built for Paper/Folia `1.21.11`
- Multi-hub routing with configurable hub order
- Automatic join assignment
- Soft player limits per hub
- Optional overflow balancing when all hubs are full
- Locked inventory selector item
- Click-to-open hub selector GUI
- Fully configurable English messages
- Admin commands for spawn setup, moving players, reloads, and status checks
- Friendly integration flow for FancyNPCs and FancyHolograms

## Current Hub Logic

MultiLobby currently tracks hubs by **plugin assignment**, not by area radius or region detection.

That means:

- A player is counted in a hub after being assigned there by join routing, GUI selection, or an admin command.
- The configured spawn is used as the teleport destination.
- The plugin does **not** currently detect hub membership from player position alone.

This design is simple, stable, and works well for hub selectors where players are moved intentionally between lobby instances.

## Requirements

- Java `21`
- Paper or Folia `1.21.11`
- Maven `3.9+` if building from source

## Installation

1. Build the plugin or download the compiled jar.
2. Place the jar in your server `plugins` folder.
3. Start the server once.
4. Edit the generated configuration if needed.
5. Restart the server or run `/multilobby reload`.

## Quick Start

After installing the plugin:

1. Join the server as an operator.
2. Stand at the spawn point for Lobby 1.
3. Run:

```text
/multilobby setspawn hub-1
```

4. Stand at the spawn point for Lobby 2.
5. Run:

```text
/multilobby setspawn hub-2
```

6. Stand at the spawn point for Lobby 3.
7. Run:

```text
/multilobby setspawn hub-3
```

8. Verify the setup:

```text
/multilobby status
```

Once that is done:

- new players will be routed to `hub-1`, then `hub-2`, then `hub-3`
- each hub defaults to a soft limit of `20` players
- when all hubs are full, overflow can still place players using round-robin balancing if enabled

## Default Join Behavior

The default configuration works like this:

- `hub-1` accepts players until it reaches `20`
- then `hub-2` accepts players until it reaches `20`
- then `hub-3` accepts players until it reaches `20`
- if all hubs are full and overflow is enabled, players are distributed `hub-1 -> hub-2 -> hub-3 -> repeat`

This gives you a soft cap while still allowing access during busy periods.

## Commands

```text
/multilobby
/multilobby menu [player]
/multilobby selector [player]
/multilobby setspawn <hub-id>
/multilobby move <player> <hub-id>
/multilobby status
/multilobby reload
```

## Permissions

```text
multilobby.admin
multilobby.reload
multilobby.setspawn
multilobby.menu
multilobby.menu.others
multilobby.selector
multilobby.selector.others
multilobby.move
multilobby.status
```

## Selector Item

By default, the plugin gives players a locked selector item:

- material: `COMPASS`
- slot: `4`
- right-click opens the hub selector GUI
- item movement, dropping, dragging, and swapping can be blocked

You can change the selector item in `config.yml`.

## Configuration

The main configuration file is:

```text
plugins/MultiLobby/config.yml
```

Important sections:

### `settings`

Controls:

- automatic join assignment
- selector item behavior
- inventory cleanup on join
- overflow mode
- auto join messages

### `menu`

Controls:

- GUI title
- GUI size
- filler item
- status lore
- highlight for the current hub

### `selector-item`

Controls:

- item material
- custom model data
- item name
- lore
- glint
- unbreakable state

### `hubs`

Each hub supports:

- `enabled`
- `display-name`
- `icon`
- `menu-slot`
- `max-players`
- `spawn.world`
- `spawn.x`
- `spawn.y`
- `spawn.z`
- `spawn.yaw`
- `spawn.pitch`

## Example Hub Configuration

```yml
hubs:
  hub-1:
    enabled: true
    display-name: "<green><bold>Hub 1"
    icon: LIME_DYE
    menu-slot: 11
    max-players: 20
    spawn:
      world: world
      x: 0.5
      y: 80.0
      z: 0.5
      yaw: 0.0
      pitch: 0.0
```

## FancyNPCs Setup

FancyNPCs is a great fit for this plugin because you can use a central selector NPC.

Recommended setup:

1. Create one NPC at your main hub selector area.
2. Give the NPC an interaction that runs:

```text
/multilobby menu
```

3. Hide or style the NPC name as desired.
4. Place a hologram above it for instructions.

Suggested NPC labels:

- `Hub Selector`
- `Choose Lobby 1, 2, or 3`

## FancyHolograms Setup

FancyHolograms works well as a visual layer above your selector NPC.

Simple example text:

```text
<gold><bold>Hub Selector
<gray>Click to choose a lobby
<dark_gray>Lobby 1, Lobby 2, Lobby 3
```

Recommended approach:

- use **one** central FancyNPCs selector
- use **one** FancyHolograms display above it
- let MultiLobby handle the real routing and balancing

You do not need one hologram per hub unless you want visual signs at each lobby area.

## Building From Source

Build with Maven:

```text
mvn -DskipTests package
```

The output jar will be generated in:

```text
target/multilobby-1.0.0.jar
```

## Project Information

- Author: `Allync`
- Package: `me.allync.multilobby`
- Platform: `Paper/Folia 1.21.11`
- License: `MIT`

## Roadmap Ideas

Possible future improvements:

- radius or cuboid-based hub detection
- PlaceholderAPI expansion for live hub counts
- WorldGuard region integration
- queue mode when all hubs are full
- cross-server routing support
- database-backed persistence

## Support Notes

If you use this plugin on Folia, keep hub areas reasonably separated if you build multiple active zones in the same world. That keeps the layout cleaner and better aligned with Folia's region-based design.

If you change hub ids in the config, re-check your saved spawns and menu layout.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
