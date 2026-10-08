Contributing to Selenium
==========================
Moonlight is happy you're willing to contribute to our projects. We are usually
very lenient with all submitted PRs, but there are still some guidelines you
can follow to make the approval process go more smoothly.

## Make yourself familiar with Paperweight

First, be sure you understand how Paperweight's server patching works.
You can read about how and when to use the different paperweight features
in the official [PaperMC Contributing Guidelines](https://github.com/PaperMC/Paper/blob/main/CONTRIBUTING.md).

## Project Scope

Selenium is strictly a project that ports 1.8 combat to modern versions.
Please keep this in mind when contributing.

### Pull Requests that could be accepted

1. Restore legacy arrow "left owner" check (bow boosting).
2. Restore legacy fishing hook mechanics.
3. Improve hit detection by modifying...
4. Improve hit response delay by modifying...
5. Optimize combat profile knockback calculation.

### Pull Requests that will be rejected

1. Restore legacy villages.
2. Add Purpur's villager lobotomization.
3. Add Slime World Manager support.
4. Optimize density function compiler.

### Additional considerations

We're not porting vanilla 1.8 to modern Minecraft, we're porting Spigot 1.8.
This means that combat features that were introduced thanks to bugs are
also candidates to be ported.

For example, fishing hooks and snowballs being able to deal knockback to players
was a bug introduced by CraftBukkit that allowed players to receive zero damage.
This became a part of 1.8 combat identity, which guarantees its inclusion as part
of Selenium.


## Design Philosophy

### Porting Legacy Code

Selenium's goal is not to blindly copy 1.8 code to modern Minecraft.
When contributing, you're expected to have read and <u>understood</u>
the code.

This means:
1. We need to identify what parts of the code in Modern Minecraft are equivalent to 1.8 Minecraft.
2. For the parts that are equivalent, do they yield the same results?
3. For the parts that don't match, how does their addition/removal changed combat behavior? (if it did).
4. If the equivalent code doesn't yield the same results, we need to locate the source of the problem.
5. When doing modifications, we respect the modern codebase and use modern features.

For reference, see [the bow bossting patch](selenium-server/minecraft-patches/features/0008-Restore-Self-Hit-By-Arrows.patch):

In 1.8 the entire logic for bows happened inside the Arrow tick method, while in modern Minecraft the logic
is spread across `AbstractArrow`, `Projectile` and `ProjectileUtil`.
We restored the features that made bow boosting possible by:

1. Restoring the legacy check used to determine if a projectile left the owner (`Projectile#isOutsideOwnerCollisionRange`).
2. Including the entity source when finding hit results and restore the fixed 0.3 margin (`AbstractArrow#findHitEntities`).
3. Restoring the arrow relative spawn location (both `AbstractArrow` constructors)

Do note that:

1. We handle positions and motion via Vec3 instead of individual variables for each component like 1.8 did.
2. At no point we copied the entire 1.8 `EntityArrow#t_` code into `AbstractArrow#tick`.


### Using Data Components

Every new versions makes it easier to re-create legacy combat without modifying the server
(See 1.21.5's `BLOCKS_ATTACKS` component or 26.4's `KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE`). \
While most of this project can be re-created with datapacks or plugins, we cannot ship a half-baked
software that requires a plugin to enable block-hitting, but requires this fork to restore
the entity tracking order.

As such, all features that can be restored with data components, will be restored with data components.
This also ensures the client can behave accordingly to what the data components define (like blocking with
swords).


### Client workarounds

The changes in 1.8 combat come both from the server and the client. Given Selenium is a <u>server</u> software,
we do not have ways to reliably modify client behavior. This includes:

1. Client-side modern entity push logic.
2. Client-side modern fishing rod pull.
3. Client-side legacy 0.1 pick margin (hitboxes being inflated).
4. Client-side slowdown.

Taking the pick margin as a reference, trying to handle this server-side would involve one of the following:
1. Tricking the client with a virtual hitbox that is inflated by 0.1.
2. Translating the animation packet into an attack packet if the entity is within a 0.1 margin.
3. An installable client-side mod that increases the pick margin.


All these cases are not really an issue if the player connects to the server using a 1.8 client, so
features like this can be moved to the following projects instead:

1. [MoonlightPowered/SeleniumClient](https://github.com/MoonlightPowered/SeleniumClient) a client-side mod.
2. [MoonlightPowered/SeleniumExtras](https://github.com/MoonlightPowered/SeleniumExtras) a Paper plugin.


