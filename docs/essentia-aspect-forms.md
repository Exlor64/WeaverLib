# Essentia Aspect Forms

Essentia Aspect Forms add a single-aspect player infusion through Thaumaturge essentia jars and pedestals. The six supported aspects are Aer, Aqua, Ignis, Terra, Herba, and Victus. A player can hold one aspect at a time; performing a new aspect ritual replaces the current one.

## Ritual

Place the WeaverLib Essentia Ritual Table on a solid floor. Relative positions below use the table as `(0, 0)` and all ritual blocks must be at the same height:

- Eight Thaumaturge pedestals at `(-2,-2)`, `(-2,0)`, `(-2,2)`, `(0,-2)`, `(0,2)`, `(2,-2)`, `(2,0)`, and `(2,2)`.
- Four normal Thaumaturge essentia jars at `(0,-3)`, `(3,0)`, `(0,3)`, and `(-3,0)`.
- Each jar must be full (250 essentia), and all four must contain the same supported aspect. The ritual consumes all 1,000 essentia.

Right-click the table to perform the ritual. Pedestals act as the ritual frame and do not consume held items. The resulting infusion has a 1,000-unit reserve. Repeating the ritual replenishes the reserve; using a different aspect replaces the player's current aspect and reserve.

## Form controls and reserve

- **N** toggles the infused form.
- **B** activates the aspect power while the form is active.
- Keeping the form active costs 1 essentia per second. Each power also costs essentia and shares a 3-second cooldown.
- The HUD shows the infused aspect and remaining reserve. Repeating the ritual with the same aspect refills the reserve.

## Aspect powers

| Aspect | While the form is active | Press B |
| --- | --- | --- |
| Aer | Speed I and Slow Falling | Wind dash in the direction faced, with an upward lift |
| Aqua | Water Breathing and Dolphin's Grace | Water pulse that extinguishes, slows, and pushes targets ahead |
| Ignis | Fire Resistance | Flame burst that ignites and damages targets ahead |
| Terra | Resistance I | Ground pulse that damages and knocks nearby targets away |
| Herba | Regeneration I | Heal nearby living targets and remove Poison |
| Victus | Regeneration II and Absorption I | Heal nearby living targets; harm undead |

Each power costs 50 essentia except the Victus pulse, which costs 80. The effects run on the server; the synced aspect and reserve are available to the client HUD.
