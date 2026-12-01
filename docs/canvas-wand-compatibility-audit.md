# Canvas and wand compatibility audit

Scope: WeaverLib 0.2.43 against its pinned Thaumaturge 1.1.0 implementation. This is a source audit, not a completed modpack playtest. No gameplay code was changed during this audit.

## Follow-up in 0.2.44

The findings below describe the original 0.2.43 audit. The requested follow-up changes are now implemented:

- Efficient's cost-bearing ancestors and global multiplier are retained in Eternal's quotation context, without applying its captured power modifier twice.
- Successful native casts use their native cooldown; invalid attempts retain a separate throttle.
- Timed Channel provides 1–10 second sustained casting and optional charged release, live aiming, original inscription battery payments, automatic stopping, Halt and an owner-only timer.
- Canvas and incantations accept 64 parts, while native Greater Focus validation remains. Packet ink is capped at 4096 points; adaptive simplification preserves stroke endpoints and keeps maximum packets below 32 KiB. Stored inscription text can hold the expanded phrases.
- Creative casts bypass ambient/battery Vis payments, including continuation/block fees, while retaining original inscription presence requirements.
- The block bridge now redirects native effect application after target admission and effect-event approval. It does not cancel successful effects.
- Ward Touch and Ward Projectile retain the payment fix introduced in 0.2.43; the reported 0.2.41 version predates it.

Accepted behavior remains unchanged for native Delay/Echo/persistent effects, equipment discounts, legacy Lux/Sana, and Plan/Exchange selection. See `thaumaturge-components.md` for current usage. Rule/geometry tests and compilation are recorded for this update; an actual client/server modpack playtest remains necessary.

## Coverage

- Compared all 55 native spell-part definitions: 49 visible player components and six internal/hidden definitions. All 49 player components have canvas counterparts; none are missing.
- Inspected the canvas compiler, server casting path, inscription payments, Eternal/Leap continuations, and the 0.2.43 block-work bridge.
- Inspected 52 native casting, engine, delivery, modifier, flow and carrier class files, plus the effect/affinity implementation and relevant spell APIs.
- Compared native casting styles, validation, quotations, cooldowns, held-caster selection, deferred ownership, source serialization and per-block payments.

## Findings to address

### 1. Efficient and Eternal can disagree about ongoing cost

Eternal captures the downstream continuation and analyzes only that subtree to quote each pulse. An Efficient modifier outside Eternal has already reduced the captured power, but its cost multiplier is outside the analyzed subtree and is lost from subsequent pulse quotations. Moving the same modifier inside Eternal changes the ongoing cost despite the same reduced effect strength.

Examples with the installed default data:

```text
incant cura[power=5] aeternum parce ego
incant cura[power=5] parce aeternum ego
```

Calculated rune pulse prices are 9 Vis and 6.72 Vis respectively, including the existing 3× multiplier. Both capture the 0.85 power multiplier. These figures were reconstructed from the installed definitions and native analyzer; they were not measured on a running server.

Relevant source: `src/main/java/dev/weaverlib/spell/EternalSpells.java:75`, `FocusSpell.java:101`; native `SpellAnalyzer.visit`, `efficient.json` and `StatModifier`.

Recommendation: define how surrounding cost modifiers apply to a loop, then preserve that quotation context alongside its captured execution state. This is a Weaver Eternal interaction and can also affect a native wand focus containing the Weaver Eternal component.

### 2. Quicken cannot overcome the canvas's one-second attempt floor

The native summary's cooldown is set on the player, but canvas casting also sets a separate cooldown of `max(20, summary.cooldown())`. `beginAttempt` imposes 20 ticks even before validating a spell. Quicken can still increase carrier speed and reduce longer cooldowns, but cannot make a short canvas spell repeat faster than once a second.

For example, the native definitions give Power-5 Heal + Self a calculated cooldown of 16 ticks, or 14 ticks with Quicken. Both remain at least 20 ticks on the canvas. Do not describe Quicken as wholly broken: its projectile-speed effect and reductions above the floor still work.

Relevant source: `src/main/java/dev/weaverlib/WeaverLib.java:391` and `:445`; native `SpellAnalyzer` and `quicken.json`.

Recommendation: decide whether the one-second floor is intentional balance or whether repeat casting should use the native cooldown. Keep invalid-packet throttling separate from gameplay cooldown.

### 3. Access revocation is not uniform across deferred effects

New casts check Weaver access. `/weaverwarp lock` explicitly clears Eternal, and 0.2.43 block jobs revalidate their owner and access. Ordinary native Delay/Echo continuations and persistent deliveries do not all go through those checks. The shared node restriction currently checks the paladin tag on a resolved live `ServerPlayer`, rather than a general Weaver-access/lifetime policy.

Consequently, locking access after firing a paid ordinary spell does not necessarily stop its pending effect. A native Delay can also resume with an unresolved caster, because its engine resolves the caster by UUID when the delayed work runs. Not every native carrier has the same lifetime rules: clouds/projectiles generally discard when their owner cannot be resolved; Delay does not use that carrier expiry path. A resolved online paladin is already blocked by the node guard.

