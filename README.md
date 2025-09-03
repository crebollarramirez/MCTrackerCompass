# MCTrackerCompass - Player Tracker Plugin

A Minecraft Spigot plugin that provides a custom compass for tracking players in the Overworld.

## Features

- **Player Tracking**: Track any online player with a special compass
- **Overworld Only**: Currently supports tracking within the Overworld dimension
- **Manual Updates**: Right-click compass to update target location and see distance
- **Horizontal Distance**: Shows accurate ground distance (ignoring height differences)
- **Action Bar Feedback**: Distance information appears above your hotbar
- **Global Target System**: All players track the same target (latest `/track` command)
- **Permission System**: Built-in permission controls for tracking abilities

## Installation

1. Download the `MCTrackerCompass-1.0-SNAPSHOT.jar` from the `target/` directory
2. Place it in your server's `plugins/` folder
3. Restart your server or reload plugins

## Commands

- `/track <player>` - Create a tracker compass to track the specified player
- `/untrack` - Stop tracking players
- `/trackinfo` - Show information about currently tracked player

## Permissions

- `mctrackercompass.track` - Allows creating tracker compasses (default: true)
- `mctrackercompass.untrack` - Allows stopping tracking (default: true)
- `mctrackercompass.trackinfo` - Allows viewing tracking information (default: true)

## How It Works

### Tracking Players

1. Use `/track <playername>` to start tracking a player
2. You'll receive a "Player Tracker Compass" that points to their location
3. The compass initially points to their location when the compass was created
4. Right-click the compass to update it to their current location

### Distance Calculation

- Shows horizontal distance only (X and Z coordinates)
- Ignores height differences for more intuitive ground travel distance
- Distance appears in action bar: "PlayerName is 150m away"

### Limitations

- **Overworld Only**: Both you and the target must be in the Overworld
- **Manual Updates**: Compass doesn't auto-update - requires right-clicking
- **Global Target**: All compasses track the same player (set by most recent `/track` command)

## Usage Example

1. To track a player named "Steve":

   ```
   /track Steve
   ```

2. You'll receive a golden compass named "Player Tracker Compass"

3. The compass points toward Steve's location when it was created

4. Right-click the compass to update it to Steve's current location

   - Compass needle will move to point to his new position
   - Action bar shows: "Steve is 247m away"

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
- **Wrong dimension**: "Tracking only works in the Overworld"
- **No target set**: "No target set. Use /track <player> first."
- **Self-tracking**: "You cannot track yourself!"

## Technical Details

- Uses lodestone compass mechanics for pointing
- Persistent data containers to identify tracker compasses
- Right-click event handling with proper hand detection
- Horizontal distance calculation: √((x₁-x₂)² + (z₁-z₂)²)

## Requirements

- Minecraft Server: Spigot/Paper 1.20.1+
- Java: 17+

## Building from Source

```bash
mvn clean package
```

The compiled JAR will be in the `target/` directory.

## Future Enhancements

Planned features for future versions:

- Cross-dimensional tracking (Nether, End)
- Per-player tracking (instead of global target)
- Automatic compass updates
- Portal detection and guidance

## License

This project is open source. Feel free to modify and distribute according to your needs.
