# Piano Note Block Helper

Client-side Fabric mod for Minecraft 26.2. Requires Java 25.

## Default controls

- **N** - layout editor
- **M** - song editor
- **P** - play / stop the selected song
- **B** - assign the note block under your crosshair to the selected layout

All keybinds can be changed in Minecraft controls.

## Layout setup

Create or select a layout, close the editor, look at a note block and press **B**. The mod reads the block's actual pitch and instrument and saves its position automatically.

## Songs

Songs use note numbers `0-24`. Every song stores its own linked layout. Selecting a song automatically activates its linked layout for playback.

During playback the current note is green, the next different note is red, and repeated notes show a white remaining-count label.
