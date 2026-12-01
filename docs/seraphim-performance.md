# Seraphim rendering update for 0.2.44

Install `WeaverLib-0.2.44-seraphim-performance.jar` on clients, replacing their existing WeaverLib JAR. The server can keep `WeaverLib-0.2.44-server-access.jar`. Mod version 0.2.44, protocol 13, registry entries, packets and data remain compatible. The rendering build includes the access patch's server rules if also installed on a server; no server update is required for the visual changes.

Wrist cuffs move from model-local Y 0.70 to 0.60, approximately 1.6 model pixels toward the forearm. Both slim and standard arms retain their width/armor handling. Leg cuff placement remains Y 0.70. Chain anchors follow the moved cuffs.

The close-up Retribution wing mesh retains all 49 feathers, both surfaces, seven vane bands, shafts and barbs. Its immutable topology is prepared once. Repeated longitudinal surface/normal samples are shared, and the frame is generated in reused primitive arrays. Surface sampling has an allocation-free overload; the existing point-returning API remains available. Body and arm clearance match the prior implementation.

Detail adapts to camera distance: full below 12 blocks, medium from 12–32, and distant from 32 onward. Inventory previews and first-person wing effects retain full detail. The three tiers use 3,210, 1,464 and 392 quads per wing. Every tier keeps all feathers; the smaller tiers reduce vane subdivisions and fine barb/shaft detail.

Chain physics retain six links, gravity, drag, floor contact, fixed-tick timing and the same constraint iterations. Solver vectors and collision data use reusable primitive storage. Capsule collision avoids square roots for outside points. Terrain shape scans are reused for at most four client ticks while their padded bounds still cover the player, refreshing sooner on movement out of that area. Posed body capsules still update each simulated tick. The renderer reuses pose/matrix scratch objects and throttles stale-player map cleanup.

Validation compares the full-detail mesh against the previous geometry, both surface APIs against the original surface implementation, and primitive chain motion/collisions against the prior solver. Existing ground drag, hover, teleport, repeated-pass and other regression tests also pass. Performance measurements cover CPU mesh generation and chain simulation, not GPU rendering or complete in-game FPS. A live modpack playtest remains necessary to measure actual frame pacing.
