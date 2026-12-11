# BlockAtlas

BlockAtlas is a client-side circular minimap for Minecraft Java Edition 26.3. Press **M** to expand the map and see more terrain. Press **M** again to return to the minimap.

The map displays XYZ coordinates, a north marker, and an arrow showing the direction you are looking. Both views show nearby players and mobs from five blocks below you to fifteen blocks above. The expanded map also shows player usernames and mob names.

## What's new in BlockAtlas 2.2.0

### Location markers

While playing, open **Options → BlockAtlas → Set Location**. Enter a name, choose a color, and press **SET** to mark the block you are standing on.

Open **Options → BlockAtlas → Locations** to see the colored names of the saved markers for the current world or server. Select a name to open **Edit Location**. Press **Save** to apply a new name or color, or use **Delete** and confirm to remove the marker.

Look toward a marker to see its name and distance in meters, even when its chunk is unloaded. Both maps show a colored pin for markers within their bounds. In the minimap, distant markers stay on the edge in the direction of their saved location. When the client loads a marked chunk, a beacon beam rises from the saved position in its chosen color. Markers are saved locally for each world or server and dimension.

## What's new in BlockAtlas 2.1.1

- Increased the minimap diameter from 99 to 114 pixels. The expanded map retains its original size.

## What's new in BlockAtlas 2.1.0

### 1. Time indicator (clock)

- Added a clock to the BlockAtlas interface. Both map views display the Overworld time next to the XYZ coordinates.

## What's new in BlockAtlas 2.0

### 1. BlockAtlas settings menu

- Open **Options → BlockAtlas** to access the new settings menu, which uses Minecraft's native buttons and layout.
- Use **Map: ON/OFF** to show or hide both the minimap and the expanded map.
- Click the indicator color to cycle through **Red**, **Purple**, **Black**, **White**, and **Yellow**. The button displays the color name in the selected color.
- One selection sets the color of the north marker, XYZ coordinates, and direction arrow on both maps. Your settings are saved between sessions.

## Installation

1. Install Fabric Loader 0.20.1 or later for Minecraft 26.3 and use Java 25 or later.
2. Place `BlockAtlas-26.3.jar` in your Minecraft profile's `mods` folder. If you previously installed `minimapa-26.3.jar`, remove that copy first.
3. Launch the Fabric 26.3 profile.
