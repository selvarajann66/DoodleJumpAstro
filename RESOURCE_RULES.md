# Doodle Jump Astro — Resource Rules

## Drop rarity
- Coins: Common. 75% of normal collectible drops.
- Gems: Epic. Three guaranteed gem pickups are placed on separate reachable early platforms in every new run; additional gem drops are rare (2.5% of normal collectible drops).
- Hearts: Epic. 1.5% of normal collectible drops.
- Shields: Epic. 0.8% platform spawn chance.
- Magnets: Epic. 0.8% platform spawn chance.

The percentages for normal collectible drops are conditional on a collectible being spawned on a platform; they are not percentages of every platform.

## Jetpack behavior
- If a jetpack pickup is collected and there is no active jetpack and no stored jetpack, it activates immediately for four seconds.
- If a jetpack is already active or at least one is stored, the new pickup is added to the persistent inventory.
- Stored jetpacks are shown in the in-game inventory strip with a quantity and a `USE` button. Tapping the button consumes one and activates it for four seconds.
- Buying a jetpack in the shop always adds it to stored inventory; it never activates immediately.
- Stored inventory is saved with the existing persistent game preferences.

## Other resources
- Hearts remain stored and are consumed automatically for a revive after a fatal hit.
- Shields remain stored and are consumed automatically on the next qualifying enemy hit; the activated shield protects for ten seconds.
- Magnets activate for ten seconds when collected.
- Gems remain persistent and can be used by the existing continue prompt.
