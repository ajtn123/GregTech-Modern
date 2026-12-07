package com.gregtechceu.gtceu.gametest.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a static method taking a {@link net.minecraft.server.level.ServerLevel}, run before the tests of a batch.
 * Minecraft 26.1 removed its own annotation; {@link GTGameTests} runs these from the batch's test environment.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface BeforeBatch {

    String batch();
}
