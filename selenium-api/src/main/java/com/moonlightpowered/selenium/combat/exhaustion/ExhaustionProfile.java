package com.moonlightpowered.selenium.combat.exhaustion;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * How exhaustion is applied when performing actions
 */
@NullMarked
@ApiStatus.Experimental
public interface ExhaustionProfile {

    /**
     * Exhaustion value caused by attacking
     *
     * @return float
     */
    float attack();

    /**
     * Exhaustion multiplier caused by taking damage
     *
     * @return float
     */
    float damage();

    /**
     * Exhaustion value caused by jumping
     *
     * @return float
     */
    float jump();

    /**
     * Exhaustion value caused by sprint-jumping
     *
     * @return float
     */
    float sprintJump();

    /**
     * Exhaustion value caused by sprinting
     *
     * @return float
     */
    float sprint();

    /**
     * Exhaustion value caused by walking
     *
     * @return float
     */
    float walk();

    /**
     * Exhaustion value caused by swimming
     *
     * @return float
     */
    float swim();

    /**
     * Exhaustion value caused by the hunger effect
     *
     * @return float
     */
    float hunger();

    /**
     * A builder for an exhaustion profile
     */
    @ApiStatus.Internal
    interface Builder {

        /**
         * @see ExhaustionProfile#attack()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder attack(float value);

        /**
         * @see ExhaustionProfile#damage()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder damage(float value);

        /**
         * @see ExhaustionProfile#jump()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder jump(float value);

        /**
         * @see ExhaustionProfile#sprintJump()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder sprintJump(float value);

        /**
         * @see ExhaustionProfile#sprint()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder sprint(float value);

        /**
         * @see ExhaustionProfile#walk()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder walk(float value);

        /**
         * @see ExhaustionProfile#swim()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder swim(float value);

        /**
         * @see ExhaustionProfile#hunger()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder hunger(float value);

    }

}
