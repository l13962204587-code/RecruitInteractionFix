# Recruit Interaction Fix

Minecraft 1.21.1 / NeoForge addon for Villager Recruits.

## Intended behavior

- Ordinary right-click on Recruits entities is blocked to prevent accidental follow/stop orders.
- Crouch + right-click is left to Recruits so its original management and hiring interactions remain available.
- If the item-use event is reached while crouching and targeting a Recruits entity, the held item's use is suppressed.

The addon detects Recruits base classes by class name, avoiding a compile-time dependency on the Recruits source project.

## Build

Requires Java 21 and Gradle 8.10.2. Run `gradle build`; the jar is generated in `build/libs/`.
