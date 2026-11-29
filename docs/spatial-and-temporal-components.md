# Spatial and temporal weaving — 0.2.45

Install 0.2.45 on the server and clients. This release keeps the angel progression commands, server-access rules, Seraphim rendering improvements and wrist adjustment. New spell behaviors/runes require protocol 14; 0.2.44 clients must update.

| Component | Arcane name and incantation | Required Normal Warp |
| --- | --- | --- |
| Mark | Vestigium — `vestigium` | 5 |
| Recall | Revocatio — `revocatio` | 5 |
| Block acceleration | Chronurgia — `chronurgia` | 8 |

English component names `mark`, `recall` and `accelerate` also work. Normal Warp is checked separately from the existing general weaving unlock. Temporary and Permanent Warp do not count toward these three component thresholds. Casting directly and creating an inscription require the threshold; an already inscribed item remains usable by any eligible holder under the existing inscription rules. Existing paladin/direct-weaving restrictions apply.

The guide automatically reveals these runes when a weaver reaches their Normal Warp threshold. A small poll catches Warp changes within one second. If Normal Warp falls below a threshold, the guide hides that entry and direct casting is blocked again; the local drawing discovery is retained. The operator's all-runes preview can still show its shape but does not waive the casting requirement. The same checks run before payment, on delayed effect execution, before channel/Eternal pulse payments and during active rune-powered Chronurgia jobs.

## Vestigium and Revocatio

Each caster has one persistent mark, recording dimension, precise position and facing. A new mark replaces the old one. Both components default to Self. Marking through a delivery records that delivery's selected location instead: an entity's feet or a block face/adjacent standing point. Marks are saved in the existing persisted-player data, including across reconnect/death.

```text
incant vestigium
incant revocatio
incant revocatio fulgor
```

The first spell marks your current feet position; the second recalls you; the third recalls a living beam target to **your** mark. Inscriptions use their activating holder's mark, not the creator's mark. Recall supports dimension travel where the target and server permit it. It rejects absent/invalid marks, unavailable dimensions, sleeping/riding/passenger-carrying targets and obstructed headroom. It tries the saved point and up to three blocks directly above it. Marking while airborne or underwater is allowed; Recall does not require a solid floor or remove environmental hazards. Generic teleport cancellation and normal dimension-travel hooks are honored. Recall resets fall distance and momentum after success.

Rune shapes, with exact paths available in the guide:

- **Vestigium:** curved loop, downward hooked pin, short crossbar — three strokes.
- **Revocatio:** nested return-path corners with an inward arrow — three strokes.
- **Chronurgia:** open curved clock ring, bent hand, upper arrow and side chevron — four strokes.

## Chronurgia

Chronurgia defaults to Touch and affects one targeted block. Use Beam or Plan for other selection arrangements. It accelerates a block entity's native server ticker (such as a furnace) and a randomly ticking block's natural random-tick frequency. It does not alter the global tick rate, randomTickSpeed, entities, fluids or scheduled redstone ticks.

```text
incant chronurgia[duration=10,rate=2]
incant chronurgia[duration=20,rate=4] fulgor
```

For drawn spells, select the Chronurgia rune and press **R**. Duration is 1–30 seconds, default 10; rate is 2/4/6/8×, default 2×. Native Extend scales duration, capped at 120 seconds. Native power scales additional ticking, capped at 16× total requested machine rate. Random ticks retain their normal stochastic frequency and respect randomTickSpeed; this is not an unconditional crop-growth tick every game tick. Blocks without supported ticking receive explicit feedback. Modded machines that ignore repeated same-time callbacks may not speed up.

The normal cast quote is paid upfront, including the duration/rate settings and the usual rune/inscription multiplier. There is no extra per-tick fuel debit. An inscription's original item must remain carried. Effects stop on expiration, owner death/logout/dimension change, unloaded terrain, removal/replacement of the block/entity, lost direct-weaving/Normal-Warp access, or lost original inscription. Machines may change their block properties, such as furnace lighting, without losing the effect.

Effects do not stack: an equal-strength recast refreshes duration; a stronger recast replaces the old strength and duration; a weaker recast leaves the stronger effect's duration untouched. A different caster cannot replace an active block's job. Limits are eight blocks per caster per level and 128 active blocks per level. Extra work is shared fairly across jobs, capped at 64 callbacks and approximately 2 ms per level tick. A single mod callback cannot be interrupted, but the budget prevents additional queued work that tick. Budget pressure slows acceleration rather than building a later catch-up burst. No chunks are kept loaded.

## Validation

Compiled against the pinned Java 21/NeoForge 21.1.256/Thaumaturge 1.1.0 APIs. Automated checks cover Normal-Warp thresholds, inscription exemptions, temporal credit and overflow bounds, mark-coordinate validation, guide unlock/revocation, rune uniqueness under scaled/quantized placement, concrete event registration and existing regression suites. Actual cross-dimension travel and individual modded machines still require an in-game modpack test.
