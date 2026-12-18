# BlockAtlas

BlockAtlas is a client-side circular minimap for Minecraft Java Edition 26.4.1 and 26.3. Press **M** to expand the map and see more terrain. Press **M** again to return to the minimap.

The map displays XYZ coordinates, a north marker, and an arrow showing the direction you are looking. Both views show nearby players and mobs from five blocks below you to fifteen blocks above. The expanded map also shows player usernames and mob names.

## Installation

1. Install **Fabric Loader 0.20.1 or later** for your Minecraft version and use **Java 25 or later**.
2. Download **one** BlockAtlas 2.2.2 JAR that matches your game version.

   | Minecraft Java Edition | Download |
   | --- | --- |
   | 26.4.1 | [BlockAtlas-26.4.1.jar](https://github.com/buldr1/BlockAtlas/raw/refs/tags/v2.2.2/downloads/BlockAtlas-26.4.1.jar) |
   | 26.3 | [BlockAtlas-26.3.jar](https://github.com/buldr1/BlockAtlas/raw/refs/tags/v2.2.2/downloads/BlockAtlas-26.3.jar) |

3. Open the `mods` folder for your Fabric profile. On Windows, the default is `%APPDATA%\.minecraft\mods`.
4. Remove any previous BlockAtlas or `minimapa` JAR from that folder, add the matching JAR, and launch the Fabric profile.

## What's new in BlockAtlas 2.2.2

- Added Minecraft 26.4.1 support for the map overlay, terrain textures, and mob portraits. A separate build is available for Minecraft 26.3.

## What's new in BlockAtlas 2.2.1

Fixed: Saved location markers now stay visible at the edge of the expanded map when they are outside its visible area.

## What's new in BlockAtlas 2.2.0

### Location markers

While playing, open **Options → BlockAtlas → Set Location**. Enter a name, choose a color, and press **SET** to mark the block you are standing on.

Open **Options → BlockAtlas → Locations** to see the colored names of the saved markers for the current world or server. Select a name to open **Edit Location**. Press **Save** to apply a new name or color, or use **Delete** and confirm to remove the marker.

Look toward a marker to see its name and distance in meters, even when its chunk is unloaded. Both maps show a colored pin for markers within their bounds. In the minimap, distant markers stay on the edge in the direction of their saved location. When the client loads a marked chunk, a beacon beam rises from the saved position in its chosen color. Markers are saved locally for each world or server and dimension
