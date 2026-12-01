# Neo Vitae compatibility

Neo Vitae integration is optional and uses no Neo Vitae compile-time classes. With Neo Vitae absent, woven spell complexity behavior is unchanged: ordinary canvas and incantation casts have no WeaverLib complexity ceiling, while focus spells bound to inscribed items retain their 65-point ceiling.

When Neo Vitae is present, WeaverLib counts Neo Vitae items in the player's four armor slots and two hand slots. If at least one is equipped or held, the compatibility ceiling becomes `max(0, 75 - 10 × item count)`. For example, one item gives a 65-point ceiling, two give 55, and no items leave ordinary spells uncapped. Inscribed spells use the lower of this compatibility ceiling and their own 65-point ceiling.

Successful Anima syphons count by the actual Essentia Vitae spent. For each 100 spent, the player's active complexity penalty increases by one. The player can accumulate partial amounts across syphons; the remainder toward the next 100 persists. Each added penalty point resets the 15-minute timer. When that timer expires, the active Anima penalty recovers completely. Anima use and item penalties subtract from the same triggered baseline of 75; the resulting cap cannot fall below zero. For inscribed spells, the effective cap is the lower of that result and 65.

The Anima penalty persists through logout and player cloning/death. Time is measured in server world ticks, so its 15-minute duration is 18,000 ticks. Players tagged `paladin` cannot cast woven spells or create inscriptions, but may activate inscribed focus spells up to complexity 40. This cap also applies without Neo Vitae and combines with any lower Neo Vitae-derived limit.
