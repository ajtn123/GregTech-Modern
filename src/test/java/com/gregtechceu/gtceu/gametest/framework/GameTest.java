package com.gregtechceu.gtceu.gametest.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a static method taking a {@link net.minecraft.gametest.framework.GameTestHelper} as a GameTest of a
 * {@link GameTestHolder} class. Minecraft 26.1 removed its own annotation, and tests are registry entries now;
 * {@link GTGameTests} registers these. The attributes keep the meaning and defaults they had before 26.1.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest {

    int timeoutTicks() default 100;

    /** Tests of one batch share a test environment, which runs the batch's {@link BeforeBatch} methods. */
    String batch() default GTGameTests.DEFAULT_BATCH;

    boolean skyAccess() default false;

    int rotationSteps() default 0;

    boolean required() default true;

    /** Manual-only tests run only when their batch is asked for with {@code -Dgtceu.gametest.batch}. */
    boolean manualOnly() default false;

    /** The structure template; the method's name when empty. */
    String template() default "";

    long setupTicks() default 0L;

    int attempts() default 1;

    int requiredSuccesses() default 1;
}
