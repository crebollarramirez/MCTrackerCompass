# MCTrackerCompass - Advanced Player Tracker Plugin

A Minecraft Spigot plugin that provides a custom compass for tracking players across dimensions.

## Features

- **Player Tracking**: Track any online player with a special compass.
- **Cross-Dimensional Tracking**: Supports tracking across Overworld, Nether, and End.
- **Portal Guidance**: Points to the last known portal if the target is in a different dimension.
- **Manual Updates**: Right-click the compass to update target location and see distance.
- **Horizontal Distance**: Shows accurate ground distance (ignoring height differences).
- **Action Bar Feedback**: Distance information appears above your hotbar.
- **Per-Player Tracking**: Each hunter can track a different target.
- **Persistent Data**: Uses Minecraft's PersistentDataContainer to identify tracker compasses.

## Installation

1. Ensure you have a Minecraft server running Spigot or Paper 1.20.1+.
2. Use the Makefile to build and install the plugin:

   ```bash
   make install
   ```

   This will compile the plugin, package it into a JAR file, and copy it to your server's `plugins/` folder.

3. Restart your server or reload plugins.

## Commands

- `/track <player>` - Create a tracker compass to track the specified player.
- `/untrack` - Stop tracking players.
- `/trackinfo` - Show information about the currently tracked player.

## Permissions

- `mctrackercompass.track` - Allows creating tracker compasses (default: true).
- `mctrackercompass.untrack` - Allows stopping tracking (default: true).
- `mctrackercompass.trackinfo` - Allows viewing tracking information (default: true).

## How It Works

### Tracking Players

1. Use `/track <playername>` to start tracking a player.
2. You'll receive a "Player Tracker Compass" that points to their location.
3. The compass initially points to their location when the compass was created.
4. Right-click the compass to update it to their current location.

### Cross-Dimensional Tracking

- If the target is in a different dimension, the compass will point to their last known portal location.
- If the target hasn't used a portal from your dimension, you'll receive a message indicating this.

### Distance Calculation

- Shows horizontal distance only (X and Z coordinates).
- Ignores height differences for more intuitive ground travel distance.
- Distance appears in the action bar: "PlayerName is 150m away".

## Usage Example

1. To track a player named "Steve":

   ```
   /track Steve
   ```

2. You'll receive a golden compass named "Player Tracker Compass".

3. The compass points toward Steve's location when it was created.

4. Right-click the compass to update it to Steve's current location.

   - Compass needle will move to point to his new position.
   - Action bar shows: "Steve is 247m away".

5. To check who you're tracking:

   ```
   /trackinfo
   ```

6. To stop tracking:
   ```
   /untrack
   ```

## Error Messages

- **Target not online**: "Player 'name' not found or is not online!"
- **No portal data**: "Target hasn't used a portal from your dimension yet."
- **No target set**: "No target set. Use /track <player> first."
- **Self-tracking**: "You cannot track yourself!"

## Technical Details

- Uses lodestone compass mechanics for pointing.
- Persistent data containers to identify tracker compasses.
- Right-click event handling with proper hand detection.
- Horizontal distance calculation: √((x₁-x₂)² + (z₁-z₂)²).
- Portal location storage by dimension for cross-dimensional tracking.

## Requirements

- Minecraft Server: Spigot/Paper 1.20.1+.
- Java: 17+.

## Building from Source

1. Clone the repository:

   ```bash
   git clone https://github.com/crebollarramirez/MCTrackerCompass
   ```

2. Navigate to the project directory:

   ```bash
   cd MCTrackerCompass
   ```

3. Use the Makefile to build the plugin:

   ```bash
   make package
   ```

4. The compiled JAR will be in the `target/` directory.

## License

This project is open source. Feel free to modify and distribute according to your needs.
