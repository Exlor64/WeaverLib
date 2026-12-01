# Angel equipment and controls — 0.2.46

Install 0.2.46 on the server and clients. The previous Normal Warp components, angel progression commands and Seraphim performance patch remain included. Curios enables the jewelry slots; scrolls and sunstones also work without Curios.

## Divine Scroll

Craft one blank scroll from five paper in an X and four glowstone dust in the remaining squares. Hold it in either hand and invoke an angel spell. This records the invocation instead of resolving it, charging 1.5 times its Grace cost. Human-guise strength/cost and the halo discount apply when recording. An unaffordable recording does not consume Grace or alter the scroll. Blank scrolls do not stack.

Right-click a filled scroll to cast its spell using the reader's position, aim and allies. Anyone, including a non-angel or paladin, can use it. It retains the recorder's angel rank and spell strength, requires no Grace or Ember from its reader, and is consumed on a successful cast. Invalid targets, redundant effects and effects over the recorded target budget retain the scroll. The original spell's PvP, line-of-sight and other targeting rules still apply. Continued spell upkeep and Holy Armor damage drains are prepaid. Scroll buffs do not grant an angel rank, unlock transformations or enable ordinary angel invocations.

The scroll records spells, rather than form changes. A stored Divine Forge processes one smeltable item held in the other hand. World Binding and Seal record the currently aimed targets' cost, with their normal minimum cost when no target is present; a later cast cannot exceed that paid target budget. Divine Boon records the current personal reserve for potency and costs 1.5 times the normal sacrifice; an amulet or Ember can cover the recording shortfall. An accepted scroll-based oath is prepaid too.

## Sunstone

In 0.2.48, empty-hand right-click recovers a placed crystal with its accumulated charge intact. Recovery respects block-break protection events. If the inventory is full, the recovered item drops on the ground. Dropped sunstones retain normal contact pickup.

Craft an Uncharged Sunstone with glass in the four corners, glowstone blocks on the four edges, and a Nether Star in the center. Place it as a crystal or throw it onto the ground. It absorbs five total minutes of direct daytime sunlight in loaded chunks; night, rain and cover pause progress. Four charging textures lead to the bright mature Sunstone. Progress persists through pickup, breaking, replacement and world saves. Acceleration cannot count the same world tick more than once. Dropped uncharged stones do not despawn while waiting to mature. Mature stones resume an ordinary item lifetime.

The mature item retains the legacy `weaverlib:sun_stone` ID. It can also be placed and recovered.

## Angel's Halo

Craft four mature Sunstones in a diamond. Wear in the Curios head slot. It doubles Grace regeneration and multiplies Grace costs by 0.75, including spells, flight/upkeep, armor drains and scroll recording. Its halo appears above the head. Multiple equipped halos do not stack.

## Sunstone Amulet

Recipe rows are `G G`, `SNS`, `GSG`: G is a gold ingot, S is a mature Sunstone, N is a Nether Star. This uses four gold ingots, three Sunstones and one Nether Star.

Wear in a Curios necklace slot. Capacity is twice the wearer's maximum personal Grace (300/600/1050 for Angel/Archangel/Seraphim). Overflow regeneration fills it after personal Grace is full. Payment uses personal Grace, then the amulet, then carried Ember. Failed payments withdraw nothing. The reserve stays in the item when removed. A lower-rank wearer attunes it to that wearer's lower capacity; excess charge is clamped. Only one equipped amulet supplies its reserve and regeneration benefit.

Outside sunlight, the amulet grants 25% of the current rank's normal Grace regeneration, including in human guise. A halo doubles this too. In human guise, ordinary sunlight regeneration remains disabled. The tooltip shows the attuned capacity and stored charge.

## Angel controls

Hold the angel key (V by default) to open the wheel; release to cancel an incomplete sequence. The configured forward key selects Divinity, left selects Inferno, and right selects Retribution. Press three times to invoke, with key repeats ignored. Mouse selection remains available. Closing after invocation does not reopen the wheel until the angel key is released and pressed again.

Crouch and press the angel key to repeat the last successfully cast angel spell, using current aim, strength, costs, rank restrictions and cooldown. Failed invocations and recording into a scroll do not overwrite the remembered spell. Form changes do not overwrite it either. Repeating while holding a blank scroll records the spell through the same payment path.

## Weaving prices

Goety casts initiated through weaving also cost 35% more soul energy, after their usual equipment discounts and before determining any personal-soul shortfall.

Direct warp weaving Vis costs increase by 35% (the existing 3× multiplier becomes 4.05×). Inscribed item casting and continuation multipliers become 2.025× normally or 1.62× for efficient metal recipes, with integer battery charges rounded up. The inscription creation fee becomes 203 Vis. Costs are increased once along each payment path, including timed channels, Eternal loops and ongoing block work.

## Validation

Production classes compile against the current NeoForge/Thaumaturge API. Automated rules cover charging totals, price composition, rank/potency restrictions, shade regeneration and transactional reserve payment, along with the existing casting, progression, rune and visual rule suites. JSON recipes, Curios data, model references and packaged class/resource contents are checked separately. Live multiplayer and visual checks in the complete modpack remain necessary.

## Repeat-cast shortcut fix — 0.2.49

Crouch plus the angel key is accepted in either press order, including while the angel wheel owns keyboard focus. The client samples the rebound crouch key directly so opening the wheel cannot erase that input. The server accepts the repeat intent without waiting for a separate crouch movement packet; its normal rank, role, cooldown, targeting and Grace-payment checks still run. Divine Boon retains the shortcut’s crouched self-target intent even if movement synchronization arrives later. Holding the keys produces one invocation until the angel key is released.
