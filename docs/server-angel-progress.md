# Server angel-progression command build

The combined `WeaverLib-0.2.44-angel-progress-performance.jar` includes these server commands and the Seraphim performance/wrist-placement patch. Install the combined JAR on clients for the visual improvements. The same JAR can replace the server build, or the server can retain `WeaverLib-0.2.44-server-angel-progress.jar`. Each installation should contain only one WeaverLib JAR.

This build is based on `WeaverLib-0.2.44-server-access.jar`, before the Seraphim rendering optimization. Replace the server's WeaverLib JAR with `WeaverLib-0.2.44-server-angel-progress.jar`. Do not install both. Existing 0.2.44 clients need no update. The server-access rules are retained, and client rendering classes match the pre-optimization base.

Operator permission level 2 is required:

```text
/weaverangel progress add PlayerName 25
/weaverangel progress add @a 10
/weaverangel progress get PlayerName
```

The add command accepts one or more online players and a positive whole number. Commands work from console, with a player name or suitable selector. Grants are stored separately from Prime blessings as `GrantedPoints` in the existing persisted angel data. Totals saturate at Java's maximum signed integer instead of overflowing. The existing `/weaverangel status` includes the granted-point count.

Total angel progression is completed visible non-recipe advancements plus Prime blessings plus granted points. The usual entry/Archangel/Seraphim thresholds remain 25/75/150. Existing angels refresh their rank immediately unless an operator stage override is active. The add command reports an active override; `/weaverangel stage auto PlayerName` restores natural rank progression. Energy follows the normal promotion behavior.

For a non-angel, granted points count toward the entry requirement but do not perform awakening. The Slow Falling/molten-gold death ritual still applies, and paladins remain unable to awaken or use angel powers. The existing operator `/weaverangel grant PlayerName` can perform its normal explicit awakening operation once progression qualifies.

The command grants advancement-equivalent angel progression rather than completing Minecraft advancement criteria. Protocol 13, mod version 0.2.44, registries, network payloads and client assets are unchanged. New command/status feedback uses server-supplied text readable by existing clients.

Validation includes Java 21 compilation, point-total/threshold/overflow/ritual tests, existing rule regressions, and a packaged-JAR comparison proving client classes match the server-access base. A live server command test remains separate.
