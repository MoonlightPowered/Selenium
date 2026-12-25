## Audit Finding Decisions

The following features have been identified to mismatch 1.8 but have not been corrected for multiple reasons.

### Iteration 0001


#### D-knockback

**Explosion damage**:
Pending

#### H-potions-and-effects

**Hidden (stacked) effects**:
This is considered a quality of life, so it is kept

#### K-hitboxes-poses-pushing

**Player crouching dimensions**:
This prevents modern players from walking inside 1.5 block height gaps, but because the client is still using the vanilla crouching dimensions, players walk through anyway. Legacy players still perceive the vanilla 1.8 hitboxes regardless whether the player is crouching or not, so the only affected area is server-side sources of damage like projectiles. Projectiles resolve hits against the standing player hitbox instead (see the Legacy Projectile Hitboxes patch).

#### L-entity-tracking

**Larger interpolation intervals**:
Modern Minecraft uses smaller interpolation intervals, which makes movement smoother and doesn't seem to affect the 1.8 client negatively. We will keep modern behavior in this case as it might provide a better experience.

#### M-player-state-lifecycle

**Join invulnerability ticks**:
This is no longer required in modern Minecraft, has very little practical uses in actual combat (with Selenium's primary use case being Practice, you won't get to use this) and can be easily abused (ie, to avoid fall damage).
