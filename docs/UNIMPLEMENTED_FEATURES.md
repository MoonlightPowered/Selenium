
## Features intentionally not implemented

1. Server-side player crouching hitbox dimensions (primarily client-sided and the server won't complain either if a player tries to crouch through 1.5 block gaps)
2. Receiving multiple player positions per tick (ViaRewind takes care of this).
3. Repeated sprint jump boost exploit in LivingEntity#jumpFromGround (backported to PandaSpigot).
4. Larger interpolation intervals (modern smaller intervals make the movement smoother, which is better, and do not affect 1.8 combat or a 1.8 client negatively in general)