Recommendation: explicitly distinguish prepaid shots that may finish, repeating effects that must stop, and casts that must be revoked on death/logout/role change. Enforce the chosen policy consistently at continuation execution. Do not accidentally apply Weaver locks to ordinary native wand spells.

Relevant source: `src/main/java/dev/weaverlib/PaladinRestrictions.java:40`, `WarpUnlock.java:150`, `BlockCastPayment.java`; native `DelayedSpells`, `CastRun.caster` and `AbstractSpellCarrier.expired`.

### 4. The block bridge changes the meaning of a canceled effect event

The 0.2.43 adapter handles selected block effects inside a lowest-priority `SpellEffectEvent` listener and cancels the original event to prevent a second native execution. Other add-ons observing canceled events can therefore see a canceled effect even though Weaver performed or scheduled it; a default listener registered later at the same priority may be skipped. No specific installed add-on failure has been demonstrated.

Normal break/place protection hooks remain in the adapter. This finding does not establish a claim-protection bypass. It identifies an integration point to test with add-ons and effect-cancellation listeners.

Relevant source: `src/main/java/dev/weaverlib/spell/WovenBlockEffects.java:60`.

## Expected differences and limitations

| Area | Canvas behavior compared with a normal wand |
| --- | --- |
| Charged/channeled casts | The compiler always creates an INSTANT spell and starts with power 1. Holding the canvas key does not charge a native cast or reproduce native channel pulses. Eternal repeats a captured continuation with its original targets and directions; it is not live, continuously aimed wand channeling. |
| Equipment discounts | Ambient and inscription payments do not use the wand payment helper, so native wand-cap, sceptre and worn-equipment Vis discounts are not automatically carried over. The rune 3× and inscription 1.5×/1.2× rates remain separate Weaver rules. This does not mean Efficient's ordinary initial-cast discount is missing: the native summary includes it. |
| Creative mode | Native instant wand casting explicitly bypasses the wand payment in creative. The canvas still calls its normal ambient/battery payment path. This can affect creative testing. |
| Spell size | Canvas and incantations accept up to 64 glyphs/words and have no WeaverLib complexity ceiling. Native graph-shape limits remain: depth 14, four branches and four repeats. Focus spells bound to inscribed items are capped at 65 total complexity. Inscribe itself occupies one glyph slot. |
| Plan and Exchange | Both still read a real held caster. Plan uses its area dimensions. Exchange needs its remembered block and replacement materials. Initial checks do not freeze those selections across Delay, carriers or Eternal, so changing the held caster before a later execution can alter or invalidate the result. Native delayed wand spells also read current held equipment. |
| Legacy glyphs | Lux/Sana use the older Pulse/Gaze/Surge grammar. They cannot simply be combined with native Beam/Amplify/Eternal glyphs. Use native Heal/Cura when building a native-component healing spell. |
| Defaults and layout | Heal/Imbue/Leap/Halt without a delivery default to Self; other effects default to Touch. The first drawn glyph anchors ordering, and later glyphs are read clockwise. Modifier placement defines a postfix spell tree, rather than modifying everything on the page. |
| Targets | Mine is a trap delivery. Harvest is crop-specific. Chain, Sprite and Spellbat primarily deliver to creatures. Widen does not make native Break mine a larger block area. These are native target rules, not additional hotbar-fuel defects. |

## Checks that passed source inspection

- Native effects and deliveries start from the same `SpellTarget.origin(player)` as the wand path and use the native execution engine.
- Native component research, aspect discovery, setting bounds and compatibility checks are retained through `Spells.analyze`.
- General modifiers copy the complete spell-state map. Delay, Echo and carrier serialization preserve that state, including Weaver's payment marker and inscription UUID segments. No evidence was found of ordinary native modifiers stripping those markers.
- Initial Efficient pricing is taken from the native summary. Amplify, Extend, Widen, Pierce, Homing, Bounce, Scatter, Fan, Branch, Relay and Sieve retain their native execution logic outside the specific differences above.
- The hidden hotbar-payment problem in Break/Ward/Exchange/erosion was addressed in 0.2.43. No additional direct hotbar-Vis consumer was found in the remaining native component implementations inspected.

## Recommended validation order

1. Efficient outside versus inside Eternal: compare captured strength and actual ongoing payment.
2. Delay, Echo, Cloud and Mine: test locking access, death, reconnect, dimension change and paladin tagging separately.
3. Quicken: compare short and long native cooldowns with canvas repeat timing.
4. The block-work bridge: exercise effect-cancellation listeners, protected claims, Silk Touch/Fortune, paired wards, replacement materials and depleted inscription batteries.
5. Document or implement native charging/channeling, equipment discount policy and a larger canvas budget before describing the two casting systems as fully interchangeable.
