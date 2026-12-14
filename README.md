# Soul Dialogue Ultimate — Minecraft 1.21.1 (Fabric)

An in-game visual editor and branching visual-novel dialogue HUD.

## Features
- Multiple characters, each with a portrait resource ID, display name and start scene.
- Any number of scenes/nodes per character.
- Per-scene speaker and dialogue text.
- Any number of clickable choices with labels, colors, visibility and target scene IDs.
- Four independently configurable windows per scene: dialogue, speaker, portrait and choices.
- Each window has independent visibility, position, size, background, border, text color and padding.
- JSON configuration is saved in `.minecraft/config/soul-dialogue/dialogues.json`.
- Existing configuration can be reloaded in-game.

## In-game editor
Press **I** in a world to open the editor:
- switch between characters and scenes;
- add/delete characters and scenes;
- edit character ID, name, portrait ID and start scene;
- edit scene ID, speaker and dialogue;
- add/delete and edit choices;
- edit each of the four windows' visibility, position, size, colors and padding;
- save all changes to JSON.

The editor is deliberately a compact first implementation. It edits one selected character, scene, choice and window at a time. Use the JSON file for bulk editing or options not exposed in this editor yet.

## Controls
- **J** — open current dialogue.
- **I** — open in-game visual editor.
- **H** — enable/disable dialogue system.
- **O** — reload JSON.
- **K** — cycle active character.
- **ESC** — close dialogue/editor.
- Click a choice to follow its branch.

Controls can be remapped in Minecraft's Controls menu.

## Build
Requirements: Java 21, Minecraft 1.21.1, Fabric Loader 0.16+, Fabric API for 1.21.1.
Open this folder in IntelliJ IDEA and run Gradle `build`. The mod JAR is written to `build/libs/`.
A Gradle wrapper is not bundled. Use installed Gradle or import through an IDE with Gradle support.

## Configuration and backups
The editor writes `config/soul-dialogue/dialogues.json`. Back up this file before manually editing it.
Coordinates and sizes are percentages of screen dimensions (0–100). Colors are `#RRGGBB`.
Character portrait IDs refer to textures packaged in the mod resource namespace, e.g.
`souldialogue:textures/portraits/guide.png`.

## Limitations in this build
- Client-side only: dialogue HUD is local and is not synchronized to multiplayer servers.
- Character/NPC triggers, quest flags, conditions, voice acting, sound effects, animated portraits, localization bundles and server-authoritative dialogue are not implemented yet.
- Portrait resources must be included in the mod JAR; this editor stores the resource ID but does not import image files from disk.
- Always test on a copied world before using a new mod build.
