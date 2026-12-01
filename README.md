# Living Clay Add-on (Fabric 1.20.1)

Separate mod. Does not modify or include any Skin Deep code or assets.
**Untested: it has not been compiled or run yet.**

## Build
Upload the contents of this folder (including the hidden `.github` folder) to a new GitHub
repository. Open Actions, run "Build mod", and download the `clayface-addon` artifact.
If it fails, copy the red error lines.

Install the jar (not the -sources one) in `mods` with Fabric API. In multiplayer, install it on
the server and every player's game.

## Play
- Craft the Living Clay Core: 8 clay blocks around 1 slimeball (or `/give @s clayaddon:clay_core`). Right-click it.
- Clay Arm: right-click to cycle arm, hammer, blade, spike.
- Mass Shaper: right-click to grow or shrink.
- Face Shaper: right-click a player to copy their skin; sneak + right-click air to change back.
- Toughness: extra health, knockback resistance, damage resistance, slow healing.
- Weaknesses: water and rain hurt and weaken you; lightning does 4x damage.

Powers are permanent in that world.
