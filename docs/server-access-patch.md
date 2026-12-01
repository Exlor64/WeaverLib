# Server access patch for 0.2.44

Replace the server's existing WeaverLib JAR with `WeaverLib-0.2.44-server-access.jar`. Do not keep both JARs installed. Clients continue using their existing 0.2.44 JAR. The mod version, protocol 13, packet codecs, registry entries, component data and client resources are unchanged. The manifest identifies this build as server patch `access-1`.

Unlocked weavers automatically receive the guide entries outside Thaumaturge's journal: Lux, Sana, Pulse, Gaze, Surge, Null, Leap, Eternal, Halt, Inscribe, Erase and Timed Channel. Osseous is also revealed when Goety is present. Journal components continue to follow their research. Existing weavers receive the entries on login; new unlocks queue an immediate guide refresh using the attachment already supported by 0.2.44 clients. Guide discoveries are retained after a later casting lock.

Normal, Permanent and Temporary Warp all count toward the existing `requiredWarp` setting, with Temporary Warp counting at full value. Once the total reaches the threshold, weaving is permanently learned even if Temporary Warp later fades. Existing operator locks remain authoritative, and the paladin tag still blocks learning/direct weaving and angel powers.

Any living, nonspectating holder can activate a single inscribed item, including a non-weaver or an operator-locked player. A player tagged `paladin` may also activate inscriptions, but focus spells are limited to 40 complexity; paladins cannot cast Weaver spells directly or create inscriptions. The holder does not need the stored components' research or aspect discoveries. Activation still validates the stored spell graph, complexity limits and available components. Batteries, cooldowns, world permissions, targets and equipment-dependent Plan/Exchange selections retain their normal rules.

Inscribed Eternal and Timed Channel spells retain this access on later pulses, and block jobs apply the same item-use policy. Losing the original carried item or its charge still stops payments. A paladin's role restriction or a Weaver access lock cancels direct Weaver loops without canceling item-powered loops. `incant siste` can stop the holder's own active loop/channel without granting other direct casting rights.

Validation: Java 21 compilation against the pinned Thaumaturge/NeoForge APIs; standalone access/progression and existing regression checks; packaged-JAR checks for unchanged client resources, packet payload classes and registry data. A live client/server modpack test remains separate.
